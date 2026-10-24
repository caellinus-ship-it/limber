package dev.limber.core.map

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GeometryTest {

    @Test
    fun parsesAbsoluteCommands() {
        assertEquals(
            listOf(
                Seg.Move(Pt(0f, 0f)),
                Seg.Line(Pt(10f, 0f)),
                Seg.Line(Pt(10f, 10f)),
                Seg.Line(Pt(0f, 10f)),
                Seg.Close,
            ),
            SvgPath.parse("M0 0L10 0V10H0Z"),
        )
    }

    @Test
    fun parsesNumbersWithoutSeparators() {
        assertEquals(listOf(Seg.Move(Pt(1.5f, -2f)), Seg.Line(Pt(30f, 4f))), SvgPath.parse("M1.5-2L3e1 4"))
    }

    @Test
    fun cubicEndsAtItsEndPoint() {
        val polygon = flatten(SvgPath.parse("M0 0C0 10 10 10 10 0")).single()
        assertEquals(Pt(0f, 0f), polygon.first())
        assertEquals(Pt(10f, 0f), polygon.last())
        assertTrue(polygon.any { it.y > 5f }, "curve should bulge upward in y")
    }

    @Test
    fun rejectsRelativeCommands() {
        val error = assertFailsWith<IllegalArgumentException> { SvgPath.parse("m0 0 l1 1") }
        assertTrue("'m'" in error.message.orEmpty(), error.message)
    }

    @Test
    fun squareContainsCenterNotOutside() {
        val square = flatten(SvgPath.parse("M0 0H10V10H0Z"))
        assertTrue(containsEvenOdd(square, Pt(5f, 5f)))
        assertFalse(containsEvenOdd(square, Pt(15f, 5f)))
    }

    @Test
    fun holeIsExcludedEvenOdd() {
        val ring = flatten(SvgPath.parse("M0 0H10V10H0Z M3 3H7V7H3Z"))
        assertEquals(2, ring.size)
        assertFalse(containsEvenOdd(ring, Pt(5f, 5f)))
        assertTrue(containsEvenOdd(ring, Pt(1f, 1f)))
    }

    @Test
    fun boundsOfTriangle() {
        val b = boundsOf(flatten(SvgPath.parse("M2 1L8 3L4 9Z")))
        assertEquals(Bounds(2f, 1f, 8f, 9f), b)
        assertEquals(6f, b.width)
        assertEquals(5f, b.centerX)
    }

    @Test
    fun principalAngleOfAHorizontalBarIs0() {
        val bar = flatten(SvgPath.parse("M0 0H100V4H0Z")).single()
        assertTrue(abs(principalAngleDegrees(bar)) <= 1f)
    }

    @Test
    fun principalAngleOfAVerticalBarIs90() {
        val bar = flatten(SvgPath.parse("M0 0H4V100H0Z")).single()
        assertTrue(abs(abs(principalAngleDegrees(bar)) - 90f) <= 1f)
    }
}
