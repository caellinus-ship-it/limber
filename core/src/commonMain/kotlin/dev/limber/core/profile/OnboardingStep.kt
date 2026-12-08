package dev.limber.core.profile

/** The first-run setup, in order. Every step after the welcome can be left empty. */
enum class OnboardingStep {
    WELCOME,
    ACTIVITIES,
    EQUIPMENT,
    ABOUT_YOU,
    INJURIES,
    GOALS,
    ;

    val next: OnboardingStep? get() = entries.getOrNull(ordinal + 1)
    val previous: OnboardingStep? get() = entries.getOrNull(ordinal - 1)

    /** "Step n of [COUNT]"; 0 for the welcome screen, which isn't counted. */
    val number: Int get() = ordinal

    companion object {
        const val COUNT = 5
    }
}
