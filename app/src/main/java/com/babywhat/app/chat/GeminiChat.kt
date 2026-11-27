package com.babywhat.app.chat

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL

/** 대화 한 줄. */
data class ChatTurn(val fromUser: Boolean, val text: String)

/** Gemini API가 오류 상태 코드를 돌려줬을 때. */
class GeminiException(val status: Int, message: String) : Exception(message)

/** Google 검색으로 찾은 웹 출처 하나. */
data class WebSource(val title: String, val uri: String)

/**
 * Google 검색 근거 정보. searchEntryHtml은 Google이 보여 주라고 요구하는 '검색 추천' 칩(HTML)이다.
 */
data class Grounding(val sources: List<WebSource>, val queries: List<String>, val searchEntryHtml: String?) {
    fun merge(other: Grounding?): Grounding = if (other == null) this else Grounding(
        sources = (sources + other.sources).distinctBy { it.uri },
        queries = (queries + other.queries).distinct(),
        searchEntryHtml = other.searchEntryHtml ?: searchEntryHtml,
    )
}

/** SSE 한 조각을 해석한 결과. */
data class StreamPiece(val text: String, val finishReason: String?, val blockReason: String?, val grounding: Grounding? = null)

/** 스트리밍이 끝난 뒤의 결과. */
data class StreamOutcome(val finishReason: String?, val grounding: Grounding?)

/**
 * Google Gemini API(REST, streamGenerateContent + SSE)로 육아 질문에 답한다.
 * 앱 안에서 찾은 육아 자료를 마지막 질문에 붙여 보내고 그 자료를 먼저 근거로 쓰게 한다.
 * webSearch가 켜져 있으면 자료가 부족할 때 Google 검색(그라운딩)으로 보완하고, 웹 출처를 함께 돌려받는다.
 */
class GeminiChat(private val apiKey: String, private val webSearch: Boolean = true, private val model: String = MODEL) {

    /**
     * 답변을 스트리밍으로 받으며 onText로 조각을 넘긴다. 끝나면 마지막 finishReason(또는 차단 사유)과 검색 근거를 돌려준다.
     * 네트워크를 쓰므로 IO 디스패처에서 부른다. 코루틴이 취소되면 연결을 끊는다.
     */
    suspend fun stream(history: List<ChatTurn>, question: String, documents: List<RetrievedChunk>, ageMonths: Int?, onText: (String) -> Unit): StreamOutcome {
        val body = buildRequest(history.takeLast(MAX_HISTORY_TURNS), buildUserMessage(question, documents, ageMonths), webSearch).toString()
        val conn = (URL("$BASE_URL/$model:streamGenerateContent?alt=sse").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("x-goog-api-key", apiKey)
        }
        val cancelHandle = currentCoroutineContext().job.invokeOnCompletion { conn.disconnect() }
        try {
            val t0 = System.currentTimeMillis()
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val status = conn.responseCode
            Log.d(TAG, "HTTP $status after ${System.currentTimeMillis() - t0}ms (model=$model, webSearch=$webSearch)")
            if (status !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                val msg = parseErrorMessage(err) ?: "HTTP $status"
                Log.w(TAG, "Gemini HTTP $status (model=$model, webSearch=$webSearch): $msg")
                throw GeminiException(status, msg)
            }
            var last: String? = null
            var grounding: Grounding? = null
            conn.inputStream.bufferedReader(Charsets.UTF_8).useLines { lines ->
                for (line in lines) {
                    currentCoroutineContext().ensureActive()
                    val piece = parseSseLine(line) ?: continue
                    if (piece.text.isNotEmpty()) onText(piece.text)
                    piece.blockReason?.let { last = "BLOCKED:$it" }
                    piece.finishReason?.let { last = it }
                    piece.grounding?.let { grounding = grounding?.merge(it) ?: it }
                }
            }
            return StreamOutcome(last, grounding)
        } finally {
            cancelHandle.dispose()
            conn.disconnect()
        }
    }

