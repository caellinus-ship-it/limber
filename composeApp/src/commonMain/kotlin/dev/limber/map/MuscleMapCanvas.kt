package dev.limber.map

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import dev.limber.core.body.Mark
import dev.limber.core.body.Marks
import dev.limber.core.body.Region
import dev.limber.core.map.Bounds
import dev.limber.core.map.ShapeKind
import dev.limber.core.map.Viewport
import dev.limber.ui.theme.LimberColors
import dev.limber.ui.theme.LocalLimberColors

private val Deep = Color(0xFF3F0F0B)
private val Skin = Color(0xFF5B4038)
private val Tendon = Color(0xFFE9DFCD)
private val Edge = Color(0xFF3A0906)
private val FiberLight = Color(0xFFFFC2B0).copy(alpha = 0.32f)
private val FiberDark = Color(0xFF3A0604).copy(alpha = 0.28f)
private val DetailLine = Color(0xFF2A0503).copy(alpha = 0.7f)
private val MuscleShadow = Color(0xFF501616)

/**
 * Draws the muscle map: red fibered muscles, off-white tendons, and today's marks
 * as a tint plus glow in the mark's color. Pain also gets a dashed white outline
 * and a slow pulse, so it never relies on color alone (spec §7).
 * A null [viewport] fits the whole scene into the canvas.
 */
@Composable
fun MuscleMapCanvas(
    scene: MapScene,
    marks: Marks,
    viewport: Viewport?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLimberColors.current
    // Animate only while something is marked pain: the pulse redraws the whole map every frame.
    val pulse = if (marks.hasPain) {
        val value by rememberInfiniteTransition(label = "pain-pulse").animateFloat(
            initialValue = 1f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "pain-pulse-alpha",
        )
        value
    } else {
        1f
    }
    Canvas(modifier) {
        val vp = viewport ?: Viewport.fit(scene.bounds, size.width, size.height, padding = 24f * density)
        withTransform({
            translate(vp.offsetX, vp.offsetY)
            scale(vp.scale, vp.scale, pivot = Offset.Zero)
        }) {
            val strokes = MapStrokes(density, vp.scale)
            for (shape in scene.shapes) {
                when (shape.kind) {
                    ShapeKind.DEEP -> drawPath(shape.path, Deep)
                    ShapeKind.SKIN -> drawPath(shape.path, Skin)
                    ShapeKind.TENDON -> drawPath(shape.path, Tendon)
                    ShapeKind.LINE -> drawPath(shape.path, DetailLine, style = Stroke(strokes.detailLine))
                    ShapeKind.MUSCLE -> drawMuscle(shape, marks.markOf(shape.area?.id ?: ""), colors, strokes, pulse)
                }
            }
            for (overlay in scene.overlays) drawOverlay(overlay, marks.markOf(overlay.area.id), colors, strokes, pulse)
        }
    }
}

private fun DrawScope.drawMuscle(shape: MapShape, mark: Mark?, colors: LimberColors, strokes: MapStrokes, pulse: Float) {
    // The IT band is a band of tissue, not muscle: drawn pale like the prototype, still tappable.
    val band = shape.area?.region == Region.OUTER_THIGH && mark == null
    if (band) {
        drawPath(shape.path, Tendon)
    } else {
        drawPath(shape.path, shade(shape.bounds, mark, colors))
        clipPath(shape.path) {
            drawPath(shape.fibersLight, FiberLight, style = Stroke(0.45f))
            drawPath(shape.fibersDark, FiberDark, style = Stroke(0.35f))
        }
    }
    drawPath(shape.path, Edge, style = Stroke(strokes.edge))
    if (mark != null) drawMarkOutline(shape.path, mark, colors, strokes, pulse)
}

private fun DrawScope.drawOverlay(overlay: MapOverlay, mark: Mark?, colors: LimberColors, strokes: MapStrokes, pulse: Float) {
    val path = Path().apply {
        addOval(
            Rect(
                overlay.cx - overlay.rx,
                overlay.cy - overlay.ry,
                overlay.cx + overlay.rx,
                overlay.cy + overlay.ry,
            ),
        )
    }
    drawPath(path, shade(overlay.bounds, mark, colors), alpha = if (mark == null) 0.75f else 1f)
    if (mark == null) {
        // A dotted rim says "you can tap here too" without competing with the muscles.
        drawPath(path, Tendon.copy(alpha = 0.6f), style = Stroke(strokes.overlayRim, pathEffect = PathEffect.dashPathEffect(strokes.overlayDash)))
    } else {
        drawMarkOutline(path, mark, colors, strokes, pulse)
    }
}

private fun DrawScope.drawMarkOutline(path: Path, mark: Mark, colors: LimberColors, strokes: MapStrokes, pulse: Float) {
    val color = markColor(mark, colors)
    drawPath(path, color.copy(alpha = 0.35f), style = Stroke(strokes.markGlow))
    if (mark == Mark.PAIN) {
        drawPath(path, color.copy(alpha = 0.6f * pulse), style = Stroke(strokes.painPulse))
        drawPath(path, Color.White, style = Stroke(strokes.painOutline, pathEffect = PathEffect.dashPathEffect(strokes.painDash)))
    } else {
        drawPath(path, color, style = Stroke(strokes.markLine))
    }
}

private fun markColor(mark: Mark, colors: LimberColors): Color = when (mark) {
    Mark.TIGHT -> colors.tight
    Mark.SORE -> colors.sore
    Mark.PAIN -> colors.pain
}

/** Rounded shading: light toward the upper middle, darkening to the edges. */
private fun shade(bounds: Bounds, mark: Mark?, colors: LimberColors): Brush {
    val stops = if (mark == null) {
        listOf(colors.bodyHighlight, colors.body, MuscleShadow)
    } else {
        val c = markColor(mark, colors)
        listOf(lerp(c, Color.White, 0.3f), c, lerp(c, Color.Black, 0.55f))
    }
    return Brush.radialGradient(
        0f to stops[0],
        0.55f to stops[1],
        1f to stops[2],
        center = Offset(bounds.left + bounds.width * 0.45f, bounds.top + bounds.height * 0.4f),
        radius = maxOf(bounds.width, bounds.height, 1f) * 0.75f,
    )
}

/**
 * Stroke sizes for the map, in scene units, from sizes in dp: outlines and the pain
 * dash stay the same physical size on a 1x desktop and a 3x phone at any zoom.
 */
internal class MapStrokes(density: Float, scale: Float) {
    /** One dp, in scene units. */
    val dp: Float = density / scale
    val edge: Float get() = 0.6f * dp
    val detailLine: Float get() = 0.8f * dp
    val markLine: Float get() = 2f * dp
    val markGlow: Float get() = 8f * dp
    val painPulse: Float get() = 12f * dp
    val painOutline: Float get() = 2f * dp
    val painDash: FloatArray get() = floatArrayOf(5f * dp, 3f * dp)
    val overlayRim: Float get() = 1.2f * dp
    val overlayDash: FloatArray get() = floatArrayOf(3f * dp, 3f * dp)
}

const val MUSCLE_MAP_TAG = "muscle-map"
