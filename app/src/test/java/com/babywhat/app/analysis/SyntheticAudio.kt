package com.babywhat.app.analysis

import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** 테스트용 합성 오디오. 하모닉이 있는 톤 덩어리(울음 단위)와 쉼을 이어 붙인다. */
object SyntheticAudio {
    const val SAMPLE_RATE = 16_000

    data class Burst(val seconds: Double, val f0: Double, val amplitude: Double)

    /**
     * @param leadSilence 첫 울음 전 무음(초). 0이면 녹음 시작 전부터 울던 것처럼 된다.
     * @param pauses 각 울음 사이 쉼(초). 부족하면 마지막 값을 반복한다.
     */
    fun cry(
        bursts: List<Burst>,
        pauses: List<Double>,
        leadSilence: Double = 0.3,
        tailSilence: Double = 0.3,
        noiseAmplitude: Double = 0.002,
        seed: Int = 7,
    ): ShortArray {
        val sr = SAMPLE_RATE
        val out = ArrayList<Double>()
        repeat((leadSilence * sr).roundToInt()) { out += 0.0 }
        bursts.forEachIndexed { i, b ->
            val n = (b.seconds * sr).roundToInt()
            val fade = (0.02 * sr).roundToInt()
            for (j in 0 until n) {
                val t = j.toDouble() / sr
                var v = 0.0
                for (h in 1..5) v += sin(2 * PI * b.f0 * h * t) / h
                val env = minOf(1.0, j.toDouble() / fade, (n - 1 - j).toDouble() / fade)
                out += b.amplitude * env * v / 1.6
            }
            if (i < bursts.lastIndex) {
                val p = pauses.getOrElse(i) { pauses.last() }
                repeat((p * sr).roundToInt()) { out += 0.0 }
            }
        }
        repeat((tailSilence * sr).roundToInt()) { out += 0.0 }
        val rnd = Random(seed)
        return ShortArray(out.size) { i ->
            val v = out[i] + (rnd.nextDouble() * 2 - 1) * noiseAmplitude
            (v.coerceIn(-1.0, 1.0) * 32767).roundToInt().toShort()
        }
    }

    /** 같은 길이·같은 쉼으로 반복되는 울음. crescendoDb만큼 처음보다 끝이 커진다. */
    fun regularCry(
        f0: Double = 450.0,
        unitSec: Double = 0.8,
        pauseSec: Double = 0.4,
        count: Int = 7,
        amplitude: Double = 0.3,
        crescendoDb: Double = 0.0,
        leadSilence: Double = 0.3,
    ): ShortArray {
        val bursts = (0 until count).map { i ->
            val db = if (count > 1) crescendoDb * i / (count - 1) - crescendoDb else 0.0
            Burst(unitSec, f0, amplitude * 10.0.pow(db / 20.0))
        }
        return cry(bursts, listOf(pauseSec), leadSilence = leadSilence)
    }

    fun silence(seconds: Double, noiseAmplitude: Double = 0.002): ShortArray =
        cry(emptyList(), listOf(0.0), leadSilence = seconds, tailSilence = 0.0, noiseAmplitude = noiseAmplitude)
}
