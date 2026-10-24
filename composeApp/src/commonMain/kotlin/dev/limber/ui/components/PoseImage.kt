package dev.limber.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.limber.ui.theme.LocalLimberColors

/**
 * Stand-in for stretch art: a figure glyph in the palette red. YogaBase's pose
 * drawings were removed (their licensing is unclear); the code-drawn figure
 * replaces this in a later plan. The name is announced to screen readers only,
 * since every place this appears already shows the name next to it.
 */
@Composable
fun PoseImage(
    name: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.AccessibilityNew,
            contentDescription = name,
            tint = LocalLimberColors.current.bodyHighlight,
            modifier = Modifier.fillMaxSize(0.55f),
        )
    }
}
