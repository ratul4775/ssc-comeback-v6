package com.ssccomeback.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.data.SscData
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.StudySession
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.ui.components.NeonGlassText
import com.ssccomeback.app.theme.AppType
import com.ssccomeback.app.ui.components.ForestTreeCanvas
import com.ssccomeback.app.ui.components.GlassCard
import kotlinx.coroutines.delay

private data class TreeSpecies(val key: String, val name: String, val unlockMinutes: Int, val color: Color)

private val SPECIES = listOf(
    TreeSpecies("Pine", "Pine", 0, Color(0xFF10B981)),
    TreeSpecies("Bamboo", "Bamboo", 60, Color(0xFF34D399)),
    TreeSpecies("Sakura", "Sakura", 180, Color(0xFFF472B6)),
    TreeSpecies("Banyan", "Banyan", 360, Color(0xFF38BDF8)),
    TreeSpecies("Golden", "Golden Oak", 600, Color(0xFFFBBF24))
)

private data class RitualItem(val id: String, val period: String, val title: String, val sub: String)

private val DEFAULT_RITUALS = listOf(
    RitualItem("m1", "Morning", "Wake up & 1 glass water", "Hydrate brain before phone"),
    RitualItem("m2", "Morning", "Morning Dua & 2 min calm breath", "রাব্বি যিদনি ইলমা"),
    RitualItem("m3", "Morning", "5 min Desk Reset", "Remove distractions, open textbook"),
    RitualItem("a1", "Afternoon", "1 Deep Study Tree Session", "25m–45m phone-free focus"),
    RitualItem("a2", "Afternoon", "Adaptive Revision Check", "Clear due 1-3-7-14-30 cards"),
    RitualItem("e1", "Evening", "Home Workout, Yoga & Jawline", "15 min energy boost"),
    RitualItem("e2", "Evening", "Log Mistakes & Tomorrow's Plan", "Set routine & morning alarm")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForestAndRitualsScreen(
    settings: AppSettings,
    sessions: List<StudySession>,
    todayKey: String,
    ritualsDoneToday: Set<String>,
    onToggleRitual: (String) -> Unit,
    onPlantCompleted: (StudySession) -> Unit,
    onOpenMethods: () -> Unit
) {
    val context = LocalContext.current
    var section by remember { mutableIntStateOf(0) } // 0 = Forest, 1 = Rituals

    val totalStudyMin = remember(sessions) { (sessions.sumOf { it.durationSec } / 60L).toInt() }
    val todayTrees = remember(sessions, todayKey) { sessions.count { it.dateKey == todayKey } }

    var selectedSpecies by remember { mutableStateOf("Pine") }
    var targetMinutes by remember { mutableIntStateOf(25) }
    var selectedSubjId by remember { mutableStateOf(SscData.subjects.first().id) }
    var planting by remember { mutableStateOf(false) }
    var withered by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableIntStateOf(targetMinutes * 60) }

    val totalTargetSec = (targetMinutes * 60).coerceAtLeast(1)
    val growthProgress = if (planting) {
        ((totalTargetSec - secondsRemaining).toFloat() / totalTargetSec.toFloat()).coerceIn(0.05f, 1f)
    } else if (withered) {
        0.4f
    } else {
        0.85f
    }

    LaunchedEffect(planting) {
        while (planting && secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining -= 1
        }
        if (planting && secondsRemaining == 0) {
            planting = false
            withered = false
            val subj = SscData.subjects.find { it.id == selectedSubjId } ?: SscData.subjects.first()
            onPlantCompleted(
                StudySession(
                    id = "tree_${System.currentTimeMillis()}",
                    subjectId = subj.id,
                    subjectName = subj.shortName,
                    durationSec = targetMinutes * 60L,
                    dateKey = todayKey
                )
            )
            Toast.makeText(context, "$selectedSpecies tree planted! (+${targetMinutes}m)", Toast.LENGTH_LONG).show()
            secondsRemaining = targetMinutes * 60
        }
    }

    val ritualPct by animateFloatAsState(
        targetValue = (ritualsDoneToday.size.toFloat() / DEFAULT_RITUALS.size.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "ritualPct"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                NeonGlassText("Focus Forest & Rituals", fontSize = 23.sp, glowColor = AppColors.CheckGreen)
                Text("Forest-style focus tree + Fabulous daily habits (Free)", color = AppColors.TextMuted, fontSize = 11.5.sp)
            }
            Box(
                modifier = Modifier
                    .background(AppColors.CyanSoft, RoundedCornerShape(999.dp))
                    .border(1.dp, AppColors.Cyan.copy(0.6f), RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenMethods)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("12 Methods", color = AppColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(14.dp))

        // Glass segmented toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(14.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SegmentBtn("Forest ($todayTrees today)", section == 0, Modifier.weight(1f)) { section = 0 }
            SegmentBtn("Rituals (${ritualsDoneToday.size}/${DEFAULT_RITUALS.size})", section == 1, Modifier.weight(1f)) { section = 1 }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = section,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
            label = "focusTab"
        ) { cur ->
            if (cur == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ForestTreeCanvas(
                        progress = growthProgress,
                        species = selectedSpecies,
                        withered = withered
                    )

                    GlassCard(padding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = NotificationHelper.formatDuration(secondsRemaining.toLong()),
                                    color = if (planting) AppColors.Cyan else AppColors.White,
                                    fontFamily = AppType.Mono,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when {
                                        withered -> "Tree withered — try again!"
                                        planting -> "Stay focused! Growing $selectedSpecies..."
                                        else -> "Pick species, subject & duration"
                                    },
                                    color = if (withered) AppColors.Red else AppColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total Grown", color = AppColors.TextMuted, fontSize = 10.5.sp)
                                Text("${sessions.size} trees", color = AppColors.CheckGreen, fontFamily = AppType.Mono, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (!planting) {
                            // Duration selector
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(15, 25, 45, 60).forEach { m ->
                                    val active = targetMinutes == m
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(if (active) AppColors.CyanSoft else Color(0x20000000), RoundedCornerShape(10.dp))
                                            .border(1.dp, if (active) AppColors.Cyan else AppColors.Hairline, RoundedCornerShape(10.dp))
                                            .clickable {
                                                targetMinutes = m
                                                secondsRemaining = m * 60
                                                withered = false
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("${m}m", fontFamily = AppType.Mono, color = if (active) AppColors.Cyan else AppColors.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            // Subject quick chips
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SscData.subjects.take(8).forEach { s ->
                                    val active = selectedSubjId == s.id
                                    Box(
                                        modifier = Modifier
                                            .background(if (active) AppColors.CheckGreenSoft else Color(0x20000000), RoundedCornerShape(999.dp))
                                            .border(1.dp, if (active) AppColors.CheckGreen else AppColors.Hairline, RoundedCornerShape(999.dp))
                                            .clickable { selectedSubjId = s.id }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(s.shortName, color = if (active) AppColors.CheckGreen else AppColors.TextSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    withered = false
                                    secondsRemaining = targetMinutes * 60
                                    planting = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.CheckGreen, contentColor = Color(0xFF04131D)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Plant Tree & Focus", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    planting = false
                                    withered = true
                                    secondsRemaining = targetMinutes * 60
                                    Toast.makeText(context, "Focus broken — tree withered!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, tint = AppColors.Red, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Give Up (Tree Withers)", color = AppColors.Red, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Unlockable Species (Free — earned purely by study minutes!)
                    GlassCard(padding = 14.dp) {
                        Text("Tree Species (Unlocked by Study Time)", color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        Text("Current total: ${totalStudyMin}m", color = AppColors.TextMuted, fontFamily = AppType.Mono, fontSize = 11.sp)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            SPECIES.forEach { sp ->
                                val unlocked = totalStudyMin >= sp.unlockMinutes
                                val active = selectedSpecies == sp.key
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (active) sp.color.copy(0.22f) else Color(0x22000000), RoundedCornerShape(12.dp))
                                        .border(1.dp, if (active) sp.color else AppColors.Hairline, RoundedCornerShape(12.dp))
                                        .clickable(enabled = unlocked && !planting) { selectedSpecies = sp.key }
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Default.Park else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (unlocked) sp.color else AppColors.TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(sp.name.take(6), color = if (unlocked) AppColors.White else AppColors.TextMuted, fontSize = 9.5.sp, maxLines = 1)
                                    Text("${sp.unlockMinutes}m", fontFamily = AppType.Mono, color = AppColors.TextMuted, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                // Fabulous-style Daily Rituals
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(accentBorder = AppColors.CheckGreen.copy(0.6f), padding = 16.dp) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Today's Rituals", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("Build momentum with small daily wins", color = AppColors.TextMuted, fontSize = 12.sp)
                            }
                            Text(
                                text = "${(ritualPct * 100).toInt()}%",
                                color = AppColors.CheckGreen,
                                fontFamily = AppType.Mono,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { ritualPct },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                            color = AppColors.CheckGreen,
                            trackColor = AppColors.Hairline
                        )
                    }

                    DEFAULT_RITUALS.groupBy { it.period }.forEach { (period, items) ->
                        Text(period.uppercase(), color = AppColors.Cyan, fontFamily = AppType.Mono, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        items.forEach { r ->
                            val done = r.id in ritualsDoneToday
                            GlassCard(
                                accentBorder = if (done) AppColors.CheckGreen.copy(0.6f) else null,
                                padding = 13.dp,
                                onClick = { onToggleRitual(r.id) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .background(if (done) AppColors.CheckGreen else Color.Transparent, CircleShape)
                                            .border(1.5.dp, if (done) AppColors.CheckGreen else AppColors.HairlineStrong, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (done) Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF04131D), modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = r.title,
                                            color = if (done) AppColors.TextMuted else AppColors.TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Text(r.sub, color = AppColors.TextMuted, fontSize = 11.5.sp)
                                    }
                                    Icon(Icons.Default.Eco, contentDescription = null, tint = if (done) AppColors.CheckGreen else AppColors.TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SegmentBtn(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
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
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
