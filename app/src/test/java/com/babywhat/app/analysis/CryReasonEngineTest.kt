package com.babywhat.app.analysis

import com.babywhat.app.analysis.SyntheticAudio.SAMPLE_RATE
import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType
import com.babywhat.app.model.FeedKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CryReasonEngineTest {
    private val extractor = CryFeatureExtractor()
    private val engine = CryReasonEngine()

    private fun context(
        ageDays: Int? = 42,
        feed: Int? = null,
        awake: Int? = null,
        diaper: Int? = null,
        sleeping: Boolean = false,
        hour: Int = 12,
    ) = CareContext(
        ageDays = ageDays,
        hourOfDay = hour,
        minutesSinceFeed = feed,
        lastFeedSummary = feed?.let { "분유 100ml" },
        minutesAwake = awake,
        sleepingNow = sleeping,
        minutesSinceDiaper = diaper,
    )

    @Test
    fun probabilitiesSumToOne_andAreSorted() {
        val f = extractor.extract(SyntheticAudio.regularCry(), SAMPLE_RATE)
        val a = engine.analyze(f, context(feed = 100, awake = 30, diaper = 60))
        assertEquals(1.0, a.ranked.sumOf { it.probability }, 1e-9)
        assertEquals(CryReason.entries.size, a.ranked.size)
        assertTrue(a.ranked.zipWithNext().all { (x, y) -> x.probability >= y.probability })
    }

    @Test
    fun rhythmicCrescendoCry_longAfterFeeding_isHunger() {
        val f = extractor.extract(SyntheticAudio.regularCry(crescendoDb = 8.0), SAMPLE_RATE)
        val a = engine.analyze(f, context(feed = 175, awake = 40, diaper = 30))
        assertEquals(CryReason.HUNGRY, a.top.reason)
        assertEquals(Confidence.HIGH, a.confidence)
        assertTrue(a.top.supporting.any { it.source == EvidenceSource.RECORD })
        // 소리 규칙은 약하게만 반영된다 (검증에서 판별력이 없었음)
        assertTrue(a.top.evidence.any { it.source == EvidenceSource.SOUND && it.weight > 0 })
        assertFalse(a.painAlert)
    }

    @Test
    fun soundOnly_isNeverConfident() {
        val f = extractor.extract(SyntheticAudio.regularCry(crescendoDb = 8.0), SAMPLE_RATE)
        val a = engine.analyze(f, context())
        assertTrue(a.cryDetected)
        assertEquals(Confidence.LOW, a.confidence)
        assertTrue(a.notes.first().contains("소리만"))
    }

    @Test
    fun colicAgeAndEvening_doNotRaiseConfidence() {
        val f = extractor.extract(SyntheticAudio.regularCry(), SAMPLE_RATE)
        val a = engine.analyze(f, context(ageDays = 42, hour = 19))
        assertEquals(Confidence.LOW, a.confidence)
        assertTrue(a.scoreOf(CryReason.GAS).supporting.any { it.source == EvidenceSource.AGE })
    }

    @Test
    fun ordinaryHighishCry_noPainAlert_andPainNotFirst() {
        val f = extractor.extract(SyntheticAudio.regularCry(f0 = 560.0), SAMPLE_RATE)
        val a = engine.analyze(f, context())
        assertFalse(a.painAlert)
        assertTrue(a.top.reason != CryReason.PAIN)
    }

    @Test
    fun shortRepeatedSounds_rightAfterFeeding_isBurp() {
        val f = extractor.extract(SyntheticAudio.regularCry(unitSec = 0.25, pauseSec = 0.25, count = 16), SAMPLE_RATE)
        val a = engine.analyze(f, context(ageDays = 30, feed = 8))
        assertEquals(CryReason.BURP, a.top.reason)
        assertTrue(a.scoreOf(CryReason.HUNGRY).opposing.isNotEmpty())
    }

    @Test
    fun softIrregularCry_pastWakeWindow_isTired() {
        val bursts = List(6) { SyntheticAudio.Burst(0.7, 400.0, 0.02) }
        val audio = SyntheticAudio.cry(bursts, pauses = listOf(0.5, 1.5, 0.8, 2.0, 0.6))
        val f = extractor.extract(audio, SAMPLE_RATE)
        assertTrue(f.cryDetected)
        val a = engine.analyze(f, context(feed = 60, awake = 120))
        assertEquals(CryReason.TIRED, a.top.reason)
    }

    @Test
    fun veryHighPitchedCry_raisesPainAlert() {
        val f = extractor.extract(SyntheticAudio.regularCry(f0 = 1200.0), SAMPLE_RATE)
        val a = engine.analyze(f, context())
        assertTrue(a.painAlert)
        assertTrue(a.scoreOf(CryReason.PAIN).supporting.any { it.source == EvidenceSource.SOUND })
    }

    @Test
    fun noCryAndNoRecords_hasLowConfidence() {
        val f = extractor.extract(SyntheticAudio.silence(8.0), SAMPLE_RATE)
        val a = engine.analyze(f, context(ageDays = null))
        assertFalse(a.cryDetected)
        assertEquals(Confidence.LOW, a.confidence)
        assertFalse(a.painAlert)
        assertTrue(a.notes.isNotEmpty())
    }

    @Test
    fun noCry_butRecordsStillGuide() {
        val f = extractor.extract(SyntheticAudio.silence(8.0), SAMPLE_RATE)
        val a = engine.analyze(f, context(feed = 200, awake = 20, diaper = 30))
        assertEquals(CryReason.HUNGRY, a.top.reason)
    }

    @Test
    fun allNeedsRecentlyMet_suggestsAttention() {
        val f = extractor.extract(SyntheticAudio.silence(8.0), SAMPLE_RATE)
        val a = engine.analyze(f, context(feed = 50, awake = 25, diaper = 30))
        assertEquals(CryReason.ATTENTION, a.top.reason)
        assertTrue(a.top.supporting.any { it.text!!.startsWith("수유·수면·기저귀가 모두") })

        // 수면 기록이 없으면 확인된 것만 말한다
        val noSleep = engine.analyze(f, context(feed = 50, diaper = 30))
        assertEquals(CryReason.ATTENTION, noSleep.top.reason)
        assertTrue(noSleep.top.supporting.any { it.text!!.startsWith("수유·기저귀가 모두") })
        val noDiaper = engine.analyze(f, context(feed = 50, awake = 25))
        assertTrue(noDiaper.scoreOf(CryReason.ATTENTION).supporting.any { it.text!!.startsWith("수유·수면이 모두") })
    }

    @Test
    fun personalHistory_shiftsTowardConfirmedReason() {
        val f = extractor.extract(SyntheticAudio.regularCry(), SAMPLE_RATE)
        val ctx = context(feed = 90, awake = 50, diaper = 60)
        val base = engine.analyze(f, ctx)
        val samples = List(15) { LabeledSample(f.toVector(), CryReason.DISCOMFORT) }
        val personal = engine.analyze(f, ctx, PersonalModel(samples))
        assertTrue(
            personal.scoreOf(CryReason.DISCOMFORT).probability >
                base.scoreOf(CryReason.DISCOMFORT).probability + 0.2,
        )
        assertTrue(personal.scoreOf(CryReason.DISCOMFORT).supporting.any { it.source == EvidenceSource.PERSONAL })
        assertEquals(15, personal.personalSamples)
    }

    @Test
    fun personalModel_needsMinimumSamples() {
        val v = DoubleArray(12)
        assertTrue(PersonalModel(List(2) { LabeledSample(v, CryReason.GAS) }).evidence(v).isEmpty())
        assertTrue(PersonalModel(List(3) { LabeledSample(v, CryReason.GAS) }).evidence(v).isNotEmpty())
        // 벡터 길이가 다른(옛 버전) 샘플은 쓰지 않는다
        assertTrue(PersonalModel(List(5) { LabeledSample(DoubleArray(3), CryReason.GAS) }).evidence(v).isEmpty())
    }

    @Test
    fun careContext_fromEvents() {
        val now = 10_000_000_000L
        val min = 60_000L
        val events = listOf(
            CareEvent(type = CareType.FEED, startTime = now - 300 * min, feedKind = FeedKind.FORMULA, amountMl = 90),
            CareEvent(type = CareType.FEED, startTime = now - 100 * min, feedKind = FeedKind.FORMULA, amountMl = 120),
            CareEvent(type = CareType.SLEEP, startTime = now - 200 * min, endTime = now - 130 * min),
            CareEvent(type = CareType.DIAPER, startTime = now - 50 * min),
            CareEvent(type = CareType.FEED, startTime = now + 30 * min), // 미래 기록은 무시
        )
        val c = CareContext.from(events, now, ageDays = 60, hourOfDay = 9)
        assertEquals(100, c.minutesSinceFeed)
        assertEquals("분유 120ml", c.lastFeedSummary)
        assertEquals(130, c.minutesAwake)
        assertEquals(50, c.minutesSinceDiaper)
        assertFalse(c.sleepingNow)

        val sleeping = CareContext.from(
            events + CareEvent(type = CareType.SLEEP, startTime = now - 30 * min),
            now,
            ageDays = 60,
            hourOfDay = 9,
        )
        assertTrue(sleeping.sleepingNow)
        assertNull(sleeping.minutesAwake)
    }

    @Test
    fun careContext_ignoresStaleRecords() {
        val now = 10_000_000_000L
        val min = 60_000L
        val events = listOf(
            CareEvent(type = CareType.FEED, startTime = now - 12 * 60 * min),
            CareEvent(type = CareType.DIAPER, startTime = now - 10 * 60 * min),
        )
        // 신생아에게 12시간 전 수유 기록은 기록이 끊긴 것으로 본다
        val c = CareContext.from(events, now, ageDays = 20, hourOfDay = 9)
        assertNull(c.minutesSinceFeed)
        assertNull(c.minutesSinceDiaper)
        assertFalse(c.hasAnyRecord)
        // 돌 지난 아기는 수유 간격이 길어서 12시간 전 기록도 쓸 수 있다
        assertNotNull(CareContext.from(events, now, ageDays = 400, hourOfDay = 9).minutesSinceFeed)
    }

    @Test
    fun ageNorms_labels() {
        assertEquals("35~60분", AgeNorms.wakeWindow(10).label)
        assertEquals("2~3시간", AgeNorms.feedingInterval(10).label)
        assertEquals("2시간 30분~3시간 30분", AgeNorms.feedingInterval(40).label)
    }
}
