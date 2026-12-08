package dev.limber.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.limber.core.stretch.Sides
import dev.limber.core.stretch.Stretch
import dev.limber.core.stretch.StretchKind
import dev.limber.core.stretch.StretchLibrary
import dev.limber.data.Pose
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.or_word
import limber.composeapp.generated.resources.stretch_hold
import limber.composeapp.generated.resources.stretch_hold_each_side
import limber.composeapp.generated.resources.stretch_how
import limber.composeapp.generated.resources.stretch_move
import limber.composeapp.generated.resources.stretch_move_each_side
import limber.composeapp.generated.resources.stretch_needs
import limber.composeapp.generated.resources.stretch_needs_one_of
import limber.composeapp.generated.resources.stretch_no_equipment
import limber.composeapp.generated.resources.stretch_works
import org.jetbrains.compose.resources.stringResource

/** A stretch in full, in a sheet from the bottom: the moving figure, how to do it, what it works and what it needs. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StretchDetailSheet(pose: Pose, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        StretchDetails(pose, Modifier.padding(horizontal = Spacing.l).padding(bottom = Spacing.xl))
    }
}

/** The body of [StretchDetailSheet], on its own so it can be tested and previewed without a sheet. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StretchDetails(pose: Pose, modifier: Modifier = Modifier, animate: Boolean = true) {
    val stretch = StretchLibrary.byId(pose.stretchId)
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PoseImage(
            pose = pose,
            animate = animate,
            shape = Shapes.large,
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f),
        )
        Spacer(Modifier.height(Spacing.l))
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            Text(pose.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            if (stretch != null) {
                Spacer(Modifier.height(Spacing.xs))
                Text(timing(stretch), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Section(stringResource(Res.string.stretch_how)) {
                Text(pose.description, style = MaterialTheme.typography.bodyLarge)
            }
            if (stretch != null) {
                Section(stringResource(Res.string.stretch_works)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                        stretch.regions.forEach { Tag(it.displayName) }
                    }
                }
                Section(stringResource(Res.string.stretch_needs)) {
                    Text(needs(stretch), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Spacer(Modifier.height(Spacing.l))
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.semantics { heading() },
    )
    Spacer(Modifier.height(Spacing.xs))
    content()
}

@Composable
private fun Tag(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, Shapes.pill)
            .padding(horizontal = Spacing.m, vertical = 6.dp),
    )
}

@Composable
private fun timing(s: Stretch): String {
    val eachSide = s.sides == Sides.BOTH
    return when (s.kind) {
        StretchKind.HOLD -> stringResource(if (eachSide) Res.string.stretch_hold_each_side else Res.string.stretch_hold, s.seconds)
        StretchKind.DYNAMIC -> stringResource(if (eachSide) Res.string.stretch_move_each_side else Res.string.stretch_move, s.seconds)
    }
}

/** "Nothing but you", or each thing needed: "wall", "one of: step, chair or couch". */
@Composable
private fun needs(s: Stretch): String {
    if (s.equipment.isEmpty()) return stringResource(Res.string.stretch_no_equipment)
    val or = stringResource(Res.string.or_word)
    val oneOf = s.equipment.filter { it.size > 1 }.map { group -> stringResource(Res.string.stretch_needs_one_of, orList(group.map { it.label }, or)) }
    val single = s.equipment.filter { it.size == 1 }.map { it.single().label }
    return (single + oneOf).joinToString("; ").replaceFirstChar { it.uppercase() }
}

/** "a, b or c", with [or] in the reader's language. */
fun orList(items: List<String>, or: String = "or"): String = when (items.size) {
    0 -> ""
    1 -> items.single()
    else -> items.dropLast(1).joinToString(", ") + " $or " + items.last()
}
