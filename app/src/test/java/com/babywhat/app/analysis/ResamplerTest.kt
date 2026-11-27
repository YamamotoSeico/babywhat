package com.babywhat.app.analysis

import com.babywhat.app.analysis.dsp.Resampler
import com.babywhat.app.analysis.dsp.YinPitchDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class ResamplerTest {
    private fun tone(hz: Double, rate: Int, seconds: Double, amp: Double = 0.5) =
        ShortArray((rate * seconds).toInt()) { (amp * 32767 * sin(2 * PI * hz * it / rate)).toInt().toShort() }

    private fun pitchOf(wave: FloatArray, rate: Int): Double {
        val signal = DoubleArray(wave.size) { wave[it].toDouble() }
        return YinPitchDetector(rate).detect(signal, 1000, 640).frequency
    }

    @Test
    fun keepsPitchAndLength_whenDownsampling() {
        val out = Resampler.resample(tone(440.0, 44_100, 1.0), 44_100, 16_000)
        assertEquals(16_000, out.size)
        assertEquals(440.0, pitchOf(out, 16_000), 4.4)
    }

    @Test
    fun keepsPitchAndLength_whenUpsampling() {
        val out = Resampler.resample(tone(400.0, 8_000, 1.0), 8_000, 16_000)
        assertEquals(16_000, out.size)
        assertEquals(400.0, pitchOf(out, 16_000), 4.0)
    }

    @Test
    fun removesFrequenciesAboveNewNyquist() {
        // 44.1kHz의 12kHz 톤은 16kHz로 내리면 사라져야 한다 (에일리어싱 방지)
        val out = Resampler.resample(tone(12_000.0, 44_100, 0.5), 44_100, 16_000)
        val peak = out.drop(200).dropLast(200).maxOf { abs(it) }
        assertTrue("peak $peak", peak < 0.05f)
    }
}
