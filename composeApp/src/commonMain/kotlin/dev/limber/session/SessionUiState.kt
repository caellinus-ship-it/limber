package dev.limber.session

import dev.limber.data.Difficulty
import dev.limber.data.Pose
import dev.limber.data.SessionCategory

data class SessionUiState(
    val category: SessionCategory,
    val poses: List<Pose>,
    val difficulty: Difficulty,
    val phase: SessionPhase,
    val paused: Boolean,
    val voiceEnabled: Boolean,
    val progress: Float,
    val streakAfter: Int,
)
