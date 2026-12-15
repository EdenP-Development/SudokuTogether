package com.playereden.sudokutogether

import android.util.AtomicFile
import com.playereden.sudokutogether.core.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.util.UUID

/** A verified primary plus a last-good private recovery snapshot. Schema 1 stays compatible. */
class LocalPlayerStore internal constructor(file: File, private val profileMaxBytes: Long) {
    constructor(file: File) : this(file, LOCAL_PROFILE_MAX_BYTES)

    init { require(profileMaxBytes in 1..LOCAL_PROFILE_MAX_BYTES) }
    private val atomic = AtomicFile(file)
    private val recovery = AtomicFile(File(file.path + ".recovery"))
    private val json = Json { encodeDefaults = true }
    var recoveryWarning: String?
        private set
    var canSave: Boolean
        private set
    private var needsRepair = false
    private var data: LocalPlayerData

    init {
        // AtomicFile.openRead reconciles/deletes sidecars, even before decoding.
        // Inspect committed candidates without changing any source bytes first.
        val primary = runCatching { read(atomic) }.getOrNull()
        val backup = runCatching { read(recovery) }.getOrNull()
        val loaded = primary ?: backup
        if (loaded != null) {
            // Old saves remain readable. Keep already-earned unlocks in memory;
            // only write the upgraded profile during a normal verified save.
            data = Achievements.preserveEarned(Cosmetics.preserveEarned(DailyLedger.preserve(loaded)))
            val preserve = buildList {
                if (primary == null || hasSidecars(atomic)) addAll(sources(atomic))
                if (backup == null || hasSidecars(recovery)) addAll(sources(recovery))
            }
            canSave = preserveSources(preserve)
            needsRepair = primary == null || preserve.isNotEmpty() || data != loaded
            recoveryWarning = when {
                !canSave -> "Saved progress was recovered, but saving is paused because the damaged file could not be preserved. Check phone storage and reopen the app."
                primary == null -> "Your last healthy local backup was recovered. Recent changes may be missing."
                hasSidecars(atomic) -> "An interrupted local save was recovered. Recent changes may be missing."
                else -> null
            }
        } else if (!exists(atomic) && !exists(recovery)) {
            data = LocalPlayerData(); canSave = true; recoveryWarning = null
        } else {
            // Read-only placeholder. No source file has been reconciled or reset.
            data = LocalPlayerData(); canSave = false
            recoveryWarning = "Local progress could not be read. Your existing files are preserved and saving is paused. Reopen the app after checking phone storage."
        }
    }

    private fun sources(file: AtomicFile): List<File> =
        listOf(file.baseFile, File(file.baseFile.path + ".bak"), File(file.baseFile.path + ".new")).filter { it.exists() }
    private fun exists(file: AtomicFile): Boolean = sources(file).isNotEmpty()
    private fun hasSidecars(file: AtomicFile): Boolean = sources(file).any { it != file.baseFile }

    private fun read(file: AtomicFile): LocalPlayerData? {
        if (!exists(file)) return null
        // Legacy .bak is the authoritative pre-transaction save; .new is never committed.
        val legacyBackup = File(file.baseFile.path + ".bak")
        val candidate = if (legacyBackup.exists()) legacyBackup else file.baseFile
        val text = candidate.inputStream().use {
            if (it.channel.size() > profileMaxBytes) throw IOException("Local progress is too large to read safely.")
            // Reject malformed UTF-8 instead of silently changing saved identity or text.
            it.readBytes().decodeToString(throwOnInvalidSequence = true)
        }
        return json.decodeFromString<LocalPlayerData>(text).also(::validateLocalPlayerData)
    }

    private fun preserveSources(sources: List<File>): Boolean = runCatching {
        sources.forEach { source ->
            if (!source.isFile || source.length() > LOCAL_PROFILE_MAX_BYTES) throw IOException("Cannot preserve damaged progress.")
            val archive = AtomicFile(File(source.path + ".unreadable-" + UUID.randomUUID()))
            writeVerifiedAtomic(archive, source.readBytes())
        }
        true
    }.getOrDefault(false)

    @Synchronized fun current(): LocalPlayerData = data

