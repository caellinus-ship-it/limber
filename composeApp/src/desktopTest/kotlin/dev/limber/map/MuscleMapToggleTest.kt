package dev.limber.map

import dev.limber.core.body.Mark
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MuscleMapToggleTest {

    private fun toggleState(mark: Mark = Mark.PAIN) = MuscleMapState(testScene, toggleMark = mark).apply { onResize(800f, 600f) }

    @Test
    fun toggleModeMarksTheRegionThenClearsIt() {
        val state = toggleState()
        state.onTap(state.screenPointOn())
        assertEquals(mapOf("hamstring_outer_l" to Mark.PAIN, "hamstring_inner_l" to Mark.PAIN), state.marks.byArea)
        state.onTap(state.screenPointOn())
        assertTrue(state.marks.byArea.isEmpty())
    }

    @Test
    fun toggleModeZoomedInMarksOneArea() {
        val state = toggleState()
        state.onZoom(3f, state.screenPointOn())
        state.onTap(state.screenPointOn())
        assertEquals(mapOf("hamstring_outer_l" to Mark.PAIN), state.marks.byArea)
    }

    @Test
    fun recolorRepaintsEverything() {
        val state = toggleState()
        state.load(setOf("calf_l", "glutes_r"))
        state.recolor(Mark.SORE)
        assertEquals(mapOf("calf_l" to Mark.SORE, "glutes_r" to Mark.SORE), state.marks.byArea)
        assertEquals(Mark.SORE, state.toggleMark)
    }

    @Test
    fun cycleModeIsUnchanged() {
        val state = MuscleMapState(testScene).apply { onResize(800f, 600f) }
        state.onTap(state.screenPointOn())
        assertEquals(Mark.TIGHT, state.marks.markOf("hamstring_outer_l"))
        assertNull(state.toggleMark)
    }
}
