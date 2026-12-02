package com.playereden.sudokutogether

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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

/** Shared identity presentation. Never infer remote accomplishments from appearance or race progress. */
@Composable internal fun MultiplayerProfileDialog(
    title: String, name: String, appearance: Appearance, status: String,
    roundProgress: String? = null, close: () -> Unit
) {
    AlertDialog(onDismissRequest = close, title = { Text(title) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimalPortrait(appearance, Modifier.size(80.dp).clearAndSetSemantics {})
                Text(name, color = Forest, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Text(status, color = Muted, textAlign = TextAlign.Center)
                roundProgress?.let { Text(it, color = Ink, textAlign = TextAlign.Center) }
            }
        }, confirmButton = {
            TextButton(close, modifier = Modifier.heightIn(min = 48.dp)) { Text("Done") }
        })
}
