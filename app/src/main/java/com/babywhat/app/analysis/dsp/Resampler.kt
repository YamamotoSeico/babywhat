package com.babywhat.app.analysis.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 샘플레이트 변환. 낮출 때는 먼저 윈도 sinc 저역 통과 필터로 에일리어싱을 막고 선형 보간한다.
 * YAMNet은 16kHz 입력만 받아서, 다른 레이트의 녹음(검증용 8kHz·44.1kHz 파일 등)을 맞출 때 쓴다.
 */
object Resampler {
    fun toFloat(pcm: ShortArray): FloatArray = FloatArray(pcm.size) { pcm[it] / 32768f }

    fun resample(pcm: ShortArray, fromRate: Int, toRate: Int): FloatArray {
        val x = toFloat(pcm)
        if (fromRate == toRate || x.isEmpty()) return x
        val source = if (toRate < fromRate) lowPass(x, cutoff = 0.45 * toRate / fromRate) else x
        val outLength = (x.size.toLong() * toRate / fromRate).toInt()
        val step = fromRate.toDouble() / toRate
        val last = source.lastIndex
        return FloatArray(outLength) { i ->
            val pos = i * step
            val i0 = min(pos.toInt(), last)
            val frac = (pos - i0).toFloat()
            val a = source[i0]
            val b = source[min(i0 + 1, last)]
            a + (b - a) * frac
        }
    }

    /** cutoff: 입력 샘플당 주기(0~0.5). 63탭 해밍 윈도 sinc. */
    private fun lowPass(x: FloatArray, cutoff: Double, taps: Int = 63): FloatArray {
        val m = taps / 2
        val h = DoubleArray(taps) { n ->
            val k = n - m
            val sinc = if (k == 0) 2 * cutoff else sin(2 * PI * cutoff * k) / (PI * k)
            sinc * (0.54 - 0.46 * cos(2 * PI * n / (taps - 1)))
        }
        val sum = h.sum()
        for (i in h.indices) h[i] /= sum
        return FloatArray(x.size) { i ->
            var acc = 0.0
            for (t in 0 until taps) {
                val j = i + t - m
                if (j in x.indices) acc += h[t] * x[j]
            }
            acc.toFloat()
        }
    }
}
