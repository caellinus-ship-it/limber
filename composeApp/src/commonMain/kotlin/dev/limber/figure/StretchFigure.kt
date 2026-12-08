package dev.limber.figure

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import dev.limber.core.figure.Figure
import dev.limber.core.figure.Joint
import dev.limber.core.figure.Rig
import dev.limber.core.map.Bounds
import dev.limber.core.map.Pt
import dev.limber.core.stretch.Prop
import dev.limber.core.stretch.PropKind
import dev.limber.core.stretch.Stretch
import dev.limber.ui.theme.LocalLimberColors

private val Outline = Color(0xFF3A0906)
private val PropGrey = Color(0xFF6B6B70)
private val Floor = Color(0xFF3A3A3D)
private const val WALL_HEIGHT = 190f
private const val PAD = 14f

/**
 * A stretch drawn as the figure: still (its key pose) or [animate]d through its
 * keyframes. [mirrored] shows the other side of a two-sided stretch.
 */
@Composable
fun StretchFigure(
    stretch: Stretch,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
    mirrored: Boolean = false,
) {
    val colors = LocalLimberColors.current
    val frame = remember(stretch, mirrored) { FigureFrame.of(stretch, mirrored) }
    val time by produceState(0L, stretch, animate) {
        if (!animate) return@produceState
        val start = withFrameMillis { it }
        while (true) withFrameMillis { value = it - start }
    }
    Canvas(modifier) {
        val pose = if (animate) poseAt(stretch, time) else stretch.keyPose
        val figure = Rig.solve(pose).let { if (mirrored) it.mirrored() else it }
        val scale = minOf(size.width / frame.bounds.width, size.height / frame.bounds.height)
        val dx = (size.width - frame.bounds.width * scale) / 2f - frame.bounds.left * scale
        val dy = (size.height - frame.bounds.height * scale) / 2f - frame.bounds.top * scale
        withTransform({
            translate(dx, dy)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawLine(Floor, Offset(frame.bounds.left, 0f), Offset(frame.bounds.right, 0f), strokeWidth = 2f / scale)
            for (prop in stretch.props) drawProp(prop, figure)
            drawFigure(figure, far = colors.body, near = colors.bodyHighlight)
        }
    }
}

/** The space a stretch's figure needs across all its keyframes, so animation never rescales it. */
internal class FigureFrame(val bounds: Bounds) {
    companion object {
        fun of(stretch: Stretch, mirrored: Boolean): FigureFrame {
            val figures = stretch.keyframes.map { Rig.solve(it.pose).let { f -> if (mirrored) f.mirrored() else f } }
            var left = Float.MAX_VALUE
            var top = Float.MAX_VALUE
            var right = -Float.MAX_VALUE
            for (f in figures) {
                for (p in f.joints.values) {
                    left = minOf(left, p.x)
                    right = maxOf(right, p.x)
                    top = minOf(top, p.y)
                }
                val head = f.joints.getValue(Joint.HEAD)
                top = minOf(top, head.y - Rig.HEAD_RADIUS)
                for (prop in stretch.props) {
                    val at = f.joints.getValue(prop.at)
                    if (prop.kind == PropKind.WALL || prop.kind == PropKind.DOOR_FRAME) top = minOf(top, -WALL_HEIGHT)
                    left = minOf(left, at.x - 24f)
                    right = maxOf(right, at.x + 24f)
                }
            }
            return FigureFrame(Bounds(left - PAD, top - PAD, right + PAD, PAD))
        }
    }
}

private fun DrawScope.drawFigure(f: Figure, far: Color, near: Color) {
    fun limb(a: Joint, b: Joint, width: Float, color: Color) {
        val pa = f.joints.getValue(a)
        val pb = f.joints.getValue(b)
        drawLine(Outline, pa.offset(), pb.offset(), strokeWidth = width + 2f, cap = StrokeCap.Round)
        drawLine(color, pa.offset(), pb.offset(), strokeWidth = width, cap = StrokeCap.Round)
    }
    // Far side first, then the torso and head, then the near side on top.
    for ((side, color) in listOf("R" to far, "L" to near)) {
        if (side == "L") {
            limb(Joint.PELVIS, Joint.CHEST, 16f, far)
            val head = f.joints.getValue(Joint.HEAD).offset()
            drawCircle(Outline, Rig.HEAD_RADIUS + 1f, head)
            drawCircle(near, Rig.HEAD_RADIUS, head)
        }
        limb(Joint.valueOf("HIP_$side"), Joint.valueOf("KNEE_$side"), 13f, color)
        limb(Joint.valueOf("KNEE_$side"), Joint.valueOf("ANKLE_$side"), 11f, color)
        limb(Joint.valueOf("ANKLE_$side"), Joint.valueOf("TOE_$side"), 7f, color)
        limb(Joint.valueOf("SHOULDER_$side"), Joint.valueOf("ELBOW_$side"), 10f, color)
        limb(Joint.valueOf("ELBOW_$side"), Joint.valueOf("HAND_$side"), 9f, color)
    }
}

private fun DrawScope.drawProp(prop: Prop, f: Figure) {
    val at = f.joints.getValue(prop.at)
    when (prop.kind) {
        PropKind.WALL, PropKind.DOOR_FRAME ->
            drawRect(PropGrey, topLeft = Offset(at.x - 2f, -WALL_HEIGHT), size = Size(8f, WALL_HEIGHT))
        PropKind.STEP, PropKind.CHAIR -> {
            val top = at.y + 5f
            drawRect(PropGrey, topLeft = Offset(at.x - 22f, top), size = Size(44f, (-top).coerceAtLeast(2f)))
        }
        PropKind.BAND -> {
            val to = f.joints.getValue(prop.to ?: prop.at)
            drawLine(PropGrey, at.offset(), to.offset(), strokeWidth = 2f)
        }
        PropKind.ROLLER -> drawCircle(PropGrey, 12f, Offset(at.x, -12f))
        PropKind.BALL -> drawCircle(PropGrey, 6f, Offset(at.x, -6f))
        PropKind.MAT -> drawRect(PropGrey, topLeft = Offset(at.x - 90f, -3f), size = Size(180f, 3f))
    }
}

private fun Pt.offset() = Offset(x, y)
