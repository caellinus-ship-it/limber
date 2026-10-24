package dev.limber.screenshots

import dev.limber.core.body.BodyAreas
import dev.limber.core.body.Mark
import dev.limber.core.body.MarkRow
import dev.limber.core.body.Region
import dev.limber.core.body.Side
import dev.limber.core.map.MuscleArt
import dev.limber.data.Pose
import dev.limber.map.MapScene
import dev.limber.map.MuscleMapState
import java.io.File
import dev.limber.data.SessionCategory
import dev.limber.session.SessionPhase
import dev.limber.session.SessionUiState

val samplePoses: List<Pose> = listOf(
    Pose(1, "Standing hamstring stretch", "Heel on a low step, leg straight.", baseTime = 30, hasTwoSides = true),
    Pose(2, "Doorway chest stretch", "Forearms on the door frame at shoulder height.", baseTime = 30, hasTwoSides = false),
    Pose(3, "Kneeling hip flexor stretch", "One knee down, other foot forward.", baseTime = 30, hasTwoSides = true),
)

val sampleCategories: List<SessionCategory> = listOf(
    SessionCategory(
        id = 1,
        categoryName = "Placeholder routine",
        categoryDescription = "Three stretches to check the player works. Real routines arrive in a later plan.",
        poses = listOf(1, 2, 3),
    ),
)

val practiceCategory: SessionCategory = sampleCategories[0]
val practicePoses: List<Pose> =
    practiceCategory.poses.mapNotNull { id -> samplePoses.firstOrNull { it.id == id } }

fun introState(secondsRemaining: Int = 7): SessionUiState = SessionUiState(
    category = practiceCategory,
    poses = practicePoses,
    phase = SessionPhase.Intro(secondsRemaining),
    paused = false,
    voiceEnabled = true,
    progress = 0f,
    streakAfter = 5,
)

fun holdingState(
    poseIndex: Int = 0,
    secondsRemaining: Int = 22,
    totalSeconds: Int = 30,
    sideSwitched: Boolean = false,
    progress: Float = 0.1f,
): SessionUiState = SessionUiState(
    category = practiceCategory,
    poses = practicePoses,
    phase = SessionPhase.Holding(
        poseIndex = poseIndex,
        totalPoses = practicePoses.size,
        secondsRemaining = secondsRemaining,
        totalSeconds = totalSeconds,
        sideSwitched = sideSwitched,
    ),
    paused = false,
    voiceEnabled = true,
    progress = progress,
    streakAfter = 5,
)

/** The real muscle map with left hamstrings tight and the right calf in pain. */
fun markedMapState(): MuscleMapState {
    val art = MuscleArt.parse(File("../composeApp/src/commonMain/composeResources/files/muscle_map.json").readText())
    return MuscleMapState(MapScene.from(art)).apply {
        setRow(MarkRow("", Mark.TIGHT, BodyAreas.inRegion(Region.HAMSTRINGS, Side.LEFT).map { it.id }), Mark.TIGHT)
        setRow(MarkRow("", Mark.PAIN, listOf("calf_r")), Mark.PAIN)
    }
}
