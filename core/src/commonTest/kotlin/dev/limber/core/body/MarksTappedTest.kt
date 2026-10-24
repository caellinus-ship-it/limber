package dev.limber.core.body

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MarksTappedTest {

    private val outerL = BodyAreas.byId("hamstring_outer_l")!!
    private val innerL = BodyAreas.byId("hamstring_inner_l")!!

    @Test
    fun zoomedOutTapAdvancesFromTheTappedArea() {
        // Pain was marked on the outer hamstring while zoomed in; zoomed out, the user taps the unmarked inner one.
        val marks = Marks().set(listOf(outerL.id), Mark.PAIN).cycle(listOf(outerL, innerL), tapped = innerL)
        assertEquals(Mark.TIGHT, marks.markOf(innerL.id))
        assertEquals(Mark.TIGHT, marks.markOf(outerL.id))
    }

    @Test
    fun hasPainReportsAnyPainMark() {
        assertFalse(Marks().set(listOf(outerL.id), Mark.SORE).hasPain)
        assertTrue(Marks().set(listOf(outerL.id), Mark.PAIN).hasPain)
    }
}
