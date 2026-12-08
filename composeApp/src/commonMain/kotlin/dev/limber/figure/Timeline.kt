package dev.limber.figure

import dev.limber.core.figure.Bone
import dev.limber.core.figure.Pose
import dev.limber.core.figure.Rig
import dev.limber.core.stretch.Stretch
import dev.limber.core.stretch.StretchKind
import kotlin.math.PI
import kotlin.math.sin

private const val BREATH_PERIOD_MS = 4000.0
private const val BREATH_DEGREES = 1.5f

/**
 * The figure's pose [timeMs] into a stretch. A hold moves through its keyframes
 * once and then stays in the last one, swaying slightly with the breath; a dynamic
 * stretch loops through its keyframes for as long as it runs.
 */
fun poseAt(stretch: Stretch, timeMs: Long): Pose {
    val frames = stretch.keyframes
    if (frames.size == 1) return breathe(frames[0].pose, timeMs)
    return when (stretch.kind) {
        StretchKind.HOLD -> {
            var t = timeMs - frames[0].holdMs
            if (t < 0) return frames[0].pose
            for (i in 1 until frames.size) {
                val f = frames[i]
                if (t < f.moveMs) return Rig.interpolate(frames[i - 1].pose, f.pose, t.toFloat() / f.moveMs)
                t -= f.moveMs
                if (t < f.holdMs) return f.pose
                t -= f.holdMs
            }
            breathe(frames.last().pose, t)
        }
        StretchKind.DYNAMIC -> {
            val cycle = frames.sumOf { it.moveMs + it.holdMs }.toLong()
            var t = timeMs.mod(cycle)
            // Each frame: hold it, then move to the next (the last moves back to the first).
            for (i in frames.indices) {
                val f = frames[i]
                if (t < f.holdMs) return f.pose
                t -= f.holdMs
                val next = frames[(i + 1) % frames.size]
                if (t < next.moveMs) return Rig.interpolate(f.pose, next.pose, t.toFloat() / next.moveMs)
                t -= next.moveMs
            }
            frames.first().pose
        }
    }
}

/** A slow rise and fall of the chest, so a hold doesn't look frozen. */
private fun breathe(pose: Pose, timeMs: Long): Pose {
    val torso = pose.angles[Bone.TORSO] ?: return pose
    val sway = (sin(2 * PI * timeMs / BREATH_PERIOD_MS) * BREATH_DEGREES).toFloat()
    return pose.with(Bone.TORSO to torso + sway)
}
