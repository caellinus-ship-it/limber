package dev.limber.session

import androidx.navigation.NavController
import dev.limber.audio.AudioPlayer
import dev.limber.data.Pose
import dev.limber.data.SessionCategory
import dev.limber.data.StretchRepository
import dev.limber.navigation.Finish
import dev.limber.navigation.MainMenu
import dev.limber.storage.UserStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SessionController(
    private val repo: StretchRepository,
    val storage: UserStorage,
    private val audio: AudioPlayer,
    private val navController: NavController,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _state = MutableStateFlow<SessionUiState?>(null)
    val state: StateFlow<SessionUiState?> = _state.asStateFlow()

    private var runJob: Job? = null
    private var paused: Boolean = false
    private var voice: Boolean = storage.voiceEnabled()
    private var skipIntroRequested: Boolean = false

    fun startSession(category: SessionCategory) {
        cancel()
        paused = false
        skipIntroRequested = false
        voice = storage.voiceEnabled()
        val poses = repo.posesForCategory(category)
        _state.value = SessionUiState(
            category = category,
            poses = poses,
            phase = SessionPhase.Idle,
            paused = false,
            voiceEnabled = voice,
            progress = 0f,
            streakAfter = storage.getStreak(),
        )
        runJob = scope.launch { runSession(category, poses) }
    }

    private suspend fun runSession(
        category: SessionCategory,
        poses: List<Pose>,
    ) {
        if (poses.isEmpty()) {
            _state.update { it?.copy(phase = SessionPhase.Finished) }
            return
        }

        // --- Intro ---
        var introRemaining = INTRO_SECONDS
        _state.update { it?.copy(phase = SessionPhase.Intro(introRemaining)) }
        while (introRemaining > 0 && !skipIntroRequested) {
            delay(1_000)
            if (paused) continue
            introRemaining--
            _state.update { it?.copy(phase = SessionPhase.Intro(introRemaining)) }
        }

        // --- Poses ---
        val totalDurationSeconds = poses.sumOf { it.baseTime.coerceAtLeast(1) }
        var elapsedSeconds = 0
        for ((index, pose) in poses.withIndex()) {
            val total = pose.baseTime.coerceAtLeast(1)
            var remaining = total
            var sideSwitched = false
            _state.update {
                it?.copy(
                    phase = SessionPhase.Holding(
                        poseIndex = index,
                        totalPoses = poses.size,
                        secondsRemaining = remaining,
                        totalSeconds = total,
                        sideSwitched = false,
                    ),
                    progress = elapsedSeconds.toFloat() / totalDurationSeconds.coerceAtLeast(1),
                )
            }

            while (remaining > 0) {
                delay(1_000)
                if (paused) continue
                remaining--
                elapsedSeconds++
                if (pose.hasTwoSides && !sideSwitched && remaining <= total / 2) {
                    sideSwitched = true
                }
                _state.update {
                    it?.copy(
                        phase = SessionPhase.Holding(
                            poseIndex = index,
                            totalPoses = poses.size,
                            secondsRemaining = remaining,
                            totalSeconds = total,
                            sideSwitched = sideSwitched,
                        ),
                        progress = elapsedSeconds.toFloat() / totalDurationSeconds.coerceAtLeast(1),
                    )
                }
            }
            // 1s gap between poses
            delay(1_000)
        }

        // --- Finish ---
        val result = storage.recordSessionCompleted(category.id)
        _state.update {
            it?.copy(
                phase = SessionPhase.Finished,
                progress = 1f,
                streakAfter = result.newStreak,
            )
        }
        navController.navigate(Finish(category.id)) {
            popUpTo(MainMenu) { inclusive = false }
        }
    }

    fun togglePause() {
        paused = !paused
        if (paused) audio.pause() else audio.resume()
        _state.update { it?.copy(paused = paused) }
    }

    fun skipIntro() {
        skipIntroRequested = true
    }

    fun toggleVoice() {
        voice = !voice
        storage.setVoiceEnabled(voice)
        if (!voice) audio.stop()
        _state.update { it?.copy(voiceEnabled = voice) }
    }

    fun cancel() {
        runJob?.cancel()
        runJob = null
        audio.stop()
        _state.value = null
    }

    fun dispose() {
        cancel()
        scope.cancel()
        audio.release()
    }

    companion object {
        const val INTRO_SECONDS = 10
    }
}
