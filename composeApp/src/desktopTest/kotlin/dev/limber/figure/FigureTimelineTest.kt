package dev.limber.figure

import dev.limber.core.stretch.StretchKind
import dev.limber.core.stretch.StretchLibrary
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FigureTimelineTest {

    private val hold = StretchLibrary.all.first { it.kind == StretchKind.HOLD && it.keyframes.size >= 2 }
    private val dynamic = StretchLibrary.all.first { it.kind == StretchKind.DYNAMIC }

    private fun angleGap(a: Float, b: Float): Float = abs((((a - b) % 360f) + 540f) % 360f - 180f)

    @Test
    fun startsAtFirstKeyframe() {
        assertEquals(hold.keyframes.first().pose.angles, poseAt(hold, 0L).angles)
    }

    @Test
    fun holdEndsInItsKeyPose() {
        val total = hold.keyframes.sumOf { it.moveMs + it.holdMs }.toLong()
        val pose = poseAt(hold, total + 10_000L)
        for ((bone, angle) in hold.keyPose.angles) {
            assertTrue(angleGap(angle, pose.angles.getValue(bone)) <= 2f, "$bone off by ${angleGap(angle, pose.angles.getValue(bone))}")
        }
    }

    @Test
    fun dynamicLoops() {
        val cycle = dynamic.keyframes.sumOf { it.moveMs + it.holdMs }.toLong()
        for (t in listOf(0L, 333L, 1234L)) {
            val a = poseAt(dynamic, t).angles
            val b = poseAt(dynamic, t + cycle).angles
            for ((bone, angle) in a) assertTrue(angleGap(angle, b.getValue(bone)) < 0.01f, "$bone at $t")
        }
    }

    @Test
    fun dynamicActuallyMoves() {
        val first = poseAt(dynamic, 0L).angles
        val later = poseAt(dynamic, dynamic.keyframes[0].holdMs + dynamic.keyframes[1].moveMs.toLong()).angles
        assertTrue(first.any { (bone, a) -> angleGap(a, later.getValue(bone)) > 5f })
    }
}
