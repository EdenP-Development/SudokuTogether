package com.playereden.sudokutogether

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.content.ClipData
import android.content.ClipboardManager
import kotlinx.coroutines.delay
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Soundtrack controller with private import restricted to developer review. Device-local preferences, no progress-save changes.
 * Activity-level owner keeps music playing between screens. Bundled music resumes only in foreground.
 */
@Composable internal fun rememberPrivateMusicPilot(enabled: Boolean, allowPrivateImport: Boolean = BuildConfig.DEBUG, prewarm: Boolean = false): @Composable () -> Unit {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val player = remember(context) { createGameMusicPlayer(context) }
    val engineSelection = remember(context) { gameMusicEngineSelection(context) }
    DisposableEffect(player) {
        if (BuildConfig.DEBUG) { StartupMusicDiagnostics.player = player; player.trace("controller attached") }
        onDispose { if (BuildConfig.DEBUG && StartupMusicDiagnostics.player === player) StartupMusicDiagnostics.player = null }
    }
    val bundled = remember(context) {
        listOf("The Final Piece", "Library Puzzle", "Warm Puzzle Time", "Sunny Sunday Puzzle",
            "Thoughtful Discovery", "Evening Puzzle").mapIndexedNotNull { i, name ->
            val path = "soundtrack/track_%02d.m4a".format(java.util.Locale.ROOT, i + 1)
            if (runCatching { context.assets.openFd(path).use { } }.isSuccess)
                Uri.parse("file:///android_asset/$path") to name else null
        }.toMap()
    }
    var tracks by remember { mutableStateOf(bundled.keys.toList()) }
    var titles by remember { mutableStateOf(bundled) }
    var expanded by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var preparing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf(if (bundled.isEmpty()) { if (allowPrivateImport) "Choose the soundtrack files." else "Soundtrack unavailable." } else "Soundtrack ready.") }
    val preferences = remember(context) { context.getSharedPreferences("gridmates_music", Context.MODE_PRIVATE) }
    var volume by remember { mutableStateOf(normalizeMusicVolume(
        runCatching { preferences.getFloat("volume", .50f) }.getOrDefault(.50f))) }
    var musicEnabled by remember { mutableStateOf(
        runCatching { preferences.getBoolean("enabled", true) }.getOrDefault(true)) }
    fun setMusicEnabled(value: Boolean) {
        musicEnabled = value
        preferences.edit().putBoolean("enabled", value).apply()
    }
    var foreground by remember { mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    var interrupted by remember { mutableStateOf(false) }
    var order by remember {
        val main = bundled.entries.firstOrNull { it.value == "Warm Puzzle Time" }?.key
        mutableStateOf(listOfNotNull(main) + bundled.keys.filter { it != main }.shuffled())
    }
    var index by remember {
        val saved = runCatching { preferences.getString("last_track", null) }.getOrNull()
        mutableIntStateOf(restoredTrackIndex(order.map { it.toString() }, saved))
    }
    fun selectTrack(position: Int) {
        if (order.isEmpty()) return
        val nextIndex = position.mod(order.size)
        if (nextIndex != index) player.clearResumePosition()
        index = nextIndex
        if (order[index] in bundled) preferences.edit().putString("last_track", order[index].toString()).apply()
    }
    fun title(uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }
    }.getOrNull()?.substringBeforeLast('.') ?: "Track"
    val latestEnabled by rememberUpdatedState(enabled)
    val latestForeground by rememberUpdatedState(foreground)
    fun playAt(position: Int, silent: Boolean = false) {
        player.trace("play request enabled=$enabled music=$musicEnabled foreground=$foreground")
        if ((!latestEnabled && !silent) || !musicEnabled || order.isEmpty() || !lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
        selectTrack(position)
        val selected = order[index]
        if (player.isActive(selected)) {
            if (!silent) player.activatePrepared()
            return
        }
        playing = false
        preparing = true
        message = "Preparing music…"
        val accepted = player.start(selected, volume, looping = order.size == 1,
            onStarted = { preparing = false; playing = true; message = "Playing" },
            onFinished = { preparing = false; playing = false; message = "Music stopped."; if (latestEnabled && latestForeground) playAt(index + 1) },
            onStopped = { interrupted = true; preparing = false; playing = false; message = "Music interrupted. Tap Play to retry." }, activate = !silent)
        if (!accepted) {
            preparing = false
            interrupted = true
            message = "Unable to play this track."
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { selected ->
        if (allowPrivateImport && selected.isNotEmpty()) {
            player.stop()
            preparing = false
            playing = false
            tracks = selected.distinct()
            titles = tracks.associateWith { title(it) }
            val main = tracks.firstOrNull { titles[it]?.replace('_', ' ')?.contains("Warm Puzzle Time", ignoreCase = true) == true }
            order = listOfNotNull(main) + tracks.filter { it != main }.shuffled()
            index = 0
            message = "${tracks.size} tracks ready."
        }
    }
    DisposableEffect(lifecycle, player) {
        val observer = LifecycleEventObserver { _, event ->
            player.trace("lifecycle $event")
            if (event == Lifecycle.Event.ON_RESUME) foreground = true
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                foreground = false
                player.suspendForLifecycle()
                preparing = false
                playing = false
                if (!interrupted && order.isNotEmpty()) message = "Music stopped."
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); player.stop() }
    }
    LaunchedEffect(enabled, foreground, musicEnabled, prewarm) {
        player.trace("gate enabled=$enabled foreground=$foreground music=$musicEnabled")
        if (!foreground || !musicEnabled || (!enabled && !prewarm)) {
            if (!musicEnabled || (!enabled && !prewarm)) player.stop() else player.suspendForLifecycle()
            preparing = false
            playing = false
            if (!interrupted && order.isNotEmpty()) message = "Music stopped."
        } else if (bundled.isNotEmpty() && !playing && !interrupted) {
            if (enabled) playAt(index)
            else if (!preparing) playAt(index, silent = true)
        }
    }
    // Optional audio never blocks game handoff. Bound a stuck asynchronous prepare.
    LaunchedEffect(preparing, foreground) {
        if (preparing && foreground) {
            delay(8000)
            if (preparing && !player.debugOrRuntimePrepared()) {
                player.trace("preparation timeout; continuing without music")
                player.stop()
                preparing = false
                playing = false
                interrupted = true
                message = "Music preparation timed out. Tap Play to retry."
            }
        }
    }
    LaunchedEffect(player) {
        if (BuildConfig.DEBUG) repeat(80) {
            delay(250)
            player.traceSample()
        }
    }
    return {
        GamePanel(Modifier.fillMaxWidth()) {
            SectionTitle("The Music Corner")
            if (engineSelection != null) {
                var nextEngine by remember { mutableStateOf(engineSelection.selected) }
                Text("Startup QA engine: ${engineSelection.active}", color = Forest)
                TextButton(onClick = {
                    nextEngine = if (nextEngine == "MediaPlayer") "Media3" else "MediaPlayer"
                    engineSelection.save(nextEngine)
                }) { Text("Next launch: $nextEngine (tap to change)") }
                Text("Force-stop this QA app and reopen to apply. No live engine swap.", color = Muted)
            }
            if (BuildConfig.DEBUG) {
                var copied by remember { mutableStateOf(false) }
                TextButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Startup audio trace", StartupMusicDiagnostics.report()))
                    copied = true
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(if (copied) "Copy startup audio trace again" else "Copy startup audio trace")
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Background music", modifier = Modifier.weight(1f), color = Forest)
                Switch(checked = musicEnabled, enabled = enabled, colors = gameSwitchColors(), onCheckedChange = { value ->
                    interrupted = false
                    setMusicEnabled(value)
                    if (value && order.isNotEmpty() && bundled.isEmpty()) playAt(index)
                    else if (!value) { player.stop(); preparing = false; playing = false; message = "Music stopped." }
                })
            }
            Text("Good puzzles. Good company.", color = Muted, style = MaterialTheme.typography.bodySmall)
            if (order.isEmpty()) {
                Text(if (allowPrivateImport) "Choose the soundtrack files to begin." else "Soundtrack unavailable.", color = Muted, style = MaterialTheme.typography.bodySmall)
            } else {
                Text(titles[order[index]] ?: "Track", color = Forest, style = MaterialTheme.typography.titleMedium)
                Text("Track ${index + 1} of ${order.size} · ${if (playing) "Playing" else if (preparing) "Preparing" else if (interrupted) "Interrupted" else "Stopped"}",
                    color = Muted, style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { if (playing || preparing) playAt(index - 1) else selectTrack(index - 1) },
                        enabled = enabled && order.size > 1, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Previous") }
                    Button(onClick = {
                        if (playing || preparing) { setMusicEnabled(false); player.stop(); preparing = false; playing = false; message = "Music stopped." }
                        else { interrupted = false; setMusicEnabled(true); playAt(index) }
                    }, enabled = enabled, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text(if (playing || preparing) "Stop" else "Play") }
                    TextButton(onClick = { if (playing || preparing) playAt(index + 1) else selectTrack(index + 1) },
                        enabled = enabled && order.size > 1, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Next") }
                }
                Text("Music volume: ${(volume * 100).toInt()}%", color = Forest)
                Slider(value = volume, onValueChange = { volume = normalizeMusicVolume(it); player.volume(volume) },
                    onValueChangeFinished = { preferences.edit().putFloat("volume", volume).apply() }, enabled = enabled)
                TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(if (expanded) "Hide soundtrack" else "View soundtrack (${order.size})")
                }
                if (expanded) order.forEachIndexed { position, track ->
                    SoundtrackChoice(titles[track] ?: "Track", position == index, enabled) {
                        interrupted = false; setMusicEnabled(true); playAt(position)
                    }
                }
            }
            if (showMusicStatusDetail(order.isNotEmpty(), message)) {
                Text(message, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            if (allowPrivateImport && bundled.isEmpty()) OutlinedButton(onClick = { player.stop(); preparing = false; playing = false; picker.launch(arrayOf("audio/*")) },
                enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (order.isEmpty()) "Choose soundtrack" else "Change test files")
            }
        }
    }
}

/** Selection indicates the current track, not necessarily active playback. */
@Composable internal fun SoundtrackChoice(title: String, current: Boolean, enabled: Boolean, choose: () -> Unit) {
    OutlinedButton(onClick = choose, enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .testTag("soundtrack_choice").semantics { selected = current },
        border = BorderStroke(if (current) 1.5.dp else 1.dp, if (current) Forest else Rule),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (current) GreenTint else Paper,
            contentColor = Forest)) {
        if (current) {
            GameIcon(GameSymbol.CHECK, Forest, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(title)
    }
}

// Test observer only; cleared on composition disposal.
internal object StartupMusicDiagnostics {
    internal var player: GameMusicPlayer? = null
    private val origin = SystemClock.elapsedRealtime()
    private val events = ArrayDeque<String>()
    @Synchronized fun record(event: String) {
        if (!BuildConfig.DEBUG) return
        if (events.size >= 240) events.removeFirst()
        events.addLast("+${SystemClock.elapsedRealtime() - origin}ms $event")
    }
    @Synchronized fun report(): String = "GridMates startup audio QA (local trace)\n" + events.joinToString("\n")
}

internal data class GameMusicEngineSelection(val active: String, val selected: String, val save: (String) -> Unit)

internal interface GameMusicPlayer {
    val debugStarts: Int
    val debugReleases: Int
    fun debugPositionMs(): Int?
    fun trace(event: String)
    fun traceSample()
    fun isActive(uri: Uri): Boolean
    fun start(uri: Uri, volume: Float, looping: Boolean, onStarted: () -> Unit, onFinished: () -> Unit, onStopped: () -> Unit, activate: Boolean = true): Boolean
    fun activatePrepared()
    fun debugOrRuntimePrepared(): Boolean
    fun debugPrepared(): Boolean
    fun volume(value: Float)
    fun clearResumePosition()
    fun suspendForLifecycle()
    fun stop()
}

internal class PilotPlayer(private val context: Context) : GameMusicPlayer {
    // Debug-only diagnostics; no persistence, identifiers or production logging.
    override var debugStarts = 0
        private set
    override var debugReleases = 0
        private set
    override fun debugPositionMs(): Int? = if (BuildConfig.DEBUG) runCatching { media?.currentPosition }.getOrNull() else null
    private val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var media: MediaPlayer? = null
    private var activeUri: Uri? = null
    private var resumeUri: Uri? = null
    private var resumePositionMs = 0
    private var hasStarted = false
    private var preparedToStart: (() -> Unit)? = null
    private var activationRequested = false
    private val traceId = System.identityHashCode(this)
    override fun trace(event: String) { if (BuildConfig.DEBUG) StartupMusicDiagnostics.record("controller=$traceId $event") }
    override fun traceSample() { if (BuildConfig.DEBUG && media != null && hasStarted) trace("sample pos=${debugPositionMs()} playing=${runCatching { media?.isPlaying }.getOrNull()}") }
    private var focus: AudioFocusRequest? = null
    private var callback: (() -> Unit)? = null
    private var level = .50f
    private val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private val listener = AudioManager.OnAudioFocusChangeListener { change ->
        trace("focus change=$change")
        if (change < 0) {
            val notify = callback
            stop()
            notify?.invoke()
        }
    }

    override fun isActive(uri: Uri): Boolean = media != null && activeUri == uri

    @Suppress("DEPRECATION")
    override fun start(uri: Uri, volume: Float, looping: Boolean, onStarted: () -> Unit, onFinished: () -> Unit, onStopped: () -> Unit, activate: Boolean): Boolean {
        trace("start request track=${if (uri.scheme == "file" && uri.path?.startsWith("/android_asset/soundtrack/") == true) uri.lastPathSegment else "private"} resume=$resumePositionMs")
        if (media != null && activeUri == uri) {
            if (activate) activatePrepared()
            return true
        }
        if (resumeUri != uri) clearResumePosition()
        releasePlayer()
        level = volume
        callback = onStopped
        activationRequested = activate
        return try {
            val next = MediaPlayer()
            media = next
            trace("media created")
            activeUri = uri
            next.setAudioAttributes(attributes)
            if (uri.scheme == "file" && uri.path?.startsWith("/android_asset/") == true) {
                context.assets.openFd(uri.path!!.removePrefix("/android_asset/")).use {
                    next.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
            } else next.setDataSource(context, uri)
            next.isLooping = looping
            next.setOnCompletionListener { if (media === it) { trace("completion"); stop(); onFinished() } }
            if (BuildConfig.DEBUG) next.setOnInfoListener { _, what, extra -> trace("media info=$what extra=$extra"); false }
            fun begin(prepared: MediaPlayer) {
                if (media !== prepared || hasStarted) return
                try {
                    val granted = if (Build.VERSION.SDK_INT >= 26) {
                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attributes).setOnAudioFocusChangeListener(listener).build()
                focus = request
                manager.requestAudioFocus(request)
            } else manager.requestAudioFocus(listener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
            trace("focus result=$granted")
            if (granted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) { fail(prepared); return }
                    prepared.setVolume(level, level)
                    prepared.start()
                    hasStarted = true
                    trace("actual start pos=${debugPositionMs()}")
                    clearResumePosition()
                    if (BuildConfig.DEBUG) debugStarts++
                    onStarted()
                } catch (_: Exception) { fail(prepared) }
            }
            fun ready(prepared: MediaPlayer) {
                if (media !== prepared) return
                preparedToStart = { begin(prepared) }
                trace("silent preparation complete")
                if (activationRequested) activatePrepared()
            }
            next.setOnPreparedListener {
                if (media === it) {
                    try {
                        val target = if (resumeUri == uri) resumePositionMs else 0
                        trace("prepared target=$target duration=${it.duration}")
                        if (target > 0 && target < it.duration) {
                            it.setOnSeekCompleteListener { sought -> trace("seek complete"); ready(sought) }
                            it.seekTo(target.toLong(), MediaPlayer.SEEK_CLOSEST)
                        } else ready(it)
                    } catch (_: Exception) { fail(it) }
                }
            }
            next.setOnErrorListener { failed, what, extra -> trace("media error=$what extra=$extra"); fail(failed); true }
            next.prepareAsync()
            true
        } catch (_: Exception) { stop(); false }
    }

    /** Preparation does not request focus or start playback until explicitly activated. */
    override fun activatePrepared() {
        activationRequested = true
        val begin = preparedToStart ?: return
        preparedToStart = null
        begin()
    }

    override fun debugOrRuntimePrepared(): Boolean = preparedToStart != null
    override fun debugPrepared(): Boolean = BuildConfig.DEBUG && debugOrRuntimePrepared()

    private fun fail(failed: MediaPlayer) {
        if (media !== failed) return
        val notify = callback
        stop()
        notify?.invoke()
    }

    override fun volume(value: Float) {
        level = value.coerceIn(0f, 1f)
        runCatching { media?.setVolume(level, level) }
    }

    override fun clearResumePosition() {
        resumeUri = null
        resumePositionMs = 0
    }

    // A temporary lifecycle interruption retains only in-memory track position.
    // Repeated pause/stop events must not erase an already captured position.
    override fun suspendForLifecycle() {
        trace("suspend pos=${debugPositionMs()}")
        val previous = media
        if (previous != null && hasStarted) {
            val position = runCatching { previous.currentPosition }.getOrDefault(0)
            resumeUri = activeUri
            resumePositionMs = position.coerceAtLeast(0)
        }
        releasePlayer()
    }

    override fun stop() {
        trace("stop pos=${debugPositionMs()}")
        clearResumePosition()
        releasePlayer()
    }

    @Suppress("DEPRECATION")
    private fun releasePlayer() {
        val previous = media
        if (previous != null) trace("release pos=${debugPositionMs()}")
        hasStarted = false
        preparedToStart = null
        activationRequested = false
        if (BuildConfig.DEBUG && previous != null) debugReleases++
        media = null
        activeUri = null
        callback = null
        runCatching { previous?.release() }
        if (Build.VERSION.SDK_INT >= 26) {
            focus?.let { runCatching { manager.abandonAudioFocusRequest(it) } }
            focus = null
        } else runCatching { manager.abandonAudioFocus(listener) }
    }
}

internal fun normalizeMusicVolume(value: Float): Float = if (value.isFinite()) value.coerceIn(0f, 1f) else .50f

internal fun restoredTrackIndex(tracks: List<String>, saved: String?): Int = tracks.indexOf(saved).coerceAtLeast(0)

/** Keep actionable errors and interruption guidance; ordinary status is already beside the track count. */
internal fun showMusicStatusDetail(hasTracks: Boolean, message: String): Boolean =
    message !in setOf("Playing", "Preparing music…", "Music stopped.", "Soundtrack ready.",
        "Choose the soundtrack files.", "Soundtrack unavailable.") &&
        !(hasTracks && message.endsWith(" tracks ready."))
