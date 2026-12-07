package com.playereden.sudokutogether

import org.junit.Assert.*
import org.junit.Test

class StartupReadinessTest {
    @Test fun allReadinessCombinationsRespectPresentationAndRecovery() {
        for (branding in listOf(false, true)) {
            for (state in StartupReadiness.entries) {
                for (blocked in listOf(false, true)) {
                    assertEquals(branding && (state == StartupReadiness.READY || state == StartupReadiness.RECOVERY),
                        startupCanShowGame(branding, state))
                    assertEquals(branding && state == StartupReadiness.READY && !blocked,
                        startupCanPlayMusic(branding, state, blocked))
                }
            }
        }
    }
}