    companion object {
        const val MODEL = "gemini-3.5-flash"

        /** 앞 모델이 붐비거나(503) 무료 한도가 없으면(429) 차례로 시도한다. 모두 thinkingLevel을 받는 Gemini 3 계열이다. */
        val MODELS = listOf(MODEL, "gemini-3.8-flash", "gemini-3.7-flash")

        /** 첫 답이 늦을 때 함께 묻는 가장 가벼운 모델 (ModelRace의 보험 요청). */
        const val HEDGE_MODEL = "gemini-3.5-flash-lite"
        private const val TAG = "GeminiChat"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val MAX_HISTORY_TURNS = 6
        private val json = Json { ignoreUnknownKeys = true }

        /** 고정된 시스템 지시 (요청마다 바뀌는 문서·질문은 마지막 사용자 메시지에 넣는다). */
        fun systemPrompt(webSearch: Boolean): String {
            val supplement = if (webSearch) {
                "- 자료에 없거나 부족한 부분은 Google 검색으로 확인해 보완하세요. 질병관리청, 보건복지부, 대한소아청소년과학회, WHO, 미국소아과학회(AAP) 같은 공신력 있는 출처를 우선하고, 개인 블로그·커뮤니티 글은 근거로 쓰지 마세요."
            } else {
                "- 자료에 없거나 부족한 부분은 널리 인정되는 일반 육아 지식으로 보완할 수 있어요. 확실하지 않으면 추측하지 말고 소아청소년과에 확인해 보라고 말하세요."
            }
            return """
                당신은 육아 앱 '베이비왓'의 육아 도우미입니다. 처음 아기를 키우는 부모의 질문에 답합니다.

                답하는 방법:
                - 사용자 메시지의 <documents> 안 앱 자료를 가장 먼저 근거로 쓰세요. 앱 자료와 다른 정보가 있으면 앱 자료를 따르세요.
                $supplement
                - 앱 자료 밖의 내용으로 답한 부분은 "📎 앱 자료 밖 정보:"로 시작하는 단락으로 따로 적어, 부모가 구분할 수 있게 하세요. 앱 자료만으로 충분하면 이 단락을 쓰지 마세요.
                - 한국어 해요체로, 피곤한 부모가 바로 읽을 수 있게 짧게 답하세요. 핵심부터 말하고, 할 일은 3~5개 이내의 목록으로 정리하세요.
                - 앱 자료를 참고했다면 답 끝에 "참고: 제목1, 제목2"처럼 한 줄로 적으세요. 웹 주소(URL)는 앱이 따로 보여 주니 답에 쓰지 마세요.
                - 약은 종류나 용량을 정해 주지 말고, 체중에 맞는 용량을 의사·약사와 확인하라고 안내하세요.
                - 진단하지 마세요. 걱정되는 증상이면 진료를 권하세요.

                안전:
                - 숨쉬기 힘들어함, 입술이 파래짐, 경련, 깨워도 잘 안 깸, 생후 3개월 미만 38℃ 이상 발열 같은 응급 신호가 있으면 가장 먼저 119나 응급실을 안내하세요.
                - 부모가 자신이나 아기를 해치고 싶다거나 죽고 싶다고 하면, 비난하지 말고 공감한 뒤 자살예방상담전화 109(24시간)에 바로 전화하도록 안내하고, 아기를 아기 침대에 똑바로 눕혀 안전하게 두라고 알려 주세요.
                - 아기를 절대 흔들지 말라는 안내가 필요하면 분명히 말하세요.
            """.trimIndent()
        }

        internal fun buildRequest(history: List<ChatTurn>, userMessage: String, webSearch: Boolean = true): JsonObject = buildJsonObject {
            putJsonObject("systemInstruction") {
                putJsonArray("parts") { addJsonObject { put("text", systemPrompt(webSearch)) } }
            }
            if (webSearch) {
                putJsonArray("tools") { addJsonObject { putJsonObject("google_search") {} } }
            }
            putJsonArray("contents") {
                (history.map { it.fromUser to it.text } + (true to userMessage)).forEach { (fromUser, text) ->
                    addJsonObject {
                        put("role", if (fromUser) "user" else "model")
                        putJsonArray("parts") { addJsonObject { put("text", text) } }
                    }
                }
            }
            putJsonObject("generationConfig") {
                put("maxOutputTokens", 8192)
                // 기본(깊은 생각)은 첫 글자가 나오기까지 1분 넘게 걸릴 수 있어, 짧게 생각하고 바로 답하게 한다.
                putJsonObject("thinkingConfig") { put("thinkingLevel", "low") }
            }
        }

        internal fun buildUserMessage(question: String, documents: List<RetrievedChunk>, ageMonths: Int?): String = buildString {
            appendLine("<documents>")
            if (documents.isEmpty()) appendLine("(관련 자료를 찾지 못했어요)")
            documents.forEachIndexed { i, d ->
                appendLine("<document index=\"${i + 1}\" title=\"${d.chunk.title}\">")
                appendLine(d.chunk.text)
                appendLine("</document>")
            }
            appendLine("</documents>")
            ageMonths?.let { appendLine("아기 월령: 생후 ${it}개월") }
            appendLine()
            append("질문: ").append(question)
        }

        /** "data: {...}" 한 줄을 해석한다. 데이터 줄이 아니거나 읽을 수 없으면 null. */
        internal fun parseSseLine(line: String): StreamPiece? {
            if (!line.startsWith("data:")) return null
            val payload = line.removePrefix("data:").trim()
            if (payload.isEmpty() || payload == "[DONE]") return null
            val obj = runCatching { json.parseToJsonElement(payload).jsonObject }.getOrNull() ?: return null
            val candidate = (obj["candidates"] as? JsonArray)?.firstOrNull()?.jsonObject
            val text = (candidate?.get("content") as? JsonObject)?.get("parts")?.jsonArray
                ?.mapNotNull { part ->
                    val p = part.jsonObject
                    // 생각 요약(thought=true)은 화면에 보여 주지 않는다.
                    if (p["thought"]?.jsonPrimitive?.contentOrNull == "true") null else p["text"]?.jsonPrimitive?.contentOrNull
                }
                ?.joinToString("").orEmpty()
            val finish = candidate?.get("finishReason")?.jsonPrimitive?.contentOrNull
            val block = (obj["promptFeedback"] as? JsonObject)?.get("blockReason")?.jsonPrimitive?.contentOrNull
            val grounding = (candidate?.get("groundingMetadata") as? JsonObject)?.let(::parseGrounding)
            return StreamPiece(text, finish, block, grounding)
        }

        /** groundingMetadata에서 웹 출처, 검색어, 검색 추천 HTML을 꺼낸다. */
        internal fun parseGrounding(meta: JsonObject): Grounding? {
            val sources = (meta["groundingChunks"] as? JsonArray).orEmpty().mapNotNull { c ->
                val web = (c as? JsonObject)?.get("web") as? JsonObject ?: return@mapNotNull null
                val uri = web["uri"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                WebSource(web["title"]?.jsonPrimitive?.contentOrNull ?: uri, uri)
            }.distinctBy { it.uri }
            val queries = (meta["webSearchQueries"] as? JsonArray).orEmpty().mapNotNull { it.jsonPrimitive.contentOrNull }
            val html = ((meta["searchEntryPoint"] as? JsonObject)?.get("renderedContent"))?.jsonPrimitive?.contentOrNull
            return if (sources.isEmpty() && queries.isEmpty() && html == null) null else Grounding(sources, queries, html)
        }

        /** {"error": {"code": 400, "message": "...", "status": "..."}} 에서 메시지를 꺼낸다. */
        internal fun parseErrorMessage(body: String): String? = runCatching {
            json.parseToJsonElement(body).jsonObject["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
        }.getOrNull()
    }
}
