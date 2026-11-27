package com.babywhat.app.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babywhat.app.data.ProfileRepository
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Period

data class SourceRef(val title: String, val articleId: String?)

data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val sources: List<SourceRef> = emptyList(),
    val flags: Set<SafetyFlag> = emptySet(),
    val streaming: Boolean = false,
    val isError: Boolean = false,
    val webSources: List<WebSource> = emptyList(),
    /** Google 검색을 썼을 때 함께 보여 줘야 하는 '검색 추천' HTML. */
    val searchEntryHtml: String? = null,
)

class ChatViewModel(
    private val apiKeys: ApiKeyStore,
    private val profiles: ProfileRepository,
) : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    val hasKey: StateFlow<Boolean> = apiKeys.effectiveKey.map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ApiKeyStore.BUILT_IN_KEY != null)

    /** 이 키로 Google 검색 보완을 쓸 수 없다고 확인되면 이번 실행 동안 검색 없이 묻는다. */
    val searchUnavailable = MutableStateFlow(false)

    private var retriever: GuideRetriever? = null
    private var job: Job? = null
    private var nextId = 0L

    val isSending: Boolean get() = job?.isActive == true

    fun send(rawQuestion: String) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || isSending) return
        val history = _messages.value.filter { !it.isError && it.text.isNotBlank() }.map { ChatTurn(it.fromUser, it.text) }
        val userId = nextId++
        val replyId = nextId++
        _messages.update { it + ChatMessage(userId, fromUser = true, text = question) }

        job = viewModelScope.launch {
            val flags = SafetyCheck.check(question)
            val docs = withContext(Dispatchers.Default) {
                val r = retriever ?: GuideRetriever.fromCatalog().also { retriever = it }
                val found = r.search(question, limit = 5)
                if (SafetyFlag.CRISIS in flags) {
                    // 위기 질문에는 상담 기관과 마음 건강 자료를 반드시 근거로 붙이고, 글자만 겹친 자료는 뺀다.
                    val crisisIds = listOf("mindcare-services", "postpartum-mental-health#summary")
                    val forced = crisisIds.mapNotNull { id -> r.chunk(id)?.let { RetrievedChunk(it, Double.MAX_VALUE) } }
                    forced + found.filter { it.chunk.articleId in setOf("postpartum-mental-health", "teamwork-rest", "purple-crying-shaken-baby") }
                } else {
                    found
                }
            }
            val sources = docs.map { SourceRef(it.chunk.title.substringBefore(" - "), it.chunk.articleId) }
                .distinctBy { it.articleId ?: it.title }
            _messages.update { it + ChatMessage(replyId, fromUser = false, text = "", sources = sources, flags = flags, streaming = true) }

            val key = apiKeys.effectiveKey.first()
            if (key == null) {
                finish(replyId, if (sources.isEmpty()) NO_KEY_NO_DOCS else NO_KEY_WITH_DOCS, isError = false)
                return@launch
            }
            val ageMonths = profiles.profile.first()?.let { Period.between(it.birthDate, LocalDate.now()).toTotalMonths().toInt() }
            // 위기 질문은 검색 없이 앱의 상담 기관 안내에 집중한다.
            val webSearch = apiKeys.webSearch.first() && SafetyFlag.CRISIS !in flags
            try {
                val outcome = withContext(Dispatchers.IO) {
                    ModelRace { model, search, onText ->
                        GeminiChat(key, search, model).stream(history, question, docs, ageMonths, onText)
                    }.run(
                        webSearch = webSearch && !searchUnavailable.value,
                        onText = { piece -> append(replyId, piece) },
                        onSearchUnavailable = { searchUnavailable.value = true },
                    )
                }
                outcome.grounding?.let { g ->
                    _messages.update { list ->
                        list.map { if (it.id == replyId) it.copy(webSources = g.sources.take(MAX_WEB_SOURCES), searchEntryHtml = g.searchEntryHtml) else it }
                    }
                }
                val finishReason = outcome.finishReason
                when {
                    finishReason == null || finishReason == "STOP" -> finish(replyId, null, isError = false)
                    finishReason == "MAX_TOKENS" -> finish(replyId, null, isError = false)
                    else -> finish(replyId, "이 질문에는 답하기 어려워요. 걱정되는 증상이면 소아청소년과에 문의해 주세요.", isError = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: GeminiException) {
                val msg = when {
                    e.status == 400 && e.message.orEmpty().contains("API key", ignoreCase = true) ->
                        "API 키가 올바르지 않아요. 설정에서 Gemini API 키를 확인해 주세요."
                    e.status == 401 || e.status == 403 -> "이 API 키로는 Gemini를 쓸 수 없어요. 키와 권한을 확인해 주세요."
                    e.status == 429 -> "이 API 키의 무료 사용 한도에 닿았어요. 잠시 뒤(하루 한도라면 내일) 다시 물어봐 주세요."
                    e.status == 503 -> "지금 Gemini 서버에 사용자가 몰려 답할 수 없어요. 잠시 뒤 다시 물어봐 주세요."
                    e.status >= 500 -> "AI 서버에서 문제가 생겼어요(${e.status}). 잠시 뒤 다시 시도해 주세요."
                    else -> "요청을 처리하지 못했어요(${e.status}). ${e.message}"
                }
                finish(replyId, msg, isError = true)
            } catch (e: SocketTimeoutException) {
                finish(replyId, "AI 답변이 너무 오래 걸려서 멈췄어요. 잠시 뒤 다시 물어봐 주세요.", isError = true)
            } catch (e: IOException) {
                finish(replyId, "인터넷에 연결할 수 없어요. 연결을 확인해 주세요.", isError = true)
            } catch (e: IllegalArgumentException) {
                // 예: 키에 영문·숫자가 아닌 글자가 섞여 HTTP 헤더에 넣을 수 없을 때
                finish(replyId, "API 키 형식이 올바르지 않아요. 설정에서 키를 다시 붙여 넣어 주세요.", isError = true)
            }
        }
    }

    fun stop() {
        job?.cancel()
        _messages.update { list -> list.map { if (it.streaming) it.copy(streaming = false) else it } }
    }

    fun clear() {
        stop()
        _messages.value = emptyList()
    }

    private fun append(id: Long, piece: String) {
        _messages.update { list -> list.map { if (it.id == id) it.copy(text = it.text + piece) else it } }
    }

    private fun finish(id: Long, replaceText: String?, isError: Boolean) {
        _messages.update { list ->
            list.map {
                if (it.id != id) it else it.copy(
                    text = replaceText ?: it.text.ifBlank { "답변을 받지 못했어요. 다시 물어봐 주세요." },
                    streaming = false,
                    isError = isError,
                )
            }
        }
    }

    companion object {
        private const val MAX_WEB_SOURCES = 5
        private const val NO_KEY_WITH_DOCS = "AI 답변을 쓰려면 설정에서 Gemini API 키를 넣어 주세요. 대신 질문과 관련된 육아 정보 글을 찾았어요. 아래 글을 눌러 확인해 보세요."
        private const val NO_KEY_NO_DOCS = "AI 답변을 쓰려면 설정에서 Gemini API 키를 넣어 주세요. 앱의 육아 정보에서는 관련 글을 찾지 못했어요."
    }
}
