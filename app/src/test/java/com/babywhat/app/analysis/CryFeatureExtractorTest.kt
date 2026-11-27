package com.babywhat.app.analysis

import com.babywhat.app.analysis.SyntheticAudio.SAMPLE_RATE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CryFeatureExtractorTest {
    private val extractor = CryFeatureExtractor()

    @Test
    fun quietRoom_isNotACry() {
        val f = extractor.extract(SyntheticAudio.silence(8.0), SAMPLE_RATE)
        assertFalse(f.cryDetected)
        assertEquals(0, f.cryUnitCount)
    }

    @Test
    fun tooShortRecording_isNotACry() {
        val f = extractor.extract(ShortArray(500), SAMPLE_RATE)
        assertFalse(f.cryDetected)
    }

    @Test
    fun adultPitchedVoice_isNotACry() {
        val f = extractor.extract(SyntheticAudio.regularCry(f0 = 150.0), SAMPLE_RATE)
        assertFalse(f.cryDetected)
    }

    @Test
    fun regularCry_measuresPitchUnitsPausesAndRhythm() {
        val f = extractor.extract(SyntheticAudio.regularCry(f0 = 450.0, unitSec = 0.8, pauseSec = 0.4, count = 7), SAMPLE_RATE)
        assertTrue(f.cryDetected)
        assertEquals(7, f.cryUnitCount)
        assertEquals(450.0, f.medianF0, 10.0)
        assertEquals(0.8, f.meanUnitSec, 0.1)
        assertEquals(0.4, f.meanPauseSec, 0.1)
        assertTrue("rhythm ${f.rhythmRegularity}", f.rhythmRegularity > 0.85)
        assertTrue("loudness ${f.loudness}", f.loudness > 0.8)
        assertEquals(0.0, f.hyperphonationRatio, 1e-9)
        assertTrue("onset known", f.firstUnitSec.isFinite())
        assertTrue("clean tone ${f.spectralFlatness}", f.spectralFlatness < 0.12)
    }

    @Test
    fun cryAlreadyGoingWhenRecordingStarts_hasUnknownOnset() {
        val f = extractor.extract(SyntheticAudio.regularCry(leadSilence = 0.0), SAMPLE_RATE)
        assertTrue(f.cryDetected)
        assertTrue(f.firstUnitSec.isNaN())
        assertEquals(0.5, f.onsetSharpness, 1e-9)
    }

    @Test
    fun crescendo_hasPositiveIntensitySlope() {
        val f = extractor.extract(SyntheticAudio.regularCry(crescendoDb = 12.0), SAMPLE_RATE)
        assertTrue("slope ${f.intensitySlopeDbPerSec}", f.intensitySlopeDbPerSec > 0.8)
    }

    @Test
    fun veryHighPitchedCry_isHyperphonated() {
        val f = extractor.extract(SyntheticAudio.regularCry(f0 = 1200.0), SAMPLE_RATE)
        assertTrue(f.cryDetected)
        assertTrue("hyper ${f.hyperphonationRatio}", f.hyperphonationRatio > 0.8)
    }

    @Test
    fun irregularPauses_lowerRhythmRegularity() {
        val bursts = List(7) { SyntheticAudio.Burst(0.6, 420.0, 0.2) }
        val audio = SyntheticAudio.cry(bursts, pauses = listOf(0.2, 2.2, 0.4, 2.8, 0.3, 1.9))
        val f = extractor.extract(audio, SAMPLE_RATE)
        assertTrue(f.cryDetected)
        assertTrue("rhythm ${f.rhythmRegularity}", f.rhythmRegularity < 0.6)
    }

    @Test
    fun featureVector_hasStableSizeAndIsFinite() {
        val f = extractor.extract(SyntheticAudio.regularCry(), SAMPLE_RATE)
        val v = f.toVector()
        assertEquals(12, v.size)
        assertTrue(v.all { it.isFinite() })
        assertTrue(CryFeatures.empty(5.0).toVector().all { it.isFinite() })
    }
}
