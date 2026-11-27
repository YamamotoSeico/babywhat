package com.babywhat.app.analysis.dsp

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** 한 프레임의 음높이 추정 결과. aperiodicity가 낮을수록 주기적인(목소리 같은) 소리다. */
data class Pitch(val frequency: Double, val aperiodicity: Double) {
    fun isVoiced(maxAperiodicity: Double = VOICED_APERIODICITY): Boolean =
        frequency.isFinite() && aperiodicity < maxAperiodicity

    companion object {
        const val VOICED_APERIODICITY = 0.3
        val UNVOICED = Pitch(Double.NaN, 1.0)
    }
}

/**
 * YIN 알고리즘(de Cheveigné & Kawahara, 2002)으로 기본 주파수(F0)를 찾는다.
 * 아기 울음의 F0는 보통 300~600Hz이고, 아주 날카로운 울음(과발성)은 1000Hz를 넘기도 해서
 * 기본 탐색 범위를 150~2000Hz로 둔다.
 */
class YinPitchDetector(
    private val sampleRate: Int,
    minFrequency: Double = 150.0,
    maxFrequency: Double = 2000.0,
    private val threshold: Double = 0.15,
) {
    private val tauMin = max(2, floor(sampleRate / maxFrequency).toInt())
    private val tauMax = ceil(sampleRate / minFrequency).toInt()
    private val diff = DoubleArray(tauMax + 2)
    private val cmnd = DoubleArray(tauMax + 2)

    /** signal[offset, offset + length) 구간의 음높이를 추정한다. 스레드 안전하지 않다. */
    fun detect(signal: DoubleArray, offset: Int, length: Int): Pitch {
        val maxTau = min(tauMax, length / 2)
        if (maxTau <= tauMin + 1) return Pitch.UNVOICED
        val window = length - maxTau

        // 1) 차이 함수
        for (tau in 1..maxTau) {
            var sum = 0.0
            var i = offset
            val end = offset + window
            while (i < end) {
                val d = signal[i] - signal[i + tau]
                sum += d * d
                i++
            }
            diff[tau] = sum
        }

        // 2) 누적 평균 정규화 차이 함수
        cmnd[0] = 1.0
        var running = 0.0
        for (tau in 1..maxTau) {
            running += diff[tau]
            cmnd[tau] = if (running > 0.0) diff[tau] * tau / running else 1.0
        }

        // 3) 절대 임계값: 임계값 아래로 처음 내려간 골짜기의 바닥
        var estimate = -1
        var tau = tauMin
        while (tau <= maxTau) {
            if (cmnd[tau] < threshold) {
                while (tau + 1 <= maxTau && cmnd[tau + 1] < cmnd[tau]) tau++
                estimate = tau
                break
            }
            tau++
        }
        if (estimate == -1) {
            var best = tauMin
            for (t in tauMin..maxTau) if (cmnd[t] < cmnd[best]) best = t
            estimate = best
        }
        val aperiodicity = cmnd[estimate]

        // 4) 포물선 보간으로 정밀도 향상
        val refined = if (estimate > 1 && estimate < maxTau) {
            val s0 = cmnd[estimate - 1]
            val s1 = cmnd[estimate]
            val s2 = cmnd[estimate + 1]
            val denom = 2.0 * (s0 - 2.0 * s1 + s2)
            if (abs(denom) > 1e-12) estimate + (s0 - s2) / denom else estimate.toDouble()
        } else {
            estimate.toDouble()
        }
        if (refined <= 0.0) return Pitch.UNVOICED
        return Pitch(sampleRate / refined, aperiodicity)
    }
}
