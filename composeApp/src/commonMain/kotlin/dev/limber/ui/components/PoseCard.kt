package dev.limber.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.limber.data.Pose
import dev.limber.ui.theme.Brushes
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.stretch_details
import org.jetbrains.compose.resources.stringResource

@Composable
fun PoseCard(pose: Pose, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.stretch_details, pose.name)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(Shapes.large)
            .then(if (onClick != null) Modifier.clickable(onClickLabel = label, onClick = onClick) else Modifier)
            .background(Brushes.card(colors.surfaceContainer, colors.surfaceContainerLow))
            .border(BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)), Shapes.large)
            .padding(Spacing.s),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PoseImage(
            pose = pose,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
        Spacer(Modifier.height(Spacing.s))
        Text(
            text = pose.name,
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs),
        )
    }
}
