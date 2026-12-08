package dev.limber.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.limber.core.profile.OnboardingStep
import dev.limber.core.profile.Profile

/** Where the first-run setup is, and the profile it is building. */
class OnboardingState(val draft: ProfileDraft, thisYear: Int) {

    var step: OnboardingStep by mutableStateOf(OnboardingStep.WELCOME)
        private set

    val basicsForm = BasicsForm(draft.profile.basics, draft.profile.units, thisYear)

    /** Only an impossible "About you" value holds the setup back; empty steps are fine. */
    val canGoNext: Boolean get() = step != OnboardingStep.ABOUT_YOU || basicsForm.result() != null

    val isLast: Boolean get() = step.next == null

    fun next(): Boolean {
        if (!canGoNext) return false
        if (step == OnboardingStep.ABOUT_YOU) draft.applyBasics(basicsForm)
        step.next?.let { step = it }
        return true
    }

    /** True when system Back has something to undo here (otherwise it leaves the app, as on the welcome). */
    val canHandleBack: Boolean get() = draft.injuryEditor != null || step.previous != null

    /** System Back: closes the injury editor first, then steps back. False when there was nothing to undo. */
    fun handleBack(): Boolean = when {
        draft.injuryEditor != null -> {
            draft.cancelInjury()
            true
        }
        step.previous != null -> {
            back()
            true
        }
        else -> false
    }

    fun back() {
        if (step == OnboardingStep.ABOUT_YOU) draft.applyBasics(basicsForm)
        step.previous?.let { step = it }
    }

    /** The profile to save when setup finishes. */
    fun result(): Profile {
        draft.applyBasics(basicsForm)
        return draft.profile
    }
}

/** Copies valid "About you" values (and the units) into the draft; impossible ones are left out. */
fun ProfileDraft.applyBasics(form: BasicsForm) = update { profile ->
    profile.copy(basics = form.result() ?: profile.basics, units = form.units)
}
