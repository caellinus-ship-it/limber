package dev.limber.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.limber.core.stretch.StretchLibrary
import dev.limber.data.Pose
import dev.limber.figure.StretchFigure

/** A stretch shown as the figure on a card: still in lists, [animate]d in the player, [mirrored] for the second side. */
@Composable
fun PoseImage(
    pose: Pose,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
    mirrored: Boolean = false,
) {
    val stretch = StretchLibrary.byId(pose.stretchId) ?: return
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .semantics { contentDescription = pose.name },
    ) {
        StretchFigure(stretch, Modifier.fillMaxSize().padding(4.dp), animate = animate, mirrored = mirrored)
    }
}
