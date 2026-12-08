package dev.limber.profile

import dev.limber.core.profile.BodyBasics
import dev.limber.core.profile.BodyInput
import dev.limber.core.profile.OnboardingStep
import dev.limber.core.profile.Profile
import dev.limber.core.profile.Units
import dev.limber.core.profile.summarize

/** The parts of the profile: one onboarding step each, and one row in Settings. */
enum class ProfileSection {
    ACTIVITIES,
    EQUIPMENT,
    ABOUT_YOU,
    INJURIES,
    GOALS,
    ;

    /** One line for the Settings row; null when nothing is saved. */
    fun summary(profile: Profile, thisYear: Int): String? = when (this) {
        ACTIVITIES -> summarize(profile.activities.sorted().map { it.label })
        EQUIPMENT -> summarize(profile.equipment.sorted().map { it.label })
        ABOUT_YOU -> basicsSummary(profile.basics, profile.units, thisYear)
        INJURIES -> summarize(profile.injuries.flatMap { it.areaLabels() }.distinct())
        GOALS -> summarize(profile.goals.sorted().map { it.label })
    }

    companion object {
        fun of(step: OnboardingStep): ProfileSection? = when (step) {
            OnboardingStep.WELCOME -> null
            OnboardingStep.ACTIVITIES -> ACTIVITIES
            OnboardingStep.EQUIPMENT -> EQUIPMENT
            OnboardingStep.ABOUT_YOU -> ABOUT_YOU
            OnboardingStep.INJURIES -> INJURIES
            OnboardingStep.GOALS -> GOALS
        }
    }
}

/** "180 cm · 74.8 kg · age 16 · Female", in the person's units; null when nothing is filled in. */
fun basicsSummary(basics: BodyBasics, units: Units, thisYear: Int): String? {
    val parts = listOfNotNull(
        basics.heightCm?.let { cm ->
            if (units == Units.METRIC) {
                "$cm cm"
            } else {
                BodyInput.feetInches(cm).let { (ft, inch) -> "$ft ft $inch in" }
            }
        },
        basics.weightKg?.let { kg -> if (units == Units.METRIC) "${BodyInput.displayKg(kg)} kg" else "${BodyInput.pounds(kg)} lb" },
        basics.ageIn(thisYear)?.let { "age $it" },
        basics.sex?.label,
    )
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}
