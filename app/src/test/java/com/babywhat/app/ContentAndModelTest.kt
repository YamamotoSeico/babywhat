package com.babywhat.app

import com.babywhat.app.analysis.CryReason
import com.babywhat.app.content.GuideBlock
import com.babywhat.app.content.GuideCatalog
import com.babywhat.app.data.RecordCodec
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.model.CareEvent
import com.babywhat.app.model.CareType
import com.babywhat.app.model.DiaperKind
import com.babywhat.app.model.FeedKind
import com.babywhat.app.ui.log.groupByDay
import com.babywhat.app.ui.log.summarizeDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ContentAndModelTest {

    /** 앱 화면이 링크로 여는 글 id. 하나라도 없으면 링크가 깨진다. */
    private val requiredArticleIds = listOf(
        "crying-checklist", "soothing-5s", "colic", "purple-crying-shaken-baby",
        "hunger-cues", "breastfeeding-basics", "formula-basics", "burping", "spit-up", "starting-solids",
        "safe-sleep", "sleep-cues-wake-windows", "sleep-by-age",
        "diaper-basics", "stool-colors", "diaper-rash",
        "fever", "emergency-signs", "checkups", "vaccination-guide", "jaundice",
        "tummy-time", "milestones-guide", "play-by-age",
        "umbilical-cord", "bathing", "room-environment",
        "postpartum-mental-health", "teamwork-rest",
    )

    @Test
    fun allRequiredArticlesExist_andIdsAreUnique() {
        val ids = GuideCatalog.articles.map { it.id }
        assertEquals("duplicate ids: ${ids.groupBy { it }.filter { it.value.size > 1 }.keys}", ids.size, ids.toSet().size)
        val missing = requiredArticleIds.filter { it !in ids }
        assertTrue("missing articles: $missing", missing.isEmpty())
    }

    @Test
    fun cryReasonLinksPointToExistingArticles() {
        val ids = GuideCatalog.articles.map { it.id }.toSet()
        CryReason.entries.forEach { reason ->
            reason.articleIds.forEach { assertTrue("${reason.name} -> $it", it in ids) }
        }
    }

    @Test
    fun articlesAreWellFormed() {
        GuideCatalog.articles.forEach { a ->
            assertTrue("${a.id} title", a.title.isNotBlank())
            assertTrue("${a.id} summary", a.summary.isNotBlank())
            assertTrue("${a.id} sections", a.sections.isNotEmpty())
            assertTrue("${a.id} age range", a.minAgeDays <= a.maxAgeDays)
            a.sections.forEach { s ->
                assertTrue("${a.id} empty section", s.blocks.isNotEmpty())
                s.blocks.forEach { b ->
                    when (b) {
                        is GuideBlock.Bullets -> assertTrue("${a.id} empty bullets", b.items.isNotEmpty())
                        is GuideBlock.Steps -> assertTrue("${a.id} empty steps", b.items.isNotEmpty())
                        else -> Unit
                    }
                }
            }
        }
    }

    @Test
    fun tipsLinkToExistingArticles_andVaccineWindowsAreValid() {
        val ids = GuideCatalog.articles.map { it.id }.toSet()
        // 0~2세 모든 날에 대해 팁 조회가 동작하고, 링크가 유효해야 한다
        (0..730 step 7).forEach { day ->
            GuideCatalog.tipsForAge(day).forEach { tip ->
                tip.articleId?.let { assertTrue("tip '${tip.title}' -> $it", it in ids) }
            }
        }
        assertTrue(GuideCatalog.vaccines.isNotEmpty())
        GuideCatalog.vaccines.forEach { assertTrue("${it.vaccine} ${it.dose}", it.startDays in 0..it.endDays) }
        assertTrue(GuideCatalog.upcomingVaccines(0).isNotEmpty())
        // 매년 맞는 인플루엔자는 홈의 "다가오는 예방접종" 자리를 계속 차지하지 않는다
        assertTrue(GuideCatalog.upcomingVaccines(300).none { it.code == "IIV" })
        assertTrue(GuideCatalog.upcomingVaccines(300).isNotEmpty())
        // 모든 팁은 글에 연결된다
        assertTrue((0..730).flatMap { GuideCatalog.tipsForAge(it, limit = 100) }.all { it.articleId != null })
        assertTrue(GuideCatalog.milestones.isNotEmpty())
        GuideCatalog.milestones.forEach { g ->
            assertTrue("${g.ageMonths}m", g.social.size + g.language.size + g.cognitive.size + g.movement.size > 0)
        }
    }

    @Test
    fun searchFindsByTitleAndBody() {
        assertTrue(GuideCatalog.search("트림").isNotEmpty())
        assertEquals(GuideCatalog.articles.size, GuideCatalog.search("  ").size)
    }

    @Test
    fun babyProfile_ageLabels() {
        val birth = LocalDate.of(2026, 1, 10)
        val p = BabyProfile("하늘", birth)
        assertEquals("오늘 태어났어요", p.ageLabel(birth))
        assertEquals("생후 12일", p.ageLabel(birth.plusDays(12)))
        assertEquals("2개월", p.ageLabel(LocalDate.of(2026, 3, 10)))
        assertEquals("2개월 5일", p.ageLabel(LocalDate.of(2026, 3, 15)))
        assertEquals("2세 3개월", p.ageLabel(LocalDate.of(2028, 4, 10)))
        assertEquals(100, p.dayCount(birth.plusDays(99)))
    }

    @Test
    fun recordCodec_roundTrips() {
        val v = doubleArrayOf(1.5, -0.25, 0.0)
        assertTrue(RecordCodec.decodeVector(RecordCodec.encodeVector(v)).contentEquals(v))
        val p = mapOf(CryReason.HUNGRY to 0.6, CryReason.TIRED to 0.4)
        assertEquals(p, RecordCodec.decodeProbabilities(RecordCodec.encodeProbabilities(p)))
        assertTrue(RecordCodec.decodeVector("").isEmpty())
        assertTrue(RecordCodec.decodeProbabilities("garbage;X=1").isEmpty())
    }

    @Test
    fun daySummary_splitsSleepAcrossMidnight() {
        val zone = ZoneId.of("Asia/Seoul")
        val day = LocalDate.of(2026, 11, 25)
        fun at(d: LocalDate, h: Int, m: Int = 0) = d.atTime(h, m).atZone(zone).toInstant().toEpochMilli()
        val events = listOf(
            CareEvent(type = CareType.SLEEP, startTime = at(day.minusDays(1), 22), endTime = at(day, 2)),
            CareEvent(type = CareType.FEED, startTime = at(day, 3), feedKind = FeedKind.FORMULA, amountMl = 120),
            CareEvent(type = CareType.FEED, startTime = at(day, 6), feedKind = FeedKind.BREAST_LEFT, endTime = at(day, 6, 15)),
            CareEvent(type = CareType.FEED, startTime = at(day, 9), feedKind = FeedKind.SOLID, amountMl = 50),
            CareEvent(type = CareType.DIAPER, startTime = at(day, 4), diaperKind = DiaperKind.MIXED),
            CareEvent(type = CareType.DIAPER, startTime = at(day, 7), diaperKind = DiaperKind.WET),
        )
        val s = summarizeDay(day, events, nowMillis = at(day, 12), zone = zone)
        assertEquals(3, s.feedCount)
        assertEquals(120, s.feedMl)
        assertEquals(120, s.sleepMinutes)
        assertEquals(2, s.diaperCount)
        assertEquals(1, s.dirtyCount)

        val groups = groupByDay(events, at(day, 12), zone)
        assertEquals(listOf(day, day.minusDays(1)), groups.map { it.date })
        assertEquals(120, groups[1].summary.sleepMinutes)
    }

    @Test
    fun careEventSummaries() {
        assertEquals("분유 120ml", CareEvent(type = CareType.FEED, startTime = 0, feedKind = FeedKind.FORMULA, amountMl = 120).summary)
        assertEquals("이유식 50g", CareEvent(type = CareType.FEED, startTime = 0, feedKind = FeedKind.SOLID, amountMl = 50).summary)
        assertEquals("모유 왼쪽 15분", CareEvent(type = CareType.FEED, startTime = 0, endTime = 15 * 60_000L, feedKind = FeedKind.BREAST_LEFT).summary)
        assertEquals("수면 1시간 30분", CareEvent(type = CareType.SLEEP, startTime = 0, endTime = 90 * 60_000L).summary)
        assertEquals("자는 중", CareEvent(type = CareType.SLEEP, startTime = 0).summary)
    }
}
