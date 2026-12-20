package com.ssccomeback.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.data.SscData
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.ChapterProgress
import com.ssccomeback.app.model.MistakeItem
import com.ssccomeback.app.model.MockTestResult
import com.ssccomeback.app.model.RevisionTask
import com.ssccomeback.app.model.StudySession
import com.ssccomeback.app.model.TestPaperAsset
import com.ssccomeback.app.storage.OfflineStore
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.ui.components.NeonGlassText
import com.ssccomeback.app.theme.AppType
import kotlinx.coroutines.delay

private fun sscGrade(pct: Int): Pair<String, Double> = when {
    pct >= 80 -> "A+" to 5.0
    pct >= 70 -> "A" to 4.0
    pct >= 60 -> "A-" to 3.5
    pct >= 50 -> "B" to 3.0
    pct >= 40 -> "C" to 2.0
    pct >= 33 -> "D" to 1.0
    else -> "F" to 0.0
}

@Composable
fun TeacherScreen(
    settings: AppSettings,
    progress: Map<String, ChapterProgress>,
    revisions: List<RevisionTask>,
    studySessions: List<StudySession>,
    mistakes: List<MistakeItem>,
    mockTests: List<MockTestResult>,
    store: OfflineStore,
    boardPapersSolved: Set<String>,
    testPaperAssets: List<TestPaperAsset>,
    todayKey: String,
    onBack: () -> Unit,
    onSaveMockTests: (List<MockTestResult>) -> Unit,
    onSaveBoardPapers: (Set<String>) -> Unit,
    onSaveTestPaperAssets: (List<TestPaperAsset>) -> Unit,
    onGoToStudy: () -> Unit,
    onGoToRevise: () -> Unit,
    onGoToTimer: () -> Unit
) {
    val context = LocalContext.current
    var section by remember { mutableIntStateOf(0) } // 0 = Coach, 1 = Mocks, 2 = Exam Sim
    var showAddMock by remember { mutableStateOf(false) }
    var prefillTitle by remember { mutableStateOf("") }

    val nowMs = remember { System.currentTimeMillis() }
    val todayMinutes = remember(studySessions, todayKey) {
        (studySessions.filter { it.dateKey == todayKey }.sumOf { it.durationSec } / 60L).toInt()
    }
    val dueRevisions = remember(revisions, nowMs) {
        revisions.count { !it.completed && it.dueAtMs <= nowMs }
    }
    val openMistakes = remember(mistakes) { mistakes.count { !it.resolved } }

    // Subject mastery map from real chapter stages
    val subjectMastery = remember(progress) {
        SscData.subjects.map { subj ->
            val total = subj.chapters.size * 4
            val done = subj.chapters.sumOf { ch -> progress[ch.id]?.completedCount() ?: 0 }
            val pct = if (total > 0) (done * 100) / total else 0
            Triple(subj.shortName, pct, "$done/$total stages")
        }
    }

    // Weakest 3 chapters for immediate attack
    val weakChapters = remember(progress) {
        SscData.subjects.flatMap { subj ->
            subj.chapters.map { ch ->
                val done = progress[ch.id]?.completedCount() ?: 0
                Triple(subj.shortName, ch.title, done)
            }
        }.filter { it.third < 4 }.sortedBy { it.third }.take(3)
    }

    // Mock test danger subjects (< 60% average)
    val dangerMocks = remember(mockTests) {
        mockTests.groupBy { it.subjectName }
            .mapValues { (_, list) ->
                val sumScore = list.sumOf { it.score }
                val sumTotal = list.sumOf { it.total }.coerceAtLeast(1)
                (sumScore * 100) / sumTotal
            }
            .filter { it.value < 60 }
            .entries.sortedBy { it.value }
    }

    val goalMinutes = settings.dailyStudyGoalMinutes.coerceAtLeast(30)
    val verdictTitle: String
    val verdictBody: String
    val verdictUrgent: Boolean
    when {
        dueRevisions >= 3 -> {
            verdictTitle = "Warning: Forgetting Curve Active!"
            verdictBody = "Sir বলছি: $dueRevisions টা revision জমে আছে। নতুন chapter পড়ার আগে এগুলো শেষ করো, না হলে পুরোনো পড়া মুছে যাবে।"
            verdictUrgent = true
        }
        dangerMocks.isNotEmpty() -> {
            val first = dangerMocks.first()
            verdictTitle = "Danger Subject: ${first.key} (${first.value}%)"
            verdictBody = "GPA 5.00 চাই? তাহলে ${first.key}-এ এখনই সময় বাড়াও। Mock test-এ 60%-এর নিচে নামলে পুরো result ঝুঁকিতে পড়বে।"
            verdictUrgent = true
        }
        todayMinutes == 0 -> {
            verdictTitle = "Zero Minutes Logged Today"
            verdictBody = "আজ এখনো 1 মিনিটও timer চালু হয়নি। এখনই 25 min deep sprint শুরু করো — কোনো অজুহাত না।"
            verdictUrgent = true
        }
        todayMinutes >= goalMinutes && dueRevisions == 0 -> {
            verdictTitle = "A+ Discipline Unlocked!"
            verdictBody = "দারুণ কাজ! আজকের $todayMinutes min target পূর্ণ হয়েছে। 1 টা mini mock দিয়ে পাকা করো।"
            verdictUrgent = false
        }
        else -> {
            val left = (goalMinutes - todayMinutes).coerceAtLeast(0)
            verdictTitle = "Keep Pushing — $left min Left Today"
            verdictBody = "তুমি track-এ আছো ($todayMinutes/$goalMinutes min)। Weak chapter আর Mistake Log clear করলে A+ আরও সহজ হবে।"
            verdictUrgent = false
        }
    }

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(36.dp)
                        .background(AppColors.Card, CircleShape)
                        .border(1.dp, AppColors.Hairline, CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AppColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    NeonGlassText("Teacher's War Room", fontSize = 21.sp, glowColor = AppColors.Cyan)
                    Text("Strict GPA 5.00 Coach • Mock Tracker • Exam Sim", color = AppColors.TextMuted, fontSize = 11.5.sp)
                }
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(AppColors.CyanSoft, CircleShape)
                    .border(1.dp, AppColors.Cyan.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(14.dp))

        // Section Tabs
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Coach", "Mocks", "Exam Sim", "Papers").forEachIndexed { idx, label ->
                val active = section == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) AppColors.CyanSoft else AppColors.Card)
                        .border(
                            1.dp,
                            if (active) AppColors.Cyan.copy(alpha = 0.7f) else AppColors.Hairline,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { section = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (active) AppColors.Cyan else AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        when (section) {
            0 -> {
                // Strict Teacher Verdict Banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (verdictUrgent) AppColors.RedSoft else AppColors.CheckGreenSoft,
                            RoundedCornerShape(20.dp)
                        )
                        .border(
                            1.dp,
                            if (verdictUrgent) AppColors.Red.copy(alpha = 0.65f) else AppColors.CheckGreen.copy(alpha = 0.55f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (verdictUrgent) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (verdictUrgent) AppColors.Red else AppColors.CheckGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = verdictTitle,
                            color = if (verdictUrgent) AppColors.Red else AppColors.CheckGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = verdictBody,
                        color = AppColors.TextPrimary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Today's 3 Non-Negotiable Missions
                Text("Today's 3 Teacher Missions", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))

                MissionRow(
                    title = "Hit daily study goal ($todayMinutes/$goalMinutes min)",
                    done = todayMinutes >= goalMinutes,
                    actionText = "Timer",
                    onAction = onGoToTimer
                )
                Spacer(Modifier.height(8.dp))
                MissionRow(
                    title = "Clear all due revisions ($dueRevisions pending)",
                    done = dueRevisions == 0,
                    actionText = "Revise",
                    onAction = onGoToRevise
                )
                Spacer(Modifier.height(8.dp))
                MissionRow(
                    title = "Fix open mistakes ($openMistakes unresolved)",
                    done = openMistakes == 0,
                    actionText = "Study",
                    onAction = onGoToStudy
                )

                Spacer(Modifier.height(18.dp))

                // Top 3 Weakest Chapters to Attack
                Text("Top 3 Priority Chapters (Attack Now)", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                weakChapters.forEach { (subj, title, done) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .background(AppColors.Card, RoundedCornerShape(16.dp))
                            .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
                            .padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(subj, color = AppColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(title, color = AppColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text("$done/4 stages complete", color = AppColors.TextMuted, fontFamily = AppType.Mono, fontSize = 10.5.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppColors.RedSoft)
                                .border(1.dp, AppColors.Red.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .clickable { onGoToStudy() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Attack", color = AppColors.Red, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Subject Mastery Heatmap (All 11 SSC Subjects)
                Text("Board Readiness Heatmap (11 Subjects)", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.Card, RoundedCornerShape(18.dp))
                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    subjectMastery.forEach { (name, pct, meta) ->
                        val barColor = when {
                            pct >= 75 -> AppColors.CheckGreen
                            pct >= 40 -> AppColors.Cyan
                            else -> AppColors.Red
                        }
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(name, color = AppColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("$pct% ($meta)", color = barColor, fontFamily = AppType.Mono, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (pct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = barColor,
                                trackColor = Color.White.copy(alpha = 0.10f)
                            )
                        }
                    }
                }
            }

            1 -> {
                // Mock Test & Score Tracker
                val avgPct = if (mockTests.isNotEmpty()) {
                    val s = mockTests.sumOf { it.score }
                    val t = mockTests.sumOf { it.total }.coerceAtLeast(1)
                    (s * 100) / t
                } else 0
                val (grade, gpa) = if (mockTests.isNotEmpty()) sscGrade(avgPct) else "—" to 0.0

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricBox(if (mockTests.isNotEmpty()) "$avgPct%" else "—", "Avg Score", AppColors.Cyan, Modifier.weight(1f))
                    MetricBox(grade, "Est. Grade", if (avgPct >= 80) AppColors.CheckGreen else AppColors.White, Modifier.weight(1f))
                    MetricBox(if (mockTests.isNotEmpty()) "$gpa" else "—", "Est. GPA", AppColors.CheckGreen, Modifier.weight(1f))
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        prefillTitle = ""
                        showAddMock = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color(0xFF05070D)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Mock Test Score", fontWeight = FontWeight.Bold)
                }

                if (dangerMocks.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppColors.RedSoft, RoundedCornerShape(16.dp))
                            .border(1.dp, AppColors.Red.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text("Danger Zone Subjects (< 60%)", color = AppColors.Red, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            dangerMocks.joinToString(" • ") { "${it.key}: ${it.value}%" },
                            color = AppColors.TextPrimary,
                            fontFamily = AppType.Mono,
                            fontSize = 11.5.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (mockTests.isNotEmpty()) {
                    val recent = mockTests.take(6).reversed()
                    Text("Recent Score Trend", color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(AppColors.Card, RoundedCornerShape(16.dp))
                            .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        recent.forEach { m ->
                            val pct = ((m.score * 100) / m.total.coerceAtLeast(1)).coerceIn(0, 100)
                            val col = when {
                                pct >= 80 -> AppColors.CheckGreen
                                pct >= 60 -> AppColors.Cyan
                                else -> AppColors.Red
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$pct%", color = col, fontFamily = AppType.Mono, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height((pct * 0.62f).coerceAtLeast(6f).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(col)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(m.subjectName.take(4), color = AppColors.TextMuted, fontSize = 9.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                Text("Mock History (${mockTests.size})", color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))

                if (mockTests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppColors.Card, RoundedCornerShape(16.dp))
                            .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "এখনো কোনো Mock Test score add করোনি।\nউপরের button-এ click করে তোমার সর্বশেষ exam score দাও।",
                            color = AppColors.TextMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                } else {
                    mockTests.forEach { m ->
                        val pct = (m.score * 100) / m.total.coerceAtLeast(1)
                        val (g, _) = sscGrade(pct)
                        val gCol = when {
                            pct >= 80 -> AppColors.CheckGreen
                            pct >= 60 -> AppColors.Cyan
                            else -> AppColors.Red
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .background(AppColors.Card, RoundedCornerShape(16.dp))
                                .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
                                .padding(13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${m.subjectName} • ${m.testTitle}", color = AppColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                val detail = buildString {
                                    append("${m.score}/${m.total} ($pct% • $g)")
                                    if (m.mcqScore > 0 || m.cqScore > 0) append("  |  MCQ ${m.mcqScore} • CQ ${m.cqScore}")
                                }
                                Text(detail, color = gCol, fontFamily = AppType.Mono, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(m.dateKey, color = AppColors.TextMuted, fontSize = 10.sp)
                            }
                            IconButton(
                                onClick = {
                                    onSaveMockTests(mockTests.filterNot { it.id == m.id })
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AppColors.TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            2 -> {
                // Time-Attack Board Exam Simulator
                ExamSimulatorSection(
                    onLogResult = { title ->
                        prefillTitle = title
                        showAddMock = true
                        section = 1
                    },
                    onFinished = {
                        Toast.makeText(context, "Time's Up! Pen down & log your score!", Toast.LENGTH_LONG).show()
                    }
                )
            }

            else -> {
                TestPaperGuideSection(
                    store = store,
                    solvedSet = boardPapersSolved,
                    assets = testPaperAssets,
                    onUpdateSolved = onSaveBoardPapers,
                    onUpdateAssets = onSaveTestPaperAssets
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showAddMock) {
        AddMockDialog(
            initialTitle = prefillTitle,
            todayKey = todayKey,
            onDismiss = { showAddMock = false },
            onSave = { item ->
                onSaveMockTests(listOf(item) + mockTests)
                showAddMock = false
                Toast.makeText(context, "Mock score saved!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun MissionRow(title: String, done: Boolean, actionText: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (done) AppColors.CheckGreenSoft else AppColors.Card, RoundedCornerShape(14.dp))
            .border(1.dp, if (done) AppColors.CheckGreen.copy(alpha = 0.5f) else AppColors.Hairline, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (done) AppColors.CheckGreen else AppColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                color = if (done) AppColors.CheckGreen else AppColors.TextPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
        if (!done) {
            Text(
                text = actionText,
                color = AppColors.Cyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun MetricBox(value: String, label: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(AppColors.Card, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontFamily = AppType.Mono, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, color = AppColors.TextMuted, fontSize = 10.5.sp)
    }
}

private data class ExamPreset(val name: String, val durationSec: Long, val hint: String, val questionCount: Int)

@Composable
private fun ExamSimulatorSection(
    onLogResult: (String) -> Unit,
    onFinished: () -> Unit
) {
    val presets = remember {
        listOf(
            ExamPreset("MCQ Blitz (30 Qs)", 30 * 60L, "60s per question pace • No backtracking!", 30),
            ExamPreset("1 CQ Sprint", 20 * 60L, "ক:2m • খ:4m • গ:6m • ঘ:8m", 4),
            ExamPreset("Mini Model Test", 60 * 60L, "10 MCQ + 3 CQ board style", 13),
            ExamPreset("Full Written", 150 * 60L, "2 hr 30 min real SSC hall timing", 0)
        )
    }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val preset = presets[selectedIdx]
    var remainingSec by remember(selectedIdx) { mutableLongStateOf(preset.durationSec) }
    var running by remember(selectedIdx) { mutableStateOf(false) }

    LaunchedEffect(running, selectedIdx) {
        while (running && remainingSec > 0L) {
            delay(1000L)
            remainingSec -= 1L
            if (remainingSec == 0L) {
                running = false
                onFinished()
            }
        }
    }

    val progressFraction = (remainingSec.toFloat() / preset.durationSec.toFloat()).coerceIn(0f, 1f)
    val mins = remainingSec / 60L
    val secs = remainingSec % 60L
    val elapsed = preset.durationSec - remainingSec
    val suggestedQ = if (preset.questionCount > 0) {
        val secPerQ = (preset.durationSec / preset.questionCount).coerceAtLeast(1L)
        ((elapsed / secPerQ) + 1).toInt().coerceAtMost(preset.questionCount)
    } else 0

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEachIndexed { idx, p ->
                val active = idx == selectedIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) AppColors.RedSoft else AppColors.Card)
                        .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, RoundedCornerShape(12.dp))
                        .clickable {
                            selectedIdx = idx
                            running = false
                            remainingSec = p.durationSec
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(p.name, color = if (active) AppColors.Red else AppColors.TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 11.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = Color.White.copy(alpha = 0.08f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(AppColors.Red, AppColors.Cyan, AppColors.CheckGreen)),
                    startAngle = -90f,
                    sweepAngle = 360f * progressFraction,
                    useCenter = false,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}",
                    color = AppColors.White,
                    fontFamily = AppType.Mono,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
                if (suggestedQ > 0) {
                    Text(
                        text = "Pace: Q$suggestedQ/${preset.questionCount}",
                        color = AppColors.Cyan,
                        fontFamily = AppType.Mono,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(preset.hint, color = AppColors.TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { running = !running },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Red, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (running) "Pause" else "Start Exam", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = {
                    running = false
                    remainingSec = preset.durationSec
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.CardElevated, contentColor = AppColors.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Reset")
            }
        }

        Spacer(Modifier.height(14.dp))
        TextButton(onClick = { onLogResult(preset.name) }) {
            Text("Finish & Log Score to Mock Tracker →", color = AppColors.Cyan, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AddMockDialog(
    initialTitle: String,
    todayKey: String,
    onDismiss: () -> Unit,
    onSave: (MockTestResult) -> Unit
) {
    val subjectNames = remember { SscData.subjects.map { it.shortName } }
    var selectedSubj by remember { mutableStateOf(subjectNames.firstOrNull() ?: "Physics") }
    var title by remember { mutableStateOf(initialTitle.ifBlank { "Model Test" }) }
    var scoreText by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("100") }
    var mcqText by remember { mutableStateOf("") }
    var cqText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1525),
        title = { Text("Log Mock Test Score", color = AppColors.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Subject", color = AppColors.TextMuted, fontSize = 11.5.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjectNames.forEach { s ->
                        val active = s == selectedSubj
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) AppColors.CyanSoft else AppColors.Card)
                                .border(1.dp, if (active) AppColors.Cyan else AppColors.Hairline, RoundedCornerShape(8.dp))
                                .clickable { selectedSubj = s }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(s, color = if (active) AppColors.Cyan else AppColors.TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Test Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scoreText,
                        onValueChange = { scoreText = it.filter(Char::isDigit) },
                        label = { Text("Marks") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = totalText,
                        onValueChange = { totalText = it.filter(Char::isDigit) },
                        label = { Text("Out of") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mcqText,
                        onValueChange = { mcqText = it.filter(Char::isDigit) },
                        label = { Text("MCQ (opt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cqText,
                        onValueChange = { cqText = it.filter(Char::isDigit) },
                        label = { Text("CQ (opt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val total = (totalText.toIntOrNull() ?: 100).coerceAtLeast(1)
                    val score = (scoreText.toIntOrNull() ?: 0).coerceIn(0, total)
                    onSave(
                        MockTestResult(
                            id = "mk_${System.currentTimeMillis()}",
                            subjectName = selectedSubj,
                            testTitle = title.trim().ifBlank { "Model Test" },
                            score = score,
                            total = total,
                            mcqScore = mcqText.toIntOrNull() ?: 0,
                            cqScore = cqText.toIntOrNull() ?: 0,
                            dateKey = todayKey
                        )
                    )
                }
            ) {
                Text("Save", color = AppColors.Cyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = AppColors.TextMuted) }
        }
    )
}
