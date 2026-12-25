package com.playereden.sudokutogether

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.playereden.sudokutogether.core.SoloProgress
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** A deliberately narrow projection: no profile, puzzle cells, IDs, dates or LAN information. */
internal data class ResultCardData private constructor(
    val daily: Boolean, val difficulty: String, val elapsedMs: Long,
    val moves: Int, val assisted: Boolean, val hints: Int, val checks: Int
) {
    val heading get() = if (daily) "Daily challenge complete" else "Puzzle completed"
    val assistance get() = if (assisted) "Assisted" else "Unassisted"
    val time get() = formatElapsed(elapsedMs)
    val checkLabel get() = if (checks == 9999) "9999+" else checks.toString()
    fun text() = listOf(
        "GridMates: Sudoku — $heading", "$difficulty · $time",
        "$moves moves · $assistance", "Hints: $hints · Checks: $checkLabel",
        "Offline, self-reported result", "Good puzzles. Good company."
    ).joinToString("\n")

    companion object {
        fun from(saved: SoloProgress?, sessionId: String, daily: Boolean): ResultCardData? {
            if (saved == null || !saved.completed || saved.id != sessionId ||
                saved.elapsedMs < 0 || saved.moves < 0 || saved.hintsUsed < 0 || saved.checksUsed < 0) return null
            val grade = when (saved.puzzle.difficulty) {
                "EASY" -> "Easy"
                "MEDIUM" -> "Medium"
                "HARD" -> "Hard"
                else -> "Unrated"
            }
            return ResultCardData(daily, grade, saved.elapsedMs, saved.moves,
                saved.assisted, saved.hintsUsed, saved.checksUsed)
        }
    }
}

/** Separate authority and path, never the retired APK installer provider. */
class ResultCardFileProvider : FileProvider()

internal object ResultCardExport {
    const val WIDTH = 1080
    const val HEIGHT = 1350
    const val DIRECTORY = "result_cards"
    const val GAME_PAGE_URL = "https://sir-spudacus.itch.io/gridmates-sudoku"
    fun authority(context: Context) = context.packageName + ".resultcards"

    fun render(context: Context, data: ResultCardData): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val forest = 0xff244838.toInt()
        val cream = 0xfffaf4e5.toInt()
        val gold = 0xffdfbf76.toInt()
        val ink = 0xff253b30.toInt()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        fun panel(l: Float, t: Float, r: Float, b: Float, radius: Float, color: Int) {
            paint.color = color
            canvas.drawRoundRect(RectF(l,t,r,b),radius,radius,paint)
        }
        fun line(text: String, y: Float, size: Float, color: Int, serif: Boolean = false, bold: Boolean = false, maxWidth: Float = 920f) {
            paint.color = color
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(if (serif) "serif" else "sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            paint.textSize = size
            val width = paint.measureText(text)
            if (width > maxWidth) paint.textSize = size * maxWidth / width
            canvas.drawText(text,540f,y,paint)
        }
        canvas.drawColor(forest)
        panel(32f,32f,1048f,1318f,40f,gold)
        panel(42f,42f,1038f,1308f,34f,cream)
        panel(72f,72f,1008f,270f,24f,forest)
        val mark = context.getDrawable(approvedGridMatesHeaderDrawable())
        if (mark != null) {
            val side = 132
            val w = mark.intrinsicWidth.coerceAtLeast(1)
            val h = mark.intrinsicHeight.coerceAtLeast(1)
            val scale = side.toFloat() / maxOf(w,h)
            val dw = (w * scale).toInt().coerceAtLeast(1)
            val dh = (h * scale).toInt().coerceAtLeast(1)
            mark.setBounds(540-dw/2, 145-dh/2, 540-dw/2+dw, 145-dh/2+dh)
            mark.draw(canvas)
        }
        line("GRIDMATES  ·  SUDOKU",241f,42f,cream,bold=true)
        line(data.heading,350f,60f,forest,serif=true,bold=true)
        line(data.difficulty.uppercase(java.util.Locale.ROOT),419f,40f,ink,bold=true)
        panel(112f,468f,968f,744f,28f,forest)
        line("COMPLETION TIME",537f,36f,gold,bold=true)
        line(data.time,670f,100f,cream,serif=true,bold=true,maxWidth=790f)
        line(data.assistance,831f,58f,forest,bold=true)
        line("${data.moves} moves",904f,44f,ink)
        line("Hints: ${data.hints}   ·   Checks: ${data.checkLabel}",974f,39f,ink)
        // Decorative empty grid: never draw or receive any puzzle digits.
        paint.color = forest
        paint.alpha = 50
        paint.strokeWidth = 3f
        for (i in 0..3) {
            val offset = i * 32f
            canvas.drawLine(492f+offset,1030f,492f+offset,1126f,paint)
            canvas.drawLine(492f,1030f+offset,588f,1030f+offset,paint)
        }
        paint.alpha = 255
        line("Offline, self-reported result",1191f,32f,ink)
        line("Good puzzles. Good company.",1251f,37f,forest,serif=true)
        return bitmap
    }

