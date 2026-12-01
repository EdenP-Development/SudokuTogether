package com.playereden.sudokutogether

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable internal fun AboutGame(onDismiss: () -> Unit) {
    AlertDialog(
        modifier = Modifier.testTag("about_gridmates"),
        onDismissRequest = onDismiss,
        title = { Text("About GridMates", color = Forest, fontFamily = FontFamily.Serif) },
        text = {
            val scroll = rememberScrollState()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (scroll.canScrollForward || scroll.canScrollBackward) Text("Scroll for progress, privacy and download information",
                color = Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("about_scroll_guidance"))
            Column(Modifier.weight(1f, fill = false).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GridMatesMark(Modifier.size(48.dp))
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
                }
                Text("Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
                HorizontalDivider()
                Text("Good puzzles. Good company.", style = MaterialTheme.typography.titleSmall)
                Text("Enjoy Solo and Daily puzzles offline, or play nearby Co-op and Versus directly with another phone on the same Wi-Fi. No account is needed.")
                Text("Your progress", style = MaterialTheme.typography.titleSmall)
                Text("Puzzles, records, settings, and earned Collection items stay on this device. Compatible app updates normally retain them. For extra protection, choose Settings → Progress → Back up progress before updating or changing phones. Don't uninstall the app to update it.")
                Text("A progress backup does not include active nearby multiplayer rooms. There is no account-based cloud recovery.")
                Text("Nearby privacy", style = MaterialTheme.typography.titleSmall)
                Text("Nearby game information and chat travel over your local Wi-Fi without encryption. Play together on a network you trust.")
                Text("Getting the game", style = MaterialTheme.typography.titleSmall)
                Text("Use the official GridMates download page for new installations and updates. Your progress backup is separate from the game installer.")
            }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("Done") } }
    )
}
