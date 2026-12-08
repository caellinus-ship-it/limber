package dev.limber.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.limber.core.stretch.StretchLibrary
import dev.limber.data.Pose
import dev.limber.figure.StretchFigure
import dev.limber.ui.theme.Brushes
import dev.limber.ui.theme.Shapes

/**
 * A stretch shown as the figure on a small stage: still in lists, [animate]d in the player,
 * [mirrored] for the second side. The stage is lit from above with a faint red glow behind the figure.
 */
@Composable
fun PoseImage(
    pose: Pose,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
    mirrored: Boolean = false,
    shape: Shape = Shapes.medium,
) {
    val stretch = StretchLibrary.byId(pose.stretchId) ?: return
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brushes.card(colors.surfaceContainerHigh, colors.surfaceContainer))
            .background(Brushes.stage(colors.surfaceContainer))
            .semantics { contentDescription = pose.name },
    ) {
        StretchFigure(stretch, Modifier.fillMaxSize().padding(4.dp), animate = animate, mirrored = mirrored)
    }
}
