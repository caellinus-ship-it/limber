package dev.limber.core.map

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ViewportTest {

    private val scene = Bounds(0f, 0f, 1000f, 500f)

    private fun near(expected: Float, actual: Float, tolerance: Float = 0.01f) = assertTrue(abs(expected - actual) <= tolerance, "expected $expected, got $actual")

    @Test
    fun fitCentersTheScene() {
        val v = Viewport.fit(scene, viewWidth = 548f, viewHeight = 548f, padding = 24f)
        near(0.5f, v.scale) // (548 - 2·24) / 1000
        near(1f, v.relativeZoom)
        near(24f, v.offsetX)
        near(149f, v.offsetY) // (548 - 500·0.5) / 2
    }

    @Test
    fun zoomKeepsTheFocusPointFixed() {
        val v = Viewport.fit(scene, 548f, 548f)
        val focus = Pt(300f, 200f)
        val before = v.toScene(focus)
        val after = v.zoomAt(2.5f, focus).toScene(focus)
        near(before.x, after.x)
        near(before.y, after.y)
    }

    @Test
    fun zoomIsClampedBothWays() {
        val v = Viewport.fit(scene, 548f, 548f)
        near(Viewport.MAX_ZOOM, v.zoomAt(1000f, Pt(0f, 0f)).relativeZoom)
        near(Viewport.MIN_ZOOM, v.zoomAt(0.0001f, Pt(0f, 0f)).relativeZoom)
    }

    @Test
    fun toSceneInvertsTheTransform() {
        val v = Viewport(scale = 2f, offsetX = 10f, offsetY = -20f, fitScale = 1f)
        assertEquals(Pt(5f, 30f), v.toScene(Pt(20f, 40f)))
    }

    @Test
    fun panMovesTheOffset() {
        val v = Viewport(scale = 2f, offsetX = 10f, offsetY = 10f, fitScale = 1f).pan(5f, -3f)
        assertEquals(15f, v.offsetX)
        assertEquals(7f, v.offsetY)
    }
}
