package com.playereden.sudokutogether

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable internal fun AboutGame(onDismiss: () -> Unit) {
    var license by remember { mutableStateOf<FontNotice?>(null) }
    val selected = license
    if (selected != null) {
        FontNoticeDialog(selected) { license = null }
        return
    }
    AlertDialog(
        modifier = Modifier.testTag("about_gridmates"),
        onDismissRequest = onDismiss,
        title = { Text("About GridMates", color = Forest, fontFamily = FontFamily.Serif) },
        text = {
            val scroll = rememberScrollState()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (scroll.canScrollForward || scroll.canScrollBackward) Text("Scroll for progress, privacy, credits and download information",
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
                Text("Connected partners may also see a limited summary of your game accomplishments and selected featured achievements. Muting Quick Chat does not hide player-card information.")
                Text("Getting the game", style = MaterialTheme.typography.titleSmall)
                Text("Use the official GridMates download page for new installations and updates. Your progress backup is separate from the game installer.")
                HorizontalDivider()
                Text("Credits and licenses", style = MaterialTheme.typography.titleSmall)
                Text("Developed by Spudacus. Artwork created with ChatGPT assistance; soundtrack created with Suno. Game sound effects are synthesized in the app.")
                Text("Font licenses", style = MaterialTheme.typography.titleSmall)
                fontNotices.forEach { notice ->
                    TextButton(onClick = { license = notice }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(notice.title)
                    }
                }
                Text("Software licenses", style = MaterialTheme.typography.titleSmall)
                softwareNotices.forEach { notice ->
                    TextButton(onClick = { license = notice }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(notice.title)
                    }
                }
            }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("Done") } }
    )
}

private data class FontNotice(val title: String, val asset: String)

private val fontNotices = listOf(
    FontNotice("Original font collection", "font_licenses.txt"),
    FontNotice("Atkinson Hyperlegible Next", "licenses/fonts/atkinsonhyperlegiblenext/OFL.txt"),
    FontNotice("Courier Prime", "licenses/fonts/courierprime/OFL.txt"),
    FontNotice("Literata", "licenses/fonts/literata/OFL.txt"),
    FontNotice("Oswald", "licenses/fonts/oswald/OFL.txt")
)

private val softwareNotices = listOf(
    FontNotice("Software attribution", "licenses/software/attribution.txt"),
    FontNotice("Apache License 2.0", "licenses/software/apache-2.0.txt"),
    FontNotice("Kotlin and JSpecify licenses", "licenses/software/kotlin.txt"),
    FontNotice("Kotlin Coroutines license", "licenses/software/coroutines.txt"),
    FontNotice("Kotlin Serialization license", "licenses/software/serialization.txt"),
    FontNotice("JetBrains Annotations license", "licenses/software/annotations.txt")
)

@Composable private fun FontNoticeDialog(notice: FontNotice, onBack: () -> Unit) {
    val assets = LocalContext.current.assets
    val content = remember(assets, notice.asset) {
        runCatching { assets.open(notice.asset).bufferedReader(Charsets.UTF_8).use { it.readText() } }.getOrNull()
    }
    AlertDialog(
        modifier = Modifier.testTag("font_license_dialog"),
        onDismissRequest = onBack,
        title = { Text(notice.title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SelectionContainer {
                    Text(content ?: "This license could not be opened. Please report this issue.",
                        modifier = Modifier.testTag("font_license_text"),
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = { TextButton(onClick = onBack) { Text("Back to About") } }
    )
}
