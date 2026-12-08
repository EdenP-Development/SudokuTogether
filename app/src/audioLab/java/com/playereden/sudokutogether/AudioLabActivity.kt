package com.playereden.sudokutogether

import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener

/** Isolated debug experiment. No game progress, network sources or telemetry. */
@OptIn(UnstableApi::class)
class AudioLabActivity : ComponentActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private val prefs by lazy { getSharedPreferences("audio_lab", MODE_PRIVATE) }
    private val origin = SystemClock.elapsedRealtime()
    private val events = ArrayDeque<String>()
    private var legacy: PilotPlayer? = null
    private var exo: ExoPlayer? = null
    private var generation = 0
    private var foreground = false
    private var launchAutoplayConsumed = false
    private lateinit var status: TextView
    private lateinit var backend: RadioGroup
    private lateinit var auto: CheckBox
    private lateinit var prepareOnly: CheckBox
    private val legacyId = android.view.View.generateViewId()
    private val media3Id = android.view.View.generateViewId()
    private val track = "soundtrack/track_03.m4a"
    private fun record(message: String) {
        if (events.size >= 180) events.removeFirst()
        events.addLast("+${SystemClock.elapsedRealtime() - origin}ms $message")
        status.text = events.takeLast(12).joinToString("\n")
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        fun label(text: String) = TextView(this).apply { this.text = text; textSize = 16f; layout.addView(this) }
        fun button(text: String, action: () -> Unit) = Button(this).apply { this.text = text; setOnClickListener { action() }; layout.addView(this) }
        label("Audio comparison • Warm Puzzle Time • 50% volume")
        label("Standalone test; use the same output route. Select engine, optionally enable autoplay, then close and relaunch this lab. Autoplay defaults off.")
        backend = RadioGroup(this).apply {
            addView(RadioButton(this@AudioLabActivity).apply { id = legacyId; text = "Android MediaPlayer" })
            addView(RadioButton(this@AudioLabActivity).apply { id = media3Id; text = "Media3 / ExoPlayer 1.8.0" })
            check(if (prefs.getBoolean("exo", false)) media3Id else legacyId)
            layout.addView(this)
        }
        auto = CheckBox(this).apply { text = "Autoplay next launch"; isChecked = prefs.getBoolean("auto", false); layout.addView(this) }
        prepareOnly = CheckBox(this).apply { text = "Prepare silently; activate with Play"; layout.addView(this) }
        status = TextView(this).apply { textSize = 12f }
        backend.setOnCheckedChangeListener { _, checked ->
            release(); prefs.edit().putBoolean("exo", checked == media3Id).apply()
            record("backend selected; stopped")
        }
        auto.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("auto", checked).apply() }
        button("Prepare / start") { begin(!prepareOnly.isChecked) }
        button("Play prepared track") {
            if (foreground) { legacy?.activatePrepared(); exo?.play(); record("explicit activation") }
        }
        button("Stop") { release(); record("stopped") }
        button("Copy comparison trace") {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Audio comparison", events.joinToString("\n") +
                "\n--- MediaPlayer local diagnostics ---\n" + StartupMusicDiagnostics.report()))
        }
        layout.addView(status)
        setContentView(ScrollView(this).apply { addView(layout) })
        record("lab created SDK=${android.os.Build.VERSION.SDK_INT}; track03; volume=.50")
    }
    private fun begin(activate: Boolean) {
        if (!foreground) return
        release()
        val id = generation
        record("begin backend=${if (backend.checkedRadioButtonId == media3Id) "Media3" else "MediaPlayer"} activate=$activate")
        if (backend.checkedRadioButtonId == media3Id) {
            try {
                val p = ExoPlayer.Builder(this).build()
                exo = p
                p.setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_GAME).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), true)
                p.volume = .50f
                p.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (generation == id) record("media3 state=$state buffered=${p.bufferedPosition}")
                    }
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (generation == id) record("media3 playing=$isPlaying")
                    }
                    override fun onPlayerError(error: PlaybackException) {
                        if (generation == id) record("media3 error=${error.errorCodeName}")
                    }
                })
                p.addAnalyticsListener(object : AnalyticsListener {
                    override fun onAudioUnderrun(eventTime: AnalyticsListener.EventTime, bufferSize: Int, bufferSizeMs: Long, elapsedSinceLastFeedMs: Long) {
                        if (generation == id) record("media3 underrun buffer=$bufferSize bufferMs=$bufferSizeMs sinceFeedMs=$elapsedSinceLastFeedMs")
                    }
                    override fun onAudioPositionAdvancing(eventTime: AnalyticsListener.EventTime, playoutStartSystemTimeMs: Long) {
                        if (generation == id) record("media3 audio position advancing")
                    }
                })
                p.setMediaItem(MediaItem.fromUri("asset:///$track"))
                p.prepare()
                if (activate) p.play()
            } catch (e: Exception) { release(); record("media3 setup failed: ${e.javaClass.simpleName}") }
        } else {
            val p = PilotPlayer(this)
            legacy = p
            if (!p.start(Uri.parse("file:///android_asset/$track"), .50f, false,
                    { if (generation == id) record("legacy started") },
                    { if (generation == id) record("legacy completed") },
                    { if (generation == id) record("legacy stopped/error") }, activate)) {
                record("legacy setup failed")
            }
        }
        sample(id, 80)
    }
    private fun sample(id: Int, remaining: Int) {
        if (generation != id || remaining <= 0 || !foreground) return
        legacy?.let { record("legacy pos=${it.debugPositionMs()} prepared=${it.debugPrepared()} starts=${it.debugStarts}"); it.traceSample() }
        exo?.let { record("media3 pos=${it.currentPosition} buffered=${it.bufferedPosition} playing=${it.isPlaying}") }
        handler.postDelayed({ sample(id, remaining - 1) }, 250)
    }
    internal fun testSelectEngine(media3: Boolean) { backend.check(if (media3) media3Id else legacyId) }
    internal fun testPrepare() = begin(false)
    internal fun testActivate() { if (foreground) { legacy?.activatePrepared(); exo?.play() } }
    internal fun testPrepared(): Boolean = legacy?.debugPrepared() == true || exo?.playbackState == Player.STATE_READY
    internal fun testPosition(): Long? = legacy?.debugPositionMs()?.toLong() ?: exo?.currentPosition
    internal fun testReleased(): Boolean = legacy == null && exo == null
    private fun release() {
        generation++
        handler.removeCallbacksAndMessages(null)
        legacy?.stop(); legacy = null
        exo?.release(); exo = null
    }
    override fun onResume() {
        super.onResume()
        foreground = true
        if (!launchAutoplayConsumed) {
            launchAutoplayConsumed = true
            if (prefs.getBoolean("auto", false)) handler.post { if (foreground) begin(true) }
        }
    }
    override fun onPause() {
        foreground = false
        release()
        super.onPause()
    }
    override fun onDestroy() { release(); super.onDestroy() }
}
