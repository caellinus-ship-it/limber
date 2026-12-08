package dev.limber.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import dev.limber.core.profile.Activity
import dev.limber.core.profile.Equipment
import dev.limber.core.profile.FoamRoller
import dev.limber.core.profile.Goal
import dev.limber.core.profile.Profile
import dev.limber.core.profile.RollerLength
import dev.limber.map.screenPointOn
import dev.limber.map.testScene
import dev.limber.navigation.MainMenu
import dev.limber.navigation.Onboarding
import dev.limber.profile.OnboardingState
import dev.limber.profile.ProfileDraft
import dev.limber.startDestination
import dev.limber.ui.screens.OnboardingScreen
import dev.limber.ui.theme.LimberTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class OnboardingUiTest {

    private var finished: Profile? = null
    private var skipped = false
    private val state = OnboardingState(ProfileDraft(Profile()), thisYear = 2026)

    private fun ComposeUiTest.show() {
        setContent {
            LimberTheme {
                OnboardingScreen(state, testScene, onFinish = { finished = it }, onSkip = { skipped = true })
            }
        }
    }

    private fun ComposeUiTest.tap(text: String) = onNodeWithText(text).performScrollTo().performClick()

    @Test
    fun freshInstallStartsAtWelcome() = runComposeUiTest {
        assertEquals(Onboarding, startDestination(null))
        assertEquals(MainMenu, startDestination(Profile()))
        show()
        onNodeWithText("Let's set up Limber").assertIsDisplayed()
    }

    @Test
    fun skipSetupSavesAnEmptyProfile() = runComposeUiTest {
        show()
        onNodeWithText("Skip setup").performClick()
        assertTrue(skipped)
        assertNull(finished)
    }

    @Test
    fun walkThroughSavesChoices() = runComposeUiTest {
        show()
        onNodeWithText("Get started").performClick()
        onNodeWithText("Step 1 of 5").assertIsDisplayed()
        tap("Running (cross-country)")
        onNodeWithText("Next").performClick()
        tap("Foam roller")
        tap("Long (about 90 cm / 36 in)")
        onNodeWithText("Next").performClick()
        onNodeWithText("Next").performClick()
        onNodeWithText("Next").performClick()
        tap("Touch my toes")
        onNodeWithText("Done").performClick()
        assertEquals(
            Profile(
                activities = setOf(Activity.RUNNING_XC),
                equipment = setOf(Equipment.FOAM_ROLLER),
                foamRoller = FoamRoller(length = RollerLength.LONG),
                goals = setOf(Goal.TOUCH_TOES),
            ),
            finished,
        )
    }

    @Test
    fun badHeightBlocksNext() = runComposeUiTest {
        show()
        onNodeWithText("Get started").performClick()
        repeat(2) { onNodeWithText("Next").performClick() }
        onNodeWithText("About you").assertIsDisplayed()
        onAllNodes(hasSetTextAction()).onFirst().performTextInput("400")
        onNodeWithText("That height doesn't look right.").assertIsDisplayed()
        onNodeWithText("Next").assertIsNotEnabled()
    }

    @Test
    fun addingAnInjuryListsIt() = runComposeUiTest {
        show()
        onNodeWithText("Get started").performClick()
        repeat(3) { onNodeWithText("Next").performClick() }
        tap("Add an injury")
        waitForIdle()
        val map = state.draft.injuryEditor!!.map
        runOnIdle { map.onTap(map.screenPointOn()) }
        onNodeWithText("Hamstrings (left)").assertIsDisplayed()
        onNodeWithText("Save").performClick()
        onNodeWithText("Hamstrings (left)").assertIsDisplayed()
        onAllNodesWithText("Avoided in routines").onFirst().assertIsDisplayed()
        assertEquals(1, state.draft.profile.injuries.size)
    }
}
