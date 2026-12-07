package com.playereden.sudokutogether

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Functional fallback; no new art, artificial delay or fabricated percentage. */
@Composable
internal fun StartupLoadingSurface(failed: Boolean, onClose: () -> Unit) {
    Surface(Modifier.fillMaxSize().testTag("startup_loading").then(
        if (failed) Modifier else Modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).consume()
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { it.consume() }
                } while (event.changes.any { it.pressed })
            }
        }
    ), color = Cream) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("GridMates: Sudoku", color = Forest, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                if (failed) {
                    Text("Unable to load local progress. Close and reopen Sudoku to retry.", color = Forest, textAlign = TextAlign.Center)
                    Button(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) { Text("Close game") }
                } else {
                    CircularProgressIndicator(color = Forest, modifier = Modifier.size(32.dp))
                    Text("Preparing your puzzles…", color = Forest, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
