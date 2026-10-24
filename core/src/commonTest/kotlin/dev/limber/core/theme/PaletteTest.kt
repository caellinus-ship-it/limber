package dev.limber.core.theme

import dev.limber.core.body.Mark
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaletteTest {

    @Test
    fun constantsMatchSpec() {
        assertEquals(0xFFA12C2C, Palette.BODY)
        assertEquals(0xFFC54D4D, Palette.BODY_HIGHLIGHT)
        assertEquals(0xFF8AC64E, Palette.TIGHT)
        assertEquals(0xFF4EC6C6, Palette.SORE)
        assertEquals(0xFF8A4EC6, Palette.PAIN)
    }

    @Test
    fun marksFollowTheSquareScheme() {
        val base = hue(Palette.BODY_HIGHLIGHT)
        assertHueOffset(90.0, hue(Palette.TIGHT) - base)
        assertHueOffset(180.0, hue(Palette.SORE) - base)
        assertHueOffset(270.0, hue(Palette.PAIN) - base)
    }

    @Test
    fun forMarkMapsEachMark() {
        assertEquals(Palette.TIGHT, Palette.forMark(Mark.TIGHT))
        assertEquals(Palette.SORE, Palette.forMark(Mark.SORE))
        assertEquals(Palette.PAIN, Palette.forMark(Mark.PAIN))
    }

    private fun assertHueOffset(expected: Double, actual: Double) {
        val normalized = ((actual % 360) + 360) % 360
        assertTrue(abs(normalized - expected) <= 1.5, "hue offset $normalized, expected $expected")
    }

    /** Standard RGB → HSL hue, in degrees. */
    private fun hue(argb: Long): Double {
        val r = ((argb shr 16) and 0xFF) / 255.0
        val g = ((argb shr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val d = max - min
        if (d == 0.0) return 0.0
        val h = when (max) {
            r -> ((g - b) / d) % 6
            g -> (b - r) / d + 2
            else -> (r - g) / d + 4
        }
        return ((h * 60) + 360) % 360
    }
}
