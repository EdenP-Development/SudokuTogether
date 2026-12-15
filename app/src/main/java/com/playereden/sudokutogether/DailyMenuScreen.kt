package com.playereden.sudokutogether

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.unit.*
import com.playereden.sudokutogether.core.*

/** Display only; never use this value as a puzzle or persistence key. */
internal fun dailyDisplayDate(date: String, compact: Boolean = false): String =
    try {
        LocalDate.parse(date).format(DateTimeFormatter.ofPattern(
            if (compact) "MMM d, uuuu" else "MMMM d, uuuu", Locale.ENGLISH))
    } catch (_: java.time.DateTimeException) { date }

/** Saved board and recorded result take precedence over the current schedule. */
internal fun dailyDisplayedDifficulty(state: GameUiState): String =
    state.profile.dailyProgress.firstOrNull { it.date == state.todayDate }?.solo?.puzzle?.difficulty
        ?: state.profile.dailyResults.firstOrNull { it.date == state.todayDate }?.difficulty
        ?: DailySchedule.difficulty(state.todayDate, DailySchedule.versionFor(state.todayDate, DailySchedule.RELEASE_ACTIVATION_DATE))

/** Daily presentation only: opening this menu never creates or modifies a puzzle. */
@Composable internal fun DailyMenuScreen(state: GameUiState, actions: GameActions, back: () -> Unit) {
    var journalOpen by remember { mutableStateOf(false) }
    if (journalOpen) {
        DailyJournalScreen(state.profile, state.todayDate) { journalOpen = false }
        return
    }
    val days = remember(state.todayDate, state.profile) {
        val completedDates = state.profile.dailyResults.map { it.date }.toSet()
        DailyActivity.recentSevenDays(state.todayDate, state.profile.records, state.profile.dailyProgress).map {
            if (it.date in completedDates) it.copy(complete = true, inProgress = false) else it
        }
    }
    val saved = state.profile.dailyProgress.firstOrNull { it.date == state.todayDate }
    val done = days.lastOrNull()?.complete == true
    val finished = days.count { it.complete }
    val recentDays = days.map { Triple(it.weekday, it.date, if (it.complete) 2 else if (it.inProgress) 1 else 0) }
    val records = state.profile.records
    val total = remember(state.profile) { DailyLedger.preserve(state.profile).dailyResults.size }
    val goal = remember(records, state.profile.ownedCosmeticIds, state.profile.dailyResults, state.profile.archivedSoloTotals) {
        Cosmetics.nextDailyGoal(records, state.profile.ownedCosmeticIds, state.profile.dailyResults, state.profile.archivedSoloTotals)
    }
    Column(Modifier.fillMaxSize().testTag("daily_menu").verticalScroll(rememberScrollState())
        .padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = back, modifier = Modifier.heightIn(min = 48.dp).testTag("daily_menu_back"),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) {
                GameIcon(GameSymbol.RIGHT, color = Forest, modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = 180f })
                Spacer(Modifier.width(6.dp))
                Text("Home", color = Forest)
            }
            Text("Daily puzzle", color = Forest, fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp)
            (state.message ?: state.saveIssue)?.let { Notice(it) }
            Surface(color = Paper, shape = RoundedCornerShape(19.dp), border = BorderStroke(1.dp, Rule)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(dailyDisplayDate(state.todayDate) + " · " + difficultyName(dailyDisplayedDifficulty(state)), color = Muted,
                        modifier = Modifier.testTag("daily_display_date"))
                    Text(when { done -> "Completed"; saved != null -> "In progress"; else -> "Ready" }, color = Forest)
                    if (done && saved == null) {
                        Text("Today's result is recorded. The review board is no longer saved.", color = Muted)
                    } else {
                        GamePrimaryButton(when { done -> "Review today's puzzle"; saved != null -> "Continue today's puzzle"; else -> "Play today's puzzle" },
                            actions.daily, enabled = !state.busy && !state.localSaveBlocked,
                            modifier = Modifier.testTag("daily_today_action"))
                    }
                }
            }
            DailyEventCard(state.todayDate)
            OutlinedButton(onClick = { journalOpen = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("daily_journal_open")) { Text("Daily Journal") }
            Surface(color = GoldTint, shape = RoundedCornerShape(19.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Recent activity", color = Forest, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("$finished / 7", color = Forest, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("daily_seven_day_summary"))
                Text("past 7 days", color = Muted, fontSize = 10.sp,
                    modifier = Modifier.weight(1f))
                if (LocalDensity.current.fontScale <= 1.3f) {
                    Row(Modifier.testTag("daily_seven_day_history"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        recentDays.forEach { (weekday, date, status) ->
                            Column(Modifier.clearAndSetSemantics {
                                testTag = "daily_weekday_${weekday.take(2)}"
                                    contentDescription = "${weekday.take(2)}, $date: " + when(status) {
                                    2 -> "completed"; 1 -> "in progress"; else -> "not completed"
                                }
                            }, horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(weekday.take(2), color = Muted, fontSize = 9.sp, lineHeight = 12.sp)
                                Box(Modifier.size(16.dp)
                                    .background(if (status == 2) Forest else Paper, CircleShape)
                                    .border(
                                        width = if (status == 1) 1.5.dp else 0.dp,
                                        color = if (status == 1) Gold else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                    contentAlignment = Alignment.Center) {
                                    when (status) {
                                        2 -> GameIcon(GameSymbol.CHECK, OnForest, Modifier.size(10.dp))
                                        1 -> Box(Modifier.size(6.dp).background(Gold, CircleShape))
                                    }
                                }
                            }
                        }
                    }
                }
            }
                }
            }
            Surface(color = Paper, shape = RoundedCornerShape(19.dp), border = BorderStroke(1.dp, Rule)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your Daily progress", color = Forest, fontWeight = FontWeight.Bold)
                    Text("$total recorded Daily ${if (total == 1) "date" else "dates"} completed",
                        modifier = Modifier.testTag("daily_recorded_total"), color = Forest)
                    goal?.let { (item, progress) ->
                        Text("Next collection goal", color = Muted, fontSize = 12.sp)
                        Text(item.name, color = Forest, fontWeight = FontWeight.SemiBold)
                        Text("${progress.alternateCurrent} / ${progress.alternateTarget} different Daily puzzles",
                            modifier = Modifier.testTag("daily_next_goal"), color = Muted)
                        LinearProgressIndicator(progress = { (progress.alternateCurrent.toFloat() / progress.alternateTarget).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(), color = Forest, trackColor = Rule)
                    } ?: Text("All existing Daily collection goals are available.", color = Muted)
                }
            }
        }
    }
}

