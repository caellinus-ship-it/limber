package dev.limber.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import dev.limber.core.profile.Activity
import dev.limber.core.profile.Goal
import dev.limber.core.profile.Injury
import dev.limber.core.profile.Profile
import dev.limber.map.testScene
import dev.limber.profile.ProfileSection
import dev.limber.ui.screens.ProfileSectionScreen
import dev.limber.ui.screens.SettingsScreen
import dev.limber.ui.theme.LimberTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SettingsUiTest {

    private val profile = Profile(
        activities = setOf(Activity.RUNNING_XC, Activity.WRESTLING),
        injuries = listOf(Injury("a", setOf("calf_r"))),
    )

    @Test
    fun summariesShowWhatIsSaved() = runComposeUiTest {
        var opened: ProfileSection? = null
        setContent { LimberTheme { SettingsScreen(profile, 2026, onBack = {}, onOpen = { opened = it }) } }
        onNodeWithText("Running (cross-country), Wrestling").assertIsDisplayed()
        onNodeWithText("Calf (right)").assertIsDisplayed()
        assertEquals(3, onAllNodesWithText("Not set").fetchSemanticsNodes().size)
        onNodeWithText("Goals").performClick()
        assertEquals(ProfileSection.GOALS, opened)
    }

    @Test
    fun rowsAreButtonsForScreenReaders() = runComposeUiTest {
        setContent { LimberTheme { SettingsScreen(profile, 2026, onBack = {}, onOpen = {}) } }
        val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        for (title in listOf("Activities", "Equipment", "About you", "Injuries", "Goals")) {
            onNode(hasText(title) and isButton).assertExists()
        }
    }

    @Test
    fun editingGoalsKeepsInjuries() = runComposeUiTest {
        var saved: Profile? = null
        setContent {
            LimberTheme { ProfileSectionScreen(ProfileSection.GOALS, profile, testScene, 2026, onSave = { saved = it }, onBack = {}) }
        }
        onNodeWithText("Sleep better").performScrollTo().performClick()
        onNodeWithText("Save").performClick()
        assertEquals(profile.copy(goals = setOf(Goal.SLEEP)), saved)
    }

    @Test
    fun backDiscards() = runComposeUiTest {
        var saved: Profile? = null
        var back = false
        setContent {
            LimberTheme {
                ProfileSectionScreen(ProfileSection.GOALS, profile, testScene, 2026, onSave = { saved = it }, onBack = { back = true })
            }
        }
        onNodeWithText("Sleep better").performScrollTo().performClick()
        onNodeWithContentDescription("Back").performClick()
        assertTrue(back)
        assertNull(saved)
    }
}
