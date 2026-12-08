package dev.limber.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.limber.ui.theme.Brushes
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing

/** A section title with a short red accent bar; marked as a heading for screen readers. */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(top = Spacing.m, bottom = Spacing.xs).semantics { heading() },
        horizontalArrangement = Arrangement.spacedBy(Spacing.s + 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(4.dp)
                .height(22.dp)
                .clip(Shapes.pill)
                .background(Brushes.hero),
        )
        Text(text = text, style = MaterialTheme.typography.headlineSmall)
    }
}
