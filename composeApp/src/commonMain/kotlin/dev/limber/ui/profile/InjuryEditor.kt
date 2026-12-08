package dev.limber.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.limber.map.MuscleMap
import dev.limber.profile.InjuryEditorState
import dev.limber.ui.components.BackIcon
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.injury_add
import limber.composeapp.generated.resources.injury_avoid
import limber.composeapp.generated.resources.injury_avoid_hint
import limber.composeapp.generated.resources.injury_current
import limber.composeapp.generated.resources.injury_edit
import limber.composeapp.generated.resources.injury_note
import limber.composeapp.generated.resources.injury_note_hint
import limber.composeapp.generated.resources.injury_past
import limber.composeapp.generated.resources.injury_still
import limber.composeapp.generated.resources.injury_tap_hint
import limber.composeapp.generated.resources.injury_was_surgery
import limber.composeapp.generated.resources.injury_where
import limber.composeapp.generated.resources.save
import org.jetbrains.compose.resources.stringResource

private val WIDE_LAYOUT = 840.dp
private val PANEL_WIDTH = 340.dp

/** Marks one injury on the muscle map, with a note and its flags. Back cancels; Save keeps it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InjuryEditor(state: InjuryEditorState, onSave: () -> Unit, onCancel: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(if (state.isNew) Res.string.injury_add else Res.string.injury_edit)) },
            navigationIcon = {
                IconButton(onClick = onCancel) { Icon(BackIcon, contentDescription = stringResource(Res.string.back)) }
            },
            actions = {
                Button(onClick = onSave, enabled = state.canSave, modifier = Modifier.padding(end = 8.dp)) {
                    Text(stringResource(Res.string.save))
                }
            },
        )
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            if (maxWidth >= WIDE_LAYOUT) {
                Row(modifier = Modifier.fillMaxSize()) {
                    MuscleMap(state.map, Modifier.weight(1f).fillMaxHeight())
                    InjuryPanel(state, Modifier.width(PANEL_WIDTH).fillMaxHeight())
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    MuscleMap(state.map, Modifier.fillMaxWidth().weight(0.55f))
                    InjuryPanel(state, Modifier.fillMaxWidth().weight(0.45f))
                }
            }
        }
    }
}

@Composable
private fun InjuryPanel(state: InjuryEditorState, modifier: Modifier) {
    val labels = state.map.marks.rows().map { it.label }
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text(stringResource(Res.string.injury_where), style = MaterialTheme.typography.titleSmall)
            Text(
                labels.joinToString(", ").ifEmpty { stringResource(Res.string.injury_tap_hint) },
                style = if (labels.isEmpty()) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                fontWeight = if (labels.isEmpty()) null else FontWeight.Medium,
                color = if (labels.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
        }
        OutlinedTextField(
            value = state.note,
            onValueChange = { state.note = it },
            label = { Text(stringResource(Res.string.injury_note)) },
            placeholder = { Text(stringResource(Res.string.injury_note_hint)) },
            supportingText = { Text("${state.note.length} / ${dev.limber.core.profile.Injury.MAX_NOTE}") },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(stringResource(Res.string.injury_still), style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(true to Res.string.injury_current, false to Res.string.injury_past).forEachIndexed { i, (current, label) ->
                SegmentedButton(
                    selected = state.current == current,
                    onClick = { state.current = current },
                    shape = SegmentedButtonDefaults.itemShape(i, 2),
                ) { Text(stringResource(label)) }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().toggleable(state.surgery, role = Role.Checkbox) { state.surgery = it },
        ) {
            Checkbox(checked = state.surgery, onCheckedChange = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.injury_was_surgery), style = MaterialTheme.typography.bodyLarge)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().toggleable(state.avoid, role = Role.Switch) { state.avoid = it },
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(Res.string.injury_avoid), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(Res.string.injury_avoid_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Switch(checked = state.avoid, onCheckedChange = null)
        }
    }
}
