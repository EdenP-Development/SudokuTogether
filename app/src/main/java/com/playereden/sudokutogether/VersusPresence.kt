package com.playereden.sudokutogether

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playereden.sudokutogether.core.GUEST
import com.playereden.sudokutogether.core.HOST
import com.playereden.sudokutogether.core.Snapshot

@Composable internal fun VersusPresence(state: GameUiState, snapshot: Snapshot, reconnect: () -> Unit) {
    val presence = versusPresenceState(snapshot, state.role, state.status, state.connected)
    key(snapshot.sessionId, snapshot.epoch) {
        Column(
            Modifier.widthIn(max = 456.dp).fillMaxWidth().testTag("versus_presence"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                presence.phase.label, color = Forest, fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp, lineHeight = 16.sp,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            presence.statusDetail?.let { detail ->
                Text(detail, color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
            }
            CompactVersusLanes(presence)
            if (state.role == GUEST && !state.connected) {
                TextButton(
                    onClick = reconnect, enabled = !state.busy,
                    modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).testTag("versus_reconnect")
                ) { Text("Reconnect") }
            }
        }
    }
}

@Composable internal fun VersusResults(state: GameUiState, snapshot: Snapshot, nextRace: () -> Unit, reconnect: () -> Unit) {
    val presence = versusPresenceState(snapshot, state.role, state.status, state.connected)
    GamePanel(Modifier.widthIn(max = 440.dp).fillMaxWidth(), color = GoldTint, padding = 12.dp) {
        Eyebrow("Race complete")
        SectionTitle(if (snapshot.winner == state.role) "Victory!" else "Your rival won",
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        VersusLanes(presence)
        CompletionRewardPanel(state, snapshot)
        when {
            state.role == HOST -> {
                if (!state.status.guestActive) {
                    Text("Waiting for your rival to return.", color = Muted, fontSize = 12.sp)
                }
                GamePrimaryButton(if (state.busy) "Opening race…" else "Next race", nextRace, state.canRematch)
            }
            !state.connected -> GamePrimaryButton("Reconnect", reconnect, !state.busy)
            else -> Text(
                if (state.status.hostActive) "Your host can start another race." else "Waiting for your host to return.",
                color = Muted, fontSize = 12.sp
            )
        }
    }
}

/** Active race: portraits and existing aggregate counts, never opponent cells. */
@Composable private fun CompactVersusLanes(presence: VersusPresenceState) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CompactVersusLane("You", presence.self, presence.target, Forest, false,
            Modifier.weight(1f).testTag("versus_you"))
        Text("VS", color = Forest, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("versus_center"))
        CompactVersusLane("Rival", presence.rival, presence.target, Gold,
            presence.phase == VersusPhase.LIVE, Modifier.weight(1f).testTag("versus_rival"))
    }
}

@Composable private fun CompactVersusLane(
    label: String, player: VersusPlayer?, target: Int, accent: Color,
    animate: Boolean, modifier: Modifier
) {
    var open by remember(player?.name) { mutableStateOf(false) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        IconButton(onClick = { open = true }, enabled = player != null,
            modifier = Modifier.size(48.dp).testTag("versus_portrait_" + label.lowercase()).semantics {
                contentDescription = if (player == null) "Open seat" else "View $label profile: ${player.name}"
            }) {
            Box(Modifier.size(40.dp).background(if (label == "You") GreenTint else GoldTint, CircleShape),
                contentAlignment = Alignment.Center) {
                if (player != null) AnimalPortrait(player.appearance, Modifier.size(36.dp).clearAndSetSemantics {})
                else GameIcon(GameSymbol.PERSON, Muted, Modifier.size(22.dp))
            }
        }
        Text(if (player == null) "Open seat" else label, color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
        if (player != null) {
            Text("${player.filled} of $target filled", color = Ink, fontSize = 11.sp, lineHeight = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        val fraction = if (player == null || target == 0) 0f else (player.filled.toFloat() / target).coerceIn(0f, 1f)
        val fill = if (animate) animateFloatAsState(fraction, tween(200), label = "Rival progress").value else fraction
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Rule)) {
            if (fill > 0f) Box(Modifier.fillMaxWidth(fill).fillMaxHeight().background(accent))
        }
    }
    if (open && player != null) AlertDialog(onDismissRequest = { open = false },
        title = { Text("Player profile") },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimalPortrait(player.appearance, Modifier.size(80.dp).clearAndSetSemantics {})
                Text(player.name, color = Forest, fontWeight = FontWeight.SemiBold)
                Text(label, color = Muted)
                Text("${player.filled} of $target filled", color = Ink)
            }
        }, confirmButton = { TextButton({ open = false }) { Text("Done") } })
}

@Composable private fun VersusLanes(presence: VersusPresenceState) {
    val stacked = LocalDensity.current.fontScale > 1.3f
    if (stacked) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            VersusLane("You", presence.self, presence.target, Forest, GreenTint, false,
                Modifier.fillMaxWidth().testTag("versus_you"), fullName = true)
            VersusLane("Rival", presence.rival, presence.target, Gold, GoldTint,
                presence.phase == VersusPhase.LIVE, Modifier.fillMaxWidth().testTag("versus_rival"), fullName = true)
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VersusLane("You", presence.self, presence.target, Forest, GreenTint, false,
                Modifier.weight(1f).testTag("versus_you"))
            VersusLane("Rival", presence.rival, presence.target, Gold, GoldTint,
                presence.phase == VersusPhase.LIVE, Modifier.weight(1f).testTag("versus_rival"))
        }
    }
}

@Composable private fun VersusLane(
    label: String,
    player: VersusPlayer?,
    target: Int,
    accent: Color,
    tint: Color,
    animate: Boolean,
    modifier: Modifier,
    fullName: Boolean = false
) {
    Surface(
        modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(14.dp), color = if (player == null) Paper else tint,
        border = BorderStroke(1.dp, Rule)
    ) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Reserve the narrow portrait row for the role label. Put the full
            // player name beneath it so a trailing emoji does not end up alone
            // on a second line on an ordinary phone-width Versus card.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (player != null) {
                    AnimalPortrait(player.appearance, Modifier.size(32.dp).clearAndSetSemantics {})
                } else {
                    Box(Modifier.size(32.dp).background(Cream, CircleShape), contentAlignment = Alignment.Center) {
                        GameIcon(GameSymbol.PERSON, Muted, Modifier.size(18.dp))
                    }
                }
                Text(label, color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
            }
            Text(player?.name ?: "Open seat", modifier = Modifier.fillMaxWidth(),
                color = Ink, fontSize = 13.sp, lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold, maxLines = if (fullName) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis)
            Text(
                if (player == null) "Join over Wi-Fi" else "${player.filled} of $target filled",
                color = Ink, fontSize = 11.sp, lineHeight = 14.sp
            )
            val fraction = if (player == null || target == 0) 0f else player.filled.toFloat() / target
            val fill = if (animate) animateFloatAsState(fraction, tween(200), label = "Rival progress").value else fraction
            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Rule)) {
                if (fill > 0f) Box(Modifier.fillMaxWidth(fill).fillMaxHeight().background(accent))
            }
        }
    }
}
