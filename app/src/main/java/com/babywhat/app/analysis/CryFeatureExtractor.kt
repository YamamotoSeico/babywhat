package com.babywhat.app.analysis

import com.babywhat.app.analysis.dsp.Fft
import com.babywhat.app.analysis.dsp.YinPitchDetector
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * 16-bit PCM 녹음에서 울음 특징을 뽑는다. Android 의존성이 없어서 JVM 단위 테스트가 가능하다.
 *
 * 1. DC 제거 + 100Hz 고역 통과 (에어컨·손 떨림 같은 저음 잡음 제거)
 * 2. 40ms 프레임 / 10ms 간격으로 세기(dBFS) 계산, 배경 소음 대비 활성 구간 찾기
 * 3. 활성 프레임마다 YIN 음높이와 FFT 스펙트럼 특징 계산
 * 4. 활성 구간을 울음 단위로 묶고, 아기 울음 음역(F0 250Hz 이상)인 단위만 울음으로 인정
 * 5. 단위들의 길이·쉼·리듬·세기 변화 등 요약 통계 계산
 */
class CryFeatureExtractor(
    private val frameMs: Double = 40.0,
    private val hopMs: Double = 10.0,
) {
    fun extract(pcm: ShortArray, sampleRate: Int): CryFeatures {
        val durationSec = pcm.size.toDouble() / sampleRate
        val frameLen = (sampleRate * frameMs / 1000.0).roundToInt()
        val hop = (sampleRate * hopMs / 1000.0).roundToInt()
        if (pcm.size < frameLen * 2) return CryFeatures.empty(durationSec)

        val x = preprocess(pcm, sampleRate)
        val frameCount = 1 + (x.size - frameLen) / hop
        val hopSec = hop.toDouble() / sampleRate

        val db = DoubleArray(frameCount) { f ->
            val start = f * hop
            var sum = 0.0
            for (i in start until start + frameLen) sum += x[i] * x[i]
            (20.0 * log10(sqrt(sum / frameLen) + 1e-10)).coerceAtLeast(-100.0)
        }
        val noiseFloor = db.percentile(0.10)
        val loudLevel = db.percentile(0.95)
        val threshold = maxOf(noiseFloor + 10.0, loudLevel - 25.0, -60.0)
        val active = BooleanArray(frameCount) { db[it] > threshold }

        val yin = YinPitchDetector(sampleRate)
        val spectral = SpectralAnalyzer(sampleRate, frameLen)
        val f0 = DoubleArray(frameCount) { Double.NaN }
        val flatness = DoubleArray(frameCount) { Double.NaN }
        val centroid = DoubleArray(frameCount) { Double.NaN }
        val highBand = DoubleArray(frameCount) { Double.NaN }
        for (f in 0 until frameCount) {
            if (!active[f]) continue
            val start = f * hop
            val pitch = yin.detect(x, start, frameLen)
            if (pitch.isVoiced()) f0[f] = pitch.frequency
            val s = spectral.analyze(x, start)
            flatness[f] = s.flatness
            centroid[f] = s.centroidHz
            highBand[f] = s.highBandRatio
        }

        val runs = findRuns(
            closeGaps(active, maxGap = (0.06 / hopSec).roundToInt()),
            minLength = (0.12 / hopSec).roundToInt(),
        )
        val units = runs.map { (s, e) ->
            val voiced = (s until e).map { f0[it] }.filter { it.isFinite() }
            Segment(
                startFrame = s,
                endFrame = e,
                startSec = s * hopSec,
                endSec = e * hopSec,
                meanDb = (s until e).map { db[it] }.average(),
                medianF0 = voiced.percentile(0.5),
                voicedRatio = voiced.size.toDouble() / (e - s),
                truncated = s == 0 || e == frameCount,
            )
        }
        val cryUnits = units.filter { it.voicedRatio >= MIN_VOICED_RATIO && it.medianF0 >= MIN_CRY_F0 }
        val totalCrySec = cryUnits.sumOf { it.durationSec }
        val peakDb = db.max()
        if (cryUnits.isEmpty() || totalCrySec < MIN_TOTAL_CRY_SEC) {
            return CryFeatures.empty(durationSec).copy(
                cryUnitCount = cryUnits.size,
                totalCrySec = totalCrySec,
                noiseFloorDb = noiseFloor,
                peakDb = peakDb,
            )
        }

        val cryFrames = cryUnits.flatMap { it.startFrame until it.endFrame }
        val voicedF0 = cryFrames.map { f0[it] }.filter { it.isFinite() }
        val meanF0 = voicedF0.meanOrNaN()
        val meanCryDb = cryFrames.map { db[it] }.average()
        val snr = (meanCryDb - noiseFloor).coerceAtLeast(0.0)

        val complete = cryUnits.filter { !it.truncated }
        val durationBasis = complete.ifEmpty { cryUnits }
        val first = cryUnits.first()
        val startedBeforeRecording = first.startFrame <= (0.1 / hopSec).roundToInt()
        val firstUnitSec = if (startedBeforeRecording) Double.NaN else first.durationSec

        val pauses = cryUnits.zipWithNext { a, b -> b.startSec - a.endSec }
        val iois = cryUnits.zipWithNext { a, b -> b.startSec - a.startSec }
        val rhythm = if (iois.size >= 2) {
            val cv = iois.stdOrNaN() / iois.average()
            val raw = (1.0 - cv).coerceIn(0.0, 1.0)
            val trust = min(1.0, iois.size / 4.0)
            0.5 + (raw - 0.5) * trust
        } else {
            0.5
        }
        val slope = if (cryUnits.size >= 3) {
            linearSlope(cryUnits.map { (it.startSec + it.endSec) / 2 }, cryUnits.map { it.meanDb })
        } else {
            0.0
        }
        val onset = if (startedBeforeRecording) {
            0.5
        } else {
            val searchEnd = min(first.endFrame, first.startFrame + (1.0 / hopSec).roundToInt())
            val peakFrame = (first.startFrame until searchEnd).maxBy { db[it] }
            1.0 - ramp((peakFrame - first.startFrame) * hopSec, 0.05, 0.6)
        }

        return CryFeatures(
            durationSec = durationSec,
            cryDetected = true,
            cryUnitCount = cryUnits.size,
            totalCrySec = totalCrySec,
            noiseFloorDb = noiseFloor,
            meanCryDb = meanCryDb,
            peakDb = peakDb,
            snrDb = snr,
            loudness = 0.5 * ramp(meanCryDb, -45.0, -20.0) + 0.5 * ramp(snr, 12.0, 35.0),
            medianF0 = voicedF0.percentile(0.5),
            f0P90 = voicedF0.percentile(0.9),
            f0Variability = voicedF0.stdOrNaN() / meanF0,
            hyperphonationRatio = voicedF0.count { it >= HYPERPHONATION_HZ }.toDouble() / voicedF0.size,
            voicedRatio = voicedF0.size.toDouble() / cryFrames.size,
            meanUnitSec = durationBasis.map { it.durationSec }.average(),
            longestUnitSec = cryUnits.maxOf { it.durationSec },
            firstUnitSec = firstUnitSec,
            meanPauseSec = pauses.meanOrNaN(),
            rhythmRegularity = rhythm,
            unitsPerMinute = cryUnits.size / (durationSec / 60.0),
            intensitySlopeDbPerSec = slope,
            onsetSharpness = onset,
            spectralFlatness = cryFrames.map { flatness[it] }.filter { it.isFinite() }.meanOrNaN(),
            spectralCentroidHz = cryFrames.map { centroid[it] }.filter { it.isFinite() }.meanOrNaN(),
            highBandRatio = cryFrames.map { highBand[it] }.filter { it.isFinite() }.meanOrNaN(),
        )
    }

    private data class Segment(
        val startFrame: Int,
        val endFrame: Int,
        val startSec: Double,
        val endSec: Double,
        val meanDb: Double,
        val medianF0: Double,
        val voicedRatio: Double,
        /** 녹음의 시작이나 끝에 걸려 잘린 단위. */
        val truncated: Boolean,
    ) {
        val durationSec get() = endSec - startSec
    }

    companion object {
        /** 성인 말소리(대략 85~255Hz)와 구분하기 위한 최소 F0. */
        const val MIN_CRY_F0 = 250.0
        const val MIN_VOICED_RATIO = 0.25
        const val MIN_TOTAL_CRY_SEC = 0.8
        const val HYPERPHONATION_HZ = 1000.0

        private fun preprocess(pcm: ShortArray, sampleRate: Int): DoubleArray {
            var mean = 0.0
            for (s in pcm) mean += s
            mean /= pcm.size
            val rc = 1.0 / (2.0 * PI * 100.0)
            val dt = 1.0 / sampleRate
            val a = rc / (rc + dt)
            val out = DoubleArray(pcm.size)
            var prevX = 0.0
            var prevY = 0.0
            for (i in pcm.indices) {
                val xi = (pcm[i] - mean) / 32768.0
                val yi = a * (prevY + xi - prevX)
                out[i] = yi
                prevX = xi
                prevY = yi
            }
            return out
        }

        /** maxGap 프레임 이하의 짧은 끊김을 메운다. */
        internal fun closeGaps(mask: BooleanArray, maxGap: Int): BooleanArray {
            val out = mask.copyOf()
            var i = 0
            while (i < out.size) {
                if (!out[i]) {
                    val start = i
                    while (i < out.size && !out[i]) i++
                    val bounded = start > 0 && i < out.size
                    if (bounded && i - start <= maxGap) for (j in start until i) out[j] = true
                } else {
                    i++
                }
            }
            return out
        }

        /** true가 minLength 프레임 이상 이어지는 구간들을 [start, end)로 돌려준다. */
        internal fun findRuns(mask: BooleanArray, minLength: Int): List<Pair<Int, Int>> {
            val runs = mutableListOf<Pair<Int, Int>>()
            var i = 0
            while (i < mask.size) {
                if (mask[i]) {
                    val start = i
                    while (i < mask.size && mask[i]) i++
                    if (i - start >= minLength) runs += start to i
                } else {
                    i++
                }
            }
            return runs
        }
    }
}

