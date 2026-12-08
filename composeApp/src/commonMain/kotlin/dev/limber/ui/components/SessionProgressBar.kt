package dev.limber.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import dev.limber.ui.theme.Brushes

/**
 * The whole session's progress: a rounded track with a red gradient fill that glides between
 * ticks instead of jumping, and a soft glow at its leading edge.
 */
@Composable
fun SessionProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val target = progress.coerceIn(0f, 1f)
    // A tick is a second, so a one-second linear glide keeps the fill moving continuously.
    val shown by animateFloatAsState(target, tween(PROGRESS_GLIDE_MILLIS, easing = LinearEasing), label = "sessionProgress")
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val glow = MaterialTheme.colorScheme.primary
    Canvas(modifier.progressSemantics(target)) {
        val radius = CornerRadius(size.height / 2f)
        drawRoundRect(track, cornerRadius = radius)
        if (shown <= 0f) return@Canvas
        val width = (size.width * shown).coerceAtLeast(size.height)
        drawRoundRect(Brushes.progress, size = Size(width, size.height), cornerRadius = radius)
        drawCircle(
            color = glow.copy(alpha = 0.35f),
            radius = size.height * 1.4f,
            center = Offset(width - size.height / 2f, size.height / 2f),
        )
        drawCircle(Color.White.copy(alpha = 0.85f), radius = size.height / 4f, center = Offset(width - size.height / 2f, size.height / 2f))
    }
}

private const val PROGRESS_GLIDE_MILLIS = 900
