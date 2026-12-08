package dev.limber.core.figure

import dev.limber.core.map.Pt
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RigTest {

    private fun dist(a: Pt, b: Pt) = hypot(a.x - b.x, a.y - b.y)
    private fun near(e: Float, a: Float, tol: Float = 0.01f) = assertTrue(abs(e - a) <= tol, "expected $e, got $a")
    private fun Figure.lowest(): Float = maxOf(joints.values.maxOf { it.y }, joints.getValue(Joint.HEAD).y + Rig.HEAD_RADIUS)

    private val squat = Pose.standing(View.SIDE).with(
        Bone.TORSO to -60f,
        Bone.THIGH_L to 0f,
        Bone.THIGH_R to 0f,
        Bone.SHIN_L to 100f,
        Bone.SHIN_R to 100f,
    )
    private val lying = Pose.standing(View.SIDE).with(
        Bone.TORSO to 180f, Bone.NECK to 180f, Bone.THIGH_L to 0f, Bone.THIGH_R to 0f, Bone.SHIN_L to 0f, Bone.SHIN_R to 0f,
        Bone.FOOT_L to -90f, Bone.FOOT_R to -90f, Bone.UPPER_ARM_L to 0f, Bone.UPPER_ARM_R to 0f, Bone.FOREARM_L to 0f, Bone.FOREARM_R to 0f,
    )

    @Test
    fun standingIsUpright() {
        val f = Rig.solve(Pose.standing(View.FRONT))
        assertTrue(f.joints.getValue(Joint.HEAD).y < f.joints.getValue(Joint.CHEST).y)
        assertTrue(f.joints.getValue(Joint.CHEST).y < f.joints.getValue(Joint.PELVIS).y)
        near(0f, f.lowest())
        // The figure's left is on the viewer's right in the front view, mirrored about the pelvis.
        near(f.joints.getValue(Joint.HIP_L).x - f.joints.getValue(Joint.PELVIS).x, f.joints.getValue(Joint.PELVIS).x - f.joints.getValue(Joint.HIP_R).x)
    }

    @Test
    fun lowestPointRestsOnTheGround() {
        near(0f, Rig.solve(squat).lowest())
        near(0f, Rig.solve(lying).lowest())
    }

    @Test
    fun bonesKeepTheirLengths() {
        for (pose in listOf(Pose.standing(View.SIDE), squat, lying)) {
            val f = Rig.solve(pose)
            near(55f, dist(f.joints.getValue(Joint.PELVIS), f.joints.getValue(Joint.CHEST)))
            near(44f, dist(f.joints.getValue(Joint.HIP_L), f.joints.getValue(Joint.KNEE_L)))
            near(42f, dist(f.joints.getValue(Joint.KNEE_R), f.joints.getValue(Joint.ANKLE_R)))
        }
    }

    @Test
    fun mirrorFlipsXAndKeepsLengths() {
        val f = Rig.solve(squat)
        val m = Rig.solve(squat).mirrored()
        val pelvis = f.joints.getValue(Joint.PELVIS)
        val mPelvis = m.joints.getValue(Joint.PELVIS)
        for (joint in Joint.entries) {
            val a = f.joints.getValue(joint)
            val b = m.joints.getValue(joint)
            near(a.x - pelvis.x, -(b.x - mPelvis.x), 0.02f)
            near(a.y, b.y, 0.02f)
        }
    }

    @Test
    fun interpolateHalfwayTakesTheShortArc() {
        val a = Pose.standing(View.SIDE).with(Bone.TORSO to 170f)
        val b = Pose.standing(View.SIDE).with(Bone.TORSO to -170f)
        val mid = Rig.interpolate(a, b, 0.5f).angles.getValue(Bone.TORSO)
        near(180f, ((mid % 360f) + 360f) % 360f)
    }

    @Test
    fun jointLimitsHold() {
        near(0f, Rig.kneeBend(Pose.standing(View.SIDE), LimbSide.L))
        near(100f, Rig.kneeBend(squat, LimbSide.L))
        near(0f, Rig.elbowBend(Pose.standing(View.SIDE), LimbSide.R))
        near(90f, Rig.elbowBend(Pose.standing(View.SIDE).with(Bone.FOREARM_R to 0f), LimbSide.R))
    }

    @Test
    fun interpolateEndsAtTheTarget() {
        assertEquals(squat.angles, Rig.interpolate(Pose.standing(View.SIDE), squat, 1f).angles)
    }
}
