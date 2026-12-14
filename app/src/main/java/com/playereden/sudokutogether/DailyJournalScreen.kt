package com.playereden.sudokutogether

import androidx.activity.compose.BackHandler
import android.content.Intent
import android.content.ActivityNotFoundException
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playereden.sudokutogether.core.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable internal fun DailyJournalScreen(profile: LocalPlayerData, todayDate: String, back: () -> Unit) {
    val context = LocalContext.current
    var shareError by remember { mutableStateOf(false) }
    val today = LocalDate.parse(todayDate)
    val current = YearMonth.from(today)
    var month by remember(todayDate) { mutableStateOf(current) }
    var selected by remember(todayDate) { mutableStateOf(todayDate) }
    val days = remember(profile,month,today) { DailyJournal.month(profile,month,today) }
    val selectedDay = days.firstOrNull { it.date == selected }
    val weekProgress = remember(profile,selected,today) { DailyJournal.weekProgress(profile,LocalDate.parse(selected),today) }
    val monthProgress = remember(profile,month,today) { DailyJournal.monthProgress(profile,month,today) }
    BackHandler(onBack = back)
    Column(Modifier.fillMaxSize().testTag("daily_journal").verticalScroll(rememberScrollState()).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = back, modifier = Modifier.heightIn(min = 48.dp).testTag("daily_journal_back")) { Text("Back to Daily", color = Forest) }
            Text("Daily Journal", color = Forest, fontFamily = FontFamily.Serif, fontSize = 26.sp)
            Surface(color = Paper, shape = RoundedCornerShape(19.dp), border = BorderStroke(1.dp, Rule)) {
                Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { month = month.minusMonths(1); selected = month.atDay(1).toString() },
                            modifier = Modifier.testTag("journal_previous")) { Text("‹", modifier = Modifier.semantics { contentDescription = "Previous month" }, fontSize = 24.sp) }
                        Text(month.format(DateTimeFormatter.ofPattern("MMMM uuuu",Locale.ENGLISH)),
                            modifier = Modifier.weight(1f).testTag("journal_month"), color = Forest,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { month = month.plusMonths(1); selected = month.atDay(1).toString() },
                            enabled = month < current, modifier = Modifier.testTag("journal_next")) { Text("›", modifier = Modifier.semantics { contentDescription = "Next month" }, fontSize = 24.sp) }
                    }
                    Row(Modifier.fillMaxWidth()) {
                        listOf("M","T","W","T","F","S","S").forEach {
                            Text(it, Modifier.weight(1f), color = Muted, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                    val offset = month.atDay(1).dayOfWeek.value - 1
                    val padded = List<JournalDay?>(offset) { null } + days
                    padded.chunked(7).forEach { week ->
                        Row(Modifier.fillMaxWidth()) {
                            (week + List<JournalDay?>(7-week.size) { null }).forEach { day ->
                                if (day == null) Spacer(Modifier.weight(1f).height(48.dp))
                                else {
                                    val status = when {
                                        day.result != null -> "completed"
                                        day.inProgress -> "in progress"
                                        day.future -> "future"
                                        else -> "not completed"
                                    }
                                    Surface(onClick = { selected = day.date }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                        .semantics { contentDescription = "${day.date}, $status"; this.selected = day.date == selected }
                                        .testTag("journal_day_${day.date}"),
                                        color = if (day.date == selected) GoldTint else Paper,
                                        shape = RoundedCornerShape(6.dp)) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                            Text(LocalDate.parse(day.date).dayOfMonth.toString(), color = if (day.future) Muted else Forest)
                                            Text(when { day.result != null -> "✓"; day.inProgress -> "•"; else -> " " }, color = Forest, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Text("✓ Completed   • In progress", color = Muted, fontSize = 12.sp)
                }
            }
            selectedDay?.let { day ->
                Text(dailyDisplayDate(day.date), color = Forest, fontWeight = FontWeight.Bold)
                val result = day.result
                if (result != null) {
                    val seconds = result.elapsedMs / 1000
                    Text("${result.difficulty.lowercase(Locale.ENGLISH).replaceFirstChar { it.uppercase() }} · ${seconds/60}m ${seconds%60}s", color = Forest)
                    Text("Hints: ${result.hintsUsed} · Checks: ${result.checksUsed}", color = Muted)
                    Text(if (result.assisted) "Assisted completion" else "Unassisted completion", color = Muted)
                    OutlinedButton(onClick = {
                        shareError = false
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, DailyResultShare.format(result))
                        }
                        try {
                            context.startActivity(Intent.createChooser(intent,"Share Daily result"))
                        } catch (_: ActivityNotFoundException) {
                            shareError = true
                        }
                    }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("journal_share_result")) {
                        Text("Share result")
                    }
                    if (shareError) Text("No sharing app is available.", color = Muted)
                } else Text(when { day.inProgress -> "In progress"; day.future -> "Upcoming"; else -> "No recorded completion" }, color = Muted)
            }
            Surface(color = Paper, shape = RoundedCornerShape(19.dp), border = BorderStroke(1.dp, Rule)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Accomplishments", color = Forest, fontWeight = FontWeight.Bold)
                    JournalProgressRow("Selected week",weekProgress,"journal_week_progress")
                    JournalProgressRow("Selected month",monthProgress,"journal_month_progress")
                    Text("Every completed puzzle counts. No streak required.", color = Muted, fontSize = 12.sp)
                }
            }
            Surface(color = GoldTint, shape = RoundedCornerShape(19.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Annual collection · ${profile.dailyCollection.size} / 365", color = Forest, fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("journal_annual_total"))
                    LinearProgressIndicator(progress = { profile.dailyCollection.size / 365f }, modifier = Modifier.fillMaxWidth(),
                        color = Forest, trackColor = Rule)
                    selectedDay?.let {
                        if (it.collected) Text("Selected calendar slot collected", color = Forest)
                    }
                    val activation = DailySchedule.RELEASE_ACTIVATION_DATE
                    Text(when {
                        activation == null -> "Annual collection is not active yet."
                        today.isBefore(LocalDate.parse(activation)) -> "Annual collection begins ${dailyDisplayDate(activation)}."
                        else -> "Annual collection is active."
                    }, color = Forest, modifier = Modifier.testTag("journal_annual_eligibility"))
                    Text("Finish the day's new Daily on the same date after the event begins to collect its calendar slot. Hints and checks are welcome.", color = Muted)
                    Text("Missed slots return each year. Older puzzles still count in your Journal. February 29 is outside the 365-slot collection.", color = Muted, fontSize = 12.sp)
                    HorizontalDivider(color = Rule)
                    Text("Daily rewards", color = Forest, fontWeight = FontWeight.Bold)
                    DailyRewards.catalog.forEach { reward ->
                        val earned = reward.id in profile.ownedCosmeticIds
                        Row(Modifier.fillMaxWidth().testTag("journal_reward_${reward.id}"),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(reward.name, color = Forest)
                                Text("${reward.requiredSlots} unique calendar slots", color = Muted, fontSize = 12.sp)
                            }
                            Text(if (earned) "Earned" else "Locked", color = if (earned) Forest else Muted,
                                fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun JournalProgressRow(label: String, progress: DailyPeriodProgress, tag: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Forest, modifier = Modifier.weight(1f))
            Text("${progress.completed} / ${progress.possible}", color = Forest, fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag(tag))
        }
        LinearProgressIndicator(progress = { progress.completed.toFloat() / progress.possible.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth(), color = Forest, trackColor = Rule)
        Text("${progress.unassisted} unassisted · ${progress.assisted} assisted", color = Muted, fontSize = 12.sp)
    }
}
