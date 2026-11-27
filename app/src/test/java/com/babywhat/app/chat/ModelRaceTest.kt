package com.babywhat.app.chat

import java.net.SocketTimeoutException
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelRaceTest {
    private val models = listOf("main", "second")
    private val hedge = "lite"

    /** 모델별로 (첫 글자까지 걸리는 시간, 결과)를 정한 가짜 호출. 결과가 예외면 그 시간 뒤에 던진다. */
    private class Fake(private val plan: Map<String, Pair<Long, Any>>) {
        val calls = mutableListOf<Pair<String, Boolean>>()
        val call: ModelCall = { model, search, onText ->
            calls += model to search
            val (wait, outcome) = plan.getValue(if (search) "$model+search" else model).let { it }
            delay(wait)
            when (outcome) {
                is Exception -> throw outcome
                else -> {
                    onText("$outcome ")
                    delay(100)
                    onText("끝")
                    StreamOutcome("STOP", null)
                }
            }
        }
    }

    private fun race(fake: Fake) = ModelRace(models, hedge, hedgeAfterMs = 12_000, call = fake.call)

    @Test
    fun fastMainModelNeverStartsHedge() = runTest {
        val fake = Fake(mapOf("main" to (5_000L to "본답")))
        val text = StringBuilder()
        race(fake).run(false, { text.append(it) })
        assertEquals("본답 끝", text.toString())
        assertEquals(listOf("main" to false), fake.calls)
    }

    @Test
    fun slowMainModelLosesToHedge() = runTest {
        val fake = Fake(mapOf("main" to (25_000L to "본답"), "lite" to (3_000L to "가벼운답")))
        val text = StringBuilder()
        race(fake).run(false, { text.append(it) })
        assertEquals("가벼운답 끝", text.toString())
        // 보험 요청은 12초에 시작해 3초 만에 첫 글자 → 25초를 다 기다리지 않는다
        assertTrue("took ${currentTime}ms", currentTime < 16_000)
    }

    @Test
    fun searchQuotaFallsBackWithoutSearch() = runTest {
        val fake = Fake(mapOf("main+search" to (500L to GeminiException(429, "quota")), "main" to (4_000L to "본답")))
        var noSearch = false
        val text = StringBuilder()
        race(fake).run(true, { text.append(it) }, onSearchUnavailable = { noSearch = true })
        assertTrue(noSearch)
        assertEquals(listOf("main" to true, "main" to false), fake.calls)
        assertEquals("본답 끝", text.toString())
    }

    @Test
    fun allMainModelsFailingStartsHedgeImmediately() = runTest {
        val fake = Fake(mapOf(
            "main" to (1_000L to GeminiException(503, "busy")),
            "second" to (1_000L to SocketTimeoutException("timeout")),
            "lite" to (2_000L to "가벼운답"),
        ))
        val text = StringBuilder()
        race(fake).run(false, { text.append(it) })
        assertEquals("가벼운답 끝", text.toString())
        assertTrue("took ${currentTime}ms", currentTime < 6_000)
    }

    @Test
    fun keyErrorFailsFastWithoutHedge() = runTest {
        val fake = Fake(mapOf("main" to (300L to GeminiException(400, "API key not valid."))))
        val error = runCatching { race(fake).run(false, {}) }.exceptionOrNull()
        assertTrue(error is GeminiException && error.status == 400)
        assertFalse(fake.calls.any { it.first == "lite" })
    }

    @Test
    fun everythingFailingReportsError() = runTest {
        val fake = Fake(mapOf(
            "main" to (1_000L to GeminiException(503, "busy")),
            "second" to (1_000L to GeminiException(503, "busy")),
            "lite" to (1_000L to GeminiException(503, "busy")),
        ))
        val error = runCatching { race(fake).run(false, {}) }.exceptionOrNull()
        assertTrue(error is GeminiException && error.status == 503)
    }
}
