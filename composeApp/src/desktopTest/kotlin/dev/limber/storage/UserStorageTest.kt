package dev.limber.storage

import com.russhwolf.settings.PreferencesSettings
import kotlinx.datetime.LocalDate
import java.util.prefs.Preferences
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UserStorageTest {

    private val node = Preferences.userRoot().node("limber-test-${Random.nextLong().toULong()}")
    private val storage = UserStorage(PreferencesSettings(node))

    private val monday = LocalDate(2026, 12, 7)
    private val tuesday = LocalDate(2026, 12, 8)
    private val thursday = LocalDate(2026, 12, 10)

    @AfterTest
    fun cleanUp() = node.removeNode()

    @Test
    fun streakGrowsOnConsecutiveDaysAndNotTwiceInADay() {
        assertEquals(1, storage.recordSessionCompleted(1, monday).newStreak)
        assertEquals(1, storage.recordSessionCompleted(2, monday).newStreak)
        assertEquals(2, storage.recordSessionCompleted(1, tuesday).newStreak)
    }

    @Test
    fun aMissedDayResetsTheStreak() {
        storage.recordSessionCompleted(1, monday)
        storage.recordSessionCompleted(1, tuesday)
        assertEquals(0, storage.refreshStreakOnLaunch(thursday))
        assertEquals(1, storage.recordSessionCompleted(1, thursday).newStreak)
    }

    @Test
    fun yesterdaysStreakIsStillAliveButNotDoneToday() {
        storage.recordSessionCompleted(1, monday)
        assertEquals(1, storage.refreshStreakOnLaunch(tuesday))
        assertTrue(storage.doneToday(monday))
        assertFalse(storage.doneToday(tuesday))
    }

    @Test
    fun completedTodayResetsEachDay() {
        storage.recordSessionCompleted(1, monday)
        storage.recordSessionCompleted(3, monday)
        assertEquals(setOf(1, 3), storage.completedToday(monday))
        assertEquals(emptySet(), storage.completedToday(tuesday))
        storage.recordSessionCompleted(2, tuesday)
        assertEquals(setOf(2), storage.completedToday(tuesday))
    }

    @Test
    fun nothingCompletedYet() {
        assertEquals(emptySet(), storage.completedToday(monday))
        assertFalse(storage.doneToday(monday))
        assertEquals(0, storage.refreshStreakOnLaunch(monday))
    }
}