/** Local date only: no network, timer service, or yearly ownership reset. */
@Composable private fun DailyEventCard(todayDate: String) {
    val activation = DailySchedule.RELEASE_ACTIVATION_DATE ?: return
    val remaining = DailySchedule.daysUntilActivation(todayDate, activation) ?: return
    Surface(color = GoldTint, shape = RoundedCornerShape(19.dp), modifier = Modifier.fillMaxWidth().testTag("daily_event_card")) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (remaining > 0) "UPCOMING EVENT" else "DAILY COLLECTION", color = Muted, fontSize = 12.sp)
            Text("A Year of Puzzles", color = Forest, fontFamily = FontFamily.Serif,
                fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            if (remaining > 0) {
                Text("Coming ${dailyDisplayDate(activation)}", color = Forest)
                Text(if (remaining == 1L) "1 day to go" else "$remaining days to go",
                    color = Forest, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("daily_event_countdown"))
                Text("Get ready! 365 calendar slots and six special rewards await. Today's original Daily is still playable.", color = Muted)
            } else {
                Text(if (todayDate == activation) "Welcome! Your Daily adventure begins today." else "Your Daily adventure continues.",
                    color = Forest, modifier = Modifier.testTag("daily_event_active"))
                Text("Fresh puzzles every day. Medium on Wednesdays, Hard on Saturdays, Easy on other days.", color = Muted)
            }
        }
    }
}
