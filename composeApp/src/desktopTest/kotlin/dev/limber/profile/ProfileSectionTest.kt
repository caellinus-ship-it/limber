package dev.limber.profile

import dev.limber.core.profile.Activity
import dev.limber.core.profile.BodyBasics
import dev.limber.core.profile.Goal
import dev.limber.core.profile.Injury
import dev.limber.core.profile.OnboardingStep
import dev.limber.core.profile.Profile
import dev.limber.core.profile.Sex
import dev.limber.core.profile.Units
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProfileSectionTest {

    @Test
    fun summariesShowWhatIsSaved() {
        val profile = Profile(
            activities = setOf(Activity.LIFTING, Activity.RUNNING_XC, Activity.WRESTLING, Activity.DESK, Activity.GAMING),
            goals = setOf(Goal.SLEEP),
            injuries = listOf(Injury("a", setOf("hamstring_outer_l", "hamstring_inner_l")), Injury("b", setOf("calf_r"))),
        )
        assertEquals("Running (cross-country), Wrestling, Weightlifting +2 more", ProfileSection.ACTIVITIES.summary(profile, 2026))
        assertEquals("Sleep better", ProfileSection.GOALS.summary(profile, 2026))
        assertEquals("Hamstrings (left), Calf (right)", ProfileSection.INJURIES.summary(profile, 2026))
        assertNull(ProfileSection.EQUIPMENT.summary(profile, 2026))
        assertNull(ProfileSection.ABOUT_YOU.summary(profile, 2026))
    }

    @Test
    fun basicsSummaryUsesThePersonsUnits() {
        val basics = BodyBasics(heightCm = 180, weightKg = 74.84, birthYear = 2010, sex = Sex.FEMALE)
        assertEquals("180 cm · 74.8 kg · age 16 · Female", basicsSummary(basics, Units.METRIC, 2026))
        assertEquals("5 ft 11 in · 165 lb · age 16 · Female", basicsSummary(basics, Units.IMPERIAL, 2026))
        assertEquals("age 16", basicsSummary(BodyBasics(birthYear = 2010), Units.METRIC, 2026))
    }

    @Test
    fun everyStepButWelcomeHasASection() {
        assertNull(ProfileSection.of(OnboardingStep.WELCOME))
        assertEquals(ProfileSection.entries, OnboardingStep.entries.mapNotNull { ProfileSection.of(it) })
    }
}
