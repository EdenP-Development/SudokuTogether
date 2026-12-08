package com.playereden.sudokutogether

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener

private fun Context.enginePrefs() = getSharedPreferences("startup_audio_engine", Context.MODE_PRIVATE)
// Freeze the selected backend for this process, including activity recreation.
private var processEngine: String? = null
// Instrumentation only; tests set/reset before launching an Activity.
internal var gameMusicEngineTestOverride: String? = null
private fun activeEngine(context: Context): String =
    gameMusicEngineTestOverride ?: processEngine ?: (if (context.enginePrefs().getString("next", "MediaPlayer") == "Media3") "Media3" else "MediaPlayer").also { processEngine = it }

internal fun createGameMusicPlayer(context: Context): GameMusicPlayer {
    val engine = activeEngine(context)
    StartupMusicDiagnostics.record("game startup backend=$engine")
    return if (engine == "Media3") Media3GameMusicPlayer(context) else PilotPlayer(context)
}
internal fun gameMusicEngineSelection(context: Context): GameMusicEngineSelection {
    val active = activeEngine(context)
    return GameMusicEngineSelection(active, context.enginePrefs().getString("next", active) ?: active) { choice ->
        if (choice == "MediaPlayer" || choice == "Media3") context.enginePrefs().edit().putString("next", choice).commit()
    }
}

@OptIn(UnstableApi::class)
internal class Media3GameMusicPlayer(private val context: Context) : GameMusicPlayer {
    override var debugStarts = 0
        private set
    override var debugReleases = 0
        private set
    private val handler = Handler(Looper.getMainLooper())
    private var player: ExoPlayer? = null
    private var uri: Uri? = null
    private var resumeUri: Uri? = null
    private var resumeMs = 0L
    private var prepared = false
    private var activation = false
    private var started = false
    private var generation = 0
    private var level = .5f
    override fun trace(event: String) { StartupMusicDiagnostics.record("controller=${System.identityHashCode(this)} media3 $event") }
    override fun debugPositionMs(): Int? = player?.currentPosition?.coerceIn(0, Int.MAX_VALUE.toLong())?.toInt()
    override fun traceSample() { if (started) trace("sample pos=${debugPositionMs()} playing=${player?.isPlaying} buffered=${player?.bufferedPosition}") }
    override fun isActive(uri: Uri) = player != null && this.uri == uri
    override fun start(uri: Uri, volume: Float, looping: Boolean, onStarted: () -> Unit, onFinished: () -> Unit, onStopped: () -> Unit, activate: Boolean): Boolean {
        if (isActive(uri)) { if (activate) activatePrepared(); return true }
        if (resumeUri != uri) clearResumePosition()
        release()
        val id = generation
        this.uri = uri
        level = volume.coerceIn(0f, 1f)
        activation = activate
        trace("start request track=${if (uri.scheme == "file" && uri.path?.startsWith("/android_asset/soundtrack/") == true) uri.lastPathSegment else "private"} resume=$resumeMs")
        return try {
            val p = ExoPlayer.Builder(context).build()
            player = p
            p.setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_GAME).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
            p.volume = level
            p.repeatMode = if (looping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            p.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (generation != id) return
                    trace("state=$state buffered=${p.bufferedPosition}")
                    if (state == Player.STATE_READY && !prepared && !started) {
                        prepared = true
                        trace("silent preparation complete")
                        if (activation) p.play()
                    }
                    if (state == Player.STATE_ENDED) { stop(); onFinished() }
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (generation != id) return
                    trace("playing=$isPlaying")
                    if (isPlaying && !started) {
                        started = true
                        prepared = false
                        debugStarts++
                        clearResumePosition()
                        trace("actual start pos=${debugPositionMs()}")
                        onStarted()
                    }
                }
                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    if (generation != id) return
                    trace("playWhenReady=$playWhenReady reason=$reason")
                    if (!playWhenReady && activation && reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS) {
                        handler.post { if (generation == id) { stop(); onStopped() } }
                    }
                }
                override fun onPlayerError(error: PlaybackException) {
                    if (generation == id) { trace("error=${error.errorCodeName}"); handler.post { if (generation == id) { stop(); onStopped() } } }
                }
            })
            p.addAnalyticsListener(object : AnalyticsListener {
                override fun onAudioUnderrun(eventTime: AnalyticsListener.EventTime, bufferSize: Int, bufferSizeMs: Long, elapsedSinceLastFeedMs: Long) {
                    if (generation == id) trace("underrun buffer=$bufferSize bufferMs=$bufferSizeMs sinceFeedMs=$elapsedSinceLastFeedMs")
                }
                override fun onAudioPositionAdvancing(eventTime: AnalyticsListener.EventTime, playoutStartSystemTimeMs: Long) {
                    if (generation == id) trace("audio position advancing")
                }
            })
            val source = if (uri.scheme == "file" && uri.path?.startsWith("/android_asset/") == true)
                Uri.parse("asset:///" + uri.path!!.removePrefix("/android_asset/")) else uri
            p.setMediaItem(MediaItem.fromUri(source), if (resumeUri == uri) resumeMs else 0L)
            p.prepare()
            true
        } catch (e: Exception) { trace("setup failed=${e.javaClass.simpleName}"); stop(); false }
    }
    override fun activatePrepared() { activation = true; if (prepared) player?.play() }
    override fun debugOrRuntimePrepared() = prepared
    override fun debugPrepared() = prepared
    override fun volume(value: Float) { level = value.coerceIn(0f, 1f); player?.volume = level }
    override fun clearResumePosition() { resumeUri = null; resumeMs = 0 }
    override fun suspendForLifecycle() {
        if (started) { resumeUri = uri; resumeMs = player?.currentPosition?.coerceAtLeast(0L) ?: 0L }
        release()
    }
    override fun stop() { clearResumePosition(); release() }
    private fun release() {
        generation++
        handler.removeCallbacksAndMessages(null)
        val previous = player
        player = null
        uri = null
        prepared = false
        activation = false
        started = false
        if (previous != null) { debugReleases++; trace("release"); runCatching { previous.release() } }
    }
}
