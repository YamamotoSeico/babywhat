package com.babywhat.app.chat

import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 모델 하나에 한 번 묻는 함수. 실제로는 GeminiChat.stream을 감싼다. */
typealias ModelCall = suspend (model: String, webSearch: Boolean, onText: (String) -> Unit) -> StreamOutcome

/**
 * 답을 오래 기다리지 않도록 모델을 고른다.
 *
 * - 기본 경로: [models]를 차례로 시도한다. 검색을 켠 요청이 429·400이면 검색 없이 같은 모델로 다시 묻고,
 *   503·500·429·404나 첫 응답 시간 초과면 다음 모델로 넘어간다.
 * - 보험 요청: [hedgeAfterMs] 안에 첫 글자가 오지 않으면 가장 가벼운 [hedgeModel]에도 동시에 묻는다.
 *   먼저 글자를 보낸 쪽만 화면에 쓰고, 다른 쪽은 취소한다. 기본 경로가 모두 실패해도 곧바로 보험 요청을 띄운다.
 * - 키 오류(400 "API key", 401, 403)나 키 형식 오류는 다른 모델로 바꿔도 소용없어서 바로 실패시킨다.
 */
class ModelRace(
    private val models: List<String> = GeminiChat.MODELS,
    private val hedgeModel: String = GeminiChat.HEDGE_MODEL,
    private val hedgeAfterMs: Long = HEDGE_AFTER_MS,
    private val call: ModelCall,
) {
    suspend fun run(webSearch: Boolean, onText: (String) -> Unit, onSearchUnavailable: () -> Unit = {}): StreamOutcome = coroutineScope {
        val winner = AtomicReference<String?>(null)
        val result = CompletableDeferred<StreamOutcome>()
        val hedgeStarted = AtomicBoolean(false)
        val pending = AtomicInteger(0)
        val firstError = AtomicReference<Exception?>(null)

        // 먼저 글자를 보낸(또는 먼저 끝난) 시도만 화면에 쓴다.
        fun claims(tag: String) = winner.compareAndSet(null, tag) || winner.get() == tag
        fun gate(tag: String): (String) -> Unit = { piece -> if (claims(tag)) onText(piece) }

        lateinit var startHedge: () -> Unit
        fun attempt(tag: String, block: suspend ((String) -> Unit) -> StreamOutcome) {
            pending.incrementAndGet()
            launch {
                try {
                    val out = block(gate(tag))
                    if (claims(tag)) result.complete(out)
                    pending.decrementAndGet()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    firstError.compareAndSet(null, e)
                    val fatal = isFatal(e)
                    if (!fatal && tag == PRIMARY) startHedge()
                    if (fatal || pending.decrementAndGet() == 0) result.completeExceptionally(firstError.get() ?: e)
                }
            }
        }
        startHedge = {
            if (winner.get() == null && hedgeStarted.compareAndSet(false, true)) {
                attempt(HEDGE) { cb -> call(hedgeModel, false, cb) }
            }
        }

        attempt(PRIMARY) { cb -> chain(webSearch, cb, onSearchUnavailable) }
        launch {
            delay(hedgeAfterMs)
            startHedge()
        }
        try {
            result.await()
        } finally {
            coroutineContext.cancelChildren()
        }
    }

    private suspend fun chain(webSearch: Boolean, onText: (String) -> Unit, onSearchUnavailable: () -> Unit): StreamOutcome {
        var search = webSearch
        var last: Exception? = null
        var emitted = false
        for (model in models.filter { it != hedgeModel }) {
            while (true) {
                try {
                    return call(model, search) { emitted = true; onText(it) }
                } catch (e: SocketTimeoutException) {
                    if (emitted) throw e
                    last = e
                    break
                } catch (e: GeminiException) {
                    last = e
                    when {
                        isFatal(e) -> throw e
                        search && (e.status == 429 || e.status == 400) -> {
                            search = false
                            onSearchUnavailable()
                        }
                        e.status == 429 || e.status == 404 || e.status >= 500 -> break
                        else -> throw e
                    }
                }
            }
        }
        throw last ?: GeminiException(503, "no model")
    }

    companion object {
        /** 이 시간 안에 첫 글자가 없으면 가벼운 모델에도 함께 묻는다. 평소 첫 글자는 6~10초 안에 온다. */
        const val HEDGE_AFTER_MS = 12_000L
        private const val PRIMARY = "primary"
        private const val HEDGE = "hedge"

        internal fun isFatal(e: Exception): Boolean = when (e) {
            is IllegalArgumentException -> true
            is GeminiException -> e.status == 401 || e.status == 403 ||
                (e.status == 400 && e.message.orEmpty().contains("API key", ignoreCase = true))
            else -> false
        }
    }
}
