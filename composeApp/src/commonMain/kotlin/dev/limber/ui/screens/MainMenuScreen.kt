package dev.limber.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import dev.limber.data.Pose
import dev.limber.data.SessionCategory
import dev.limber.ui.components.CategoryCard
import dev.limber.ui.components.PoseCard
import dev.limber.ui.components.SectionHeader
import dev.limber.ui.components.StreakHeader
import dev.limber.ui.components.StretchDetailSheet
import dev.limber.ui.components.pressScale
import dev.limber.ui.components.rememberEntrance
import dev.limber.ui.components.staggeredEntrance
import dev.limber.ui.theme.Brushes
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.credits
import limber.composeapp.generated.resources.map_menu_subtitle
import limber.composeapp.generated.resources.map_menu_title
import limber.composeapp.generated.resources.section_all_poses
import limber.composeapp.generated.resources.section_sessions
import limber.composeapp.generated.resources.settings_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainMenuScreen(
    streak: Int,
    categories: List<SessionCategory>,
    poses: List<Pose>,
    completedCategoryIds: Set<Int>,
    onCategoryClick: (SessionCategory) -> Unit,
    onCreditsClick: () -> Unit = {},
    onMuscleMapClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    doneToday: Boolean? = null,
) {
    val posesById = poses.associateBy { it.id }
    // The stretch whose details are open, if any.
    var details by remember { mutableStateOf<Pose?>(null) }
    details?.let { StretchDetailSheet(pose = it, onDismiss = { details = null }) }
    val entrance = rememberEntrance()
    // Entrance order, top to bottom. Worked out here, not in the lazy builder, which can run again.
    val mapSlot = if (streak > 0) 1 else 0
    val routinesSlot = mapSlot + 1
    val firstCategorySlot = routinesSlot + 1
    val stretchesSlot = firstCategorySlot + categories.size
    val gridSlot = stretchesSlot + 1

    // Centered with a max width, so a wide desktop window doesn't leave everything hugging the left edge.
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Spacing.l, vertical = Spacing.l),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(Spacing.s))
                        Text(stringResource(Res.string.settings_title))
                    }
                }
            }

            if (streak > 0) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    StreakHeader(streak = streak, doneToday = doneToday, modifier = Modifier.staggeredEntrance(entrance, 0))
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                MuscleMapCard(onClick = onMuscleMapClick, modifier = Modifier.staggeredEntrance(entrance, mapSlot))
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(
                    text = stringResource(Res.string.section_sessions),
                    modifier = Modifier.staggeredEntrance(entrance, routinesSlot),
                )
            }

            itemsIndexed(categories, key = { _, it -> it.id }) { i, category ->
                val categoryPoses = category.poses.mapNotNull { posesById[it] }
                CategoryCard(
                    category = category,
                    poses = categoryPoses,
                    completed = completedCategoryIds.contains(category.id),
                    onClick = { onCategoryClick(category) },
                    minutes = minutesFor(categoryPoses),
                    modifier = Modifier.staggeredEntrance(entrance, firstCategorySlot + i),
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(
                    text = stringResource(Res.string.section_all_poses),
                    modifier = Modifier.padding(top = Spacing.s).staggeredEntrance(entrance, stretchesSlot),
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(2),
                    modifier = Modifier
                        .height(STRETCH_GRID_HEIGHT)
                        .staggeredEntrance(entrance, gridSlot)
                        .layout { measurable, constraints ->
                            // Bleed to the screen edges so cards scroll out from under the margin.
                            val inset = Spacing.l.roundToPx()
                            val placeable = measurable.measure(
                                constraints.copy(
                                    minWidth = constraints.minWidth + inset * 2,
                                    maxWidth = constraints.maxWidth + inset * 2,
                                ),
                            )
                            layout(constraints.maxWidth, placeable.height) {
                                placeable.place(-inset, 0)
                            }
                        },
                    horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                    verticalArrangement = Arrangement.spacedBy(Spacing.m),
                    contentPadding = PaddingValues(horizontal = Spacing.l),
                ) {
                    items(poses, key = { it.id }) { pose ->
                        PoseCard(
                            pose = pose,
                            onClick = { details = pose },
                            modifier = Modifier.width(150.dp),
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(onClick = onCreditsClick) {
                        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(Spacing.s))
                        Text(stringResource(Res.string.credits))
                    }
                }
            }
        }
    }
}

private val MAX_CONTENT_WIDTH = 960.dp

/** Whole minutes, rounded to the nearest and never zero, for a routine's label. */
internal fun minutesFor(poses: List<Pose>): Int = ((poses.sumOf { it.baseTime } + 30) / 60).coerceAtLeast(1)

// Two rows of stretch cards: square art plus a two-line name.
private val STRETCH_GRID_HEIGHT = 452.dp

@Composable
private fun MuscleMapCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().pressScale(interaction),
        shape = Shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier.background(Brushes.ember).padding(Spacing.l),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.l),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(Shapes.medium)
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.AccessibilityNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.map_menu_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    text = stringResource(Res.string.map_menu_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
