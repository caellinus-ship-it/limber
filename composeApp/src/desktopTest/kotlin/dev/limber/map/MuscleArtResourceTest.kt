package dev.limber.map

import dev.limber.core.body.BodyAreas
import dev.limber.core.body.BodyView
import dev.limber.core.map.MuscleArt
import dev.limber.core.map.ShapeKind
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MuscleArtResourceTest {

    // Gradle runs tests from the module directory.
    private val art = MuscleArt.parse(File("src/commonMain/composeResources/files/muscle_map.json").readText())

    @Test
    fun bothViewsLoad() {
        assertEquals(listOf(BodyView.FRONT, BodyView.BACK), art.views.map { it.id })
        assertEquals(587f to 1137f, art.views[0].width to art.views[0].height)
        assertEquals(596f to 1133f, art.views[1].width to art.views[1].height)
    }

    @Test
    fun muscleKeysMatchTheCatalog() {
        val inArt = art.views.flatMap { v -> v.shapes.filter { it.kind == ShapeKind.MUSCLE }.mapNotNull { it.artKey } }.toSet()
        val inCatalog = BodyAreas.all.flatMap { it.artKeys }.toSet()
        assertEquals(inCatalog, inArt)
        assertEquals(119, inArt.size)
    }

    @Test
    fun everyShapeHasPathData() {
        assertTrue(art.views.all { v -> v.shapes.all { it.d.isNotBlank() } })
    }

    @Test
    fun overlaysSitOnTheRightSideOfTheirView() {
        val expectedView = mapOf("hip_flexor" to BodyView.FRONT, "foot_sole" to BodyView.FRONT, "lower_back" to BodyView.BACK, "lower_calf" to BodyView.BACK)
        val placed = art.views.flatMap { v -> v.overlays.map { Triple(it, v, it.areaId) } }
        assertEquals(8, placed.size)
        assertEquals(8, placed.map { it.third }.toSet().size)
        for ((overlay, view, id) in placed) {
            val base = id.removeSuffix("_l").removeSuffix("_r")
            assertEquals(expectedView[base], view.id, id)
            val onViewersRight = overlay.ellipse.cx > view.width / 2
            // The body's own left is on the viewer's right from the front, and on the viewer's left from behind.
            val bodysLeft = id.endsWith("_l")
            assertEquals(bodysLeft == (view.id == BodyView.FRONT), onViewersRight, "$id cx=${overlay.ellipse.cx}")
        }
    }
}
