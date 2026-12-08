package dev.limber.data

import dev.limber.core.stretch.Sides
import dev.limber.core.stretch.StretchKind
import dev.limber.core.stretch.StretchLibrary

/**
 * Stretches and routines for the session player. Every library stretch becomes a
 * [Pose]; the three routines are hand-picked samples until the routine plan builds
 * real morning, day and night routines from the check-in and the profile.
 */
class StretchRepository {

    private val poses: List<Pose> = StretchLibrary.all.mapIndexed { i, s ->
        val twoSided = s.sides == Sides.BOTH
        Pose(
            id = i + 1,
            stretchId = s.id,
            name = s.name,
            description = s.cue,
            baseTime = if (twoSided) s.seconds * 2 else s.seconds,
            hasTwoSides = twoSided,
            moving = s.kind == StretchKind.DYNAMIC,
        )
    }

    private val idByStretch = poses.associate { it.stretchId to it.id }

    private val categories: List<SessionCategory> = listOf(
        routine(
            1, "Morning sampler", "Loosen up: a few easy moves, then longer holds.",
            "arm_circles", "leg_swings", "cat_cow", "standing_quad", "standing_side_bend", "kneeling_hip_flexor",
        ),
        routine(
            2,
            "Desk reset",
            "Three minutes for your neck, shoulders and wrists.",
            "neck_side",
            "cross_body_shoulder",
            "wrist_forearm",
            "arm_circles",
        ),
        routine(
            3, "Wind-down", "Slow holds on the floor before bed.",
            "childs_pose", "figure_four", "lying_twist", "butterfly", "seated_forward_fold", "pigeon",
        ),
    )

    private fun routine(id: Int, name: String, description: String, vararg stretchIds: String) = SessionCategory(id, name, description, stretchIds.map { idByStretch.getValue(it) })

    fun poses(): List<Pose> = poses
    fun categories(): List<SessionCategory> = categories
    fun poseById(id: Int): Pose? = poses.firstOrNull { it.id == id }
    fun categoryById(id: Int): SessionCategory? = categories.firstOrNull { it.id == id }
    fun posesForCategory(c: SessionCategory): List<Pose> = c.poses.mapNotNull { poseById(it) }

    /** How long [c] takes start to finish, in seconds: every stretch, both sides. */
    fun durationSeconds(c: SessionCategory): Int = posesForCategory(c).sumOf { it.baseTime }
}
