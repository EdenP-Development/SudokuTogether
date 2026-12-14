package com.playereden.sudokutogether

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization

internal data class GiftFeedback(val message: String, val success: Boolean)

@Composable internal fun GiftRedeemSettings(feedback: GiftFeedback?, enabled: Boolean, redeem: (String) -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    GamePanel(Modifier.fillMaxWidth()) {
        SectionTitle("Gifts")
        Text("Have a gift code? Unlock special Collection items here.", color = Muted)
        OutlinedTextField(
            value = code, onValueChange = { code = it.take(80) },
            label = { Text("Gift code") }, singleLine = true, enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth().testTag("gift_code_input")
        )
        OutlinedButton(onClick = { redeem(code) }, enabled = enabled && code.isNotBlank(),
            modifier = Modifier.fillMaxWidth().testTag("gift_redeem_button")) { Text("Redeem code") }
        feedback?.let { Notice(it.message, success = it.success) }
    }
}
