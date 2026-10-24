package dev.limber.session

/** What the hold screen tells the user under the timer. */
enum class HoldingCue { HOLD, OTHER_SIDE, NEXT_SOON }

/** The next stretch wins over the side switch: in the last seconds that is what matters. */
fun holdingCue(phase: SessionPhase.Holding): HoldingCue = when {
    phase.secondsRemaining <= NEXT_SOON_SECONDS -> HoldingCue.NEXT_SOON
    phase.sideSwitched -> HoldingCue.OTHER_SIDE
    else -> HoldingCue.HOLD
}

private const val NEXT_SOON_SECONDS = 3
