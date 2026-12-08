package dev.limber.storage

import com.russhwolf.settings.Settings
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class UserStorage(private val settings: Settings = Settings()) {

    fun completedCategoryIds(): Set<Int> = settings.getStringOrNull(KEY_COMPLETED_CATEGORIES)
        ?.split(",")
        ?.mapNotNull { it.toIntOrNull() }
        ?.toSet()
        .orEmpty()

    fun markCategoryCompleted(id: Int) {
        val current = completedCategoryIds().toMutableSet()
        current += id
        settings.putString(KEY_COMPLETED_CATEGORIES, current.joinToString(","))
    }

    fun getStreak(): Int = settings.getInt(KEY_STREAK, 0)

    fun getLastCompletedDate(): LocalDate? = settings.getStringOrNull(KEY_LAST_COMPLETED_DATE)?.let {
        runCatching { LocalDate.parse(it) }.getOrNull()
    }

    /** Chimes in the session player. Stored under its old "voice" key so the choice carries over. */
    fun voiceEnabled(): Boolean = settings.getBoolean(KEY_VOICE_ENABLED, true)
    fun setVoiceEnabled(enabled: Boolean) = settings.putBoolean(KEY_VOICE_ENABLED, enabled)

    /** Records a session completion for today and returns the updated streak. */
    fun recordSessionCompleted(
        categoryId: Int,
        today: LocalDate = todayLocal(),
    ): SessionCompletionResult {
        val last = getLastCompletedDate()
        val alreadyCompletedToday = last == today
        val newStreak = when {
            last == null -> 1
            alreadyCompletedToday -> getStreak().coerceAtLeast(1)
            last == today.minus(1, DateTimeUnit.DAY) -> getStreak() + 1
            else -> 1
        }
        settings.putInt(KEY_STREAK, newStreak)
        settings.putString(KEY_LAST_COMPLETED_DATE, today.toString())
        markCategoryCompleted(categoryId)
        settings.putString(KEY_COMPLETED_TODAY, "$today:" + (completedToday(today) + categoryId).sorted().joinToString(","))
        return SessionCompletionResult(newStreak)
    }

    /** The routines finished on [today]; a new day starts empty, so the menu's ticks reset each morning. */
    fun completedToday(today: LocalDate = todayLocal()): Set<Int> {
        val stored = settings.getStringOrNull(KEY_COMPLETED_TODAY) ?: return emptySet()
        val date = stored.substringBefore(':', missingDelimiterValue = "")
        if (date != today.toString()) return emptySet()
        return stored.substringAfter(':').split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    /** True once any routine was finished on [today]: the streak is safe for the day. */
    fun doneToday(today: LocalDate = todayLocal()): Boolean = getLastCompletedDate() == today

    /**
     * Returns the streak if it's still valid (last completion was today or yesterday),
     * otherwise zeroes it out and returns 0.
     */
    fun refreshStreakOnLaunch(today: LocalDate = todayLocal()): Int {
        val last = getLastCompletedDate()
        return when {
            last == null -> {
                settings.putInt(KEY_STREAK, 0)
                0
            }
            last == today || last == today.minus(1, DateTimeUnit.DAY) -> getStreak()
            else -> {
                settings.putInt(KEY_STREAK, 0)
                0
            }
        }
    }

    data class SessionCompletionResult(val newStreak: Int)

    companion object {
        const val KEY_COMPLETED_CATEGORIES = "completed_categories"
        const val KEY_STREAK = "streak"
        const val KEY_LAST_COMPLETED_DATE = "last_completed_date"
        const val KEY_VOICE_ENABLED = "voice_enabled"
        const val KEY_COMPLETED_TODAY = "completed_today"
    }
}

internal fun todayLocal(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
