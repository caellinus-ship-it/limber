package dev.limber.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.limber.ui.components.BackIcon
import dev.limber.ui.theme.Shapes
import dev.limber.ui.theme.Spacing
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.credits
import org.jetbrains.compose.resources.stringResource

/**
 * Licenses and attributions. The CC BY license on the muscle art requires the
 * credit to be visible in the app, so this screen is reachable from the menu.
 * The text is shown whole; each titled section gets its own card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsScreen(
    text: String,
    onBack: () -> Unit,
) {
    val sections = remember(text) { creditSections(text) }
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(Res.string.credits)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(imageVector = BackIcon, contentDescription = stringResource(Res.string.back))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = MAX_WIDTH).fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Spacing.l,
                    end = Spacing.l,
                    top = Spacing.s,
                    bottom = Spacing.xl,
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.m),
            ) {
                items(sections) { section -> CreditCard(section) }
            }
        }
    }
}

@Composable
private fun CreditCard(section: CreditSection) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Shapes.large)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), Shapes.large)
            .padding(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        if (section.title != null) {
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.primary,
                modifier = Modifier.semantics { heading() },
            )
        }
        section.paragraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface.copy(alpha = 0.88f),
            )
        }
    }
}

/** A run of paragraphs, led by a title when the credits text gives one. */
internal data class CreditSection(val title: String?, val paragraphs: List<String>)

/**
 * Splits the credits text into sections. A paragraph led by one short line with no closing
 * punctuation ("YogaBase", "Muscle illustrations") starts a new section, and that line is its
 * title. A paragraph that is a single line ("Copyright 2025 …") is body text, never a title.
 */
internal fun creditSections(text: String): List<CreditSection> {
    val paragraphs = text.split(Regex("\n\\s*\n")).map { it.trim() }.filter { it.isNotEmpty() }
    val sections = mutableListOf<CreditSection>()
    var title: String? = null
    var body = mutableListOf<String>()
    fun flush() {
        if (title != null || body.isNotEmpty()) sections += CreditSection(title, body.toList())
        title = null
        body = mutableListOf()
    }
    paragraphs.forEach { paragraph ->
        val firstLine = paragraph.lineSequence().first()
        val isTitle = '\n' in paragraph &&
            firstLine.length <= TITLE_MAX &&
            firstLine.last() !in ".:!?)”\"" &&
            '(' !in firstLine
        if (isTitle) {
            flush()
            title = firstLine
            body += paragraph.substringAfter('\n').trim()
        } else {
            body += paragraph
        }
    }
    flush()
    return sections
}

private const val TITLE_MAX = 40
private val MAX_WIDTH = 720.dp
