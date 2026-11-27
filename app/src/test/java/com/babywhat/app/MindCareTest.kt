package com.babywhat.app

import com.babywhat.app.content.Epds
import com.babywhat.app.content.EpdsLevel
import com.babywhat.app.content.EpdsResult
import com.babywhat.app.content.MindCare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MindCareTest {
    @Test
    fun epdsHasTenQuestionsScoredZeroToThree() {
        assertEquals(10, Epds.questions.size)
        Epds.questions.forEach { q ->
            assertEquals(q.text, 4, q.options.size)
            assertEquals(q.text, setOf(0, 1, 2, 3), q.options.map { it.score }.toSet())
        }
    }

    @Test
    fun scoringLevels() {
        assertEquals(EpdsLevel.LOW, EpdsResult.of(List(10) { 0 }).level)
        assertEquals(EpdsLevel.LOW, EpdsResult.of(listOf(1, 1, 1, 1, 1, 1, 1, 1, 1, 0)).level) // 9점
        assertEquals(EpdsLevel.BORDER, EpdsResult.of(listOf(1, 1, 1, 1, 1, 1, 1, 1, 2, 0)).level) // 10점
        assertEquals(EpdsLevel.HIGH, EpdsResult.of(listOf(2, 2, 2, 2, 2, 1, 1, 1, 0, 0)).level) // 13점
        assertEquals(30, EpdsResult.of(List(10) { 3 }).total)
    }

    @Test
    fun anySelfHarmAnswerFlagsRiskRegardlessOfTotal() {
        val r = EpdsResult.of(List(9) { 0 } + 1)
        assertEquals(EpdsLevel.LOW, r.level)
        assertTrue(r.selfHarmRisk)
        assertFalse(EpdsResult.of(List(10) { 2 }.toMutableList().also { it[9] = 0 }).selfHarmRisk)
    }

    @Test
    fun servicesAreWellFormed() {
        assertTrue(MindCare.crisisServices.any { it.phone == "109" })
        MindCare.services.forEach { s ->
            assertTrue(s.name, s.phone != null || s.url != null)
            s.phone?.let { assertTrue(it, Regex("""^\d{2,4}(-\d{3,4}){0,2}$""").matches(it)) }
            s.url?.let { assertTrue(it, it.startsWith("https://")) }
        }
    }
}
