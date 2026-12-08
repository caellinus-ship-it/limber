package dev.limber.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.limber.data.SessionCategory
import dev.limber.ui.components.rememberEntrance
import dev.limber.ui.components.staggeredEntrance
import dev.limber.ui.theme.Brushes
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back_to_menu
import limber.composeapp.generated.resources.great_job
import limber.composeapp.generated.resources.minutes_short
import limber.composeapp.generated.resources.pose_count
import limber.composeapp.generated.resources.restart_session
import limber.composeapp.generated.resources.routine_summary
import limber.composeapp.generated.resources.streak_days
import limber.composeapp.generated.resources.streak_header
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FinishScreen(
    category: SessionCategory,
    streak: Int,
    onRestart: () -> Unit,
    onBackToMenu: () -> Unit,
    stretchCount: Int? = null,
    minutes: Int? = null,
) {
    val entrance = rememberEntrance()
    Box(
        modifier = Modifier.fillMaxSize().background(CelebrationGlow),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = MAX_WIDTH)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DoneBadge()
            Spacer(Modifier.height(Spacing.xl))
            Text(
                text = stringResource(Res.string.great_job),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.staggeredEntrance(entrance, 1).semantics { heading() },
            )
            Spacer(Modifier.height(Spacing.s))
            val summary = if (stretchCount != null && minutes != null) {
                stringResource(
                    Res.string.routine_summary,
                    category.categoryName,
                    stringResource(
                        Res.string.routine_summary,
                        pluralStringResource(Res.plurals.pose_count, stretchCount, stretchCount),
                        pluralStringResource(Res.plurals.minutes_short, minutes, minutes),
                    ),
                )
            } else {
                category.categoryName
            }
            Text(
                text = summary,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.staggeredEntrance(entrance, 2),
            )
            Spacer(Modifier.height(Spacing.xl))
            StreakTile(streak, Modifier.staggeredEntrance(entrance, 3))
            Spacer(Modifier.height(Spacing.xxl))
            Column(Modifier.fillMaxWidth().staggeredEntrance(entrance, 4)) {
                Button(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = Shapes.pill,
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.size(Spacing.s))
                    Text(stringResource(Res.string.restart_session), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(Spacing.m))
                OutlinedButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = Shapes.pill,
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.size(Spacing.s))
                    Text(stringResource(Res.string.back_to_menu), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/** A check in a glowing red disc that springs in, with a halo ring around it. */
@Composable
private fun DoneBadge() {
    val still = LocalInspectionMode.current
    val pop = remember { Animatable(if (still) 1f else 0.4f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 300f)) }
    val ring = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .size(132.dp)
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
                alpha = ((pop.value - 0.4f) / 0.6f).coerceIn(0f, 1f)
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(ring.copy(alpha = 0.10f))
            drawCircle(ring.copy(alpha = 0.18f), radius = size.minDimension * 0.42f)
        }
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(Brushes.hero),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
private fun StreakTile(streak: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Shapes.large)
            .background(Brushes.card(colors.surfaceContainerHigh, colors.surfaceContainer))
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), Shapes.large)
            .padding(horizontal = Spacing.xl, vertical = Spacing.l)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.l),
    ) {
        Icon(
            Icons.Filled.LocalFireDepartment,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(36.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.streak_header),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = pluralStringResource(Res.plurals.streak_days, streak, streak),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface,
            )
        }
    }
}

private val MAX_WIDTH = 480.dp

/** A warm red glow rising from behind the badge. */
private val CelebrationGlow = Brush.radialGradient(
    colors = listOf(Color(0x33C54D4D), Color(0x00C54D4D)),
    radius = 900f,
)
