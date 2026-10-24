package dev.limber.map

import dev.limber.core.map.MuscleArt
import dev.limber.core.map.Viewport
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class MapStrokesTest {

    @Test
    fun strokesAreSizedInDpNotPixels() {
        // On a 2.75x phone at a map scale of 0.5, a 2dp outline is 2 · 2.75 / 0.5 scene units.
        val strokes = MapStrokes(density = 2.75f, scale = 0.5f)
        assertEquals(11f, strokes.painOutline, 0.001f)
        assertEquals(5.5f, strokes.dp, 0.001f)
    }

    @Test
    fun fitPaddingIsInDp() {
        val scene = MapScene.from(MuscleArt.parse(File("src/commonMain/composeResources/files/muscle_map.json").readText()))
        val state = MuscleMapState(scene).apply { onResize(800f, 600f, density = 2f) }
        assertEquals(Viewport.fit(scene.bounds, 800f, 600f, padding = 48f), state.viewport)
    }
}