    /** Called only after explicit Share image, never just for opening the preview. */
    fun imageIntent(context: Context, bitmap: Bitmap): Intent {
        require(bitmap.width == WIDTH && bitmap.height == HEIGHT)
        val directory = File(context.cacheDir, DIRECTORY)
        check(directory.isDirectory || directory.mkdirs())
        val cutoff = System.currentTimeMillis() - 24L * 60 * 60 * 1000
        directory.listFiles()?.filter { it.isFile && it.name.startsWith("gridmates-") &&
            it.name.endsWith(".png") && it.lastModified() < cutoff }?.forEach { it.delete() }
        val file = File.createTempFile("gridmates-", ".png", directory)
        try {
            file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            val uri = FileProvider.getUriForFile(context, authority(context), file)
            return Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newUri(context.contentResolver, "GridMates result", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (failure: Exception) {
            file.delete()
            throw failure
        }
    }

    /** Only optional text sharing includes the verified public game page; no network request. */
    fun shareText(data: ResultCardData) = data.text() + "\n\n" + GAME_PAGE_URL

    fun textIntent(data: ResultCardData) = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText(data))
    }
}

@Composable internal fun ResultCardPreview(data: ResultCardData, close: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    val rendered by produceState<Result<Bitmap>?>(null, data, context) {
        value = withContext(Dispatchers.Default) { runCatching { ResultCardExport.render(context, data) } }
    }
    val bitmap = rendered?.getOrNull()
    AlertDialog(
        modifier = Modifier.testTag("result_card_preview"),
        onDismissRequest = { if (!busy) close() },
        title = { Text("Preview result") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (bitmap != null) Image(bitmap.asImageBitmap(), contentDescription = data.text(),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).aspectRatio(0.8f).testTag("result_card_image"))
                else if (rendered == null) Text("Preparing result card…")
                else Text("Image unavailable. You can still share or copy the text.")
                Text("Only these result details are included. Nothing is posted automatically.")
                Text("Shared or copied text also includes the game page:\n" + ResultCardExport.GAME_PAGE_URL,
                    modifier = Modifier.testTag("result_card_text_link"))
                if (error) Text("Sharing is unavailable. You can copy the text instead.")
                TextButton(onClick = {
                    error = runCatching { context.startActivity(Intent.createChooser(ResultCardExport.textIntent(data), "Share result")) }.isFailure
                }, enabled = !busy, modifier = Modifier.testTag("result_card_text")) { Text("Share text") }
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(ResultCardExport.shareText(data)))
                    copied = true
                }, enabled = !busy, modifier = Modifier.testTag("result_card_copy")) {
                    Text(if (copied) "Copied" else "Copy text")
                }
            }
        },
        confirmButton = {
            TextButton(enabled = bitmap != null && !busy, modifier = Modifier.testTag("result_card_share_image"), onClick = {
                val card = bitmap ?: return@TextButton
                busy = true
                error = false
                scope.launch {
                    try {
                        val intent = withContext(Dispatchers.IO) { ResultCardExport.imageIntent(context, card) }
                        context.startActivity(Intent.createChooser(intent, "Share result"))
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        error = true
                    } finally {
                        busy = false
                    }
                }
            }) { Text(if (busy) "Preparing…" else "Share image") }
        },
        dismissButton = { TextButton(onClick = close, enabled = !busy,
            modifier = Modifier.testTag("result_card_cancel")) { Text("Cancel") } }
    )
}
