package dev.limber.map

import dev.limber.core.body.BodyAreas
import dev.limber.core.map.MuscleArt
import dev.limber.core.map.Pt
import dev.limber.core.map.ShapeKind
import dev.limber.core.map.containsEvenOdd
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MapSceneTest {

    private val scene = MapScene.from(MuscleArt.parse(File("src/commonMain/composeResources/files/muscle_map.json").readText()))

    /** A point inside shape [index] that no muscle or overlay painted after it also covers, or null. */
    private fun exposedPointOf(index: Int): Pt? {
        val shape = scene.shapes[index]
        val later = scene.shapes.drop(index + 1).filter { it.kind == ShapeKind.MUSCLE }
        val b = shape.bounds
        val steps = 24
        for (i in 1 until steps) {
            for (j in 1 until steps) {
                val p = Pt(b.left + b.width * i / steps, b.top + b.height * j / steps)
                if (!containsEvenOdd(shape.polygons, p)) continue
                if (later.any { containsEvenOdd(it.polygons, p) }) continue
                if (scene.overlays.any { it.contains(p) }) continue
                return p
            }
        }
        return null
    }

    @Test
    fun tapInsideAShapeHitsItsArea() {
        val checked = mutableSetOf<String>()
        scene.shapes.forEachIndexed { index, shape ->
            if (shape.kind != ShapeKind.MUSCLE) return@forEachIndexed
            val p = exposedPointOf(index) ?: return@forEachIndexed
            val expected = BodyAreas.fromArtKey(shape.artKey!!)!!
            assertEquals(expected.id, scene.hitTest(p)?.id, "tap inside ${shape.artKey} at $p")
            checked += shape.artKey
        }
        assertTrue(checked.size >= 110, "only ${checked.size} of 119 muscle keys had an exposed point")
    }

    @Test
    fun overlayCentersHitTheirOverlay() {
        assertEquals(8, scene.overlays.size)
        for (overlay in scene.overlays) {
            assertEquals(overlay.area.id, scene.hitTest(Pt(overlay.cx, overlay.cy))?.id)
        }
    }

    @Test
    fun backViewSitsRightOfTheFrontView() {
        val back = scene.shapes.first { it.artKey == "biceps_femoris_l" }
        assertTrue(back.bounds.left > scene.views.first().bounds.right)
    }

    @Test
    fun emptySpaceHitsNothing() {
        assertEquals(null, scene.hitTest(Pt(scene.bounds.left + 1f, scene.bounds.top + 1f)))
    }
}
