package com.ssccomeback.app.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.data.SscData
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.ChapterProgress
import com.ssccomeback.app.model.MistakeItem
import com.ssccomeback.app.model.RevisionTask
import com.ssccomeback.app.model.RoutineBlock
import com.ssccomeback.app.model.StudyAlarm
import com.ssccomeback.app.model.StudySession
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.ui.components.NeonGlassText
import com.ssccomeback.app.theme.AppType
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    settings: AppSettings,
    progress: Map<String, ChapterProgress>,
    revisions: List<RevisionTask>,
    routineBlocks: List<RoutineBlock>,
    studyAlarms: List<StudyAlarm>,
    studySessions: List<StudySession>,
    mistakes: List<MistakeItem>,
    todayKey: String,
    onNavigate: (Int) -> Unit,
    onOpenRoutine: (Int) -> Unit, // 0 = Routine Planner, 1 = Study Alarms
    onOpenHub: (Int) -> Unit,     // 0 = Subject Timer, 1 = Dua, 2 = Mistake Log
    onOpenTeacher: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddWater: () -> Unit
) {
    // Live breathing pulse dot for Nothing OS feel
    val pulse = rememberInfiniteTransition(label = "homePulse")
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "homePulseAlpha"
    )

    val nowSnapshot = remember { System.currentTimeMillis() }
    val diffDaysSnapshot = ((settings.examTargetMs - nowSnapshot).coerceAtLeast(0L) / 86_400_000L).toInt()
    val totalDays = settings.totalCountdownDays.coerceAtLeast(1)
    val elapsedDays = (totalDays - diffDaysSnapshot).coerceAtLeast(0)
    val gridDays = totalDays.coerceAtMost(90)

    val dueCount = remember(revisions, nowSnapshot) { revisions.count { !it.completed && it.dueAtMs <= nowSnapshot } }
    val totalStages = remember { SscData.subjects.sumOf { it.chapters.size * 4 } }
    val doneStages = remember(progress) { progress.values.sumOf { it.completedCount() } }
    val overallPct = if (totalStages > 0) (doneStages * 100) / totalStages else 0

    val todayIso = remember { NotificationHelper.todayIsoDay() }
    val todayRoutine = remember(routineBlocks, todayIso) { routineBlocks.filter { todayIso in it.daysMask } }
    val doneRoutineToday = todayRoutine.count { it.completedToday }
    val activeAlarmCount = studyAlarms.count { it.enabled }
    val nextBlock = todayRoutine.firstOrNull { !it.completedToday }

    val todayStudySec = remember(studySessions, todayKey) { studySessions.filter { it.dateKey == todayKey }.sumOf { it.durationSec } }
    val allTimeStudySec = remember(studySessions) { studySessions.sumOf { it.durationSec } }
    val openMistakes = remember(mistakes) { mistakes.count { !it.resolved } }
    val dailyGoalSec = (settings.dailyStudyGoalMinutes.coerceAtLeast(30)) * 60L
    val animatedGoal by animateFloatAsState(
        targetValue = (todayStudySec.toFloat() / dailyGoalSec.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "homeGoalBar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).alpha(pulseAlpha).background(AppColors.Red, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Offline Study OS",
                        color = AppColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                NeonGlassText(
                    text = "SSC Comeback",
                    fontSize = 25.sp,
                    glowColor = AppColors.Cyan,
                    blurRadius = 20f
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .background(AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = AppColors.Red, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${settings.studyStreak}d",
                        color = AppColors.TextPrimary,
                        fontFamily = AppType.Mono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = { onOpenRoutine(1) },
                    modifier = Modifier
                        .size(36.dp)
                        .background(AppColors.Card, CircleShape)
                        .border(1.dp, AppColors.Hairline, CircleShape)
                ) {
                    Icon(Icons.Default.Alarm, contentDescription = "Study Alarms", tint = if (activeAlarmCount > 0) AppColors.Red else AppColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(36.dp)
                        .background(AppColors.Card, CircleShape)
                        .border(1.dp, AppColors.Hairline, CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = AppColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Refined Countdown Widget (only inner clock recomposes per second for fast rendering)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(22.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${settings.examTitle} বাকি",
                    color = AppColors.TextSecondary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Set days",
                    color = AppColors.Red,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onOpenSettings() }
                )
            }

            Spacer(Modifier.height(12.dp))

            LiveCountdownClock(examTargetMs = settings.examTargetMs)

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "$totalDays-day tracker", color = AppColors.TextMuted, fontSize = 11.5.sp)
                Text(
                    text = "$elapsedDays done • $diffDaysSnapshot left",
                    color = AppColors.TextSecondary,
                    fontFamily = AppType.Mono,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 15,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (i in 0 until gridDays) {
                    val passed = i < elapsedDays
                    val isToday = i == elapsedDays
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(
                                when {
                                    isToday -> AppColors.Red
                                    passed -> AppColors.Hairline
                                    else -> AppColors.White.copy(alpha = 0.85f)
                                },
                                CircleShape
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Daily Study Time Progress Bar (tap to open Subject Timer)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                .clickable { onOpenHub(0) }
                .padding(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Today's Study Time", color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${NotificationHelper.formatShortDuration(todayStudySec)} / ${settings.dailyStudyGoalMinutes}m",
                    color = if (animatedGoal >= 1f) AppColors.CheckGreen else AppColors.Red,
                    fontFamily = AppType.Mono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { animatedGoal },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                color = if (animatedGoal >= 1f) AppColors.CheckGreen else AppColors.Red,
                trackColor = AppColors.Hairline
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "All-time total: ${NotificationHelper.formatShortDuration(allTimeStudySec)} • Tap for Subject Timer",
                color = AppColors.TextMuted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        // Compact 3-Widget Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile("$overallPct%", "Syllabus", false, Modifier.weight(1f)) { onNavigate(1) }
            StatTile(dueCount.toString(), "Due Revise", dueCount > 0, Modifier.weight(1f)) { onNavigate(2) }
            StatTile("${settings.dailyFocusDone}/${settings.dailyFocusGoal}", "Focus", false, Modifier.weight(1f)) { onNavigate(3) }
        }

        Spacer(Modifier.height(12.dp))

        // Subject Timer & Dua / Mistakes Quick Split
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.Timer,
                title = "Subject Timer",
                metric = NotificationHelper.formatShortDuration(todayStudySec),
                sub = "11 subjects tracked",
                accent = false,
                modifier = Modifier.weight(1f),
                onClick = { onOpenHub(0) }
            )
            QuickActionCard(
                icon = Icons.Default.MenuBook,
                title = "Dua & Mistakes",
                metric = "5 Duas",
                sub = if (openMistakes > 0) "$openMistakes errors open" else "Focus & ease",
                accent = false,
                modifier = Modifier.weight(1f),
                onClick = { onOpenHub(1) }
            )
        }

        Spacer(Modifier.height(10.dp))

        // Routine Planner & Study Alarms Quick Split
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.Schedule,
                title = "Routine Planner",
                metric = "$doneRoutineToday/${todayRoutine.size} done",
                sub = nextBlock?.let { "${NotificationHelper.formatTime(it.startHour, it.startMinute)} ${it.subjectTag}" } ?: "All done today",
                accent = false,
                modifier = Modifier.weight(1f),
                onClick = { onOpenRoutine(0) }
            )
            QuickActionCard(
                icon = Icons.Default.Alarm,
                title = "Study Alarms",
                metric = "$activeAlarmCount active",
                sub = studyAlarms.firstOrNull { it.enabled }?.let { "Next ${NotificationHelper.formatTime(it.hour, it.minute)}" } ?: "Tap to add",
                accent = activeAlarmCount > 0,
                modifier = Modifier.weight(1f),
                onClick = { onOpenRoutine(1) }
            )
        }

        Spacer(Modifier.height(12.dp))

        // Daily Hydration Check
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                .clickable { onAddWater() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).background(AppColors.CardElevated, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = AppColors.White, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Daily Water Intake", color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tap to log • 8 glasses goal", color = AppColors.TextMuted, fontSize = 12.sp)
                }
            }
            Text(
                text = "${settings.dailyWaterGlasses}/8",
                color = if (settings.dailyWaterGlasses >= 8) AppColors.CheckGreen else AppColors.TextPrimary,
                fontFamily = AppType.Mono,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        Text("Today’s Roadmap", color = AppColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))

        RoadmapItem(
            icon = Icons.Default.School,
            title = "Teacher's War Room (GPA 5.00 Coach)",
            subtitle = "Strict verdict • 3 daily missions • Mock score GPA tracker • Danger subjects • Board Exam Simulator",
            urgent = openMistakes > 0 || dueCount > 0
        ) { onOpenTeacher() }
        Spacer(Modifier.height(10.dp))
        RoadmapItem(
            icon = Icons.Default.CameraAlt,
            title = "Study & Capture Blurting Note",
            subtitle = "Basic → Short (ক, খ) → অনুধাবন → Creative (গ, ঘ) + ${settings.quickRevisionMinutes}m & 1-3-7-14-30d adaptive alerts",
            urgent = true
        ) { onNavigate(1) }
        Spacer(Modifier.height(10.dp))
        RoadmapItem(
            icon = Icons.Default.Alarm,
            title = "Adaptive Spaced Repetition",
            subtitle = "Active recall grading (Forgot / Hard / Good / Easy) দিয়ে মনে রাখার শক্তি বাড়াও",
            urgent = dueCount > 0
        ) { onNavigate(2) }
        Spacer(Modifier.height(10.dp))
        RoadmapItem(
            icon = Icons.Default.AutoAwesome,
            title = "Study Methods & Focus Timer",
            subtitle = "Japanese, Chinese ও Global 12 methods + cartoon boy tutorial",
            urgent = false
        ) { onNavigate(3) }
        Spacer(Modifier.height(10.dp))
        RoadmapItem(
            icon = Icons.Default.FitnessCenter,
            title = "Workout, Yoga & Jawline",
            subtitle = "No equipment • animated tutorial + rep timer (${settings.completedWorkoutsToday.size} done today)",
            urgent = false
        ) { onNavigate(4) }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun LiveCountdownClock(examTargetMs: Long) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMs = System.currentTimeMillis()
        }
    }
    val diffMs = (examTargetMs - nowMs).coerceAtLeast(0L)
    val daysLeft = (diffMs / 86_400_000L).toInt()
    val hoursLeft = ((diffMs / 3_600_000L) % 24).toInt()
    val minsLeft = ((diffMs / 60_000L) % 60).toInt()
    val secsLeft = ((diffMs / 1000L) % 60).toInt()

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ClockCell(daysLeft.toString(), "Days", false, Modifier.weight(1f))
        ClockCell(hoursLeft.toString().padStart(2, '0'), "Hrs", false, Modifier.weight(1f))
        ClockCell(minsLeft.toString().padStart(2, '0'), "Min", false, Modifier.weight(1f))
        ClockCell(secsLeft.toString().padStart(2, '0'), "Sec", true, Modifier.weight(1f))
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    metric: String,
    sub: String,
    accent: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(if (accent) AppColors.RedSoft else AppColors.Card, RoundedCornerShape(18.dp))
            .border(1.dp, if (accent) AppColors.Red.copy(alpha = 0.6f) else AppColors.Hairline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Icon(icon, contentDescription = null, tint = if (accent) AppColors.Red else AppColors.White, modifier = Modifier.size(18.dp))
            Text(
                text = metric,
                color = if (accent) AppColors.Red else AppColors.TextSecondary,
                fontFamily = AppType.Mono,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(title, color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(sub, color = AppColors.TextMuted, fontFamily = AppType.Mono, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun ClockCell(value: String, label: String, accent: Boolean, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(if (accent) AppColors.RedSoft else Color.Black, RoundedCornerShape(14.dp))
            .border(1.dp, if (accent) AppColors.Red else AppColors.Hairline, RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = if (accent) AppColors.Red else AppColors.TextPrimary,
            fontFamily = AppType.Mono,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(text = label, color = AppColors.TextMuted, fontSize = 10.5.sp)
    }
}

@Composable
private fun StatTile(value: String, label: String, accent: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .background(if (accent) AppColors.RedSoft else AppColors.Card, RoundedCornerShape(16.dp))
            .border(1.dp, if (accent) AppColors.Red else AppColors.Hairline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = if (accent) AppColors.Red else AppColors.TextPrimary,
            fontFamily = AppType.Mono,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(3.dp))
        Text(text = label, color = AppColors.TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun RoadmapItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    urgent: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(18.dp))
            .border(1.dp, if (urgent) AppColors.Red.copy(alpha = 0.55f) else AppColors.Hairline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(if (urgent) AppColors.RedSoft else AppColors.CardElevated, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (urgent) AppColors.Red else AppColors.White, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = AppColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = AppColors.TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(18.dp))
    }
}
