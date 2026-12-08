package dev.limber.core.figure

import dev.limber.core.map.Pt
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** SIDE: profile, facing screen-right. FRONT: facing the viewer (the figure's left is on the viewer's right). */
enum class View { SIDE, FRONT }

enum class LimbSide { L, R }

enum class Bone { TORSO, NECK, UPPER_ARM_L, FOREARM_L, UPPER_ARM_R, FOREARM_R, THIGH_L, SHIN_L, FOOT_L, THIGH_R, SHIN_R, FOOT_R }

enum class Joint { PELVIS, CHEST, HEAD, SHOULDER_L, ELBOW_L, HAND_L, SHOULDER_R, ELBOW_R, HAND_R, HIP_L, KNEE_L, ANKLE_L, TOE_L, HIP_R, KNEE_R, ANKLE_R, TOE_R }

/**
 * A pose as the world direction of every bone, in degrees: 0 = forward (screen
 * right), 90 = down, -90 = up, 180 = back. Absolute angles make poses easy to
 * author ("thigh horizontal, shin straight down") and to interpolate.
 */
data class Pose(val view: View, val angles: Map<Bone, Float>) {

    fun with(vararg changes: Pair<Bone, Float>): Pose = copy(angles = angles + changes)

    companion object {
        fun standing(view: View): Pose = when (view) {
            View.SIDE -> Pose(
                view,
                mapOf(
                    Bone.TORSO to -90f, Bone.NECK to -90f,
                    Bone.UPPER_ARM_L to 90f, Bone.FOREARM_L to 90f, Bone.UPPER_ARM_R to 90f, Bone.FOREARM_R to 90f,
                    Bone.THIGH_L to 90f, Bone.SHIN_L to 90f, Bone.FOOT_L to 0f,
                    Bone.THIGH_R to 90f, Bone.SHIN_R to 90f, Bone.FOOT_R to 0f,
                ),
            )
            View.FRONT -> Pose(
                view,
                mapOf(
                    Bone.TORSO to -90f, Bone.NECK to -90f,
                    Bone.UPPER_ARM_L to 82f, Bone.FOREARM_L to 86f, Bone.UPPER_ARM_R to 98f, Bone.FOREARM_R to 94f,
                    Bone.THIGH_L to 88f, Bone.SHIN_L to 90f, Bone.FOOT_L to 20f,
                    Bone.THIGH_R to 92f, Bone.SHIN_R to 90f, Bone.FOOT_R to 160f,
                ),
            )
        }
    }
}

/** Joint positions in figure units; y grows downward and the floor is y = 0, so every joint has y <= 0. */
data class Figure(val view: View, val joints: Map<Joint, Pt>) {
    /** The figure doing the other side: flipped left↔right about the pelvis. */
    fun mirrored(): Figure {
        val cx = joints.getValue(Joint.PELVIS).x
        return copy(joints = joints.mapValues { (_, p) -> Pt(2 * cx - p.x, p.y) })
    }
}

object Rig {
    const val HEAD_RADIUS = 11f
    private const val TORSO = 55f
    private const val NECK = 12f
    private const val UPPER_ARM = 30f
    private const val FOREARM = 28f
    private const val THIGH = 44f
    private const val SHIN = 42f
    private const val FOOT = 16f

    /** Forward kinematics, then the whole figure is lowered or raised until its lowest point touches the floor. */
    fun solve(pose: Pose): Figure {
        val a = pose.angles
        val shoulderOffset = if (pose.view == View.FRONT) 14f else 2f
        val hipOffset = if (pose.view == View.FRONT) 9f else 2f
        val j = mutableMapOf<Joint, Pt>()
        val pelvis = Pt(0f, 0f)
        val torso = a.getValue(Bone.TORSO)
        val chest = pelvis + dir(torso) * TORSO
        val normal = dir(torso + 90f)
        j[Joint.PELVIS] = pelvis
        j[Joint.CHEST] = chest
        j[Joint.HEAD] = chest + dir(a.getValue(Bone.NECK)) * (NECK + HEAD_RADIUS)
        for (side in LimbSide.entries) {
            val sign = if (side == LimbSide.L) 1f else -1f
            val shoulder = chest + normal * (sign * shoulderOffset)
            val elbow = shoulder + dir(a.getValue(bone("UPPER_ARM", side))) * UPPER_ARM
            val hand = elbow + dir(a.getValue(bone("FOREARM", side))) * FOREARM
            val hip = pelvis + normal * (sign * hipOffset)
            val knee = hip + dir(a.getValue(bone("THIGH", side))) * THIGH
            val ankle = knee + dir(a.getValue(bone("SHIN", side))) * SHIN
            val toe = ankle + dir(a.getValue(bone("FOOT", side))) * FOOT
            j[joint("SHOULDER", side)] = shoulder
            j[joint("ELBOW", side)] = elbow
            j[joint("HAND", side)] = hand
            j[joint("HIP", side)] = hip
            j[joint("KNEE", side)] = knee
            j[joint("ANKLE", side)] = ankle
            j[joint("TOE", side)] = toe
        }
        val lowest = maxOf(j.values.maxOf { it.y }, j.getValue(Joint.HEAD).y + HEAD_RADIUS)
        return Figure(pose.view, j.mapValues { (_, p) -> Pt(p.x, p.y - lowest) })
    }

    /** Eased (smoothstep) blend from [a] to [b], each bone along the short way round. */
    fun interpolate(a: Pose, b: Pose, t: Float): Pose {
        val s = t.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
        if (s >= 1f) return b
        return b.copy(
            angles = b.angles.mapValues { (bone, to) ->
                val from = a.angles[bone] ?: to
                from + shortDelta(from, to) * s
            },
        )
    }

    /** How far a knee is bent, in degrees: 0 straight, positive = the natural way (shin folding back). SIDE poses facing right. */
    fun kneeBend(pose: Pose, side: LimbSide): Float = shortDelta(pose.angles.getValue(bone("THIGH", side)), pose.angles.getValue(bone("SHIN", side)))

    /** How far an elbow is bent, in degrees: 0 straight, positive = the natural way (forearm folding forward). SIDE poses facing right. */
    fun elbowBend(pose: Pose, side: LimbSide): Float = -shortDelta(pose.angles.getValue(bone("UPPER_ARM", side)), pose.angles.getValue(bone("FOREARM", side)))

    private fun bone(name: String, side: LimbSide) = Bone.valueOf("${name}_${side.name}")
    private fun joint(name: String, side: LimbSide) = Joint.valueOf("${name}_${side.name}")
}

private fun dir(degrees: Float): Pt {
    val r = degrees * PI.toFloat() / 180f
    return Pt(cos(r), sin(r))
}

private operator fun Pt.plus(o: Pt) = Pt(x + o.x, y + o.y)
private operator fun Pt.times(k: Float) = Pt(x * k, y * k)

internal fun normalize(a: Float): Float = ((a % 360f) + 540f) % 360f - 180f

/** Signed shortest turn from [from] to [to], in (-180, 180]. */
internal fun shortDelta(from: Float, to: Float): Float = normalize(to - from)
