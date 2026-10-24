package dev.limber.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.limber.ui.components.BackIcon
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.back
import limber.composeapp.generated.resources.credits
import org.jetbrains.compose.resources.stringResource

/**
 * Licenses and attributions. The CC BY license on the muscle art requires the
 * credit to be visible in the app, so this screen is reachable from the menu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsScreen(
    text: String,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(Res.string.credits)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(imageVector = BackIcon, contentDescription = stringResource(Res.string.back))
                }
            },
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}
