package com.babywhat.app.ui.cry

import android.annotation.SuppressLint
import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.babywhat.app.analysis.CareContext
import com.babywhat.app.analysis.CryAnalysis
import com.babywhat.app.analysis.CryFeatureExtractor
import com.babywhat.app.analysis.CryFeatures
import com.babywhat.app.analysis.CryReason
import com.babywhat.app.analysis.CryReasonEngine
import com.babywhat.app.analysis.SoundCheck
import com.babywhat.app.audio.CryRecorder
import com.babywhat.app.audio.YamnetCryDetector
import com.babywhat.app.data.CareRepository
import com.babywhat.app.data.CryRepository
import com.babywhat.app.data.ProfileRepository
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.model.CareEvent
import com.babywhat.app.ui.log.CareActionsViewModel
import com.babywhat.app.ui.util.ticker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.atomic.AtomicBoolean

sealed interface CryUiState {
    data object Idle : CryUiState

    data class Recording(val elapsedMillis: Long, val levels: List<Float>) : CryUiState {
        val canFinish: Boolean get() = elapsedMillis >= CryViewModel.MIN_RECORD_MS
    }

    data object Analyzing : CryUiState

    data class Result(
        val analysis: CryAnalysis,
        val features: CryFeatures,
        /** 저장된 기록 id. 울음이 감지되지 않았으면 저장하지 않아 null. */
        val recordId: Long?,
        val confirmed: CryReason?,
        /** YAMNet 소리 분류 결과. 모델을 쓸 수 없으면 null. */
        val sound: SoundCheck? = null,
    ) : CryUiState

    data class Failed(val message: String) : CryUiState
}

class CryViewModel(
    careRepository: CareRepository,
    private val cryRepository: CryRepository,
    profileRepository: ProfileRepository,
    private val recorder: CryRecorder,
    private val yamnet: () -> YamnetCryDetector?,
) : CareActionsViewModel(careRepository) {
    private val extractor = CryFeatureExtractor()
    private val engine = CryReasonEngine()

    private val profile = profileRepository.profile.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val recentEvents = careRepository
        .observeSince(System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** 대기 화면에 보여 주는 "함께 참고하는 기록". */
    val careContext: StateFlow<CareContext> = combine(profile, recentEvents, ticker(30_000L)) { p, events, now ->
        contextAt(p, events, now)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), contextAt(null, emptyList(), System.currentTimeMillis()))

    val ongoingSleep: StateFlow<CareEvent?> = recentEvents
        .map { events -> events.firstOrNull { it.isOngoingSleep } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _state = MutableStateFlow<CryUiState>(CryUiState.Idle)
    val state: StateFlow<CryUiState> = _state.asStateFlow()

    private val stopRequested = AtomicBoolean(false)
    private var job: Job? = null

    /** 화면에서 마이크 권한을 확인한 뒤에만 호출한다. */
    @SuppressLint("MissingPermission")
    fun start() {
        if (job?.isActive == true) return
        stopRequested.set(false)
        _state.value = CryUiState.Recording(0, emptyList())
        job = viewModelScope.launch {
            val startedAt = SystemClock.elapsedRealtime()
            val levels = ArrayDeque<Float>()
            val pcm = try {
                recorder.record(MAX_RECORD_MS, stopRequested = { stopRequested.get() }) { level ->
                    val snapshot = synchronized(levels) {
                        levels.addLast(level)
                        while (levels.size > LEVEL_HISTORY) levels.removeFirst()
                        levels.toList()
                    }
                    _state.value = CryUiState.Recording(SystemClock.elapsedRealtime() - startedAt, snapshot)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = CryUiState.Failed(e.message ?: "녹음하다가 문제가 생겼어요.")
                return@launch
            }
            if (pcm.size < recorder.sampleRate * MIN_RECORD_MS / 1000) {
                _state.value = CryUiState.Failed("녹음이 너무 짧아요. 3초 이상 들려주세요.")
                return@launch
            }

            _state.value = CryUiState.Analyzing
            val now = System.currentTimeMillis()
            val context = contextAt(profile.value, recentEvents.value, now)
            val personal = cryRepository.personalModel()
            val (features, analysis, sound) = withContext(Dispatchers.Default) {
                val raw = extractor.extract(pcm, recorder.sampleRate)
                // YAMNet이 울음이 아니라고 보면(고양이·웃음·말소리 등) 울음으로 치지 않는다.
                val y = runCatching { yamnet()?.classify(pcm, recorder.sampleRate) }.getOrNull()
                val check = y?.let { SoundCheck.of(it.cryScore, it.peakCryScore, it.topLabel, it.topScore) }
                val f = if (raw.cryDetected && check?.isCry == false) raw.copy(cryDetected = false) else raw
                Triple(f, engine.analyze(f, context, personal), check)
            }
            val recordId = if (features.cryDetected) cryRepository.save(features, analysis, now) else null
            _state.value = CryUiState.Result(analysis, features, recordId, confirmed = null, sound = sound)
        }
    }

    /** 최소 녹음 시간이 지나면 기다리지 않고 바로 분석한다. */
    fun finishNow() {
        stopRequested.set(true)
    }

    fun cancel() {
        job?.cancel()
        job = null
        _state.value = CryUiState.Idle
    }

    fun reset() {
        _state.value = CryUiState.Idle
    }

    /** 부모가 알려 준 실제 이유를 저장한다 (null이면 지움). */
    fun confirm(reason: CryReason?) {
        val current = _state.value as? CryUiState.Result ?: return
        val id = current.recordId ?: return
        _state.value = current.copy(confirmed = reason)
        viewModelScope.launch { cryRepository.setConfirmed(id, reason) }
    }

    private fun contextAt(profile: BabyProfile?, events: List<CareEvent>, now: Long): CareContext {
        val time = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault())
        return CareContext.from(events, now, profile?.ageDays(time.toLocalDate()), time.hour)
    }

    companion object {
        const val MAX_RECORD_MS = 10_000L
        const val MIN_RECORD_MS = 3_000L
        const val LEVEL_HISTORY = 48
    }
}
