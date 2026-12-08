package dev.limber.session

import kotlin.test.Test
import kotlin.test.assertEquals

class HoldingCueTest {

    private fun holding(secondsRemaining: Int, sideSwitched: Boolean, poseIndex: Int = 0) = SessionPhase.Holding(
        poseIndex = poseIndex,
        totalPoses = 3,
        secondsRemaining = secondsRemaining,
        totalSeconds = 30,
        sideSwitched = sideSwitched,
    )

    @Test
    fun firstSideHolds() {
        assertEquals(HoldingCue.HOLD, holdingCue(holding(secondsRemaining = 20, sideSwitched = false), moving = false))
    }

    @Test
    fun secondSideSaysSwitch() {
        assertEquals(HoldingCue.OTHER_SIDE, holdingCue(holding(secondsRemaining = 12, sideSwitched = true), moving = false))
        assertEquals(HoldingCue.OTHER_SIDE, holdingCue(holding(secondsRemaining = 12, sideSwitched = true), moving = true))
    }

    @Test
    fun movingStretchesSayKeepMoving() {
        assertEquals(HoldingCue.KEEP_MOVING, holdingCue(holding(secondsRemaining = 20, sideSwitched = false), moving = true))
    }

    @Test
    fun lastSecondsAnnounceTheNextStretch() {
        assertEquals(HoldingCue.NEXT_SOON, holdingCue(holding(secondsRemaining = 3, sideSwitched = true), moving = true))
        assertEquals(HoldingCue.NEXT_SOON, holdingCue(holding(secondsRemaining = 2, sideSwitched = false), moving = false))
    }

    @Test
    fun lastStretchSaysAlmostDoneNotNext() {
        assertEquals(HoldingCue.ALMOST_DONE, holdingCue(holding(secondsRemaining = 3, sideSwitched = false, poseIndex = 2), moving = false))
        assertEquals(HoldingCue.HOLD, holdingCue(holding(secondsRemaining = 10, sideSwitched = false, poseIndex = 2), moving = false))
    }
}
