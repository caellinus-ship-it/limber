package dev.limber.core.body

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MarksTest {

    private fun area(id: String) = BodyAreas.byId(id)!!
    private val outerL = area("hamstring_outer_l")
    private val innerL = area("hamstring_inner_l")

    @Test
    fun granularitySwitchesAt2point5() {
        assertEquals(Granularity.REGION, granularityAt(2.49f))
        assertEquals(Granularity.AREA, granularityAt(2.5f))
    }

    @Test
    fun regionTapTargetsTheWholeRegionOnThatSide() {
        assertEquals(listOf("hamstring_outer_l", "hamstring_inner_l"), tapTargets(innerL, Granularity.REGION).map { it.id })
    }

    @Test
    fun areaTapTargetsJustTheArea() {
        assertEquals(listOf(innerL), tapTargets(innerL, Granularity.AREA))
    }

    @Test
    fun cycleGoesTightSorePainClear() {
        var marks = Marks()
        val seen = (1..4).map {
            marks = marks.cycle(listOf(outerL))
            marks.markOf(outerL.id)
        }
        assertEquals(listOf(Mark.TIGHT, Mark.SORE, Mark.PAIN, null), seen)
    }

    @Test
    fun cycleAppliesTheFirstTargetsNextMarkToAll() {
        val marks = Marks().set(listOf(outerL.id), Mark.SORE).cycle(listOf(outerL, innerL))
        assertEquals(Mark.PAIN, marks.markOf(outerL.id))
        assertEquals(Mark.PAIN, marks.markOf(innerL.id))
    }

    @Test
    fun setNullClears() {
        val marks = Marks().set(listOf(outerL.id), Mark.TIGHT).set(listOf(outerL.id), null)
        assertNull(marks.markOf(outerL.id))
        assertEquals(emptyList(), marks.rows())
    }

    @Test
    fun wholeRegionCollapsesToOneRow() {
        val rows = Marks().set(listOf(outerL.id, innerL.id), Mark.TIGHT).rows()
        assertEquals(listOf(MarkRow("Hamstrings (left)", Mark.TIGHT, listOf(outerL.id, innerL.id))), rows)
    }

    @Test
    fun bracketedRegionNameTakesTheSideInsideItsBrackets() {
        val quadsL = BodyAreas.inRegion(Region.QUADS, Side.LEFT).map { it.id }
        val rows = Marks().set(quadsL, Mark.PAIN).rows()
        assertEquals(listOf("Quads (front of thigh, left)"), rows.map { it.label })
    }

    @Test
    fun mixedRegionListsAreas() {
        val rows = Marks().set(listOf(outerL.id), Mark.TIGHT).set(listOf(innerL.id), Mark.SORE).rows()
        assertEquals(
            listOf(
                MarkRow("Hamstring (outer, left)", Mark.TIGHT, listOf(outerL.id)),
                MarkRow("Hamstring (inner, left)", Mark.SORE, listOf(innerL.id)),
            ),
            rows,
        )
    }

    @Test
    fun centerAreaRowHasNoSide() {
        assertEquals(listOf(MarkRow("Abs", Mark.TIGHT, listOf("abs"))), Marks().set(listOf("abs"), Mark.TIGHT).rows())
    }

    @Test
    fun rowsAreOrderedByRegionThenSide() {
        val marks = Marks()
            .set(listOf("calf_r"), Mark.PAIN)
            .set(listOf(outerL.id, innerL.id), Mark.TIGHT)
            .set(BodyAreas.inRegion(Region.SHOULDERS, Side.LEFT).map { it.id }, Mark.SORE)
            .set(listOf("calf_l"), Mark.SORE)
        assertEquals(
            listOf("Shoulders (left)", "Hamstrings (left)", "Calf (left)", "Calf (right)"),
            marks.rows().map { it.label },
        )
    }
}
