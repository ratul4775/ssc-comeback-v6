package com.ssccomeback.app.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ssccomeback.app.data.StudyMethodsData
import com.ssccomeback.app.model.StudyMethod
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.ui.components.NeonGlassText
import com.ssccomeback.app.theme.AppType
import com.ssccomeback.app.ui.components.AnimatedBoyCanvas
import kotlinx.coroutines.delay

@Composable
fun MethodsScreen(
    focusDoneToday: Int,
    focusGoalToday: Int,
    onFocusSessionCompleted: () -> Unit
) {
    val context = LocalContext.current
    var originFilter by remember { mutableStateOf("All") }
    var selected by remember { mutableStateOf<StudyMethod?>(null) }

    var timerSec by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && timerSec > 0) {
            delay(1000L)
            timerSec -= 1
            if (timerSec == 0) {
                running = false
                onFocusSessionCompleted()
                Toast.makeText(context, "Focus session complete! Great work.", Toast.LENGTH_LONG).show()
            }
        }
    }

    val mins = timerSec / 60
    val secs = timerSec % 60
    val list = StudyMethodsData.methods.filter { originFilter == "All" || it.origin == originFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        NeonGlassText("Study Methods", fontSize = 23.sp, glowColor = AppColors.Violet)
        Text("Japanese, Chinese & Global techniques", color = AppColors.TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))

        // Refined Pomodoro Focus Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(22.dp))
                .border(1.dp, if (running) AppColors.Red else AppColors.Hairline, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pomodoro Timer • $focusDoneToday/$focusGoalToday today",
                    color = if (running) AppColors.Red else AppColors.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}",
                    color = AppColors.TextPrimary,
                    fontFamily = AppType.Mono,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 25, 45).forEach { m ->
                        Box(
                            modifier = Modifier
                                .background(Color.Black, RoundedCornerShape(999.dp))
                                .border(1.dp, AppColors.Hairline, RoundedCornerShape(999.dp))
                                .clickable { running = false; timerSec = m * 60 }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("${m}m", color = AppColors.TextSecondary, fontFamily = AppType.Mono, fontSize = 11.sp)
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(if (running) AppColors.Red else AppColors.White, CircleShape)
                        .clickable { running = !running },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (running) Color.White else Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color.Black, CircleShape)
                        .border(1.dp, AppColors.Hairline, CircleShape)
                        .clickable { running = false; timerSec = 25 * 60 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Japanese", "Chinese", "Global").forEach { f ->
                val active = originFilter == f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) AppColors.White else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (active) AppColors.White else AppColors.Hairline, RoundedCornerShape(999.dp))
                        .clickable { originFilter = f }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(f, color = if (active) Color.Black else AppColors.TextSecondary, fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        list.forEach { method ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(AppColors.Card, RoundedCornerShape(18.dp))
                    .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                    .clickable { selected = method }
                    .padding(15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(method.origin, color = AppColors.Red, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    Text(method.durationHint, color = AppColors.TextMuted, fontFamily = AppType.Mono, fontSize = 11.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(method.name, color = AppColors.TextPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
                Text(method.tagline, color = AppColors.TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(method.bestFor, color = AppColors.TextMuted, fontSize = 11.5.sp, modifier = Modifier.weight(1f))
                    Text("Tutorial →", color = AppColors.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    selected?.let { method ->
        Dialog(onDismissRequest = { selected = null }) {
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
                        Text(method.name, color = AppColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { selected = null }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = AppColors.TextPrimary)
                        }
                    }

                    AnimatedBoyCanvas(animKey = method.animKey)
                    Spacer(Modifier.height(12.dp))
                    Text(method.tagline, color = AppColors.Red, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(10.dp))

                    method.steps.forEachIndexed { idx, step ->
                        Row(modifier = Modifier.padding(bottom = 8.dp)) {
                            Text("0${idx + 1}  ", color = AppColors.TextMuted, fontFamily = AppType.Mono, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(step, color = AppColors.TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "SSC Tip: ${method.sscTip}",
                        color = AppColors.TextPrimary,
                        fontSize = 12.5.sp,
                        modifier = Modifier.fillMaxWidth().background(Color(0xFF131D2E), RoundedCornerShape(12.dp)).border(1.dp, AppColors.Hairline, RoundedCornerShape(12.dp)).padding(11.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { selected = null },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Got it", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
