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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.ui.components.NeonGlassText
import com.ssccomeback.app.theme.AppType

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onRequestPermissions: () -> Unit,
    onResetAll: () -> Unit
) {
    val context = LocalContext.current
    var customDays by remember(settings.totalCountdownDays) { mutableStateOf(settings.totalCountdownDays.toString()) }

    fun applyDays(days: Int) {
        val safe = days.coerceIn(1, 365)
        onUpdateSettings(
            settings.copy(
                totalCountdownDays = safe,
                examTargetMs = System.currentTimeMillis() + safe.toLong() * 86_400_000L
            )
        )
        Toast.makeText(context, "Countdown updated to $safe days!", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.TextPrimary)
            }
            NeonGlassText("Settings", fontSize = 23.sp, glowColor = AppColors.Cyan)
        }
        Spacer(Modifier.height(10.dp))

        // Countdown Target
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("Exam Countdown Days", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(90, 60, 40, 30).forEach { d ->
                    val active = settings.totalCountdownDays == d
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (active) AppColors.Red else Color.Black, RoundedCornerShape(10.dp))
                            .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, RoundedCornerShape(10.dp))
                            .clickable { applyDays(d) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${d}d", fontFamily = AppType.Mono, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customDays,
                    onValueChange = { customDays = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Custom days") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.White,
                        unfocusedBorderColor = AppColors.Hairline,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary
                    )
                )
                Button(
                    onClick = { applyDays(customDays.toIntOrNull() ?: 90) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.White, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Set", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Quick revision delay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("Adaptive Revision (1-3-7-14-30)", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("Quick delay + SM-2 cycle: 1d → 3d → 7d → 14d → 30d", color = AppColors.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(5, 10, 15, 20, 30).forEach { m ->
                    val sel = settings.quickRevisionMinutes == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (sel) AppColors.White else Color.Black, RoundedCornerShape(10.dp))
                            .border(1.dp, if (sel) AppColors.White else AppColors.Hairline, RoundedCornerShape(10.dp))
                            .clickable { onUpdateSettings(settings.copy(quickRevisionMinutes = m)) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${m}m", fontFamily = AppType.Mono, color = if (sel) Color.Black else AppColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("${settings.quickRevisionMinutes}m", "1d", "3d", "7d", "14d", "30d").forEach { step ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(AppColors.RedSoft, RoundedCornerShape(8.dp))
                            .border(1.dp, AppColors.Red.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(step, fontFamily = AppType.Mono, color = AppColors.Red, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Daily Study Time Goal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("Daily Study Time Goal", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(120, 180, 240, 360).forEach { m ->
                    val sel = settings.dailyStudyGoalMinutes == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (sel) AppColors.Red else Color.Black, RoundedCornerShape(10.dp))
                            .border(1.dp, if (sel) AppColors.Red else AppColors.Hairline, RoundedCornerShape(10.dp))
                            .clickable { onUpdateSettings(settings.copy(dailyStudyGoalMinutes = m)) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${m / 60}h", fontFamily = AppType.Mono, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Daily Focus Goal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("Daily Alarms", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Morning Study Alarm", color = AppColors.TextPrimary, fontSize = 14.sp)
                    Text("Daily at 06:30 AM", color = AppColors.TextMuted, fontFamily = AppType.Mono, fontSize = 11.5.sp)
                }
                Switch(
                    checked = settings.dailyStudyAlarmEnabled,
                    onCheckedChange = {
                        val u = settings.copy(dailyStudyAlarmEnabled = it)
                        onUpdateSettings(u)
                        NotificationHelper.scheduleDailyAlarms(context, u)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AppColors.Red)
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Fitness & Jawline Alarm", color = AppColors.TextPrimary, fontSize = 14.sp)
                    Text("Daily at 05:00 PM", color = AppColors.TextMuted, fontFamily = AppType.Mono, fontSize = 11.5.sp)
                }
                Switch(
                    checked = settings.dailyWorkoutAlarmEnabled,
                    onCheckedChange = {
                        val u = settings.copy(dailyWorkoutAlarmEnabled = it)
                        onUpdateSettings(u)
                        NotificationHelper.scheduleDailyAlarms(context, u)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = AppColors.Red)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        // Background Alarm Reliability Fix Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(18.dp))
                .border(1.dp, AppColors.Cyan.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("Background Alarm Fix", color = AppColors.Cyan, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "App background-এ বা screen off থাকলেও alarm যেন ঠিকমতো বাজে, তার জন্য নিচের 2টি permission allow করো।",
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { NotificationHelper.openExactAlarmSettings(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color(0xFF04131D)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("Exact Alarms", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                Button(
                    onClick = { NotificationHelper.openBatteryOptimizationSettings(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.CardElevated, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("No Battery Kill", fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onRequestPermissions,
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.White, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enable Notifications & Camera", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.RedSoft, RoundedCornerShape(12.dp))
                .border(1.dp, AppColors.Red, RoundedCornerShape(12.dp))
                .clickable(onClick = onResetAll)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Reset All Offline Data", color = AppColors.Red, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(24.dp))
    }
}
