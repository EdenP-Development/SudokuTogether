package com.playereden.sudokutogether

import android.content.Context
import android.content.SharedPreferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.playereden.sudokutogether.core.*
import kotlinx.serialization.json.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.InputStream
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ProgressBackupTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val settingsName = "progress-backup-test-${UUID.randomUUID()}"
    private lateinit var root: File
    private lateinit var preferences: SharedPreferences
    private val profileFile get() = File(root, "local-player.json")
    private val recentId = "standard-0123456789abcdef"
    private val requestedAppearance = Appearance("cobalt", "linen", "serif", "leaf", "woodland_cat")
    private val expectedAppearance = Appearance("cobalt", "classic", "serif", "leaf")

    @Before fun prepare() {
        root = File(context.cacheDir, settingsName).also { check(it.mkdirs()) }
        preferences = context.getSharedPreferences(settingsName, Context.MODE_PRIVATE)
    }

    @After fun clean() {
        context.deleteSharedPreferences(settingsName)
        root.deleteRecursively()
    }

    @Test fun hardExhaustionAndCancellationPreserveExistingSoloAndAllowRecovery() {
        val app = context.applicationContext as android.app.Application
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val original = LocalPlayerStore(profileFile).update {
            it.copy(activeSolo = PersonalPlay.newSolo(DailyChallenge.puzzle("2026-12-14"), 1000L))
        }.activeSolo!!
        val goodSeed = (2001L..2048L).first {
            HumanSudoku.assess(Sudoku.generate(it, 24)).grade == HumanSudoku.Grade.HARD
        }
        val blocked = Sudoku.generate(goodSeed, 24)
        val otherSeed = (2049L..3000L).first {
            val puzzle = Sudoku.generate(it, 24)
            puzzle.id != blocked.id && HumanSudoku.assess(puzzle).grade == HumanSudoku.Grade.HARD
        }
        check(preferences.edit().putString("difficulty", "HARD")
            .putString("recentPuzzleIds", blocked.id).commit())
        val phase = java.util.concurrent.atomic.AtomicInteger(0)
        val calls = java.util.concurrent.atomic.AtomicInteger(0)
        val entered = java.util.concurrent.CountDownLatch(1)
        val release = java.util.concurrent.CountDownLatch(1)
        val store = androidx.lifecycle.ViewModelStore()
        lateinit var model: GameViewModel
        fun await(predicate: () -> Boolean) {
            val deadline = android.os.SystemClock.elapsedRealtime() + 60000
            while (!predicate() && android.os.SystemClock.elapsedRealtime() < deadline)
                android.os.SystemClock.sleep(25)
            assertTrue("ViewModel did not reach expected state", predicate())
        }
        try {
            instrumentation.runOnMainSync {
                val factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                        GameViewModel(app, kotlinx.coroutines.Dispatchers.IO, root, settingsName) {
                            calls.incrementAndGet()
                            when (phase.get()) {
                                0 -> goodSeed
                                1 -> {
                                    entered.countDown()
                                    check(release.await(15, java.util.concurrent.TimeUnit.SECONDS))
                                    otherSeed
                                }
                                else -> otherSeed
                            }
                        } as T
                }
                model = androidx.lifecycle.ViewModelProvider(store, factory)[GameViewModel::class.java]
            }
            await { model.startup.value == StartupReadiness.READY }
            instrumentation.runOnMainSync { model.solo(false) }
            await { !model.state.value.busy && model.state.value.message?.contains("previous puzzle was not replaced") == true }
            assertEquals(400, calls.get())
            assertEquals(original, LocalPlayerStore(profileFile).current().activeSolo)
            assertEquals(blocked.id, preferences.getString("recentPuzzleIds", ""))
            phase.set(1)
            instrumentation.runOnMainSync { model.solo(false) }
            assertTrue(entered.await(15, java.util.concurrent.TimeUnit.SECONDS))
            instrumentation.runOnMainSync { model.home() }
            release.countDown()
            phase.set(2)
            // A new request may queue behind the cancelled generator; its
            // generation token must prevent the stale request from committing.
            instrumentation.runOnMainSync { model.solo(true) }
            await { !model.state.value.busy && model.state.value.snapshot?.sessionId == original.id }
            assertEquals(original.puzzle, LocalPlayerStore(profileFile).current().activeSolo!!.puzzle)
            assertEquals(blocked.id, preferences.getString("recentPuzzleIds", ""))
            instrumentation.runOnMainSync { model.home(); model.solo(false) }
            await { !model.state.value.busy && model.state.value.snapshot?.puzzle?.id == Sudoku.generate(otherSeed, 24).id }
            val saved = LocalPlayerStore(profileFile).current().activeSolo!!
            assertEquals(HumanSudoku.Grade.HARD, HumanSudoku.assess(saved.puzzle).grade)
            assertNotEquals(original.id, saved.id)
            instrumentation.runOnMainSync { model.home(); model.solo(true) }
            await { !model.state.value.busy && model.state.value.snapshot?.sessionId == saved.id }
            assertEquals(saved.puzzle, model.state.value.snapshot!!.puzzle)
        } finally {
            release.countDown()
            instrumentation.runOnMainSync { store.clear() }
        }
    }

    @Test fun annualCollectionSurvivesOrdinaryUpdatesAndPortableRestore() {
        val entries = (0 until 365).map { index ->
            val date = java.time.LocalDate.of(2027,1,1).plusDays(index.toLong()).toString()
            DailyCollectionEntry(DailyCollection.slot(date)!!,date)
        }
        val sourceFile = File(root,"annual-source.json")
        val source = LocalPlayerStore(sourceFile)
        source.update { it.copy(dailyCollection = entries) }
        source.update { it.copy(dailyCollection = emptyList(),records = emptyList()) }
        val reopened = LocalPlayerStore(sourceFile)
        assertEquals(entries,reopened.current().dailyCollection)
        val bytes = ProgressBackup.encode(reopened.current(),BackupSettings(),"1.0.0-beta.5")
        val preview = ProgressBackup.decode(bytes.inputStream())
        assertEquals(entries,preview.progress.dailyCollection)
        val destination = LocalPlayerStore(profileFile)
        val restored = ProgressBackupStore(profileFile,preferences).restore(destination,preview)
        assertEquals(entries,restored.dailyCollection)
        assertEquals(entries,LocalPlayerStore(profileFile).current().dailyCollection)
    }

    @Test fun annualRewardOwnershipAndEquippedEmblemSurvivePortableRestore() {
        val entries = (0 until 365).map { index ->
            val date = java.time.LocalDate.of(2027, 1, 1).plusDays(index.toLong()).toString()
            DailyCollectionEntry(DailyCollection.slot(date)!!, date)
        }
        val sourceFile = File(root, "annual-rewards-source.json")
        val source = LocalPlayerStore(sourceFile)
        val rewardIds = DailyRewards.catalog.map { it.id }.toSet()
        assertTrue(source.current().ownedCosmeticIds.none { it in rewardIds })
        for (threshold in listOf(1, 7, 30, 90, 180, 365)) {
            val expected = DailyRewards.catalog.filter { it.requiredSlots <= threshold }.map { it.id }.toSet()
            source.update { it.copy(dailyCollection = entries.take(threshold)) }
            assertEquals(expected, source.current().ownedCosmeticIds.filter { it in rewardIds }.toSet())
            assertEquals(expected, LocalPlayerStore(sourceFile).current().ownedCosmeticIds.filter { it in rewardIds }.toSet())
        }
        val appearance = Appearance(emblem = "daily_full_circle")
        check(preferences.edit().putString("cosmeticEmblem", appearance.emblem).commit())
        val bytes = ProgressBackupStore(sourceFile, preferences).export(source, "1.0.0-beta.5")
        val preview = ProgressBackup.decode(bytes.inputStream())
        assertEquals(appearance, preview.settings.appearance)
        assertEquals(entries, preview.progress.dailyCollection)
        val destination = LocalPlayerStore(profileFile)
        val restored = ProgressBackupStore(profileFile, preferences).restore(destination, preview)
        assertEquals(rewardIds, restored.ownedCosmeticIds.filter { it in rewardIds }.toSet())
        assertEquals(appearance, readAppearance())
        assertEquals(entries, LocalPlayerStore(profileFile).current().dailyCollection)
        destination.update { it.copy(dailyCollection = emptyList(), ownedCosmeticIds = emptyList()) }
        assertEquals(rewardIds, LocalPlayerStore(profileFile).current().ownedCosmeticIds.filter { it in rewardIds }.toSet())
        assertEquals(appearance, readAppearance())
    }

    @Test fun legacyAndHybridDailySessionsSurviveRestartAndPortableRestore() {
        val legacyDate = "2026-12-31"
        val hybridDate = "2027-01-02"
        val activation = "2027-01-01"
        val sourceFile = File(root, "versioned-daily-source.json")
        val source = LocalPlayerStore(sourceFile)
        source.update { DailyChallenge.open(it, legacyDate, 1000L) }
        source.update { DailyChallenge.openVersioned(it, hybridDate, hybridDate, 2000L, activation) }
        val before = source.current()
        assertEquals(listOf(DailySchedule.LEGACY, DailySchedule.HYBRID),
            before.dailyProgress.map { it.scheduleVersion })
        assertEquals("HARD", before.dailyProgress.last().solo.puzzle.difficulty)
        assertEquals(before, LocalPlayerStore(sourceFile).current())
        val bytes = ProgressBackup.encode(before, BackupSettings(), "1.0.0-beta.5")
        val preview = ProgressBackup.decode(bytes.inputStream())
        assertEquals(before.dailyProgress, preview.progress.dailyProgress)
        val destination = LocalPlayerStore(profileFile)
        val restored = ProgressBackupStore(profileFile, preferences).restore(destination, preview)
        assertEquals(before.dailyProgress, restored.dailyProgress)
        val reopened = LocalPlayerStore(profileFile).current()
        assertEquals(restored, reopened)
        assertEquals(reopened, DailyChallenge.openVersioned(reopened, legacyDate, hybridDate, 3000L, activation))
        assertEquals(reopened, DailyChallenge.openVersioned(reopened, hybridDate, hybridDate, 3000L, activation))
        assertTrue(reopened.dailyCollection.isEmpty())
        assertTrue(reopened.dailyResults.isEmpty())
    }

    @Test fun dailyJournalSurvivesRecordPruningRestartAndPortableRestore() {
        val results = List(3653) { index ->
            DailyResult(java.time.LocalDate.of(2027,1,1).plusDays(index.toLong()).toString(),
                recentId, "EASY", 1234L, false, 0, 0)
        }
        val source = LocalPlayerStore(File(root, "journal-source.json"))
        val original = source.update { it.copy(dailyResults = results) }
        source.update { it.copy(records = emptyList(), dailyResults = emptyList()) }
        val reopened = LocalPlayerStore(File(root, "journal-source.json"))
        assertEquals(original.dailyResults, reopened.current().dailyResults)
        val bytes = ProgressBackup.encode(reopened.current(), BackupSettings(), "1.0.0-beta.5")
        assertTrue(bytes.size < ProgressBackup.MAX_BYTES)
        val preview = ProgressBackup.decode(bytes.inputStream())
        assertEquals(results, preview.progress.dailyResults)
        val destination = LocalPlayerStore(profileFile)
        val restored = ProgressBackupStore(profileFile, preferences).restore(destination, preview)
        assertEquals(results, restored.dailyResults)
        assertEquals(results, LocalPlayerStore(profileFile).current().dailyResults)
    }

    @Test fun dailyLedgerCapacityAndNativeStorageTimings() {
        // Descriptive emulator measurements, not physical-device latency promises.
        // Use valid synthetic historical records; no annual eligibility is inferred.
        for (count in listOf(365, 3653, DailyLedger.MAX_RESULTS)) {
            val results = List(count) { index ->
                val date = java.time.LocalDate.of(2027, 1, 1).plusDays(index.toLong()).toString()
                DailyResult(date, recentId, "EASY", 1234L, false, 0, 0)
            }
            val file = File(root, "ledger-capacity-$count.json")
            val store = LocalPlayerStore(file)
            val start = android.os.SystemClock.elapsedRealtime()
            store.update { it.copy(dailyResults = results) }
            val initialMs = android.os.SystemClock.elapsedRealtime() - start
            // Prepare once, outside the measurements. Each timed transaction
            // changes elapsed time on the same saved puzzle, as leaving play does.
            val prepared = PersonalPlay.newSolo(DailySchedule.puzzle("2027-01-01", DailySchedule.LEGACY), 1000L)
            store.update { it.copy(activeSolo = prepared) }
            val timings = mutableListOf<Long>()
            repeat(3) { index ->
                val elapsed = (index + 1) * 1000L
                val begin = android.os.SystemClock.elapsedRealtime()
                val saved = store.update { data ->
                    data.copy(activeSolo = PersonalPlay.withElapsed(data.activeSolo!!, elapsed))
                }
                timings += android.os.SystemClock.elapsedRealtime() - begin
                assertEquals(elapsed, saved.activeSolo!!.elapsedMs)
                assertEquals(prepared.id, saved.activeSolo!!.id)
            }
            val reopenStart = android.os.SystemClock.elapsedRealtime()
            val reopened = LocalPlayerStore(file)
            val reopenMs = android.os.SystemClock.elapsedRealtime() - reopenStart
            assertEquals(results, reopened.current().dailyResults)
            assertTrue(reopened.canSave)
            assertTrue(reopened.current().dailyCollection.isEmpty())
            assertTrue(file.length() <= LOCAL_PROFILE_MAX_BYTES)
            val exportStart = android.os.SystemClock.elapsedRealtime()
            val bytes = ProgressBackup.encode(reopened.current(), BackupSettings(), "1.0.0-beta.5")
            val exportMs = android.os.SystemClock.elapsedRealtime() - exportStart
            assertTrue(bytes.size <= ProgressBackup.MAX_BYTES)
            val decodeStart = android.os.SystemClock.elapsedRealtime()
            val preview = ProgressBackup.decode(bytes.inputStream())
            val decodeMs = android.os.SystemClock.elapsedRealtime() - decodeStart
            assertEquals(results, preview.progress.dailyResults)
            val destinationFile = File(root, "ledger-restored-$count.json")
            val destination = LocalPlayerStore(destinationFile)
            val restoreStart = android.os.SystemClock.elapsedRealtime()
            val restored = ProgressBackupStore(destinationFile, preferences).restore(destination, preview)
            val restoreMs = android.os.SystemClock.elapsedRealtime() - restoreStart
            assertEquals(results, restored.dailyResults)
            assertEquals(results, LocalPlayerStore(destinationFile).current().dailyResults)
            println("DAILY_STORAGE_ELAPSED,$count,${file.length()},${bytes.size},$initialMs,${timings.joinToString(":")},$reopenMs,$exportMs,$decodeMs,$restoreMs")
        }
    }

    @Test fun portableRestoreKeepsDestinationIdentityAndRoomsAndUsesImportedResultsForStyles() {
        val source = LocalPlayerStore(File(root, "source.json"))
        val incoming = source.update { fixture(it.playerId) }
        check(preferences.edit().putString("name", "River").putString("cosmeticInk", "cobalt")
            .putString("cosmeticBoard", "linen").putString("cosmeticFont", "serif")
            .putString("cosmeticEmblem", "leaf").putString("cosmeticPortrait", "woodland_cat")
            .putBoolean("uniformNumbers", true).putBoolean("touchFeedback", false)
            .putBoolean("autoCleanNotes", true).putBoolean("requireRoomCode", true)
            .putString("difficulty", "HARD").putString("recentPuzzleIds", recentId)
            .putString("lastAddress", "192.0.2.42:9876").putString("guestToken", "private-token").commit())
        val bytes = ProgressBackupStore(File(root, "source.json"), preferences).export(source, "0.11.0-dev4-qa")
        val text = bytes.toString(Charsets.UTF_8)
        for (privateValue in listOf(incoming.playerId, "playerId", "lastAddress", "192.0.2.42", "private-token")) {
            assertFalse("The portable file contains $privateValue", text.contains(privateValue))
        }

        val destination = LocalPlayerStore(profileFile)
        val original = destination.update { it.copy(records = (1..5).map { n -> solved("original-$n") }) }
        val rooms = listOf("host-session.json", "host-race-session.json", "guest-session.json")
            .map { File(root, it).also { file -> file.writeText("saved room ${file.name}") } }
        check(preferences.edit().putString("name", "Destination")
            .putString("lastAddress", "192.0.2.11:4321").putString("guestToken", "destination-token").commit())
        val untouchedProfile = profileFile.readBytes()
        val untouchedPreferences = preferences.all

        val exported = ProgressBackup.decode(bytes.inputStream())
        assertEquals(expectedAppearance, exported.settings.appearance)
        val unearnedRequest = Json.parseToJsonElement(text).jsonObject
            .withField(JsonPrimitive("linen"), "settings", "appearance", "board")
            .withField(JsonPrimitive("woodland_cat"), "settings", "appearance", "portrait")
        val preview = ProgressBackup.decode(unearnedRequest.toString().byteInputStream())
        assertEquals("0.11.0-dev4-qa", preview.appVersion)
        assertTrue(preview.hasSolo)
        assertEquals(1, preview.dailyCount)
        assertEquals(4, preview.recordCount)
        assertArrayEquals(untouchedProfile, profileFile.readBytes())
        assertEquals(untouchedPreferences, preferences.all)

        val restored = ProgressBackupStore(profileFile, preferences).restore(destination, preview)
        assertEquals(incoming.copy(playerId = original.playerId), restored)
        assertEquals(restored, LocalPlayerStore(profileFile).current())
        assertEquals(NameCollection.normalizedProfileName("River", restored), preferences.getString("name", null))
        assertEquals(expectedAppearance, readAppearance())
        assertTrue(preferences.getBoolean("uniformNumbers", false))
        assertFalse(preferences.getBoolean("touchFeedback", true))
        assertTrue(preferences.getBoolean("autoCleanNotes", false))
        assertTrue(preferences.getBoolean("requireRoomCode", false))
        assertEquals("HARD", preferences.getString("difficulty", null))
        assertEquals(recentId, preferences.getString("recentPuzzleIds", null))
        assertEquals("192.0.2.11:4321", preferences.getString("lastAddress", null))
        assertEquals("destination-token", preferences.getString("guestToken", null))
        rooms.forEach { assertEquals("saved room ${it.name}", it.readText()) }
    }

    @Test fun outstandingCommittedMarkerBlocksNewBackupOperationsUntilStartupRecovery() {
        val player = LocalPlayerStore(profileFile)
        val store = ProgressBackupStore(profileFile, preferences)
        val restored = store.restore(player, incomingPreview())
        val before = profileFile.readBytes()
        val settingsBefore = preferences.all
        // Simulate a completed transaction whose marker could not be removed.
        val marker = File(profileFile.path + ".restore.committed").also { it.writeText("retained marker") }
        assertEquals(ProgressBackupException.Reason.RECOVERY_REQUIRED,
            assertThrows(ProgressBackupException::class.java) { store.export(player, "1.0.0-beta.3") }.reason)
        assertEquals(ProgressBackupException.Reason.RECOVERY_REQUIRED,
            assertThrows(ProgressBackupException::class.java) { store.restore(player, incomingPreview()) }.reason)
        assertArrayEquals(before, profileFile.readBytes())
        assertEquals(settingsBefore, preferences.all)
        assertTrue(marker.exists())
        val reopened = LocalPlayerStore(profileFile)
        assertFalse(store.recoverPendingRestore(reopened))
        assertFalse(marker.exists())
        assertEquals(restored, reopened.current())
        assertTrue(store.export(reopened, "1.0.0-beta.3").isNotEmpty())
    }

    @Test fun soundPreferenceIsDeviceLocalAndSurvivesPortableRestore() {
        val player = LocalPlayerStore(profileFile)
        check(preferences.edit().putBoolean("soundEffects", true).commit())
        val store = ProgressBackupStore(profileFile, preferences)
        val exported = store.export(player, "1.0.0-beta.3")
        assertFalse(exported.toString(Charsets.UTF_8).contains("soundEffects"))
        store.restore(player, incomingPreview())
        assertTrue(preferences.getBoolean("soundEffects", false))
        check(preferences.edit().putBoolean("soundEffects", false).commit())
        store.restore(player, incomingPreview())
        assertFalse(preferences.getBoolean("soundEffects", true))
    }

    @Test fun exportUsesCurrentDefaultsForRetiredStyleAndDifficultyPreferences() {
        val player = LocalPlayerStore(profileFile)
        check(preferences.edit().putString("cosmeticBoard", "old-tile-style")
            .putString("cosmeticEmblem", "forest").putString("difficulty", "EXPERT")
            .putString("recentPuzzleIds", "bad|$recentId").commit())

        val bytes = ProgressBackupStore(profileFile, preferences).export(player, "0.11.0-dev4-qa")
        val preview = ProgressBackup.decode(bytes.inputStream())
        assertEquals(Appearance(), preview.settings.appearance)
        assertEquals("EASY", preview.settings.difficulty)
        assertEquals(listOf(recentId), preview.settings.recentPuzzleIds)
    }

    @Test fun invalidSchemaTypesAndUnexpectedDataAreRejectedBeforeRestore() {
        val valid = backupJson()
        val malformed = listOf(
            valid.withField(JsonPrimitive("1"), "schema").toString(),
            valid.withField(JsonPrimitive(1), "settings", "name").toString(),
            valid.withField(JsonPrimitive("true"), "settings", "touchFeedback").toString(),
            valid.withField(JsonPrimitive("3"), "progress", "activeSolo", "moves").toString(),
            valid.withField(JsonPrimitive("192.0.2.42:9876"), "settings", "lastAddress").toString(),
            valid.withField(JsonPrimitive("imported-player"), "progress", "playerId").toString(),
            valid.withField(JsonArray(listOf(JsonPrimitive("192.0.2.42:9876"))), "settings", "recentPuzzleIds").toString(),
            valid.toString().replace("\"schema\":1", "\"schema\":1,\"schema\":1"),
            valid.toString() + "{}"
        )
        malformed.forEachIndexed { index, raw ->
            assertEquals("Malformed backup $index", ProgressBackupException.Reason.INVALID,
                assertThrows(ProgressBackupException::class.java) { ProgressBackup.decode(raw.byteInputStream()) }.reason)
        }
        val future = valid.withField(JsonPrimitive(3), "schema").toString()
        assertEquals(ProgressBackupException.Reason.UNSUPPORTED_VERSION,
            assertThrows(ProgressBackupException::class.java) { ProgressBackup.decode(future.byteInputStream()) }.reason)
        val brokenUtf8 = valid.toString().toByteArray() + byteArrayOf(0xc3.toByte(), 0x28)
        assertEquals(ProgressBackupException.Reason.INVALID,
            assertThrows(ProgressBackupException::class.java) { ProgressBackup.decode(brokenUtf8.inputStream()) }.reason)
    }

    @Test fun inputLargerThanTheBackupLimitIsRejectedWhileReading() {
        val input = object : InputStream() {
            private var remaining = ProgressBackup.MAX_BYTES + 1
            override fun read(): Int = if (remaining-- > 0) ' '.code else -1
            override fun read(bytes: ByteArray, offset: Int, length: Int): Int {
                if (remaining <= 0) return -1
                val count = minOf(remaining, length)
                bytes.fill(' '.code.toByte(), offset, offset + count)
                remaining -= count
                return count
            }
        }
        assertEquals(ProgressBackupException.Reason.TOO_LARGE,
            assertThrows(ProgressBackupException::class.java) { ProgressBackup.decode(input) }.reason)
    }

    @Test fun impossibleUndoAndInconsistentCompletedRecordsAreRejected() {
        val valid = backupJson()
        val brokenUndo = valid.withField(JsonArray(listOf(JsonObject(mapOf(
            "cell" to JsonPrimitive(0), "before" to JsonObject(mapOf("value" to JsonPrimitive(99)))
        )))), "progress", "activeSolo", "history")
        val activeRecord = valid.getValue("progress").jsonObject.getValue("records").jsonArray[0].jsonObject
            .withField(JsonPrimitive("unfinished-solo"), "id")
        val badRecord = valid.withField(JsonArray(listOf(activeRecord)), "progress", "records")
        val duplicateRecord = valid.withField(JsonArray(listOf(activeRecord, activeRecord)), "progress", "records")
        listOf(brokenUndo, badRecord, duplicateRecord).forEach { data ->
            assertEquals(ProgressBackupException.Reason.INVALID,
                assertThrows(ProgressBackupException::class.java) { ProgressBackup.decode(data.toString().byteInputStream()) }.reason)
        }
    }

    @Test fun oldProgressWithDefaultedFieldsCanBeExportedAndRestored() {
        val valid = backupJson()
        val progress = valid.getValue("progress").jsonObject
        val solo = progress.getValue("activeSolo").jsonObject
        val legacyUndo = JsonObject(mapOf("cell" to JsonPrimitive(0), "before" to JsonObject(emptyMap())))
        val legacySolo = JsonObject(solo.withField(JsonArray(listOf(legacyUndo)), "history") -
            setOf("checksUsed", "hintsUsed", "usedNoteAssist"))
        val legacy = valid.withField(legacySolo, "progress", "activeSolo")
        val backup = ProgressBackup.decode(legacy.toString().byteInputStream())
        val destination = LocalPlayerStore(profileFile)
        val originalId = destination.current().playerId
        ProgressBackupStore(profileFile, preferences).restore(destination, backup)
        val reloaded = LocalPlayerStore(profileFile).current()
        val restoredSolo = requireNotNull(reloaded.activeSolo)
        assertEquals(originalId, reloaded.playerId)
        assertEquals(listOf(SoloUndo(0, Cell())), restoredSolo.history)
        assertEquals(0, restoredSolo.checksUsed)
    }

    @Test fun preferencesWriteFailureRollsBackTheProfileAndExactSettings() {
        val player = LocalPlayerStore(profileFile)
        val original = player.update { it.copy(records = listOf(solved("old-solve"))) }
        check(preferences.edit().putString("name", "Before").putBoolean("touchFeedback", true)
            .putString("lastAddress", "192.0.2.10:9000").commit())
        val originalPreferences = preferences.all
        val failing = onFirstPreferenceCommit { false }

        val error = assertThrows(ProgressBackupException::class.java) {
            ProgressBackupStore(profileFile, failing).restore(player, incomingPreview())
        }

        assertEquals(ProgressBackupException.Reason.STORAGE, error.reason)
        assertEquals(original, player.current())
        assertEquals(original, LocalPlayerStore(profileFile).current())
        assertEquals(originalPreferences, preferences.all)
        assertFalse(ProgressBackupStore(profileFile, preferences).recoverPendingRestore(player))
        profileFile.writeText("broken primary after rollback")
        assertEquals(original, LocalPlayerStore(profileFile).current())
    }

    @Test fun interruptionRollsBackBothStoresOnNextOpen() {
        val player = LocalPlayerStore(profileFile)
        val original = player.update { it.copy(records = listOf(solved("original-solve"))) }
        check(preferences.edit().putString("name", "Before interruption").commit())
        val originalPreferences = preferences.all
        val interrupted = onFirstPreferenceCommit { throw TestInterruption() }

        assertThrows(TestInterruption::class.java) {
            ProgressBackupStore(profileFile, interrupted).restore(player, incomingPreview())
        }
        assertEquals(NameCollection.normalizedProfileName("River", player.current()), preferences.getString("name", null))
        val reopened = LocalPlayerStore(profileFile)
        assertEquals("unfinished-solo", reopened.current().activeSolo?.id)

        val backupStore = ProgressBackupStore(profileFile, preferences)
        assertTrue(backupStore.recoverPendingRestore(reopened))
        assertEquals(original, reopened.current())
        assertEquals(original, LocalPlayerStore(profileFile).current())
        assertEquals(originalPreferences, preferences.all)
        assertFalse(backupStore.recoverPendingRestore(reopened))
    }

    private fun fixture(playerId: String): LocalPlayerData {
        val digits = "123456789456789123789123456234567891567891234891234567345678912678912345912345678"
        val puzzle = Puzzle(recentId, digits.mapIndexed { i, digit -> if (i < 2) 0 else digit.digitToInt() }, "EASY")
        val solo = PersonalPlay.newSolo(puzzle, 1_000L).copy(id = "unfinished-solo", moves = 3, elapsedMs = 14_000L,
            hintsUsed = 1, usedNoteAssist = true, checksUsed = 1,
            cells = puzzle.clues.map { Cell(it) }.toMutableList().also {
                it[0] = Cell(value = 1, revision = 3)
                it[1] = Cell(notes = 2, revision = 3)
            }, history = listOf(SoloUndo(0, Cell(notes = 1, revision = 1), mapOf(1 to Cell(notes = 3, revision = 2)))))
        return LocalPlayerData(playerId = playerId, activeSolo = solo,
            dailyProgress = listOf(DailyProgress("2026-07-11",
                PersonalPlay.newSolo(DailyChallenge.puzzle("2026-07-11"), 1_000L).copy(id = "unfinished-daily"))),
            records = listOf(solved("solo-record"), solved("daily-record").copy(mode = DAILY, difficulty = "EASY", dailyDate = "2026-07-12"),
                solved("session-one:epoch-one:host").copy(mode = COOP),
                solved("session-two:epoch-two:guest").copy(mode = VERSUS, result = "WIN")))
    }

    @Test fun ambiguousSoloAndMismatchedDailyBoardsAreRejectedBeforePreview() {
        val json = backupJson()
        val blankClues = JsonArray(List(81) { JsonPrimitive(0) })
        val ambiguous = json.withField(blankClues, "progress", "activeSolo", "puzzle", "clues")
        val daily = json.getValue("progress").jsonObject.getValue("dailyProgress").jsonArray.single().jsonObject
        val wrongDate = json.withField(JsonArray(listOf(daily.withField(JsonPrimitive("2026-07-13"), "date"))),
            "progress", "dailyProgress")
        for (invalid in listOf(ambiguous, wrongDate)) {
            val error = assertThrows(ProgressBackupException::class.java) {
                ProgressBackup.decode(invalid.toString().byteInputStream())
            }
            assertEquals(ProgressBackupException.Reason.INVALID, error.reason)
        }
    }

    private fun solved(id: String) = GameRecord(id, SOLO, "SOLVED", recentId, 30_000L, 20, 31_000L)

    private fun backupJson() = Json.parseToJsonElement(incomingBytes().toString(Charsets.UTF_8)).jsonObject

    private fun incomingBytes() = ProgressBackup.encode(fixture("source-installation"),
        BackupSettings(name = "River", appearance = requestedAppearance, recentPuzzleIds = listOf(recentId)), "0.11.0-dev4-qa", 42L)

    private fun incomingPreview() = ProgressBackup.decode(incomingBytes().inputStream())

    private fun readAppearance() = Appearance(
        preferences.getString("cosmeticInk", "")!!, preferences.getString("cosmeticBoard", "")!!,
        preferences.getString("cosmeticFont", "")!!, preferences.getString("cosmeticEmblem", "")!!,
        preferences.getString("cosmeticPortrait", "")!!
    )

    private fun JsonObject.withField(value: JsonElement, vararg path: String): JsonObject {
        val name = path.first()
        val nested = if (path.size == 1) value else getValue(name).jsonObject.withField(value, *path.drop(1).toTypedArray())
        return JsonObject(this + (name to nested))
    }

    private fun onFirstPreferenceCommit(after: () -> Boolean): SharedPreferences = object : SharedPreferences by preferences {
        private var first = true
        override fun edit(): SharedPreferences.Editor {
            val real = preferences.edit()
            return object : SharedPreferences.Editor by real {
                override fun commit(): Boolean {
                    check(real.commit())
                    if (!first) return true
                    first = false
                    return after()
                }
            }
        }
    }

    private class TestInterruption : Error()

    @Test fun ownedCosmeticsArePortableAndOlderBackupWithoutLedgerRemainsReadable() {
        val source = LocalPlayerData(
            playerId = "original-phone",
            ownedCosmeticIds = listOf("rose", "woodland_rabbit")
        )
        val bytes = ProgressBackup.encode(source, BackupSettings(), "1.0.0-beta.2", 1000L)
        val preview = ProgressBackup.decode(bytes.inputStream())
        val restored = preview.progress.forInstallation("different-phone")
        assertEquals("different-phone", restored.playerId)
        assertEquals(source.ownedCosmeticIds, restored.ownedCosmeticIds)
        assertTrue(Cosmetics.allowed("rose", restored.records, restored.ownedCosmeticIds))

        val original = Json.parseToJsonElement(bytes.decodeToString()).jsonObject.toMutableMap()
        val progress = original.getValue("progress").jsonObject.toMutableMap()
        progress.remove("ownedCosmeticIds")
        original["progress"] = JsonObject(progress)
        val oldBackup = ProgressBackup.decode(JsonObject(original).toString().byteInputStream())
        assertTrue(oldBackup.progress.ownedCosmeticIds.isEmpty())
    }

    @Test fun exportRestoreKeepsEquippedStyleThatWasEarnedBeforeHistoryWasTrimmed() {
        val sourceFile = File(root, "owned-source.json")
        val source = LocalPlayerStore(sourceFile)
        source.update { it.copy(ownedCosmeticIds = listOf("rose"), records = emptyList()) }
        check(preferences.edit().putString("cosmeticInk", "rose").commit())
        val backup = ProgressBackupStore(sourceFile, preferences).export(source, "1.0.0-beta.2")
        val decoded = ProgressBackup.decode(backup.inputStream())
        assertEquals("rose", decoded.settings.appearance.ink)

        val destinationFile = File(root, "owned-destination.json")
        val destination = LocalPlayerStore(destinationFile)
        val restored = ProgressBackupStore(destinationFile, preferences).restore(destination, decoded)
        assertEquals(listOf("rose"), restored.ownedCosmeticIds)
        assertEquals("rose", preferences.getString("cosmeticInk", null))
        assertTrue(Cosmetics.allowed("rose", restored.records, restored.ownedCosmeticIds))
    }

    @Test fun earnedVeteranMedalsSurvivePortableBackupAndLegacyBackupStillImports() {
        val records = (1..100).map {
            GameRecord("veteran-$it", SOLO, "SOLVED", "p-$it", 1_200_000L, 32, it.toLong(),
                difficulty = "EASY", assisted = true)
        }
        val earned = Achievements.preserveEarned(LocalPlayerData(playerId = "veteran",
            records = records)).copy(records = emptyList())
        assertTrue("solo-100" in earned.earnedAchievementIds)
        val bytes = ProgressBackup.encode(earned, BackupSettings(), "1.0.0-beta.2", 1000L)
        val imported = ProgressBackup.decode(bytes.inputStream()).progress.forInstallation("recipient")
        assertEquals(earned.earnedAchievementIds, imported.earnedAchievementIds)
        assertTrue(Achievements.progress(imported.records, imported.earnedAchievementIds)
            .first { it.id == "solo-100" }.unlocked)

        // Prior Beta 1 backups omit the new optional field; they must stay valid.
        val envelope = Json.parseToJsonElement(bytes.decodeToString()).jsonObject.toMutableMap()
        val progress = envelope.getValue("progress").jsonObject.toMutableMap()
        progress.remove("earnedAchievementIds")
        envelope["progress"] = JsonObject(progress)
        val legacy = ProgressBackup.decode(JsonObject(envelope).toString().byteInputStream())
        assertTrue(legacy.progress.earnedAchievementIds.isEmpty())

        progress["earnedAchievementIds"] = JsonArray(listOf(JsonPrimitive("forged-medal")))
        envelope["progress"] = JsonObject(progress)
        try {
            ProgressBackup.decode(JsonObject(envelope).toString().byteInputStream())
            fail("Unknown achievement IDs cannot be restored")
        } catch (expected: ProgressBackupException) {
            assertEquals(ProgressBackupException.Reason.INVALID, expected.reason)
        }
    }

    @Test fun longCanonicalNameSurvivesExportRestoreAndRestartWithEarnedWords() {
        val name = "Everlasting Constellation Hummingbird"
        val earned = listOf("daily-60", "hard-50", "quick-thinker")
        val sourceFile = File(root, "name-source.json")
        val source = LocalPlayerStore(sourceFile)
        val incoming = source.update { fixture(it.playerId).copy(earnedAchievementIds = earned) }
        check(preferences.edit().putString("name", name).commit())
        val bytes = ProgressBackupStore(sourceFile, preferences).export(source, "1.0.0-beta.3")
        val preview = ProgressBackup.decode(bytes.inputStream())
        assertEquals(name, preview.settings.name)
        val destination = LocalPlayerStore(profileFile)
        val destinationId = destination.current().playerId
        check(preferences.edit().putString("name", "Legacy").commit())
        val restored = ProgressBackupStore(profileFile, preferences).restore(destination, preview)
        assertEquals(incoming.copy(playerId = destinationId), restored)
        val reloaded = LocalPlayerStore(profileFile).current()
        assertEquals(restored, reloaded)
        assertEquals(name, preferences.getString("name", null))
        assertTrue(NameCollection.canEquip(requireNotNull(NameCollection.parseCanonical(name)), NameCollection.earnedIds(reloaded)))
        assertEquals(name, ProgressBackup.decode(ProgressBackupStore(profileFile, preferences).export(destination, "1.0.0-beta.3").inputStream()).settings.name)
    }

    @Test fun legacyNicknameRemainsReadableButOversizeArbitraryTextIsRejected() {
        val legacy = ProgressBackup.decode(incomingBytes().inputStream())
        assertEquals("River", legacy.settings.name)
        val invalid = backupJson().withField(JsonPrimitive("x".repeat(25)), "settings", "name")
        assertEquals(ProgressBackupException.Reason.INVALID,
            assertThrows(ProgressBackupException::class.java) {
                ProgressBackup.decode(invalid.toString().byteInputStream())
            }.reason)
    }

    @Test fun restoreReevaluatesLocalMigrationNoticeWithoutExportingIt() {
        val player = LocalPlayerStore(profileFile)
        val id = player.current().playerId
        val store = ProgressBackupStore(profileFile, preferences)
        store.restore(player, incomingPreview())
        assertTrue(preferences.getBoolean("nameMigrationNotice", false))
        assertEquals(NameCollection.normalizedProfileName("River", player.current()), preferences.getString("name", null))
        assertEquals(id, player.current().playerId)
        assertFalse(store.export(player, "1.0.0-beta.3").decodeToString().contains("nameMigrationNotice"))

        val name = "Everlasting Constellation Hummingbird"
        val source = LocalPlayerData(playerId = "source", earnedAchievementIds =
            listOf("daily-60", "hard-50", "quick-thinker"), ownedCosmeticIds = listOf("rose"))
        val canonical = ProgressBackup.decode(ProgressBackup.encode(source,
            BackupSettings(name = name), "1.0.0-beta.3", 1000L).inputStream())
        val restored = store.restore(player, canonical)
        assertFalse(preferences.getBoolean("nameMigrationNotice", false))
        assertEquals(name, preferences.getString("name", null))
        assertEquals(id, restored.playerId)
        assertEquals(source.earnedAchievementIds.toSet(), restored.earnedAchievementIds.toSet())
        assertTrue("rose" in restored.ownedCosmeticIds)
        assertTrue(NameCollection.canEquip(requireNotNull(NameCollection.parseCanonical(name)), NameCollection.earnedIds(restored)))

        check(preferences.edit().putBoolean("nameMigrationNotice", false).commit())
        val before = preferences.all
        val failing = onFirstPreferenceCommit { false }
        assertThrows(ProgressBackupException::class.java) {
            ProgressBackupStore(profileFile, failing).restore(player, incomingPreview())
        }
        assertEquals(before, preferences.all)
        assertEquals(restored, player.current())
    }

    @Test fun giftPackAndEquippedGiftSurvivePortableExportAndRestore() {
        val sourceFile = File(root, "gift-source.json")
        val source = LocalPlayerStore(sourceFile)
        val incoming = source.update { fixture(it.playerId).copy(
            ownedCosmeticIds = GiftCosmetics.pigeonPack + "rose") }
        check(preferences.edit().putString("cosmeticPortrait", "gift_pigeon_friend")
            .putString("cosmeticEmblem", "gift_cozy_heart")
            .putString("cosmeticInk", "rose").commit())
        val bytes = ProgressBackupStore(sourceFile, preferences).export(source, "1.0.0-beta.5")
        val decoded = ProgressBackup.decode(bytes.inputStream())
        assertTrue(decoded.progress.ownedCosmeticIds.containsAll(GiftCosmetics.ids))
        assertEquals("gift_pigeon_friend", decoded.settings.appearance.portrait)
        assertEquals("gift_cozy_heart", decoded.settings.appearance.emblem)
        val destination = LocalPlayerStore(profileFile)
        val destinationId = destination.current().playerId
        val backupStore = ProgressBackupStore(profileFile, preferences)
        val restored = backupStore.restore(destination, decoded)
        assertEquals(incoming.copy(playerId = destinationId), restored)
        assertEquals(restored, LocalPlayerStore(profileFile).current())
        assertEquals(decoded.settings.appearance, readAppearance())
        assertTrue(Cosmetics.allowed("rose", restored.records, restored.ownedCosmeticIds))
        assertEquals(incoming, LocalPlayerStore(sourceFile).current())

        // Explicit restore of a gift-free backup removes gifts and rejects
        // equipped gift IDs when the incoming ledger does not own them.
        val noGifts = LocalPlayerData(playerId = "gift-free-source")
        val oldBytes = ProgressBackup.encode(noGifts,
            BackupSettings(appearance = decoded.settings.appearance), "1.0.0-beta.5")
        val oldPreview = ProgressBackup.decode(oldBytes.inputStream())
        val replaced = backupStore.restore(destination, oldPreview)
        assertEquals(destinationId, replaced.playerId)
        assertTrue(replaced.ownedCosmeticIds.none { it in GiftCosmetics.ids })
        assertTrue(readAppearance().portrait !in GiftCosmetics.ids)
        assertTrue(readAppearance().emblem !in GiftCosmetics.ids)
        assertEquals(replaced, LocalPlayerStore(profileFile).current())
    }

    @Test fun soloArchivePortableVersionRoundTripAndLegacyGuard() {
        val archive = LifetimeTotals(solo = SoloTotals(unassisted = 1, totalMs = 250, bestUnassistedMs = 250))
        val source = LocalPlayerData(archivedSoloTotals = archive)
        val encoded = ProgressBackup.encode(source, BackupSettings(), "1.0.0-beta.5", 1000)
        val envelope = Json.parseToJsonElement(encoded.decodeToString()).jsonObject
        assertEquals(2, envelope.getValue("schema").jsonPrimitive.int)
        val preview = ProgressBackup.decode(encoded.inputStream())
        assertEquals(archive, preview.progress.forInstallation("recipient").archivedSoloTotals)
        val mislabeled = envelope.withField(JsonPrimitive(1), "schema")
        assertEquals(ProgressBackupException.Reason.INVALID,
            assertThrows(ProgressBackupException::class.java) {
                ProgressBackup.decode(mislabeled.toString().byteInputStream())
            }.reason)
        val legacy = ProgressBackup.encode(LocalPlayerData(), BackupSettings(), "1.0.0-beta.5", 1000)
        assertEquals(1, Json.parseToJsonElement(legacy.decodeToString()).jsonObject.getValue("schema").jsonPrimitive.int)
        assertEquals(LifetimeTotals(), ProgressBackup.decode(legacy.inputStream()).progress.forInstallation("recipient").archivedSoloTotals)
    }

    @Test fun archiveRestoreReplacesTotalsAndFailedRestoreRollsThemBack() {
        fun archive(count: Long) = LifetimeTotals(solo = SoloTotals(
            unassisted = count, totalMs = count * 250, bestUnassistedMs = 250))
        fun preview(count: Long) = ProgressBackup.decode(ProgressBackup.encode(
            LocalPlayerData(archivedSoloTotals = archive(count)), BackupSettings(),
            "1.0.0-beta.5", 1000).inputStream())
        val player = LocalPlayerStore(profileFile)
        val store = ProgressBackupStore(profileFile, preferences)
        val first = store.restore(player, preview(3))
        assertEquals(archive(3), first.archivedSoloTotals)
        val second = store.restore(player, preview(1))
        assertEquals(archive(1), second.archivedSoloTotals)
        assertEquals(second, store.restore(player, preview(1)))
        val failing = onFirstPreferenceCommit { false }
        assertThrows(ProgressBackupException::class.java) {
            ProgressBackupStore(profileFile, failing).restore(player, preview(5))
        }
        assertEquals(second, player.current())
        assertEquals(second, LocalPlayerStore(profileFile).current())
    }

    @Test fun combinedLifetimeCapacitySurvivesPruningRestartAndPortableRestore() {
        val oldSolo = GameRecord("archive-solo", SOLO, "SOLVED", recentId, 1000L, 30, 1L, "EASY")
        val retained = (1 until MAX_RECORDS).map { index ->
            GameRecord("mixed-$index", COOP, "SOLVED", recentId, 1000L, 30, index.toLong() + 1)
        }
        val daily = List(DailyLedger.MAX_RESULTS) { index ->
            DailyResult(java.time.LocalDate.of(2027, 1, 1).plusDays(index.toLong()).toString(),
                recentId, "EASY", 1234L, false, 0, 0)
        }
        val source = LocalPlayerStore(profileFile)
        val start = android.os.SystemClock.elapsedRealtime()
        source.update { it.copy(records = listOf(oldSolo) + retained, dailyResults = daily) }
        val initialMs = android.os.SystemClock.elapsedRealtime() - start
        val pruneStart = android.os.SystemClock.elapsedRealtime()
        val next = source.update { data ->
            data.copy(records = (data.records + oldSolo.copy(id = "new-solo", finishedAtMs = MAX_RECORDS.toLong() + 1)).takeLast(MAX_RECORDS))
        }
        val pruneMs = android.os.SystemClock.elapsedRealtime() - pruneStart
        assertEquals(1L, next.archivedSoloTotals.solo.solved)
        assertEquals(2L, LifetimeStatistics.summarize(next.records, next.archivedSoloTotals).solo.solved)
        assertEquals(MAX_RECORDS, next.records.size)
        assertEquals(daily, next.dailyResults)
        val reopenStart = android.os.SystemClock.elapsedRealtime()
        val reopened = LocalPlayerStore(profileFile).current()
        val reopenMs = android.os.SystemClock.elapsedRealtime() - reopenStart
        assertEquals(next, reopened)
        val exportStart = android.os.SystemClock.elapsedRealtime()
        val bytes = ProgressBackup.encode(reopened, BackupSettings(), "1.0.0-beta.5")
        val exportMs = android.os.SystemClock.elapsedRealtime() - exportStart
        assertTrue(profileFile.length() <= LOCAL_PROFILE_MAX_BYTES)
        assertTrue(bytes.size <= ProgressBackup.MAX_BYTES)
        val decodeStart = android.os.SystemClock.elapsedRealtime()
        val preview = ProgressBackup.decode(bytes.inputStream())
        val decodeMs = android.os.SystemClock.elapsedRealtime() - decodeStart
        val destinationFile = File(root, "combined-restored.json")
        val destination = LocalPlayerStore(destinationFile)
        val identity = destination.current().playerId
        val restoreStart = android.os.SystemClock.elapsedRealtime()
        val restored = ProgressBackupStore(destinationFile, preferences).restore(destination, preview)
        val restoreMs = android.os.SystemClock.elapsedRealtime() - restoreStart
        assertEquals(identity, restored.playerId)
        assertEquals(next.records, restored.records)
        assertEquals(next.dailyResults, restored.dailyResults)
        assertEquals(next.archivedSoloTotals, restored.archivedSoloTotals)
        assertEquals(next.ownedCosmeticIds, restored.ownedCosmeticIds)
        assertEquals(next.earnedAchievementIds, restored.earnedAchievementIds)
        assertEquals(restored, LocalPlayerStore(destinationFile).current())
        println("COMBINED_STORAGE_ELAPSED,${profileFile.length()},${bytes.size},$initialMs,$pruneMs,$reopenMs,$exportMs,$decodeMs,$restoreMs")
    }
}
