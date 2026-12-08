package dev.limber.session

import dev.limber.audio.AudioPlayer
import dev.limber.audio.Chimes
import dev.limber.audio.SoundCue
import dev.limber.data.Pose
import dev.limber.data.SessionCategory
import dev.limber.data.StretchRepository
import dev.limber.storage.UserStorage
import dev.limber.storage.todayLocal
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
import kotlinx.datetime.LocalDate

/**
 * Runs a routine as a phase machine: intro countdown, then each stretch (switching sides halfway
 * through a two-sided one), then finished. Time advances in short steps that only count while
 * not paused, so pause stops the clock at once and resume picks up where it left off.
 *
 * Everything runs on [scope] (the main thread in the app); the UI calls the commands from there too.
 * [onFinished] gets the routine's id once the finish is recorded, and decides where to go next.
 */
class SessionController(
    private val repo: StretchRepository,
    private val storage: UserStorage,
    private val audio: AudioPlayer,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
    private val today: () -> LocalDate = ::todayLocal,
    private val onFinished: (categoryId: Int) -> Unit = {},
) {
    private val _state = MutableStateFlow<SessionUiState?>(null)
    val state: StateFlow<SessionUiState?> = _state.asStateFlow()

    private var runJob: Job? = null
    private val paused = MutableStateFlow(false)
    private var sound: Boolean = storage.voiceEnabled()

    /** Set by a command, picked up by the run loop at its next step. */
    private var jump: Jump? = null

    private sealed interface Jump {
        data object SkipIntro : Jump
        data class To(val index: Int) : Jump
    }

    fun startSession(category: SessionCategory) {
        cancel()
        paused.value = false
        jump = null
        sound = storage.voiceEnabled()
        val poses = repo.posesForCategory(category)
        _state.value = SessionUiState(
            category = category,
            poses = poses,
            phase = SessionPhase.Idle,
            paused = false,
            voiceEnabled = sound,
            progress = 0f,
            streakAfter = storage.getStreak(),
        )
        runJob = scope.launch { runSession(category, poses) }
    }

    private suspend fun runSession(category: SessionCategory, poses: List<Pose>) {
        if (poses.isNotEmpty()) {
            runIntro()
            runStretches(poses)
        }
        finish(category)
    }

    private suspend fun runIntro() {
        var remaining = INTRO_SECONDS
        _state.update { it?.copy(phase = SessionPhase.Intro(remaining)) }
        var counted = 0
        while (remaining > 0) {
            if (jump != null) break
            if (step()) counted += STEP_MS
            if (counted >= SECOND_MS) {
                counted = 0
                remaining--
                _state.update { it?.copy(phase = SessionPhase.Intro(remaining)) }
            }
        }
        // Skipping the intro is the only jump it takes; a stray "next" shouldn't skip stretch one too.
        jump = null
    }

    private suspend fun runStretches(poses: List<Pose>) {
        val totalSeconds = poses.sumOf { it.baseTime.coerceAtLeast(1) }.coerceAtLeast(1)
        val startOf = poses.runningFold(0) { acc, p -> acc + p.baseTime.coerceAtLeast(1) }
        var index = 0
        while (index in poses.indices) {
            val pose = poses[index]
            val total = pose.baseTime.coerceAtLeast(1)
            var remaining = total
            var sideSwitched = false
            var counted = 0
            fun publish() = _state.update {
                it?.copy(
                    phase = SessionPhase.Holding(index, poses.size, remaining, total, sideSwitched),
                    progress = (startOf[index] + total - remaining).toFloat() / totalSeconds,
                )
            }
            publish()
            chime(SoundCue.STRETCH_START)
            var next = index + 1
            while (remaining > 0) {
                val requested = jump
                if (requested is Jump.To) {
                    jump = null
                    next = requested.index
                    break
                }
                if (step()) counted += STEP_MS
                if (counted >= SECOND_MS) {
                    counted = 0
                    remaining--
                    if (pose.hasTwoSides && !sideSwitched && remaining <= total / 2) {
                        sideSwitched = true
                        chime(SoundCue.SWITCH_SIDE)
                    }
                    publish()
                }
            }
            // A jump that landed in the very last step still counts: it says where to go next.
            val late = jump
            if (late is Jump.To) {
                jump = null
                next = late.index
            }
            index = next
        }
    }

    private fun finish(category: SessionCategory) {
        val result = storage.recordSessionCompleted(category.id, today())
        _state.update { it?.copy(phase = SessionPhase.Finished, progress = 1f, streakAfter = result.newStreak) }
        chime(SoundCue.FINISH)
        onFinished(category.id)
    }

    /**
     * Waits out one step. True if it counted: the routine was running for all of it. While paused it
     * returns early when a jump comes in, so "next" and "previous" still work on a paused routine.
     */
    private suspend fun step(): Boolean {
        while (paused.value && jump == null) delay(STEP_MS.toLong())
        if (jump != null) return false
        delay(STEP_MS.toLong())
        return !paused.value
    }

    private fun chime(cue: SoundCue) {
        if (sound && !paused.value) audio.play(Chimes.wav(cue))
    }

    fun togglePause() {
        val now = !paused.value
        paused.value = now
        // Chimes are under a second: stop one that's ringing rather than resume it later. Resuming
        // a finished platform player would replay the last chime on every resume.
        if (now) audio.stop()
        _state.update { it?.copy(paused = now) }
    }

    fun skipIntro() {
        if (_state.value?.phase is SessionPhase.Intro) jump = Jump.SkipIntro
    }

    /** On to the next stretch, or to the finish from the last one. */
    fun next() {
        val holding = _state.value?.phase as? SessionPhase.Holding ?: return
        jump = Jump.To(holding.poseIndex + 1)
    }

    /**
     * Back to the start of this stretch, like a music player: a few seconds in, "previous" restarts
     * it; right at its start (or on the first stretch) it goes back one.
     */
    fun previous() {
        val holding = _state.value?.phase as? SessionPhase.Holding ?: return
        val elapsed = holding.totalSeconds - holding.secondsRemaining
        val target = if (elapsed >= RESTART_AFTER_SECONDS || holding.poseIndex == 0) holding.poseIndex else holding.poseIndex - 1
        jump = Jump.To(target)
    }

    /** Straight to stretch [index], e.g. from a tap on the routine strip. */
    fun jumpTo(index: Int) {
        val current = _state.value ?: return
        if (current.phase !is SessionPhase.Holding || index !in current.poses.indices) return
        jump = Jump.To(index)
    }

    fun toggleVoice() {
        sound = !sound
        storage.setVoiceEnabled(sound)
        if (!sound) audio.stop()
        _state.update { it?.copy(voiceEnabled = sound) }
    }

    fun cancel() {
        runJob?.cancel()
        runJob = null
        jump = null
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
        private const val SECOND_MS = 1_000
        private const val STEP_MS = 100
        private const val RESTART_AFTER_SECONDS = 3
    }
}
