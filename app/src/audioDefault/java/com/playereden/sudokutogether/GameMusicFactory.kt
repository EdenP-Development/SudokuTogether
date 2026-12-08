package com.playereden.sudokutogether

import android.content.Context

internal fun createGameMusicPlayer(context: Context): GameMusicPlayer = PilotPlayer(context)
internal fun gameMusicEngineSelection(context: Context): GameMusicEngineSelection? = null
