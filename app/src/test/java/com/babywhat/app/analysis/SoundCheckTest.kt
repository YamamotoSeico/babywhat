package com.babywhat.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundCheckTest {
    @Test
    fun thresholdDecidesCry() {
        assertTrue(SoundCheck.of(0.05f, 0.4f, "Crying, sobbing", 0.4f).isCry)
        assertTrue(SoundCheck.of(0.02f, SoundCheck.PEAK_CRY_THRESHOLD, "Speech", 0.3f).isCry)
        assertFalse(SoundCheck.of(0.01f, 0.05f, "Cat", 0.6f).isCry)
    }

    @Test
    fun koreanLabels() {
        assertEquals("고양이 소리", SoundCheck.of(0f, 0f, "Cat", 0.5f).topLabelKo)
        assertEquals("Hiccup", SoundCheck.of(0f, 0f, "Hiccup", 0.5f).topLabelKo)
    }
}
