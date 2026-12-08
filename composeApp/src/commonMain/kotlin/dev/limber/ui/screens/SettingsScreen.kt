package dev.limber.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.limber.core.profile.Profile
import dev.limber.profile.ProfileSection
import dev.limber.ui.components.BackIcon
import dev.limber.ui.profile.FORM_MAX_WIDTH
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.section_about
import limber.composeapp.generated.resources.section_activities
import limber.composeapp.generated.resources.section_equipment
import limber.composeapp.generated.resources.section_goals
import limber.composeapp.generated.resources.section_injuries
import limber.composeapp.generated.resources.settings_not_set
import limber.composeapp.generated.resources.settings_profile
import limber.composeapp.generated.resources.settings_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The short name of a section, for Settings rows and the editor's title. */
fun ProfileSection.label(): StringResource = when (this) {
    ProfileSection.ACTIVITIES -> Res.string.section_activities
    ProfileSection.EQUIPMENT -> Res.string.section_equipment
    ProfileSection.ABOUT_YOU -> Res.string.section_about
    ProfileSection.INJURIES -> Res.string.section_injuries
    ProfileSection.GOALS -> Res.string.section_goals
}

/** Settings: for now, the profile from setup, one row per part with what's saved. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(profile: Profile, thisYear: Int, onBack: () -> Unit, onOpen: (ProfileSection) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(Res.string.settings_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(BackIcon, contentDescription = stringResource(Res.string.back)) }
            },
        )
        Box(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = FORM_MAX_WIDTH).fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(Res.string.settings_profile),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                for (section in ProfileSection.entries) {
                    SettingsRow(
                        title = stringResource(section.label()),
                        summary = section.summary(profile, thisYear) ?: stringResource(Res.string.settings_not_set),
                        onClick = { onOpen(section) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(title: String, summary: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        // A clickable Card has no role of its own; screen readers should announce a button.
        modifier = Modifier.semantics { role = Role.Button },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
