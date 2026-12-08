package dev.limber.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import dev.limber.ui.theme.Motion
import dev.limber.ui.theme.TimerStyle

/**
 * mm:ss where each digit rolls up as it changes, like a split-flap board counting down.
 * Read out as the plain time; the per-digit pieces are hidden from screen readers.
 */
@Composable
fun RollingTimer(
    totalSeconds: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = TimerStyle,
    color: Color = LocalContentColor.current,
) {
    val text = formatTime(totalSeconds)
    Row(modifier.clearAndSetSemantics { contentDescription = text }) {
        text.forEachIndexed { index, char ->
            AnimatedContent(
                targetState = char,
                transitionSpec = {
                    (
                        slideInVertically(tween(Motion.MEDIUM, easing = Motion.EmphasizedDecelerate)) { it / 2 } +
                            fadeIn(tween(Motion.MEDIUM))
                        ) togetherWith (
                        slideOutVertically(tween(Motion.SHORT)) { -it / 2 } +
                            fadeOut(tween(Motion.SHORT))
                        )
                },
                label = "digit$index",
            ) { digit ->
                Text(text = digit.toString(), style = style, color = color)
            }
        }
    }
}

/** 0 → "00:00", 75 → "01:15". */
fun formatTime(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val mm = (clamped / 60).toString().padStart(2, '0')
    val ss = (clamped % 60).toString().padStart(2, '0')
    return "$mm:$ss"
}
