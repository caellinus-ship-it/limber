package dev.limber.breathing

import dev.limber.data.BreathingTechnique

data class BreathingUiState(
    val technique: BreathingTechnique,
    val phase: BreathingPhase,
    val paused: Boolean,
)
