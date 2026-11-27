package com.babywhat.app.analysis

import com.babywhat.app.analysis.dsp.Fft
import com.babywhat.app.analysis.dsp.YinPitchDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class DspTest {

    @Test
    fun fft_findsSineAtItsBin() {
        val n = 64
        val re = DoubleArray(n) { sin(2 * PI * 8 * it / n) }
        val im = DoubleArray(n)
        Fft(n).transform(re, im)
        val mags = DoubleArray(n / 2) { sqrt(re[it] * re[it] + im[it] * im[it]) }
        assertEquals(8, mags.indices.maxBy { mags[it] })
        assertEquals(n / 2.0, mags[8], 1e-9)
    }

    @Test
    fun yin_detectsPureTone() {
        val sr = 16_000
        val signal = DoubleArray(640) { 0.5 * sin(2 * PI * 440.0 * it / sr) }
        val pitch = YinPitchDetector(sr).detect(signal, 0, signal.size)
        assertTrue(pitch.isVoiced())
        assertEquals(440.0, pitch.frequency, 440.0 * 0.01)
    }

    @Test
    fun yin_detectsFundamentalOfHarmonicTone() {
        val sr = 16_000
        for (f0 in listOf(300.0, 500.0, 750.0, 1200.0)) {
            val signal = DoubleArray(640) { i ->
                (1..5).sumOf { h -> sin(2 * PI * f0 * h * i / sr) / h }
            }
            val pitch = YinPitchDetector(sr).detect(signal, 0, signal.size)
            assertTrue("voiced at $f0", pitch.isVoiced())
            assertEquals("f0 $f0", f0, pitch.frequency, f0 * 0.02)
        }
    }

    @Test
    fun yin_marksNoiseAsUnvoiced() {
        val rnd = Random(1)
        val signal = DoubleArray(640) { rnd.nextDouble() * 2 - 1 }
        val pitch = YinPitchDetector(16_000).detect(signal, 0, signal.size)
        assertFalse(pitch.isVoiced())
    }

    @Test
    fun closeGapsAndFindRuns() {
        val mask = booleanArrayOf(true, true, false, true, true, false, false, false, true, true, true)
        val closed = CryFeatureExtractor.closeGaps(mask, maxGap = 1)
        assertTrue(closed[2])
        assertFalse(closed[5])
        val runs = CryFeatureExtractor.findRuns(closed, minLength = 3)
        assertEquals(listOf(0 to 5, 8 to 11), runs)
    }
}
