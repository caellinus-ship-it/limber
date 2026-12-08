package dev.limber.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import dev.limber.data.Pose
import dev.limber.data.SessionCategory
import dev.limber.ui.components.CategoryCard
import dev.limber.ui.components.PoseCard
import dev.limber.ui.components.StreakHeader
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
) {
    val posesById = poses.associateBy { it.id }

    // Centered with a max width, so a wide desktop window doesn't leave everything hugging the left edge.
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(Res.string.settings_title))
                    }
                }
            }

            if (streak > 0) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    StreakHeader(streak = streak)
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                MuscleMapCard(onClick = onMuscleMapClick)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(Res.string.section_sessions),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            items(categories, key = { it.id }) { category ->
                val categoryPoses = category.poses.mapNotNull { posesById[it] }
                CategoryCard(
                    category = category,
                    poses = categoryPoses,
                    completed = completedCategoryIds.contains(category.id),
                    onClick = { onCategoryClick(category) },
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.section_all_poses),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(2),
                    modifier = Modifier
                        .height(STRETCH_GRID_HEIGHT)
                        .layout { measurable, constraints ->
                            val inset = 16.dp.roundToPx()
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    items(poses, key = { it.id }) { pose ->
                        PoseCard(
                            pose = pose,
                            modifier = Modifier.width(150.dp),
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                TextButton(onClick = onCreditsClick) {
                    Text(stringResource(Res.string.credits))
                }
            }
        }
    }
}

private val MAX_CONTENT_WIDTH = 960.dp

// Two rows of stretch cards: square art plus a two-line name.
private val STRETCH_GRID_HEIGHT = 440.dp

@Composable
private fun MuscleMapCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(Res.string.map_menu_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.map_menu_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
