package dev.limber.session

import kotlin.test.Test
import kotlin.test.assertEquals

class HoldingCueTest {

    private fun holding(secondsRemaining: Int, sideSwitched: Boolean) = SessionPhase.Holding(
        poseIndex = 0,
        totalPoses = 3,
        secondsRemaining = secondsRemaining,
        totalSeconds = 30,
        sideSwitched = sideSwitched,
    )

    @Test
    fun firstSideHolds() {
        assertEquals(HoldingCue.HOLD, holdingCue(holding(secondsRemaining = 20, sideSwitched = false)))
    }

    @Test
    fun secondSideSaysSwitch() {
        assertEquals(HoldingCue.OTHER_SIDE, holdingCue(holding(secondsRemaining = 12, sideSwitched = true)))
    }

    @Test
    fun lastSecondsAnnounceTheNextStretch() {
        assertEquals(HoldingCue.NEXT_SOON, holdingCue(holding(secondsRemaining = 3, sideSwitched = true)))
        assertEquals(HoldingCue.NEXT_SOON, holdingCue(holding(secondsRemaining = 2, sideSwitched = false)))
    }
}
