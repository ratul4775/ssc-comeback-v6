package com.ssccomeback.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.data.DuasData
import com.ssccomeback.app.data.SscData
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.MistakeItem
import com.ssccomeback.app.model.StudySession
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerAndStatsScreen(
    settings: AppSettings,
    sessions: List<StudySession>,
    mistakes: List<MistakeItem>,
    todayKey: String,
    initialSection: Int = 0, // 0 = Timer & Stats, 1 = Focus Dua, 2 = Mistake Log
    onBack: () -> Unit,
    onSaveSession: (StudySession) -> Unit,
    onUpdateMistakes: (List<MistakeItem>) -> Unit
) {
    val context = LocalContext.current
    var section by remember(initialSection) { mutableIntStateOf(initialSection) }
    var statsScopeToday by remember { mutableStateOf(true) }

    // Subject-wise live timer state
    var selectedSubjectId by remember { mutableStateOf(SscData.subjects.first().id) }
    var running by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableLongStateOf(0L) }
    var showAddMistake by remember { mutableStateOf(false) }

    val selectedSubject = remember(selectedSubjectId) {
        SscData.subjects.find { it.id == selectedSubjectId } ?: SscData.subjects.first()
    }

    LaunchedEffect(running) {
        while (running) {
            delay(1000L)
            elapsedSec += 1L
        }
    }

    // Breathing pulse animation when timer is actively running
    val pulseTransition = rememberInfiniteTransition(label = "timerPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    val todaySessions = remember(sessions, todayKey) { sessions.filter { it.dateKey == todayKey } }
    val todayTotalSec = remember(todaySessions) { todaySessions.sumOf { it.durationSec } }
    val allTimeTotalSec = remember(sessions) { sessions.sumOf { it.durationSec } }
    val scopedSessions = if (statsScopeToday) todaySessions else sessions
    val scopedTotalSec = if (statsScopeToday) todayTotalSec else allTimeTotalSec

    val perSubjectMap = remember(scopedSessions) {
        scopedSessions.groupBy { it.subjectName }
            .mapValues { (_, list) -> list.sumOf { it.durationSec } }
            .entries
            .sortedByDescending { it.value }
    }
    val maxSubjectSec = (perSubjectMap.firstOrNull()?.value ?: 1L).coerceAtLeast(1L)

    val dailyGoalSec = (settings.dailyStudyGoalMinutes.coerceAtLeast(30)) * 60L
    val goalProgress by animateFloatAsState(
        targetValue = (todayTotalSec.toFloat() / dailyGoalSec.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "goalProg"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.TextPrimary)
                }
                Column {
                    Text(
                        text = when (section) {
                            0 -> "Subject Timer & Stats"
                            1 -> "Focus & Ease Dua"
                            else -> "Mistake Log"
                        },
                        color = AppColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (section) {
                            0 -> "Track exact study time per subject"
                            1 -> "Authentic Quran & Hadith duas"
                            else -> "Track & fix repeated exam errors"
                        },
                        color = AppColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                }
            }
            if (section == 2) {
                IconButton(
                    onClick = { showAddMistake = true },
                    modifier = Modifier.size(38.dp).background(AppColors.Red, CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Mistake", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Segmented Nav
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(14.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HubTab("Timer", section == 0, Modifier.weight(1f)) { section = 0 }
            HubTab("Dua", section == 1, Modifier.weight(1f)) { section = 1 }
            HubTab("Mistakes", section == 2, Modifier.weight(1f)) { section = 2 }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = section,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
            label = "hubSection"
        ) { currentSection ->
            when (currentSection) {
                0 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Live Stopwatch Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.Card, RoundedCornerShape(22.dp))
                                .border(1.dp, if (running) AppColors.Red else AppColors.Hairline, RoundedCornerShape(22.dp))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .alpha(if (running) pulseAlpha else 0.35f)
                                        .background(if (running) AppColors.Red else AppColors.TextMuted, CircleShape)
                                )
                                Text(
                                    text = if (running) "RECORDING • ${selectedSubject.shortName}" else "SELECT SUBJECT • ${selectedSubject.shortName}",
                                    color = if (running) AppColors.Red else AppColors.TextMuted,
                                    fontFamily = AppType.Mono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = NotificationHelper.formatDuration(elapsedSec),
                                color = if (running) AppColors.White else AppColors.TextPrimary,
                                fontFamily = AppType.Mono,
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(14.dp))

                            // Subject picker chips
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SscData.subjects.forEach { subj ->
                                    val active = subj.id == selectedSubjectId
                                    Box(
                                        modifier = Modifier
                                            .background(if (active) AppColors.Red else Color.Black, RoundedCornerShape(999.dp))
                                            .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, RoundedCornerShape(999.dp))
                                            .clickable {
                                                if (!running) {
                                                    selectedSubjectId = subj.id
                                                } else {
                                                    Toast.makeText(context, "Save or pause current timer first", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = subj.shortName,
                                            color = if (active) Color.White else AppColors.TextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { running = !running },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (running) AppColors.CardElevated else AppColors.Red,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Icon(
                                        imageVector = if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (running) "Pause" else "Start", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (elapsedSec >= 5L) {
                                            running = false
                                            onSaveSession(
                                                StudySession(
                                                    id = "ss_${System.currentTimeMillis()}",
                                                    subjectId = selectedSubject.id,
                                                    subjectName = selectedSubject.shortName,
                                                    durationSec = elapsedSec,
                                                    dateKey = todayKey
                                                )
                                            )
                                            Toast.makeText(
                                                context,
                                                "Saved ${NotificationHelper.formatShortDuration(elapsedSec)} for ${selectedSubject.shortName}!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            elapsedSec = 0L
                                        } else {
                                            Toast.makeText(context, "Study at least 5 sec to save", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.1f)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = AppColors.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Save", color = AppColors.White, fontWeight = FontWeight.SemiBold)
                                }

                                IconButton(
                                    onClick = {
                                        running = false
                                        elapsedSec = 0L
                                    },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(Color.Black, RoundedCornerShape(12.dp))
                                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(12.dp))
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = AppColors.TextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // Total Study Time Summary
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TotalTimeCard("Today Total", NotificationHelper.formatShortDuration(todayTotalSec), true, Modifier.weight(1f))
                            TotalTimeCard("All-Time Total", NotificationHelper.formatShortDuration(allTimeTotalSec), false, Modifier.weight(1f))
                        }

                        // Daily Goal Bar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.Card, RoundedCornerShape(18.dp))
                                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                                .padding(15.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Daily Study Goal", color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${todayTotalSec / 60L}m / ${settings.dailyStudyGoalMinutes}m",
                                    color = if (goalProgress >= 1f) AppColors.CheckGreen else AppColors.Red,
                                    fontFamily = AppType.Mono,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { goalProgress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                color = if (goalProgress >= 1f) AppColors.CheckGreen else AppColors.Red,
                                trackColor = AppColors.Hairline
                            )
                        }

                        // Subject-wise Breakdown
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.Card, RoundedCornerShape(18.dp))
                                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Time by Subject", color = AppColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ScopePill("Today", statsScopeToday) { statsScopeToday = true }
                                    ScopePill("All", !statsScopeToday) { statsScopeToday = false }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            if (perSubjectMap.isEmpty()) {
                                Text(
                                    text = "এখনও কোনো study session save করা হয়নি। উপরে subject বেছে Start → Save করো!",
                                    color = AppColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            } else {
                                perSubjectMap.forEach { (subjName, sec) ->
                                    val barRatio by animateFloatAsState(
                                        targetValue = (sec.toFloat() / maxSubjectSec.toFloat()).coerceIn(0.05f, 1f),
                                        animationSpec = tween(450),
                                        label = "subjBar_$subjName"
                                    )
                                    val pct = if (scopedTotalSec > 0) (sec * 100L) / scopedTotalSec else 0L
                                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(subjName, color = AppColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                            Text(
                                                text = "${NotificationHelper.formatShortDuration(sec)} ($pct%)",
                                                color = AppColors.TextSecondary,
                                                fontFamily = AppType.Mono,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { barRatio },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                            color = AppColors.Red,
                                            trackColor = AppColors.Hairline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Authentic Focus & Ease Duas
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "পড়তে বসার আগে মন শান্ত ও ফোকাস বাড়াতে নিচের authentic দোয়াগুলো পড়ো:",
                            color = AppColors.TextSecondary,
                            fontSize = 12.5.sp
                        )
                        DuasData.studyDuas.forEach { dua ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AppColors.Card, RoundedCornerShape(18.dp))
                                    .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                                    .animateContentSize()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(dua.title, color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text(dua.reference, color = AppColors.Red, fontFamily = AppType.Mono, fontSize = 10.sp)
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = dua.arabic,
                                    color = AppColors.White,
                                    fontSize = 21.sp,
                                    lineHeight = 32.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                        .padding(14.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text("উচ্চারণ: ${dua.pronunciation}", color = AppColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(4.dp))
                                Text("অর্থ: ${dua.meaning}", color = AppColors.TextSecondary, fontSize = 12.5.sp)
                                Spacer(Modifier.height(6.dp))
                                Text("কখন পড়বে: ${dua.whenToRead}", color = AppColors.TextMuted, fontSize = 11.5.sp)
                            }
                        }
                    }
                }

                else -> {
                    // Mistake Log (Proven high-impact exam technique)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "মডেল টেস্ট বা CQ-তে যে ভুলগুলো বারবার হয়, সেগুলো এখানে লিখে রাখো ও পরীক্ষার আগে দেখো।",
                            color = AppColors.TextSecondary,
                            fontSize = 12.5.sp
                        )
                        if (mistakes.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AppColors.Card, RoundedCornerShape(18.dp))
                                    .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No mistakes logged yet", color = AppColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                Text("Tap + to save a weak topic or repeated error.", color = AppColors.TextMuted, fontSize = 12.sp)
                            }
                        } else {
                            mistakes.forEach { m ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(AppColors.Card, RoundedCornerShape(16.dp))
                                        .border(1.dp, if (m.resolved) AppColors.CheckGreen.copy(0.45f) else AppColors.Hairline, RoundedCornerShape(16.dp))
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(if (m.resolved) AppColors.CheckGreen else Color.Transparent, CircleShape)
                                            .border(1.5.dp, if (m.resolved) AppColors.CheckGreen else AppColors.HairlineStrong, CircleShape)
                                            .clickable {
                                                onUpdateMistakes(mistakes.map { if (it.id == m.id) it.copy(resolved = !it.resolved) else it })
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (m.resolved) {
                                            Icon(Icons.Default.Check, contentDescription = "Fixed", tint = Color.Black, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.subjectName, color = AppColors.Red, fontFamily = AppType.Mono, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = m.topic,
                                            color = if (m.resolved) AppColors.TextMuted else AppColors.TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            textDecoration = if (m.resolved) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        if (m.note.isNotBlank()) {
                                            Text(m.note, color = AppColors.TextSecondary, fontSize = 12.sp)
                                        }
                                    }
                                    IconButton(
                                        onClick = { onUpdateMistakes(mistakes.filterNot { it.id == m.id }) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = AppColors.TextMuted, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showAddMistake) {
        AddMistakeDialog(
            onDismiss = { showAddMistake = false },
            onSave = { m ->
                onUpdateMistakes(listOf(m) + mistakes)
                showAddMistake = false
                Toast.makeText(context, "Mistake saved!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun HubTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(if (selected) AppColors.CardElevated else Color.Transparent, RoundedCornerShape(10.dp))
            .border(1.dp, if (selected) AppColors.HairlineStrong else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) AppColors.White else AppColors.TextMuted,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun TotalTimeCard(label: String, value: String, accent: Boolean, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(if (accent) AppColors.RedSoft else AppColors.Card, RoundedCornerShape(18.dp))
            .border(1.dp, if (accent) AppColors.Red.copy(0.6f) else AppColors.Hairline, RoundedCornerShape(18.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = AppColors.TextMuted, fontSize = 11.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            color = if (accent) AppColors.Red else AppColors.White,
            fontFamily = AppType.Mono,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ScopePill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (active) AppColors.White else Color.Black, RoundedCornerShape(999.dp))
            .border(1.dp, if (active) AppColors.White else AppColors.Hairline, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = if (active) Color.Black else AppColors.TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMistakeDialog(onDismiss: () -> Unit, onSave: (MistakeItem) -> Unit) {
    var subj by remember { mutableStateOf("Physics") }
    var topic by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.CardSolid,
        title = { Text("Log Mistake / Weak Point", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SscData.subjects.take(8).forEach { s ->
                        val active = subj == s.shortName
                        Box(
                            modifier = Modifier
                                .background(if (active) AppColors.Red else Color(0xFF162235), RoundedCornerShape(8.dp))
                                .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, RoundedCornerShape(8.dp))
                                .clickable { subj = s.shortName }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) { Text(s.shortName, color = Color.White, fontSize = 10.5.sp) }
                    }
                }
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic / Mistake (e.g. Sign error in Eq)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.White,
                        unfocusedBorderColor = AppColors.Hairline,
                        focusedTextColor = AppColors.White,
                        unfocusedTextColor = AppColors.White
                    )
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Correct approach / tip") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.White,
                        unfocusedBorderColor = AppColors.Hairline,
                        focusedTextColor = AppColors.White,
                        unfocusedTextColor = AppColors.White
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (topic.isNotBlank()) {
                        onSave(
                            MistakeItem(
                                id = "mk_${System.currentTimeMillis()}",
                                subjectName = subj,
                                topic = topic.trim(),
                                note = note.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Red, contentColor = Color.White)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = AppColors.TextMuted) }
        }
    )
}
