package dev.limber.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatTimeTest {
    @Test
    fun padsMinutesAndSeconds() {
        assertEquals("00:00", formatTime(0))
        assertEquals("00:07", formatTime(7))
        assertEquals("01:15", formatTime(75))
        assertEquals("10:00", formatTime(600))
    }

    @Test
    fun neverShowsANegativeClock() {
        assertEquals("00:00", formatTime(-3))
    }
}
