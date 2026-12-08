package dev.limber.session

/** What the hold screen tells the user under the timer. */
enum class HoldingCue { HOLD, KEEP_MOVING, OTHER_SIDE, NEXT_SOON, ALMOST_DONE }

/**
 * The end of the stretch wins over the side switch: in the last seconds that is what matters,
 * and on the last stretch there is no "next", only the finish. A [moving] stretch is a repeated
 * movement, so it says "keep moving" rather than "hold".
 */
fun holdingCue(phase: SessionPhase.Holding, moving: Boolean): HoldingCue = when {
    phase.secondsRemaining <= NEXT_SOON_SECONDS && phase.poseIndex == phase.totalPoses - 1 -> HoldingCue.ALMOST_DONE
    phase.secondsRemaining <= NEXT_SOON_SECONDS -> HoldingCue.NEXT_SOON
    phase.sideSwitched -> HoldingCue.OTHER_SIDE
    moving -> HoldingCue.KEEP_MOVING
    else -> HoldingCue.HOLD
}

private const val NEXT_SOON_SECONDS = 3
