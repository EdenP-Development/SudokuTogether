package com.playereden.sudokutogether

import android.content.Context

internal fun createGameMusicPlayer(context: Context): GameMusicPlayer = Media3GameMusicPlayer(context)
internal fun gameMusicEngineSelection(context: Context): GameMusicEngineSelection? = null
