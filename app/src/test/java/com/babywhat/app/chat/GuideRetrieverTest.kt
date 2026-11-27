package com.babywhat.app.chat

import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideRetrieverTest {
    private val retriever = GuideRetriever.fromCatalog()

    private fun topArticles(q: String, n: Int = 3) = retriever.search(q, n).mapNotNull { it.chunk.articleId }

    @Test
    fun findsRelevantArticles() {
        assertTrue(topArticles("아기가 열이 38도예요").contains("fever"))
        assertTrue(topArticles("트림은 어떻게 시켜요?").contains("burping"))
        assertTrue(topArticles("이유식은 언제 시작해요?").contains("starting-solids"))
        assertTrue(topArticles("배꼽이 아직 안 떨어졌어요").contains("umbilical-cord"))
        assertTrue(topArticles("흰색 변을 봤어요").contains("stool-colors"))
    }

    @Test
    fun findsVaccineAndMindCareChunks() {
        assertTrue(retriever.search("2개월 예방접종 뭐 맞아요", 5).any { it.chunk.id.startsWith("vaccine-") })
        assertTrue(retriever.search("산후우울 상담 전화번호", 5).any { it.chunk.id == "mindcare-services" || it.chunk.articleId == "postpartum-mental-health" })
    }

    @Test
    fun unrelatedQueryReturnsLittle() {
        assertTrue(retriever.search("주식 투자 추천", 5).isEmpty())
        assertTrue(retriever.search("   ", 5).isEmpty())
    }

    @Test
    fun bigramsIgnoreSpacesAndPunctuation() {
        assertEquals(listOf("트림", "어떻", "떻게"), GuideRetriever.bigrams("트림, 어떻게?"))
    }

    @Test
    fun userMessageCarriesDocumentsAgeAndQuestionOnly() {
        val docs = retriever.search("트림은 어떻게 시켜요?", 3)
        val msg = GeminiChat.buildUserMessage("트림은 어떻게 시켜요?", docs, ageMonths = 1)
        assertTrue(msg.startsWith("<documents>"))
        assertTrue(msg.contains("트림시키는 방법"))
        assertTrue(msg.contains("아기 월령: 생후 1개월"))
        assertTrue(msg.endsWith("질문: 트림은 어떻게 시켜요?"))
        assertTrue(GeminiChat.buildUserMessage("x", emptyList(), null).contains("관련 자료를 찾지 못했어요"))
    }

    @Test
    fun geminiRequestShape() {
        val req = GeminiChat.buildRequest(listOf(ChatTurn(true, "안녕"), ChatTurn(false, "안녕하세요")), "질문")
        val contents = req["contents"]!!.jsonArray
        assertEquals(listOf("user", "model", "user"), contents.map { it.jsonObject["role"]!!.jsonPrimitive.content })
        assertTrue(req["systemInstruction"]!!.toString().contains("베이비왓"))
        assertEquals("8192", req["generationConfig"]!!.jsonObject["maxOutputTokens"]!!.jsonPrimitive.content)
        // 기본은 Google 검색 도구를 붙이고, 끄면 빼며 지시문도 바뀐다.
        assertTrue(req["tools"]!!.jsonArray.single().jsonObject.containsKey("google_search"))
        assertTrue(req["systemInstruction"]!!.toString().contains("Google 검색"))
        val noSearch = GeminiChat.buildRequest(emptyList(), "질문", webSearch = false)
        assertTrue(noSearch["tools"] == null)
        assertTrue(!noSearch["systemInstruction"]!!.toString().contains("Google 검색"))
        assertTrue(noSearch["systemInstruction"]!!.toString().contains("앱 자료 밖 정보"))
    }

    @Test
    fun groundingParsing() {
        val line = """data: {"candidates":[{"content":{"parts":[{"text":"끝"}]},"finishReason":"STOP","groundingMetadata":{"webSearchQueries":["아기 손톱 깎기 시기"],"searchEntryPoint":{"renderedContent":"<div>chips</div>"},"groundingChunks":[{"web":{"uri":"https://example.org/a","title":"kdca.go.kr"}},{"web":{"uri":"https://example.org/a","title":"dup"}},{"retrievedContext":{}}]}}]}"""
        val g = GeminiChat.parseSseLine(line)!!.grounding!!
        assertEquals(listOf(WebSource("kdca.go.kr", "https://example.org/a")), g.sources)
        assertEquals(listOf("아기 손톱 깎기 시기"), g.queries)
        assertEquals("<div>chips</div>", g.searchEntryHtml)
        val merged = g.merge(Grounding(listOf(WebSource("b", "https://example.org/b")), listOf("x"), null))
        assertEquals(2, merged.sources.size)
        assertEquals("<div>chips</div>", merged.searchEntryHtml)
        assertEquals(null, GeminiChat.parseSseLine("""data: {"candidates":[{"content":{"parts":[{"text":"a"}]}}]}""")!!.grounding)
    }

    @Test
    fun geminiSseParsing() {
        val chunk = """data: {"candidates":[{"content":{"role":"model","parts":[{"text":"트림은 "},{"text":"이렇게"}]}}]}"""
        assertEquals(StreamPiece("트림은 이렇게", null, null), GeminiChat.parseSseLine(chunk))
        val last = """data: {"candidates":[{"content":{"parts":[{"text":"요."}]},"finishReason":"STOP"}]}"""
        assertEquals("STOP", GeminiChat.parseSseLine(last)!!.finishReason)
        val thought = """data: {"candidates":[{"content":{"parts":[{"text":"생각","thought":true},{"text":"답"}]}}]}"""
        assertEquals("답", GeminiChat.parseSseLine(thought)!!.text)
        val blocked = """data: {"promptFeedback":{"blockReason":"SAFETY"}}"""
        assertEquals("SAFETY", GeminiChat.parseSseLine(blocked)!!.blockReason)
        assertEquals(null, GeminiChat.parseSseLine(""))
        assertEquals(null, GeminiChat.parseSseLine("data: not-json"))
        assertEquals("API key not valid.", GeminiChat.parseErrorMessage("""{"error":{"code":400,"message":"API key not valid.","status":"INVALID_ARGUMENT"}}"""))
    }

    @Test
    fun apiKeyFormat() {
        assertTrue(ApiKeyStore.isValidFormat("AIzaSyExampleExampleExample"))
        assertTrue(!ApiKeyStore.isValidFormat("ㅑㅜㅍ먀ㅇ-ㅅㄷㄴㅅ-됴"))
        assertTrue(!ApiKeyStore.isValidFormat("short"))
        assertTrue(!ApiKeyStore.isValidFormat("has space inside key"))
    }

    @Test
    fun safetyFlags() {
        assertEquals(setOf(SafetyFlag.CRISIS), SafetyCheck.check("요즘 너무 힘들어서 죽고 싶어요"))
        assertEquals(setOf(SafetyFlag.CRISIS), SafetyCheck.check("죽고 시퍼요"))
        assertEquals(setOf(SafetyFlag.EMERGENCY), SafetyCheck.check("아기가 경련을 해요"))
        assertTrue(SafetyCheck.check("트림 시키는 법 알려줘").isEmpty())
    }
}
