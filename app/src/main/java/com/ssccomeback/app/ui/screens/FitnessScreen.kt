package com.ssccomeback.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ssccomeback.app.data.ExercisesData
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.ExerciseItem
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.ui.components.NeonGlassText
import com.ssccomeback.app.theme.AppType
import com.ssccomeback.app.ui.components.AnimatedExerciseCanvas
import kotlinx.coroutines.delay

@Composable
fun FitnessScreen(
    settings: AppSettings,
    onWorkoutDone: (String) -> Unit
) {
    var category by remember { mutableStateOf("Workout") }
    var selected by remember { mutableStateOf<ExerciseItem?>(null) }
    var timeLeft by remember { mutableIntStateOf(45) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning, selected) {
        while (timerRunning && timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
            if (timeLeft == 0) timerRunning = false
        }
    }

    val filtered = ExercisesData.exercises.filter { it.category == category }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        NeonGlassText("Fitness & Jawline", fontSize = 23.sp, glowColor = AppColors.CheckGreen)
        Text("No equipment • ${settings.completedWorkoutsToday.size} completed today", color = AppColors.TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Workout", "Yoga", "Jawline").forEach { cat ->
                val active = category == cat
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) AppColors.White else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (active) AppColors.White else AppColors.Hairline, RoundedCornerShape(999.dp))
                        .clickable { category = cat }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(cat, color = if (active) Color.Black else AppColors.TextSecondary, fontSize = 12.5.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        filtered.forEach { item ->
            val done = settings.completedWorkoutsToday.contains(item.id)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(AppColors.Card, RoundedCornerShape(18.dp))
                    .border(1.dp, if (done) AppColors.HairlineStrong else AppColors.Hairline, RoundedCornerShape(18.dp))
                    .clickable {
                        selected = item
                        timeLeft = item.durationSec
                        timerRunning = false
                    }
                    .padding(15.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = AppColors.TextPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(item.repsText, color = AppColors.Red, fontFamily = AppType.Mono, fontSize = 11.5.sp)
                    }
                    Icon(
                        if (done) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (done) AppColors.CheckGreen else AppColors.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(item.benefit, color = AppColors.TextSecondary, fontSize = 12.5.sp)
                Text(item.note, color = AppColors.TextMuted, fontSize = 11.5.sp, modifier = Modifier.padding(top = 3.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    selected?.let { item ->
        Dialog(onDismissRequest = { timerRunning = false; selected = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AppColors.CardSolid,
                shadowElevation = 24.dp,
                modifier = Modifier.fillMaxWidth().border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.name, color = AppColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { timerRunning = false; selected = null }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = AppColors.TextPrimary)
                        }
                    }
                    AnimatedExerciseCanvas(animKey = item.animKey)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131D2E), RoundedCornerShape(14.dp))
                            .border(1.dp, if (timerRunning) AppColors.Red else AppColors.Hairline, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Timer", color = AppColors.TextMuted, fontSize = 11.sp)
                            Text("${timeLeft}s", fontFamily = AppType.Mono, color = if (timerRunning) AppColors.Red else AppColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { timerRunning = !timerRunning },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerRunning) AppColors.Red else AppColors.White,
                                contentColor = if (timerRunning) Color.White else Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (timerRunning) "Pause" else "Start", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    item.steps.forEachIndexed { idx, s ->
                        Row(modifier = Modifier.padding(bottom = 6.dp)) {
                            Text("0${idx + 1}  ", color = AppColors.TextMuted, fontFamily = AppType.Mono, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(s, color = AppColors.TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onWorkoutDone(item.id); timerRunning = false; selected = null },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mark Completed", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
