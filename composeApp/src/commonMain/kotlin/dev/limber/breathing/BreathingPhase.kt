package dev.limber.breathing

import dev.limber.data.BreathingStep

sealed class BreathingPhase {
    data object Idle : BreathingPhase()

    data class Active(
        val step: BreathingStep,
        val stepProgress: Float,
        val secondsRemaining: Int,
        val secondsTotal: Int,
        val cycleIndex: Int,
        val totalCycles: Int,
    ) : BreathingPhase()

    data object Finished : BreathingPhase()
}
