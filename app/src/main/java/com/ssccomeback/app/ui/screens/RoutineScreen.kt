package com.ssccomeback.app.ui.screens

import android.app.TimePickerDialog
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.ssccomeback.app.model.RoutineBlock
import com.ssccomeback.app.model.StudyAlarm
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType

private val DAY_LABELS = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
private val SUBJECT_TAGS = listOf("Physics", "Chemistry", "Biology", "Math", "BGS", "ICT", "Bangla", "English", "Revision", "Fitness", "Core")

private fun formatDaysSummary(days: Set<Int>): String {
    if (days.isEmpty()) return "Once"
    if (days.size == 7) return "Every day"
    val names = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
    return days.sorted().mapNotNull { names[it] }.joinToString(", ")
}

@Composable
fun RoutineScreen(
    routineBlocks: List<RoutineBlock>,
    studyAlarms: List<StudyAlarm>,
    initialSection: Int = 0, // 0 = Routine Planner, 1 = Study Alarms
    onBack: () -> Unit,
    onUpdateRoutine: (List<RoutineBlock>) -> Unit,
    onUpdateAlarms: (List<StudyAlarm>) -> Unit
) {
    val context = LocalContext.current
    var section by remember(initialSection) { mutableIntStateOf(initialSection) }
    var filterToday by remember { mutableStateOf(true) }
    var showAddRoutineDialog by remember { mutableStateOf(false) }
    var showAddAlarmDialog by remember { mutableStateOf(false) }

    val todayIso = remember { NotificationHelper.todayIsoDay() }
    val todayBlocks = routineBlocks.filter { todayIso in it.daysMask }
    val shownBlocks = if (filterToday) todayBlocks else routineBlocks
    val doneToday = todayBlocks.count { it.completedToday }
    val progressRatio = if (todayBlocks.isNotEmpty()) doneToday.toFloat() / todayBlocks.size.toFloat() else 0f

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
                        text = if (section == 0) "Routine Planner" else "Study Alarms",
                        color = AppColors.TextPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (section == 0) "Daily SSC schedule ও block alerts" else "Exact offline alarm ও focus trigger",
                        color = AppColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                }
            }

            IconButton(
                onClick = {
                    if (section == 0) showAddRoutineDialog = true else showAddAlarmDialog = true
                },
                modifier = Modifier
                    .size(38.dp)
                    .background(AppColors.Red, CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(14.dp))

        // Segmented toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(14.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SegmentedTab("Routine (${routineBlocks.size})", section == 0, Modifier.weight(1f)) { section = 0 }
            SegmentedTab("Study Alarms (${studyAlarms.count { it.enabled }})", section == 1, Modifier.weight(1f)) { section = 1 }
        }

        Spacer(Modifier.height(16.dp))

        if (section == 0) {
            // Today Progress Card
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
                    Text("Today's Routine Progress", color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "$doneToday/${todayBlocks.size} done",
                        color = if (todayBlocks.isNotEmpty() && doneToday == todayBlocks.size) AppColors.CheckGreen else AppColors.Red,
                        fontFamily = AppType.Mono,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (todayBlocks.isNotEmpty() && doneToday == todayBlocks.size) AppColors.CheckGreen else AppColors.Red,
                    trackColor = AppColors.Hairline
                )
            }

            Spacer(Modifier.height(12.dp))

            // Today / All Days filter
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChipPill("Today (${todayBlocks.size})", filterToday) { filterToday = true }
                FilterChipPill("All Days (${routineBlocks.size})", !filterToday) { filterToday = false }
            }

            Spacer(Modifier.height(12.dp))

            if (shownBlocks.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Schedule,
                    title = "কোনো Routine block নেই",
                    subtitle = "উপরের + বাটনে ক্লিক করে নতুন study block যোগ করো।"
                )
            } else {
                shownBlocks.forEach { block ->
                    RoutineBlockCard(
                        block = block,
                        onToggleDone = {
                            val updated = routineBlocks.map {
                                if (it.id == block.id) it.copy(completedToday = !it.completedToday) else it
                            }
                            onUpdateRoutine(updated)
                        },
                        onToggleAlarm = {
                            val newEnabled = !block.alarmEnabled
                            val updatedBlock = block.copy(alarmEnabled = newEnabled)
                            val updated = routineBlocks.map { if (it.id == block.id) updatedBlock else it }
                            onUpdateRoutine(updated)
                            NotificationHelper.scheduleRoutineBlockAlarm(context, updatedBlock)
                            Toast.makeText(
                                context,
                                if (newEnabled) "Block alarm ON (${NotificationHelper.formatTime(block.startHour, block.startMinute)})" else "Block alarm OFF",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onDelete = {
                            NotificationHelper.cancelRoutineBlockAlarm(context, block.id)
                            onUpdateRoutine(routineBlocks.filterNot { it.id == block.id })
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showAddRoutineDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.HairlineStrong)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = AppColors.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Routine Block", color = AppColors.White, fontWeight = FontWeight.SemiBold)
            }
        } else {
            // Study Alarms Test Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Card, RoundedCornerShape(16.dp))
                    .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Offline Alarm Check", color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("5 sec পর test alarm ও vibration বাজবে", color = AppColors.TextMuted, fontSize = 11.5.sp)
                }
                Button(
                    onClick = {
                        NotificationHelper.scheduleTestAlarm5s(context)
                        Toast.makeText(context, "Test alarm set for 5 sec!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.CardElevated, contentColor = AppColors.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Test 5s", fontFamily = AppType.Mono, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            if (studyAlarms.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Alarm,
                    title = "কোনো Study Alarm নেই",
                    subtitle = "উপরের + বাটনে ক্লিক করে exact offline alarm সেট করো।"
                )
            } else {
                studyAlarms.forEach { alarm ->
                    StudyAlarmCard(
                        alarm = alarm,
                        onToggleEnabled = { enabled ->
                            val updatedAlarm = alarm.copy(enabled = enabled)
                            val updated = studyAlarms.map { if (it.id == alarm.id) updatedAlarm else it }
                            onUpdateAlarms(updated)
                            NotificationHelper.scheduleStudyAlarm(context, updatedAlarm)
                            Toast.makeText(
                                context,
                                if (enabled) "Alarm set for ${NotificationHelper.formatTime(alarm.hour, alarm.minute)}" else "Alarm disabled",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onToggleVibrate = {
                            val updatedAlarm = alarm.copy(vibrate = !alarm.vibrate)
                            onUpdateAlarms(studyAlarms.map { if (it.id == alarm.id) updatedAlarm else it })
                            if (updatedAlarm.enabled) NotificationHelper.scheduleStudyAlarm(context, updatedAlarm)
                        },
                        onDelete = {
                            NotificationHelper.cancelStudyAlarm(context, alarm.id)
                            onUpdateAlarms(studyAlarms.filterNot { it.id == alarm.id })
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { showAddAlarmDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Red, contentColor = Color.White)
            ) {
                Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Study Alarm", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showAddRoutineDialog) {
        AddRoutineDialog(
            onDismiss = { showAddRoutineDialog = false },
            onSave = { block ->
                val updated = (routineBlocks + block).sortedBy { it.startHour * 60 + it.startMinute }
                onUpdateRoutine(updated)
                if (block.alarmEnabled) NotificationHelper.scheduleRoutineBlockAlarm(context, block)
                showAddRoutineDialog = false
                Toast.makeText(context, "Routine block saved!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showAddAlarmDialog) {
        AddStudyAlarmDialog(
            onDismiss = { showAddAlarmDialog = false },
            onSave = { alarm ->
                val updated = (studyAlarms + alarm).sortedBy { it.hour * 60 + it.minute }
                onUpdateAlarms(updated)
                if (alarm.enabled) NotificationHelper.scheduleStudyAlarm(context, alarm)
                showAddAlarmDialog = false
                Toast.makeText(context, "Alarm set for ${NotificationHelper.formatTime(alarm.hour, alarm.minute)}", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun SegmentedTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(if (selected) AppColors.CardElevated else Color.Transparent, RoundedCornerShape(10.dp))
            .border(
                1.dp,
                if (selected) AppColors.HairlineStrong else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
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
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) AppColors.RedSoft else AppColors.Card, RoundedCornerShape(999.dp))
            .border(1.dp, if (selected) AppColors.Red else AppColors.Hairline, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) AppColors.Red else AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun RoutineBlockCard(
    block: RoutineBlock,
    onToggleDone: () -> Unit,
    onToggleAlarm: () -> Unit,
    onDelete: () -> Unit
) {
    val timeRange = "${NotificationHelper.formatTime(block.startHour, block.startMinute)} - ${NotificationHelper.formatTime(block.endHour, block.endMinute)}"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(18.dp))
            .border(
                1.dp,
                if (block.completedToday) AppColors.CheckGreen.copy(alpha = 0.45f) else AppColors.Hairline,
                RoundedCornerShape(18.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Done circle checkbox
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(if (block.completedToday) AppColors.CheckGreen else Color.Transparent, CircleShape)
                .border(1.5.dp, if (block.completedToday) AppColors.CheckGreen else AppColors.HairlineStrong, CircleShape)
                .clickable(onClick = onToggleDone),
            contentAlignment = Alignment.Center
        ) {
            if (block.completedToday) {
                Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = timeRange,
                    color = if (block.completedToday) AppColors.TextMuted else AppColors.Red,
                    fontFamily = AppType.Mono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .background(AppColors.CardElevated, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(block.subjectTag, color = AppColors.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = block.title,
                color = if (block.completedToday) AppColors.TextMuted else AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (block.completedToday) TextDecoration.LineThrough else TextDecoration.None
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = formatDaysSummary(block.daysMask),
                color = AppColors.TextMuted,
                fontSize = 11.sp
            )
        }

        IconButton(onClick = onToggleAlarm, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = if (block.alarmEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                contentDescription = "Toggle alarm",
                tint = if (block.alarmEnabled) AppColors.White else AppColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Delete",
                tint = AppColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun StudyAlarmCard(
    alarm: StudyAlarm,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleVibrate: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (alarm.enabled) AppColors.Card else AppColors.Bg, RoundedCornerShape(20.dp))
            .border(
                1.dp,
                if (alarm.enabled) AppColors.Red.copy(alpha = 0.55f) else AppColors.Hairline,
                RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = NotificationHelper.formatTime(alarm.hour, alarm.minute),
                    color = if (alarm.enabled) AppColors.White else AppColors.TextMuted,
                    fontFamily = AppType.Mono,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = alarm.label,
                    color = if (alarm.enabled) AppColors.TextSecondary else AppColors.TextMuted,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Switch(
                checked = alarm.enabled,
                onCheckedChange = onToggleEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AppColors.Red,
                    uncheckedThumbColor = AppColors.TextMuted,
                    uncheckedTrackColor = AppColors.CardElevated
                )
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                DAY_LABELS.forEach { (iso, letter) ->
                    val active = iso in alarm.repeatDays
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                when {
                                    active && alarm.enabled -> AppColors.RedSoft
                                    active -> AppColors.CardElevated
                                    else -> Color.Transparent
                                },
                                CircleShape
                            )
                            .border(
                                1.dp,
                                when {
                                    active && alarm.enabled -> AppColors.Red
                                    active -> AppColors.HairlineStrong
                                    else -> AppColors.Hairline
                                },
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            color = if (active && alarm.enabled) AppColors.Red else AppColors.TextMuted,
                            fontFamily = AppType.Mono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${alarm.focusMinutes}m",
                    color = AppColors.TextMuted,
                    fontFamily = AppType.Mono,
                    fontSize = 11.5.sp,
                    modifier = Modifier
                        .background(AppColors.CardElevated, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
                Text(
                    text = if (alarm.vibrate) "Vib" else "Mute",
                    color = if (alarm.vibrate) AppColors.TextSecondary else AppColors.TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleVibrate)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = AppColors.TextMuted, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(18.dp))
            .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, color = AppColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = AppColors.TextMuted, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddRoutineDialog(onDismiss: () -> Unit, onSave: (RoutineBlock) -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Physics") }
    var startHour by remember { mutableIntStateOf(6) }
    var startMin by remember { mutableIntStateOf(0) }
    var endHour by remember { mutableIntStateOf(7) }
    var endMin by remember { mutableIntStateOf(30) }
    var days by remember { mutableStateOf(setOf(1, 2, 3, 4, 5, 6, 7)) }
    var alarmOn by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.CardSolid,
        title = { Text("New Routine Block", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Block title (e.g. Physics Ch 2 Study)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.White,
                        unfocusedBorderColor = AppColors.Hairline,
                        focusedTextColor = AppColors.White,
                        unfocusedTextColor = AppColors.White
                    )
                )

                Text("Subject / Tag", color = AppColors.TextMuted, fontSize = 11.5.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SUBJECT_TAGS.forEach { s ->
                        val active = tag == s
                        Box(
                            modifier = Modifier
                                .background(if (active) AppColors.Red else Color(0xFF162235), RoundedCornerShape(8.dp))
                                .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, RoundedCornerShape(8.dp))
                                .clickable { tag = s }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(s, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(context, { _, h, m -> startHour = h; startMin = m }, startHour, startMin, true).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Start ${NotificationHelper.formatTime(startHour, startMin)}", fontFamily = AppType.Mono, color = Color.White, fontSize = 11.5.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(context, { _, h, m -> endHour = h; endMin = m }, endHour, endMin, true).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("End ${NotificationHelper.formatTime(endHour, endMin)}", fontFamily = AppType.Mono, color = Color.White, fontSize = 11.5.sp)
                    }
                }

                Text("Repeat Days", color = AppColors.TextMuted, fontSize = 11.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DAY_LABELS.forEach { (iso, letter) ->
                        val active = iso in days
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(if (active) AppColors.Red else Color(0xFF162235), CircleShape)
                                .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, CircleShape)
                                .clickable {
                                    days = if (active && days.size > 1) days - iso else days + iso
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(letter, color = Color.White, fontFamily = AppType.Mono, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Block start alarm", color = AppColors.TextPrimary, fontSize = 13.sp)
                    Switch(
                        checked = alarmOn,
                        onCheckedChange = { alarmOn = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppColors.Red)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = title.trim().ifBlank { "$tag Study Block" }
                    onSave(
                        RoutineBlock(
                            id = "rt_${System.currentTimeMillis()}",
                            title = clean,
                            subjectTag = tag,
                            startHour = startHour,
                            startMinute = startMin,
                            endHour = endHour,
                            endMinute = endMin,
                            daysMask = days,
                            alarmEnabled = alarmOn,
                            completedToday = false
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Red, contentColor = Color.White)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = AppColors.TextMuted) }
        }
    )
}

@Composable
private fun AddStudyAlarmDialog(onDismiss: () -> Unit, onSave: (StudyAlarm) -> Unit) {
    val context = LocalContext.current
    var label by remember { mutableStateOf("Study Session শুরু করো") }
    var hour by remember { mutableIntStateOf(6) }
    var minute by remember { mutableIntStateOf(0) }
    var days by remember { mutableStateOf(setOf(1, 2, 3, 4, 5, 6, 7)) }
    var focusMin by remember { mutableIntStateOf(45) }
    var vibrate by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.CardSolid,
        title = { Text("New Study Alarm", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF131D2E), RoundedCornerShape(14.dp))
                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(14.dp))
                        .clickable {
                            TimePickerDialog(context, { _, h, m -> hour = h; minute = m }, hour, minute, true).show()
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = NotificationHelper.formatTime(hour, minute),
                            color = AppColors.Red,
                            fontFamily = AppType.Mono,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Tap to change time", color = AppColors.TextMuted, fontSize = 11.sp)
                    }
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Alarm Label") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.White,
                        unfocusedBorderColor = AppColors.Hairline,
                        focusedTextColor = AppColors.White,
                        unfocusedTextColor = AppColors.White
                    )
                )

                Text("Repeat Days (empty = Once)", color = AppColors.TextMuted, fontSize = 11.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DAY_LABELS.forEach { (iso, letter) ->
                        val active = iso in days
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(if (active) AppColors.Red else Color(0xFF162235), CircleShape)
                                .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, CircleShape)
                                .clickable {
                                    days = if (active) days - iso else days + iso
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(letter, color = Color.White, fontFamily = AppType.Mono, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text("Focus Target", color = AppColors.TextMuted, fontSize = 11.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 45, 60, 90).forEach { m ->
                        val active = focusMin == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) AppColors.RedSoft else Color(0xFF162235), RoundedCornerShape(8.dp))
                                .border(1.dp, if (active) AppColors.Red else AppColors.Hairline, RoundedCornerShape(8.dp))
                                .clickable { focusMin = m }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${m}m", fontFamily = AppType.Mono, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vibrate on ring", color = AppColors.TextPrimary, fontSize = 13.sp)
                    Switch(
                        checked = vibrate,
                        onCheckedChange = { vibrate = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppColors.Red)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        StudyAlarm(
                            id = "al_${System.currentTimeMillis()}",
                            label = label.trim().ifBlank { "Study Alarm" },
                            hour = hour,
                            minute = minute,
                            repeatDays = days,
                            enabled = true,
                            vibrate = vibrate,
                            focusMinutes = focusMin
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Red, contentColor = Color.White)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = AppColors.TextMuted) }
        }
    )
}
