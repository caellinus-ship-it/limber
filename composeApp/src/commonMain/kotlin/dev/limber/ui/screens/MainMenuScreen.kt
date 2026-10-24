package dev.limber.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import limber.composeapp.generated.resources.section_all_poses
import limber.composeapp.generated.resources.section_sessions
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainMenuScreen(
    streak: Int,
    categories: List<SessionCategory>,
    poses: List<Pose>,
    completedCategoryIds: Set<Int>,
    onCategoryClick: (SessionCategory) -> Unit,
    onCreditsClick: () -> Unit = {},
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
            if (streak > 0) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    StreakHeader(streak = streak)
                }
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
