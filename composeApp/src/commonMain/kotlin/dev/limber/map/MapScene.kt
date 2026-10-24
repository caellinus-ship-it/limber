package dev.limber.map

import androidx.compose.ui.graphics.Path
import dev.limber.core.body.BodyArea
import dev.limber.core.body.BodyAreas
import dev.limber.core.body.BodyView
import dev.limber.core.map.Bounds
import dev.limber.core.map.MuscleArt
import dev.limber.core.map.Pt
import dev.limber.core.map.Seg
import dev.limber.core.map.ShapeKind
import dev.limber.core.map.SvgPath
import dev.limber.core.map.boundsOf
import dev.limber.core.map.containsEvenOdd
import dev.limber.core.map.flatten
import dev.limber.core.map.principalAngleDegrees
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** One drawable shape, in scene coordinates (the two views laid out side by side). */
class MapShape(
    val kind: ShapeKind,
    val artKey: String?,
    val area: BodyArea?,
    val polygons: List<List<Pt>>,
    val bounds: Bounds,
    val path: Path,
    /** Fiber lines along the muscle's long axis, drawn clipped to [path]; empty for non-muscles. */
    val fibersLight: Path,
    val fibersDark: Path,
)

/** A tappable area the art has no shape for, drawn as an ellipse. */
class MapOverlay(val area: BodyArea, val cx: Float, val cy: Float, val rx: Float, val ry: Float) {
    val bounds = Bounds(cx - rx, cy - ry, cx + rx, cy + ry)

    fun contains(p: Pt): Boolean {
        val dx = (p.x - cx) / rx
        val dy = (p.y - cy) / ry
        return dx * dx + dy * dy <= 1f
    }
}

class MapView(val id: BodyView, val bounds: Bounds)

/**
 * The muscle map ready to draw and tap: both views side by side (front, then
 * back, [VIEW_GAP] apart), every shape flattened once for hit tests.
 */
class MapScene(
    val views: List<MapView>,
    val shapes: List<MapShape>,
    val overlays: List<MapOverlay>,
    val bounds: Bounds,
) {
    /** The area under [p], topmost first: overlays, then muscles in reverse paint order. Skin, tendons and the like never hit. */
    fun hitTest(p: Pt): BodyArea? {
        overlays.lastOrNull { it.contains(p) }?.let { return it.area }
        return shapes.lastOrNull { it.area != null && it.bounds.contains(p) && containsEvenOdd(it.polygons, p) }?.area
    }

    companion object {
        const val VIEW_GAP = 40f
        private const val FIBER_SPACING = 2.6f

        fun from(art: MuscleArt): MapScene {
            val views = mutableListOf<MapView>()
            val shapes = mutableListOf<MapShape>()
            val overlays = mutableListOf<MapOverlay>()
            var x = 0f
            for (view in art.views) {
                views += MapView(view.id, Bounds(x, 0f, x + view.width, view.height))
                for (shape in view.shapes) shapes += buildShape(shape.kind, shape.artKey, SvgPath.parse(shape.d), x)
                for (o in view.overlays) {
                    val area = BodyAreas.byId(o.areaId) ?: continue
                    overlays += MapOverlay(area, o.ellipse.cx + x, o.ellipse.cy, o.ellipse.rx, o.ellipse.ry)
                }
                x += view.width + VIEW_GAP
            }
            val height = art.views.maxOf { it.height }
            return MapScene(views, shapes, overlays, Bounds(0f, 0f, x - VIEW_GAP, height))
        }

        private fun buildShape(kind: ShapeKind, artKey: String?, segs: List<Seg>, dx: Float): MapShape {
            val shifted = segs.map { it.shiftedBy(dx) }
            val polygons = flatten(shifted)
            val bounds = boundsOf(polygons)
            val area = artKey?.let { BodyAreas.fromArtKey(it) }
            val path = Path().apply { shifted.forEach { addTo(this, it) } }
            val (light, dark) = if (kind == ShapeKind.MUSCLE) {
                val angle = principalAngleDegrees(polygons.flatten())
                fiberLines(bounds, angle, 0f) to fiberLines(bounds, angle, FIBER_SPACING / 2f)
            } else {
                Path() to Path()
            }
            return MapShape(kind, artKey, area, polygons, bounds, path, light, dark)
        }

        private fun Seg.shiftedBy(dx: Float): Seg = when (this) {
            is Seg.Move -> Seg.Move(Pt(p.x + dx, p.y))
            is Seg.Line -> Seg.Line(Pt(p.x + dx, p.y))
            is Seg.Cubic -> Seg.Cubic(Pt(c1.x + dx, c1.y), Pt(c2.x + dx, c2.y), Pt(p.x + dx, p.y))
            Seg.Close -> Seg.Close
        }

        private fun addTo(path: Path, seg: Seg) {
            when (seg) {
                is Seg.Move -> path.moveTo(seg.p.x, seg.p.y)
                is Seg.Line -> path.lineTo(seg.p.x, seg.p.y)
                is Seg.Cubic -> path.cubicTo(seg.c1.x, seg.c1.y, seg.c2.x, seg.c2.y, seg.p.x, seg.p.y)
                Seg.Close -> path.close()
            }
        }

        /** Parallel lines along [angleDegrees] covering [bounds], [FIBER_SPACING] apart, shifted sideways by [shift]. */
        private fun fiberLines(bounds: Bounds, angleDegrees: Float, shift: Float): Path {
            val a = angleDegrees * PI.toFloat() / 180f
            val dirX = cos(a)
            val dirY = sin(a)
            val half = sqrt(bounds.width * bounds.width + bounds.height * bounds.height) / 2f + 1f
            val path = Path()
            var k = -half
            while (k <= half) {
                val cx = bounds.centerX - dirY * (k + shift)
                val cy = bounds.centerY + dirX * (k + shift)
                path.moveTo(cx - dirX * half, cy - dirY * half)
                path.lineTo(cx + dirX * half, cy + dirY * half)
                k += FIBER_SPACING
            }
            return path
        }
    }
}
