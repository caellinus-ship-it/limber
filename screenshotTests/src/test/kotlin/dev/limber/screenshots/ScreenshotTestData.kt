package dev.limber.screenshots

import dev.limber.core.body.BodyAreas
import dev.limber.core.body.Mark
import dev.limber.core.body.MarkRow
import dev.limber.core.body.Region
import dev.limber.core.body.Side
import dev.limber.core.map.MuscleArt
import dev.limber.data.Pose
import dev.limber.data.StretchRepository
import dev.limber.map.MapScene
import dev.limber.map.MuscleMapState
import java.io.File
import dev.limber.data.SessionCategory
import dev.limber.session.SessionPhase
import dev.limber.session.SessionUiState

private val repository = StretchRepository()

val samplePoses: List<Pose> = repository.poses()

val sampleCategories: List<SessionCategory> = repository.categories()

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
