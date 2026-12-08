package dev.limber.profile

import dev.limber.core.profile.OnboardingStep
import dev.limber.core.profile.Profile
import dev.limber.core.profile.Units
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingStateTest {

    private fun state() = OnboardingState(ProfileDraft(Profile()), thisYear = 2026)

    @Test
    fun nextWalksAllSteps() {
        val state = state()
        val seen = mutableListOf(state.step)
        while (!state.isLast) {
            assertTrue(state.next())
            seen += state.step
        }
        assertEquals<List<OnboardingStep>>(OnboardingStep.entries, seen)
    }

    @Test
    fun aboutYouErrorsBlockNext() {
        val state = state()
        repeat(3) { state.next() }
        assertEquals(OnboardingStep.ABOUT_YOU, state.step)
        state.basicsForm.age = "200"
        assertFalse(state.canGoNext)
        assertFalse(state.next())
        assertEquals(OnboardingStep.ABOUT_YOU, state.step)
    }

    @Test
    fun leavingAboutYouAppliesTheBasics() {
        val state = state()
        repeat(3) { state.next() }
        state.basicsForm.switchUnits(Units.IMPERIAL)
        state.basicsForm.heightFeet = "5"
        state.basicsForm.heightInches = "11"
        state.next()
        assertEquals(180, state.draft.profile.basics.heightCm)
        assertEquals(Units.IMPERIAL, state.draft.profile.units)
    }

    @Test
    fun backFromWelcomeDoesNothing() {
        val state = state()
        state.back()
        assertEquals(OnboardingStep.WELCOME, state.step)
        state.next()
        state.back()
        assertEquals(OnboardingStep.WELCOME, state.step)
    }

    @Test
    fun systemBackClosesTheInjuryEditorFirst() {
        val state = state()
        repeat(4) { state.next() }
        state.draft.editInjury(null, dev.limber.map.testScene)
        assertTrue(state.canHandleBack)
        assertTrue(state.handleBack())
        assertEquals(null, state.draft.injuryEditor)
        assertEquals(OnboardingStep.INJURIES, state.step)
    }

    @Test
    fun systemBackStepsBackUntilTheWelcome() {
        val state = state()
        assertFalse(state.canHandleBack)
        assertFalse(state.handleBack())
        state.next()
        assertTrue(state.canHandleBack)
        assertTrue(state.handleBack())
        assertEquals(OnboardingStep.WELCOME, state.step)
    }
}
