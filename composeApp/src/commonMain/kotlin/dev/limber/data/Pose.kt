package dev.limber.data

/**
 * The session player's view of one stretch, built from the stretch library by
 * [StretchRepository]. [baseTime] covers both sides of a two-sided stretch.
 * [moving] stretches are a repeated movement rather than a still hold.
 * Kept until the routine plan rebuilds the player around library stretches directly.
 */
data class Pose(
    val id: Int,
    val stretchId: String,
    val name: String,
    val description: String,
    val baseTime: Int,
    val hasTwoSides: Boolean,
    val moving: Boolean = false,
)