/** 프레임 하나의 스펙트럼 특징. Hann 창 + 영 채움 FFT. */
internal class SpectralAnalyzer(sampleRate: Int, private val frameLen: Int) {
    data class Result(val flatness: Double, val centroidHz: Double, val highBandRatio: Double)

    private val size = Fft.nextPowerOfTwo(frameLen)
    private val fft = Fft(size)
    private val window = DoubleArray(frameLen) { 0.5 - 0.5 * cos(2.0 * PI * it / (frameLen - 1)) }
    private val re = DoubleArray(size)
    private val im = DoubleArray(size)
    private val binHz = sampleRate.toDouble() / size
    private val nyquist = sampleRate / 2.0

    private fun bin(hz: Double): Int = (hz / binHz).roundToInt().coerceIn(1, size / 2)

    private val kLow = bin(100.0)
    private val kHigh = bin(minOf(8000.0, nyquist))
    private val kHighBand = bin(minOf(2000.0, nyquist))
    private val kFlatLow = bin(300.0)
    private val kFlatHigh = bin(minOf(6000.0, nyquist))

    fun analyze(signal: DoubleArray, offset: Int): Result {
        for (i in 0 until size) {
            re[i] = if (i < frameLen) signal[offset + i] * window[i] else 0.0
            im[i] = 0.0
        }
        fft.transform(re, im)
        var total = 0.0
        var weighted = 0.0
        var high = 0.0
        var logSum = 0.0
        var linSum = 0.0
        var count = 0
        for (k in kLow..kHigh) {
            val p = re[k] * re[k] + im[k] * im[k]
            total += p
            weighted += p * k * binHz
            if (k >= kHighBand) high += p
            if (k in kFlatLow..kFlatHigh) {
                logSum += ln(p + 1e-12)
                linSum += p
                count++
            }
        }
        val flat = if (count > 0 && linSum > 0.0) exp(logSum / count) / (linSum / count) else Double.NaN
        return Result(
            flatness = if (flat.isFinite()) flat.coerceIn(0.0, 1.0) else Double.NaN,
            centroidHz = if (total > 0.0) weighted / total else Double.NaN,
            highBandRatio = if (total > 0.0) high / total else Double.NaN,
        )
    }
}
