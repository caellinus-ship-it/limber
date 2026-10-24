package dev.limber.map

import dev.limber.core.body.Mark
import dev.limber.core.body.MarkRow
import dev.limber.core.map.MuscleArt
import dev.limber.core.map.Pt
import dev.limber.core.map.Viewport
import dev.limber.core.map.containsEvenOdd
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MuscleMapStateTest {

    private val scene = MapScene.from(MuscleArt.parse(File("src/commonMain/composeResources/files/muscle_map.json").readText()))

    /** Screen point over an exposed part of the outer left hamstring, for the state's current viewport. */
    private fun MuscleMapState.screenPointOnOuterLeftHamstring(): Pt {
        val shape = scene.shapes.first { it.artKey == "biceps_femoris_l" }
        val b = shape.bounds
        val p = (1 until 20).flatMap { i -> (1 until 20).map { j -> Pt(b.left + b.width * i / 20, b.top + b.height * j / 20) } }
            .first { containsEvenOdd(shape.polygons, it) && scene.hitTest(it)?.id == "hamstring_outer_l" }
        val vp = viewport!!
        return Pt(p.x * vp.scale + vp.offsetX, p.y * vp.scale + vp.offsetY)
    }

    @Test
    fun tapAtFitMarksTheWholeRegion() {
        val state = MuscleMapState(scene).apply { onResize(800f, 600f) }
        state.onTap(state.screenPointOnOuterLeftHamstring())
        assertEquals(Mark.TIGHT, state.marks.markOf("hamstring_outer_l"))
        assertEquals(Mark.TIGHT, state.marks.markOf("hamstring_inner_l"))
    }

    @Test
    fun tapZoomedInMarksOneArea() {
        val state = MuscleMapState(scene).apply { onResize(800f, 600f) }
        state.onZoom(3f, state.screenPointOnOuterLeftHamstring())
        state.onTap(state.screenPointOnOuterLeftHamstring())
        assertEquals(Mark.TIGHT, state.marks.markOf("hamstring_outer_l"))
        assertNull(state.marks.markOf("hamstring_inner_l"))
    }

    @Test
    fun tapOnEmptySpaceDoesNothing() {
        val state = MuscleMapState(scene).apply { onResize(800f, 600f) }
        state.onTap(Pt(2f, 2f))
        assertTrue(state.marks.byArea.isEmpty())
    }

    @Test
    fun setRowChangesEveryAreaInIt() {
        val state = MuscleMapState(scene).apply { onResize(800f, 600f) }
        state.onTap(state.screenPointOnOuterLeftHamstring())
        val row: MarkRow = state.marks.rows().single()
        state.setRow(row, Mark.PAIN)
        assertEquals(listOf(Mark.PAIN, Mark.PAIN), row.areaIds.map { state.marks.markOf(it) })
        state.setRow(state.marks.rows().single(), null)
        assertTrue(state.marks.byArea.isEmpty())
    }

    @Test
    fun resizeRefitsWhenNeverZoomed() {
        val state = MuscleMapState(scene)
        state.onResize(800f, 600f)
        state.onResize(400f, 300f)
        assertEquals(Viewport.fit(scene.bounds, 400f, 300f), state.viewport)
    }

    @Test
    fun resizeKeepsTheUsersZoom() {
        val state = MuscleMapState(scene).apply { onResize(800f, 600f) }
        state.onZoom(2f, Pt(400f, 300f))
        val zoomed = state.viewport
        state.onResize(810f, 600f)
        assertEquals(zoomed, state.viewport)
        state.fit()
        assertEquals(Viewport.fit(scene.bounds, 810f, 600f), state.viewport)
    }
}
