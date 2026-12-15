package com.playereden.sudokutogether

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.playereden.sudokutogether.core.Appearance
import com.playereden.sudokutogether.core.Achievements
import com.playereden.sudokutogether.core.MultiplayerProfileSummary

/** Shared identity presentation. Never infer remote accomplishments from appearance or race progress. */
@Composable internal fun MultiplayerProfileDialog(
    title: String, name: String, appearance: Appearance, status: String,
    roundProgress: String? = null, summary: MultiplayerProfileSummary? = null, close: () -> Unit
) {
    AlertDialog(onDismissRequest = close, title = { Text(title) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimalPortrait(appearance, Modifier.size(80.dp).clearAndSetSemantics {})
                Text(name, modifier = Modifier.fillMaxWidth(), color = Forest,
                    style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                    softWrap = true, maxLines = Int.MAX_VALUE)
                Text(status, color = Muted, textAlign = TextAlign.Center)
                roundProgress?.let { Text(it, color = Ink, textAlign = TextAlign.Center) }
                if (summary != null && summary.isValid()) {
                    Text("Accomplishments", color = Forest, fontWeight = FontWeight.SemiBold)
                    Text("Game counts reflect retained history. Earned rewards are preserved separately.",
                        color = Muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    for ((label, count) in listOf(
                        "Solo completed" to summary.soloSolved, "Daily completed" to summary.dailySolved,
                        "Co-op completed" to summary.coopSolved, "Versus wins" to summary.versusWins,
                        "Versus losses" to summary.versusLosses, "Versus draws" to summary.versusDraws,
                        "Achievements earned" to summary.achievements, "Cosmetics unlocked" to summary.cosmetics
                    )) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(label, color = Muted, modifier = Modifier.weight(1f))
                            Text(count.toString(), color = Forest, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (summary.featuredAchievementIds.isNotEmpty()) {
                        Text("Featured achievements", color = Forest, fontWeight = FontWeight.SemiBold)
                        val catalog = Achievements.progress(emptyList()).associateBy { it.id }
                        summary.featuredAchievementIds.forEach { id ->
                            catalog[id]?.let { medal ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GameIcon(achievementCategoryIcon(medal.category), Gold, Modifier.size(24.dp))
                                    Text(medal.title, color = Forest, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }, confirmButton = {
            TextButton(close, modifier = Modifier.heightIn(min = 48.dp)) { Text("Done") }
        })
}
