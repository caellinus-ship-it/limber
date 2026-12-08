package dev.limber.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.limber.core.profile.OnboardingStep
import dev.limber.core.profile.Profile
import dev.limber.map.MapScene
import dev.limber.profile.OnboardingState
import dev.limber.profile.ProfileSection
import dev.limber.ui.profile.FORM_MAX_WIDTH
import dev.limber.ui.profile.InjuryEditor
import dev.limber.ui.profile.ProfileSectionContent
import dev.limber.ui.profile.title
import dev.limber.ui.profile.why
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.onboarding_done
import limber.composeapp.generated.resources.onboarding_get_started
import limber.composeapp.generated.resources.onboarding_next
import limber.composeapp.generated.resources.onboarding_skip_setup
import limber.composeapp.generated.resources.onboarding_step
import limber.composeapp.generated.resources.onboarding_welcome_body
import limber.composeapp.generated.resources.onboarding_welcome_title
import org.jetbrains.compose.resources.stringResource

/**
 * First-run setup: a welcome, then five optional steps. [scene] is the muscle map,
 * null while it is still loading (adding an injury waits for it). [onFinish]
 * gets the finished profile; [onSkip] means "set nothing up".
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun OnboardingScreen(state: OnboardingState, scene: MapScene?, onFinish: (Profile) -> Unit, onSkip: () -> Unit) {
    val draft = state.draft
    // System Back (Android back, Esc on desktop) steps back instead of leaving setup and losing it.
    BackHandler(enabled = state.canHandleBack) { state.handleBack() }
    val editor = draft.injuryEditor
    if (editor != null) {
        InjuryEditor(editor, onSave = { draft.saveInjury() }, onCancel = draft::cancelInjury)
        return
    }
    val section = ProfileSection.of(state.step)
    if (section == null) {
        Welcome(onStart = { state.next() }, onSkip = onSkip)
        return
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
            Column(modifier = Modifier.widthIn(max = FORM_MAX_WIDTH).fillMaxWidth().padding(20.dp)) {
                Text(
                    stringResource(Res.string.onboarding_step, state.step.number, OnboardingStep.COUNT),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.step.number / OnboardingStep.COUNT.toFloat() },
                    modifier = Modifier.fillMaxWidth(),
                    drawStopIndicator = {},
                )
                Spacer(Modifier.height(20.dp))
                Text(stringResource(section.title()), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(section.why()), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                ProfileSectionContent(
                    section = section,
                    draft = draft,
                    basicsForm = state.basicsForm,
                    onAddInjury = scene?.let { s -> { draft.editInjury(null, s) } },
                    onEditInjury = { injury -> scene?.let { draft.editInjury(injury, it) } },
                )
            }
        }
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = state::back) { Text(stringResource(Res.string.back)) }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { if (state.isLast) onFinish(state.result()) else state.next() },
                enabled = state.canGoNext,
            ) {
                Text(stringResource(if (state.isLast) Res.string.onboarding_done else Res.string.onboarding_next))
            }
        }
    }
}

@Composable
private fun Welcome(onStart: () -> Unit, onSkip: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(Res.string.onboarding_welcome_title),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(Res.string.onboarding_welcome_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text(stringResource(Res.string.onboarding_get_started)) }
            TextButton(onClick = onSkip) { Text(stringResource(Res.string.onboarding_skip_setup)) }
        }
    }
}
