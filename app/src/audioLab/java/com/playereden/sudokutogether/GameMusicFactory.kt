package com.playereden.sudokutogether

import android.content.Context

private fun Context.enginePrefs() = getSharedPreferences("startup_audio_engine", Context.MODE_PRIVATE)
// Freeze the selected backend for this process, including activity recreation.
private var processEngine: String? = null
// Instrumentation only; tests set/reset before launching an Activity.
internal var gameMusicEngineTestOverride: String? = null
private fun activeEngine(context: Context): String =
    gameMusicEngineTestOverride ?: processEngine ?: (if (context.enginePrefs().getString("next", "Media3") == "Media3") "Media3" else "MediaPlayer").also { processEngine = it }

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

