package dev.limber.session

import com.russhwolf.settings.PreferencesSettings
import dev.limber.audio.AudioPlayer
import dev.limber.audio.Chimes
import dev.limber.audio.SoundCue
import dev.limber.data.SessionCategory
import dev.limber.data.StretchRepository
import dev.limber.storage.UserStorage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import java.util.prefs.Preferences
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SessionControllerTest {

    private class RecordingAudio : AudioPlayer {
        val played = mutableListOf<ByteArray>()
        var stops = 0
        override fun play(data: ByteArray, loop: Boolean) {
            played += data
        }
        override fun stop() {
            stops++
        }
        override fun release() {}
        fun cues(): List<SoundCue> = played.map { bytes -> SoundCue.entries.first { Chimes.wav(it) === bytes } }
    }

    private val node = Preferences.userRoot().node("limber-test-${Random.nextLong().toULong()}")
    private val storage = UserStorage(PreferencesSettings(node))
    private val repo = StretchRepository()
    private val audio = RecordingAudio()
    private val day = LocalDate(2026, 12, 8)
    private val finished = mutableListOf<Int>()

    // One-sided arm circles (30 s), then the two-sided wrist stretch (20 s a side).
    private val armCircles = repo.poses().first { it.stretchId == "arm_circles" }
    private val wrist = repo.poses().first { it.stretchId == "wrist_forearm" }
    private val routine = SessionCategory(42, "Test", "", listOf(armCircles.id, wrist.id))

    @AfterTest
    fun cleanUp() = node.removeNode()

    private fun TestScope.controller() = SessionController(
        repo,
        storage,
        audio,
        scope = backgroundScope,
        today = { day },
        onFinished = { finished += it },
    )

    private fun SessionController.holding() = assertIs<SessionPhase.Holding>(state.value?.phase)

    private fun TestScope.seconds(n: Int) {
        advanceTimeBy(n * 1_000L)
        runCurrent()
    }

    @Test
    fun introCountsDownThenTheFirstStretchStarts() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        assertEquals(SessionPhase.Intro(SessionController.INTRO_SECONDS), c.state.value?.phase)
        seconds(4)
        assertEquals(SessionPhase.Intro(SessionController.INTRO_SECONDS - 4), c.state.value?.phase)
        seconds(SessionController.INTRO_SECONDS - 4)
        val h = c.holding()
        assertEquals(0, h.poseIndex)
        assertEquals(armCircles.baseTime, h.secondsRemaining)
        assertEquals(listOf(SoundCue.STRETCH_START), audio.cues())
    }

    @Test
    fun skipIntroStartsAtOnceAndDoesNotSkipTheFirstStretch() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        c.next() // ignored during the intro
        advanceTimeBy(150)
        runCurrent()
        assertEquals(0, c.holding().poseIndex)
    }

    @Test
    fun pauseStopsTheClockAtOnceAndResumeCarriesOn() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        seconds(5)
        val before = c.holding().secondsRemaining
        c.togglePause()
        seconds(20)
        assertEquals(before, c.holding().secondsRemaining)
        assertTrue(c.state.value!!.paused)
        c.togglePause()
        seconds(3)
        assertEquals(before - 3, c.holding().secondsRemaining)
    }

    @Test
    fun twoSidedStretchSwitchesHalfwayWithAChime() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        advanceTimeBy(150)
        runCurrent()
        c.jumpTo(1)
        seconds(1)
        assertEquals(1, c.holding().poseIndex)
        assertEquals(false, c.holding().sideSwitched)
        seconds(wrist.baseTime / 2)
        assertEquals(true, c.holding().sideSwitched)
        assertEquals(SoundCue.SWITCH_SIDE, audio.cues().last())
    }

    @Test
    fun nextSkipsAndNextOnTheLastStretchFinishes() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        seconds(2)
        c.next()
        seconds(1)
        assertEquals(1, c.holding().poseIndex)
        c.next()
        seconds(1)
        assertEquals(SessionPhase.Finished, c.state.value?.phase)
        assertEquals(listOf(42), finished)
        assertEquals(setOf(42), storage.completedToday(day))
        assertEquals(SoundCue.FINISH, audio.cues().last())
    }

    @Test
    fun nextWorksWhilePausedAndStaysPaused() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        seconds(1)
        c.togglePause()
        c.next()
        seconds(1)
        val h = c.holding()
        assertEquals(1, h.poseIndex)
        assertEquals(wrist.baseTime, h.secondsRemaining)
        assertTrue(c.state.value!!.paused)
    }

    @Test
    fun previousRestartsAStretchOnceItIsUnderwayElseGoesBack() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        seconds(1)
        c.next()
        seconds(5)
        assertEquals(1, c.holding().poseIndex)
        c.previous()
        seconds(1)
        assertEquals(1, c.holding().poseIndex, "a few seconds in, previous restarts the stretch")
        c.previous()
        advanceTimeBy(150)
        runCurrent()
        assertEquals(0, c.holding().poseIndex, "at the start, previous goes back one")
        assertEquals(armCircles.baseTime, c.holding().secondsRemaining)
    }

    @Test
    fun aJumpInTheLastInstantOfAStretchDoesNotLeakIntoTheNext() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        advanceTimeBy(150)
        runCurrent()
        // To the last moment of arm circles, then "next" just before its final second ends.
        advanceTimeBy(armCircles.baseTime * 1_000L - 120)
        runCurrent()
        c.next()
        advanceTimeBy(200)
        runCurrent()
        assertEquals(1, c.holding().poseIndex)
        seconds(3)
        assertEquals(1, c.holding().poseIndex, "a stale jump cut the next stretch short")
        val remaining = c.holding().secondsRemaining
        assertTrue(remaining in wrist.baseTime - 3..wrist.baseTime - 2, "wrist stretch has $remaining s left")
    }

    @Test
    fun pausingSilencesAChimeAndResumingDoesNotReplayIt() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        seconds(1)
        val playedBefore = audio.played.size
        val stopsBefore = audio.stops
        c.togglePause()
        c.togglePause()
        assertEquals(stopsBefore + 1, audio.stops)
        assertEquals(playedBefore, audio.played.size)
    }

    @Test
    fun aWholeRoutineRunsToTheEndAndRecordsIt() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        seconds(SessionController.INTRO_SECONDS + armCircles.baseTime + wrist.baseTime + 1)
        assertEquals(SessionPhase.Finished, c.state.value?.phase)
        assertEquals(1f, c.state.value?.progress)
        assertEquals(1, c.state.value?.streakAfter)
        assertEquals(listOf(42), finished)
    }

    @Test
    fun progressCountsTimeThroughTheWholeRoutine() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.skipIntro()
        seconds(armCircles.baseTime)
        val total = (armCircles.baseTime + wrist.baseTime).toFloat()
        assertEquals(armCircles.baseTime / total, c.state.value!!.progress, 0.02f)
    }

    @Test
    fun soundOffPlaysNothing() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.toggleVoice()
        c.skipIntro()
        seconds(armCircles.baseTime + wrist.baseTime + 2)
        assertTrue(audio.played.isEmpty())
        assertEquals(false, storage.voiceEnabled())
    }

    @Test
    fun cancelClearsTheSession() = runTest {
        val c = controller()
        c.startSession(routine)
        runCurrent()
        c.cancel()
        seconds(60)
        assertEquals(null, c.state.value)
        assertTrue(finished.isEmpty())
    }
}
