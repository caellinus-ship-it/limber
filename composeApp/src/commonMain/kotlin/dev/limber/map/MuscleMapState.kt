package dev.limber.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.limber.core.body.BodyView
import dev.limber.core.body.Granularity
import dev.limber.core.body.Mark
import dev.limber.core.body.MarkRow
import dev.limber.core.body.Marks
import dev.limber.core.body.granularityAt
import dev.limber.core.body.tapTargets
import dev.limber.core.map.Pt
import dev.limber.core.map.Viewport

/**
 * What the muscle map screen remembers: where the user is looking and what they
 * marked. All rules live in core; this only routes screen events to them.
 * Marks are kept for the session; saving them is the morning check-in's job.
 */
class MuscleMapState(val scene: MapScene) {

    var viewport: Viewport? by mutableStateOf(null)
        private set

    var marks: Marks by mutableStateOf(Marks())
        private set

    private var viewWidth = 0f
    private var viewHeight = 0f

    /** True once the user has zoomed or panned, so a window resize stops refitting. */
    private var moved = false

    val granularity: Granularity get() = granularityAt(viewport?.relativeZoom ?: 1f)

    fun onResize(width: Float, height: Float) {
        if (width <= 0f || height <= 0f) return
        viewWidth = width
        viewHeight = height
        if (!moved || viewport == null) viewport = Viewport.fit(scene.bounds, width, height)
    }

    fun onTap(screen: Pt) {
        val vp = viewport ?: return
        val area = scene.hitTest(vp.toScene(screen)) ?: return
        marks = marks.cycle(tapTargets(area, granularity))
    }

    fun onZoom(factor: Float, focus: Pt) {
        val vp = viewport ?: return
        viewport = vp.zoomAt(factor, focus)
        moved = true
    }

    fun onPan(dx: Float, dy: Float) {
        val vp = viewport ?: return
        if (dx == 0f && dy == 0f) return
        viewport = vp.pan(dx, dy)
        moved = true
    }

    /** Back to the whole body. */
    fun fit() {
        moved = false
        if (viewWidth > 0f) viewport = Viewport.fit(scene.bounds, viewWidth, viewHeight)
    }

    /** Fills the view with one side of the body, keeping the fit scale as the zoom reference. */
    fun show(view: BodyView) {
        val target = scene.views.firstOrNull { it.id == view }?.bounds ?: return
        if (viewWidth <= 0f) return
        val fitAll = Viewport.fit(scene.bounds, viewWidth, viewHeight)
        viewport = Viewport.fit(target, viewWidth, viewHeight).copy(fitScale = fitAll.fitScale)
        moved = true
    }

    fun setRow(row: MarkRow, mark: Mark?) {
        marks = marks.set(row.areaIds, mark)
    }

    fun clearAll() {
        marks = Marks()
    }

    /** The middle of the view, where the zoom buttons zoom. */
    fun center(): Pt = Pt(viewWidth / 2f, viewHeight / 2f)
}
