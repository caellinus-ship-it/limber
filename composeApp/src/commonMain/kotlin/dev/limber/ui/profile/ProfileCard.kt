package dev.limber.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.limber.ui.components.pressScale
import dev.limber.ui.theme.Brushes
import dev.limber.ui.theme.Shapes

/** The hairline border every card in the app shares. */
@Composable
internal fun cardBorder(): BorderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

/**
 * A tappable card in the house style: lit from above, a hairline border and a slight
 * press. Announced as a button, since a clickable Card has no role of its own.
 */
@Composable
internal fun ProfileCard(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().pressScale(interaction).semantics { role = Role.Button },
        shape = Shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = cardBorder(),
        interactionSource = interaction,
    ) {
        Box(Modifier.fillMaxWidth().background(Brushes.card(colors.surfaceContainerHigh, colors.surfaceContainer))) {
            content()
        }
    }
}
