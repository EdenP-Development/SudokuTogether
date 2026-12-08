package com.playereden.sudokutogether

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.sudokutogether.core.*
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class StartupStorageTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val name = "startup-fixture-" + UUID.randomUUID()
    private val root = File(app.cacheDir, name)
    private val playerFile get() = File(root, "local-player.json")
    private val prefs get() = app.getSharedPreferences(name, 0)
    private val store = ViewModelStore()

    @Before fun prepare() { check(root.mkdirs()) }
    @After fun clean() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { store.clear() }
        app.deleteSharedPreferences(name)
        root.deleteRecursively()
    }

    private fun launch(): GameViewModel {
        lateinit var model: GameViewModel
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            model = GameViewModel(app, Dispatchers.IO, root, name)
            store.put("startup", model)
        }
        val deadline = SystemClock.elapsedRealtime() + 10000
        while (model.startup.value == StartupReadiness.LOADING && SystemClock.elapsedRealtime() < deadline)
            SystemClock.sleep(25)
        assertNotEquals(StartupReadiness.LOADING, model.startup.value)
        return model
    }

    private fun saved(): LocalPlayerData {
        val digits = "123456789456789123789123456234567891567891234891234567345678912678912345912345678".map { it.digitToInt() }
        val puzzle = Puzzle("startup-fixture", digits.mapIndexed { i, n -> if (i == 0) 0 else n }, "EASY")
        val solo = PersonalPlay.newSolo(puzzle, 1000L).copy(cells = puzzle.clues.map { Cell(it) }.toMutableList().also {
            it[0] = Cell(notes = 4, revision = 1)
        }, moves = 1, elapsedMs = 1200L, hintsUsed = 1, history = listOf(SoloUndo(0, Cell())))
        return LocalPlayerData(playerId = "startup-existing", activeSolo = solo)
    }

    private class SimulatedInterruption : Error()

    @Test fun interruptedRestoreRollsBackBothStoresBeforeModelReady() {
        val player = LocalPlayerStore(playerFile)
        val original = player.update { saved().copy(playerId = it.playerId) }
        check(prefs.edit().putString("name", NameCollection.normalizedProfileName("Player", original))
            .putString("difficulty", "HARD").putBoolean("uniformNumbers", true).commit())
        val originalPreferences = prefs.all
        val incoming = original.copy(activeSolo = null)
        val preview = ProgressBackup.decode(ProgressBackup.encode(incoming,
            BackupSettings(difficulty = "EASY", uniformNumbers = false), "1.0.0-beta.4", 42L).inputStream())
        val interrupted = object : android.content.SharedPreferences by prefs {
            override fun edit(): android.content.SharedPreferences.Editor {
                val real = prefs.edit()
                return object : android.content.SharedPreferences.Editor by real {
                    override fun commit(): Boolean {
                        check(real.commit())
                        throw SimulatedInterruption()
                    }
                }
            }
        }
        assertThrows(SimulatedInterruption::class.java) {
            ProgressBackupStore(playerFile, interrupted).restore(player, preview)
        }
        val journal = File(playerFile.path + ".restore")
        assertTrue(journal.exists())
        assertNull(LocalPlayerStore(playerFile).current().activeSolo)
        assertEquals("EASY", prefs.getString("difficulty", null))

        val model = launch()
        assertEquals(StartupReadiness.READY, model.startup.value)
        assertEquals(original, model.state.value.profile)
        assertEquals(original, LocalPlayerStore(playerFile).current())
        assertTrue(model.state.value.resumeSolo)
        assertEquals("HARD", model.state.value.selectedDifficulty)
        assertTrue(model.state.value.uniformNumbers)
        assertEquals(originalPreferences, prefs.all)
        assertFalse(journal.exists())
        assertFalse(model.progressBackup.value.recoveryRequired)
    }

    @Test fun savedMultiplayerSessionsAdvertiseResumeWithoutChangingFiles() {
        val puzzle = checkNotNull(saved().activeSolo).puzzle
        val rooms = listOf(
            "host-session.json" to GameSession.create(puzzle).saved(),
            "host-race-session.json" to GameSession.create(puzzle, mode = VERSUS).saved(),
            "guest-session.json" to GameSession.create(puzzle).saved()
        ).associate { (name, session) ->
            val file = File(root, name)
            AtomicSessionStore(file).save(session)
            file to file.readBytes()
        }
        val model = launch()
        assertEquals(StartupReadiness.READY, model.startup.value)
        assertTrue(model.state.value.resumeHost)
        assertTrue(model.state.value.resumeRace)
        assertTrue(model.state.value.resumeGuest)
        rooms.forEach { (file, bytes) -> assertArrayEquals(bytes, file.readBytes()) }
    }

    @Test fun unreadableRestoreJournalBlocksHandoffWithoutDeletingEvidence() {
        val original = saved()
        playerFile.writeText(Json.encodeToString(original))
        val before = playerFile.readBytes()
        val journal = File(playerFile.path + ".restore").also { it.writeText("incomplete restore journal") }
        val journalBefore = journal.readBytes()
        val model = launch()
        assertEquals(StartupReadiness.RECOVERY, model.startup.value)
        assertTrue(model.progressBackup.value.recoveryRequired)
        assertTrue(model.state.value.localSaveBlocked)
        assertArrayEquals(before, playerFile.readBytes())
        assertArrayEquals(journalBefore, journal.readBytes())
    }

    @Test fun validCommittedRestoreMarkerIsReconciledBeforeReady() {
        val player = LocalPlayerStore(playerFile)
        val original = player.update { saved().copy(playerId = it.playerId) }
        val marker = File(playerFile.path + ".restore.committed").also { it.writeText("retained commit evidence") }
        val model = launch()
        assertEquals(StartupReadiness.READY, model.startup.value)
        assertEquals(original.activeSolo, model.state.value.profile.activeSolo)
        assertFalse(model.progressBackup.value.recoveryRequired)
        assertFalse(marker.exists())
    }

    @Test fun freshProfileIsReadyWithoutInventingSavedPuzzle() {
        val model = launch()
        assertEquals(StartupReadiness.READY, model.startup.value)
        assertFalse(model.state.value.resumeSolo)
        assertFalse(model.state.value.localSaveBlocked)
    }

    @Test fun existingProfileAndSettingsSurviveRealStartup() {
        val original = saved()
        playerFile.writeText(Json.encodeToString(original))
        val before = playerFile.readBytes()
        check(prefs.edit().putBoolean("uniformNumbers", true).putBoolean("soundEffects", false)
            .putBoolean("autoCleanNotes", true).putString("difficulty", "HARD").commit())
        val model = launch()
        val state = model.state.value
        assertEquals(StartupReadiness.READY, model.startup.value)
        assertEquals("startup-existing", state.profile.playerId)
        assertEquals(original.activeSolo, state.profile.activeSolo)
        assertTrue(state.resumeSolo)
        assertTrue(state.uniformNumbers)
        assertTrue(state.autoCleanNotes)
        assertFalse(state.soundEffects)
        assertEquals("HARD", state.selectedDifficulty)
        assertArrayEquals(before, playerFile.readBytes())
    }

    @Test fun damagedProfileIsBlockedAndOriginalBytesPreserved() {
        playerFile.writeText("damaged startup fixture")
        val before = playerFile.readBytes()
        val model = launch()
        assertEquals(StartupReadiness.RECOVERY, model.startup.value)
        assertTrue(model.state.value.localSaveBlocked)
        assertNotNull(model.state.value.saveIssue)
        assertArrayEquals(before, playerFile.readBytes())
    }

    @Test fun healthyBackupIsLoadedWithoutReplacingDamagedPrimary() {
        playerFile.writeText("damaged primary")
        val before = playerFile.readBytes()
        val original = saved()
        File(playerFile.path + ".recovery").writeText(Json.encodeToString(original))
        val model = launch()
        assertEquals(StartupReadiness.READY, model.startup.value)
        assertEquals("startup-existing", model.state.value.profile.playerId)
        assertEquals(original.activeSolo, model.state.value.profile.activeSolo)
        assertNotNull(model.state.value.saveIssue)
        assertArrayEquals(before, playerFile.readBytes())
    }
}
