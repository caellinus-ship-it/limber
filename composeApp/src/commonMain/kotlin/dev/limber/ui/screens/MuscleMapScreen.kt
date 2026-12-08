package dev.limber.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.limber.core.body.Mark
import dev.limber.core.body.MarkRow
import dev.limber.map.MuscleMap
import dev.limber.map.MuscleMapState
import dev.limber.ui.components.BackIcon
import dev.limber.ui.theme.LimberColors
import dev.limber.ui.theme.LocalLimberColors
import dev.limber.ui.theme.Motion
import dev.limber.ui.theme.Radius
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.map_clear_all
import limber.composeapp.generated.resources.map_key
import limber.composeapp.generated.resources.map_key_pain
import limber.composeapp.generated.resources.map_key_sore
import limber.composeapp.generated.resources.map_key_tight
import limber.composeapp.generated.resources.map_marked_today
import limber.composeapp.generated.resources.map_nothing_marked
import limber.composeapp.generated.resources.map_remove
import limber.composeapp.generated.resources.map_title
import limber.composeapp.generated.resources.mark_pain
import limber.composeapp.generated.resources.mark_sore
import limber.composeapp.generated.resources.mark_tight
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val WIDE_LAYOUT = 840.dp
private val PANEL_WIDTH = 320.dp
private val OnMarkColor = Color(0xFF111111)

/** The muscle map with the "Marked today" list: side by side on wide windows, stacked on phones. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuscleMapScreen(state: MuscleMapState, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(Res.string.map_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(imageVector = BackIcon, contentDescription = stringResource(Res.string.back))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            if (maxWidth >= WIDE_LAYOUT) {
                Row(modifier = Modifier.fillMaxSize()) {
                    MuscleMap(state, Modifier.weight(1f).fillMaxHeight())
                    MarkedPanel(
                        state,
                        Modifier
                            .width(PANEL_WIDTH)
                            .fillMaxHeight()
                            .padding(end = Spacing.m, bottom = Spacing.m)
                            .clip(Shapes.large),
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    MuscleMap(state, Modifier.fillMaxWidth().weight(0.6f))
                    MarkedPanel(
                        state,
                        Modifier
                            .fillMaxWidth()
                            .weight(0.4f)
                            .clip(RoundedCornerShape(topStart = Radius.large, topEnd = Radius.large)),
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkedPanel(state: MuscleMapState, modifier: Modifier) {
    val colors = LocalLimberColors.current
    val rows = state.marks.rows()
    LazyColumn(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentPadding = PaddingValues(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    text = stringResource(Res.string.map_marked_today),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                AnimatedVisibility(rows.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                    TextButton(onClick = state::clearAll) { Text(stringResource(Res.string.map_clear_all)) }
                }
            }
        }
        if (rows.isEmpty()) {
            item(key = "empty") { EmptyMarks(Modifier.animateItem()) }
        }
        items(rows, key = { it.label }) { row ->
            MarkedRow(row, colors, Modifier.animateItem(), onSet = { state.setRow(row, it) })
        }
        item(key = "key") {
            Column(Modifier.animateItem().padding(top = Spacing.m)) {
                Text(
                    stringResource(Res.string.map_key),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(Spacing.s))
                KeyLine(colors.tight, Res.string.map_key_tight)
                KeyLine(colors.sore, Res.string.map_key_sore)
                KeyLine(colors.pain, Res.string.map_key_pain, dashed = true)
            }
        }
    }
}

@Composable
private fun EmptyMarks(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Shapes.medium)
            .border(1.dp, colors.outlineVariant, Shapes.medium)
            .padding(Spacing.l),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(colors.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
        }
        Text(
            text = stringResource(Res.string.map_nothing_marked),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun MarkedRow(row: MarkRow, colors: LimberColors, modifier: Modifier = Modifier, onSet: (Mark?) -> Unit) {
    Surface(
        shape = Shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(start = Spacing.m, top = Spacing.m, bottom = Spacing.s)) {
            Text(row.label, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(Spacing.s))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                MarkButton(Res.string.mark_tight, colors.tight, row.mark == Mark.TIGHT, Modifier.weight(1f)) { onSet(Mark.TIGHT) }
                MarkButton(Res.string.mark_sore, colors.sore, row.mark == Mark.SORE, Modifier.weight(1f)) { onSet(Mark.SORE) }
                MarkButton(Res.string.mark_pain, colors.pain, row.mark == Mark.PAIN, Modifier.weight(1f)) { onSet(Mark.PAIN) }
                IconButton(onClick = { onSet(null) }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(Res.string.map_remove),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** A mark choice: the mark's color fills it when chosen, and a tick says so without relying on color. */
@Composable
private fun MarkButton(label: StringResource, color: Color, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val container by animateColorAsState(if (selected) color else Color.Transparent, tween(Motion.MEDIUM), label = "markFill")
    val content by animateColorAsState(
        if (selected) OnMarkColor else MaterialTheme.colorScheme.onSurfaceVariant,
        tween(Motion.MEDIUM),
        label = "markText",
    )
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp).semantics { this.selected = selected },
        shape = Shapes.small,
        contentPadding = PaddingValues(horizontal = Spacing.xs),
        border = BorderStroke(1.dp, if (selected) color else MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = container, contentColor = content),
    ) {
        AnimatedVisibility(selected) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.padding(end = Spacing.xs).size(16.dp))
        }
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
private fun KeyLine(color: Color, text: StringResource, dashed: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = Spacing.xs)) {
        Canvas(Modifier.size(16.dp)) {
            drawCircle(color)
            if (dashed) {
                // The map draws pain with a dashed white outline too (spec §7), so the key shows it.
                val stroke = 1.5.dp.toPx()
                drawCircle(
                    Color.White,
                    radius = size.minDimension / 2f - stroke,
                    style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.dp.toPx()))),
                )
            }
        }
        Spacer(Modifier.width(Spacing.s + 2.dp))
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
