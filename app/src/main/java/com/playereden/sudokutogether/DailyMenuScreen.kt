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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.playereden.sudokutogether.core.*

/** Daily presentation only: opening this menu never creates or modifies a puzzle. */
@Composable internal fun DailyMenuScreen(state: GameUiState, actions: GameActions, back: () -> Unit) {
    val days = remember(state.todayDate, state.profile.records, state.profile.dailyProgress) {
        DailyActivity.recentSevenDays(state.todayDate, state.profile.records, state.profile.dailyProgress)
    }
    val saved = state.profile.dailyProgress.firstOrNull { it.date == state.todayDate }
    val done = days.lastOrNull()?.complete == true
    val finished = days.count { it.complete }
    val recentDays = days.map { Triple(it.weekday, it.date, if (it.complete) 2 else if (it.inProgress) 1 else 0) }
    val records = state.profile.records
    val total = remember(records) { DailyChallenge.completedDays(records) }
    val goal = remember(records, state.profile.ownedCosmeticIds) {
        Cosmetics.nextDailyGoal(records, state.profile.ownedCosmeticIds)
    }
    Column(Modifier.fillMaxSize().testTag("daily_menu").verticalScroll(rememberScrollState())
        .padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = back, modifier = Modifier.heightIn(min = 48.dp).testTag("daily_menu_back")) { Text("Back home") }
            Text("Daily puzzle", color = Forest, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            (state.message ?: state.saveIssue)?.let { Notice(it) }
            Surface(color = Paper, shape = RoundedCornerShape(19.dp), border = BorderStroke(1.dp, Rule)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.todayDate + " · Easy", color = Muted)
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
                        Text("Next collection goal: ${item.name}", color = Forest)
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
