package dev.limber.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import dev.limber.core.profile.Profile
import dev.limber.map.MapScene
import dev.limber.profile.BasicsForm
import dev.limber.profile.ProfileDraft
import dev.limber.profile.ProfileSection
import dev.limber.profile.applyBasics
import dev.limber.ui.components.BackIcon
import dev.limber.ui.profile.FORM_MAX_WIDTH
import dev.limber.ui.profile.InjuryEditor
import dev.limber.ui.profile.ProfileSectionContent
import dev.limber.ui.profile.why
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.save
import org.jetbrains.compose.resources.stringResource

/**
 * Edits one part of the saved profile from Settings. Save hands back the whole
 * profile with only this part changed; Back discards the edits.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProfileSectionScreen(
    section: ProfileSection,
    profile: Profile,
    scene: MapScene?,
    thisYear: Int,
    onSave: (Profile) -> Unit,
    onBack: () -> Unit,
) {
    val draft = remember(profile) { ProfileDraft(profile) }
    val form = remember(profile) { BasicsForm(profile.basics, profile.units, thisYear) }
    val editor = draft.injuryEditor
    // System Back closes the injury editor rather than dropping every edit in this section.
    BackHandler(enabled = editor != null) { draft.cancelInjury() }
    if (editor != null) {
        InjuryEditor(editor, onSave = { draft.saveInjury() }, onCancel = draft::cancelInjury)
        return
    }
    val canSave = section != ProfileSection.ABOUT_YOU || form.result() != null
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(section.label())) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(BackIcon, contentDescription = stringResource(Res.string.back)) }
            },
            actions = {
                Button(
                    onClick = {
                        if (section == ProfileSection.ABOUT_YOU) draft.applyBasics(form)
                        onSave(draft.profile)
                    },
                    enabled = canSave,
                    modifier = Modifier.padding(end = 8.dp),
                ) { Text(stringResource(Res.string.save)) }
            },
        )
        Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
            Column(modifier = Modifier.widthIn(max = FORM_MAX_WIDTH).fillMaxWidth().padding(20.dp)) {
                Text(stringResource(section.why()), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                ProfileSectionContent(
                    section = section,
                    draft = draft,
                    basicsForm = form,
                    onAddInjury = scene?.let { s -> { draft.editInjury(null, s) } },
                    onEditInjury = { injury -> scene?.let { draft.editInjury(injury, it) } },
                )
            }
        }
    }
}