    @Synchronized fun update(transform: (LocalPlayerData) -> LocalPlayerData): LocalPlayerData {
        if (!canSave) throw IOException("Existing local progress needs recovery. It has not been replaced.")
        val proposed = DailyLedger.preserve(transform(data))
        // Archive the evicted prefix in the same transaction as the new record window.
        // Legacy duplicate records remain readable; normalize only for accounting.
        val archive = if (data.records == proposed.records) data.archivedSoloTotals else
            LifetimeStatistics.archiveSoloEvicted(data.records.distinctBy { it.id }, proposed.records.distinctBy { it.id }, data.archivedSoloTotals)
        // Normal updates are monotonic for earned rewards: even a future caller
        // rebuilding a profile cannot accidentally drop previous ownership.
        // Explicit, confirmed portable restore uses replaceForRestore instead.
        val next = Achievements.preserveEarned(Cosmetics.preserveEarned(proposed.copy(
            ownedCosmeticIds = (data.ownedCosmeticIds + proposed.ownedCosmeticIds).distinct(),
            earnedAchievementIds = (data.earnedAchievementIds + proposed.earnedAchievementIds).distinct(),
            dailyResults = DailyLedger.merge(data.dailyResults, proposed.dailyResults),
            dailyCollection = DailyCollection.merge(data.dailyCollection, proposed.dailyCollection),
            archivedSoloTotals = archive
        )))
        require(next.playerId == data.playerId)
        validateLocalPlayerData(next)
        if (next == data && !needsRepair) return data
        // Preflight both payloads before touching either committed copy.
        val nextBytes = encodeProfile(next)
        val previousBytes = encodeProfile(data)
        writeVerifiedAtomic(recovery, previousBytes)
        writeVerifiedAtomic(atomic, nextBytes)
        data = next; needsRepair = false
        return data
    }

    /** Return a successful gift receipt only after the existing verified save commits. */
    @Synchronized fun redeemGift(input: String): CosmeticRedeem.Result =
        redeemGiftWith(input, CosmeticRedeem::redeem)

    /** Internal transaction seam; the public entry point always uses the production catalog. */
    @Synchronized internal fun redeemGiftWith(input: String,
        evaluate: (LocalPlayerData, String) -> CosmeticRedeem.Result): CosmeticRedeem.Result {
        val receipt = evaluate(data, input)
        if (receipt.status != CosmeticRedeem.Status.REDEEMED) return receipt
        val saved = update { receipt.profile }
        return receipt.copy(profile = saved)
    }

    @Synchronized internal fun replaceForRestore(next: LocalPlayerData, rollback: Boolean) {
        if (!canSave && (!rollback || !preserveSources(sources(atomic) + sources(recovery)))) {
            throw IOException("Existing local progress needs recovery. It has not been replaced.")
        }
        // Only replaying our private journal can recover an identity that had not yet been saved.
        require(rollback || next.playerId == data.playerId)
        val migrated = Achievements.preserveEarned(Cosmetics.preserveEarned(DailyLedger.preserve(next)))
        validateLocalPlayerData(migrated)
        // The separate transaction journal protects the previous pair. Both normal
        // profile copies must agree with the settings after the restore commits.
        val bytes = encodeProfile(migrated)
        writeVerifiedAtomic(recovery, bytes)
        writeVerifiedAtomic(atomic, bytes)
        if (read(atomic) != migrated || read(recovery) != migrated) throw IOException("Restored progress could not be reloaded.")
        data = migrated
        needsRepair = false
        canSave = true
        recoveryWarning = null
    }

    @Synchronized internal fun verifyRestoredProfile() {
        val persisted = runCatching { read(atomic) }.getOrNull() ?: read(recovery)
        if (!canSave || persisted != data) throw IOException("Restored progress could not be reloaded.")
    }

    private fun encodeProfile(saved: LocalPlayerData): ByteArray {
        val bytes = json.encodeToString(saved).toByteArray(Charsets.UTF_8)
        if (bytes.size.toLong() > profileMaxBytes) throw IOException("Local progress is too large to save safely.")
        return bytes
    }
}

internal const val LOCAL_PROFILE_MAX_BYTES = 64L * 1024 * 1024

