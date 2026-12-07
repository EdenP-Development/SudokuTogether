package com.playereden.sudokutogether

/** One-shot model initialization result, independent of later gameplay operations. */
internal enum class StartupReadiness { LOADING, READY, RECOVERY, FAILED }

internal fun startupCanShowGame(brandingFinished: Boolean, readiness: StartupReadiness): Boolean =
    brandingFinished && readiness in setOf(StartupReadiness.READY, StartupReadiness.RECOVERY)

internal fun startupCanPlayMusic(brandingFinished: Boolean, readiness: StartupReadiness, backupBlocked: Boolean): Boolean =
    brandingFinished && readiness == StartupReadiness.READY && !backupBlocked

/** Instrumentation-only presentation seam; never modifies storage or initialization work. */
internal object StartupReadinessTestControl {
    val override = androidx.compose.runtime.mutableStateOf<StartupReadiness?>(null)
}
