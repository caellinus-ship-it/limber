package dev.limber.core.body

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MarksToggleTest {

    private val outer = BodyAreas.byId("hamstring_outer_l")!!
    private val inner = BodyAreas.byId("hamstring_inner_l")!!

    @Test
    fun toggleSetsThenClears() {
        val once = Marks().toggle(listOf(outer), outer, Mark.PAIN)
        assertEquals(Mark.PAIN, once.markOf(outer.id))
        assertTrue(once.toggle(listOf(outer), outer, Mark.PAIN).byArea.isEmpty())
    }

    @Test
    fun toggleClearsTheWholeRegionWhenTheTappedAreaIsMarked() {
        val marks = Marks().set(listOf(inner.id), Mark.SORE)
        val cleared = marks.toggle(listOf(outer, inner), inner, Mark.SORE)
        assertTrue(cleared.byArea.isEmpty())
        val marked = Marks().toggle(listOf(outer, inner), outer, Mark.SORE)
        assertEquals(setOf(outer.id, inner.id), marked.byArea.keys)
    }
}
