package dev.limber.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.limber.data.Pose
import dev.limber.data.SessionCategory
import dev.limber.ui.theme.Brushes
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.completed
import limber.composeapp.generated.resources.minutes_short
import limber.composeapp.generated.resources.pose_count
import limber.composeapp.generated.resources.routine_summary
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CategoryCard(
    category: SessionCategory,
    poses: List<Pose>,
    completed: Boolean,
    onClick: () -> Unit,
    minutes: Int? = null,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().pressScale(interaction),
        shape = Shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
        interactionSource = interaction,
    ) {
        Column(
            modifier = Modifier
                .background(Brushes.card(colors.surfaceContainerHigh, colors.surfaceContainer))
                .padding(Spacing.l),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = category.categoryName,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (completed) CompletedBadge()
            }
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = category.categoryDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(Spacing.m))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // The chip keeps its size; on a narrow card the thumbnails give way, clipped at the edge.
                Row(
                    modifier = Modifier.weight(1f).clipToBounds(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    poses.take(MAX_THUMBNAILS).forEach { pose ->
                        PoseImage(pose = pose, modifier = Modifier.size(THUMBNAIL), shape = Shapes.small)
                    }
                }
                CountChip(poses.size, minutes)
            }
        }
    }
}

@Composable
private fun CompletedBadge() {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Brushes.hero),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = stringResource(Res.string.completed),
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun CountChip(count: Int, minutes: Int?) {
    Row(
        modifier = Modifier
            .clip(Shapes.pill)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(start = Spacing.m, end = Spacing.s, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(
            text = pluralStringResource(Res.plurals.pose_count, count, count).let { stretches ->
                if (minutes == null) stretches else stringResource(Res.string.routine_summary, stretches, pluralStringResource(Res.plurals.minutes_short, minutes, minutes))
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
        )
    }
}

private const val MAX_THUMBNAILS = 5
private val THUMBNAIL = 46.dp
