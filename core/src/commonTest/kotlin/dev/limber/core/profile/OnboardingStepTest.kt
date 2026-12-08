package dev.limber.core.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OnboardingStepTest {

    @Test
    fun stepsRunInOrder() {
        val walked = generateSequence(OnboardingStep.WELCOME) { it.next }.toList()
        assertEquals(OnboardingStep.entries, walked)
        val back = generateSequence(OnboardingStep.GOALS) { it.previous }.toList()
        assertEquals(OnboardingStep.entries.reversed(), back)
    }

    @Test
    fun welcomeHasNoNumberAndGoalsIsFive() {
        assertEquals(0, OnboardingStep.WELCOME.number)
        assertEquals(1, OnboardingStep.ACTIVITIES.number)
        assertEquals(OnboardingStep.COUNT, OnboardingStep.GOALS.number)
    }

    @Test
    fun ends() {
        assertNull(OnboardingStep.GOALS.next)
        assertNull(OnboardingStep.WELCOME.previous)
    }
}