internal fun writeVerifiedAtomic(file: AtomicFile, bytes: ByteArray) {
    val stream = file.startWrite()
    try {
        stream.write(bytes)
        stream.fd.sync()
        file.finishWrite(stream)
        // Some framework versions log file failures instead of throwing.
        val verified = file.openRead().use { input ->
            input.channel.size() == bytes.size.toLong() && input.readBytes().contentEquals(bytes)
        }
        if (!verified) throw IOException("The local save could not be verified.")
    } catch (error: Exception) {
        file.failWrite(stream)
        throw if (error is IOException) error else IOException("The local save failed.", error)
    }
}

internal fun validateLocalPlayerData(saved: LocalPlayerData) {
    LifetimeStatistics.validateSoloArchive(saved.archivedSoloTotals)
    if (saved.archivedSoloTotals != LifetimeTotals()) LifetimeStatistics.summarize(saved.records.filter { it.mode == SOLO }, saved.archivedSoloTotals)
    DailyLedger.validate(saved.dailyResults)
    DailyCollection.validate(saved.dailyCollection)
    require(saved.schema == 1 && saved.playerId.length in 1..128 && saved.records.size <= MAX_RECORDS)
    require(saved.ownedCosmeticIds.size <= Cosmetics.knownIds.size &&
        saved.ownedCosmeticIds.toSet().size == saved.ownedCosmeticIds.size &&
        saved.ownedCosmeticIds.all { it in Cosmetics.knownIds })
    require(saved.earnedAchievementIds.size <= Achievements.knownIds.size &&
        saved.earnedAchievementIds.toSet().size == saved.earnedAchievementIds.size &&
        saved.earnedAchievementIds.all { it in Achievements.knownIds })
    fun validCell(cell: Cell): Boolean = cell.value in 0..9 && cell.notes in 0..511 &&
        cell.revision >= 0 && (cell.value == 0 || cell.notes == 0)
    fun validateProgress(solo: SoloProgress) {
        require(solo.id.isNotBlank() && solo.cells.size == 81 && solo.puzzle.clues.size == 81 && solo.elapsedMs >= 0 && solo.moves >= 0)
        require(solo.puzzle.clues.all { it in 0..9 } && Sudoku.conflicts(solo.puzzle.clues).isEmpty())
        require(solo.history.size <= 128 && solo.cells.all { validCell(it) && it.revision <= solo.moves } &&
            solo.hintsUsed in 0..9999 && solo.checksUsed in 0..9999)
        require(solo.history.all { undo ->
            undo.cell in 0..80 && solo.puzzle.clues[undo.cell] == 0 && validCell(undo.before) &&
                undo.before.revision < solo.moves && undo.relatedBefore.size <= 20 &&
                undo.relatedBefore.all { (i, previous) ->
                    i in 0..80 && i != undo.cell && solo.puzzle.clues[i] == 0 &&
                        SudokuAssistance.isPeer(i, undo.cell) && validCell(previous) &&
                        previous.value == 0 && previous.revision < solo.moves
                }
        })
        require(solo.puzzle.clues.indices.all { i -> solo.puzzle.clues[i] == 0 || solo.cells[i].value == solo.puzzle.clues[i] })
        require(solo.completed == Sudoku.complete(solo.puzzle, solo.cells.map { it.value }))
    }
    saved.activeSolo?.let(::validateProgress)
    require(saved.dailyProgress.size <= DailyChallenge.MAX_SAVED_DAYS)
    require(saved.dailyProgress.map { it.date }.toSet().size == saved.dailyProgress.size)
    saved.dailyProgress.forEach { daily ->
        require(runCatching { java.time.LocalDate.parse(daily.date).toString() == daily.date }.getOrDefault(false))
        require(daily.solo.puzzle.difficulty == DailySchedule.difficulty(daily.date, daily.scheduleVersion))
        validateProgress(daily.solo)
    }
    require(saved.records.all { it.id.isNotBlank() && it.elapsedMs >= 0 && it.moves >= 0 &&
        it.hintsUsed in 0..9999 && it.checksUsed in 0..9999 && (it.checksUsed == 0 || it.assisted) })
}
