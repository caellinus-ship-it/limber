package dev.limber.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import dev.limber.ui.theme.Motion

/** Shrinks a pressable surface a touch while it's held, so a tap feels physical. */
@Composable
fun Modifier.pressScale(interactionSource: InteractionSource, pressed: Float = 0.97f): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressed else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * One clock, 0 to 1, for a screen's entrance. Items stagger off it by index, so anything scrolled
 * into view after the entrance is simply there. Previews and screenshots start finished.
 */
@Composable
fun rememberEntrance(durationMillis: Int = ENTRANCE_MILLIS): Animatable<Float, *> {
    val still = LocalInspectionMode.current
    val progress = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis, easing = Motion.Standard))
    }
    return progress
}

/** Fades and lifts the [index]th item in as [entrance] runs. */
fun Modifier.staggeredEntrance(entrance: Animatable<Float, *>, index: Int): Modifier = graphicsLayer {
    val slot = (index.coerceAtMost(MAX_STAGGERED) * STAGGER)
    val local = ((entrance.value - slot) / (1f - MAX_STAGGERED * STAGGER)).coerceIn(0f, 1f)
    val eased = Motion.EmphasizedDecelerate.transform(local)
    alpha = eased
    translationY = (1f - eased) * LIFT.toPx()
}

private const val ENTRANCE_MILLIS = 900
private const val STAGGER = 0.06f
private const val MAX_STAGGERED = 6
private val LIFT = 24.dp
