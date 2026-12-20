package com.ssccomeback.app.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.data.SscData
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.Chapter
import com.ssccomeback.app.model.ChapterProgress
import com.ssccomeback.app.model.StageKey
import com.ssccomeback.app.model.StudyNote
import com.ssccomeback.app.storage.OfflineStore
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType
import com.ssccomeback.app.ui.components.NeonGlassText
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyScreen(
    settings: AppSettings,
    progress: Map<String, ChapterProgress>,
    store: OfflineStore,
    onProgressChange: (Map<String, ChapterProgress>) -> Unit,
    onNoteSaved: (StudyNote) -> Unit
) {
    val context = LocalContext.current
    var selectedSubject by remember { mutableStateOf(SscData.subjects.first()) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") } // All, Pending, Done
    var activeChapter by remember { mutableStateOf<Chapter?>(null) }

    var partLabel by remember { mutableStateOf("Part 1") }
    var blurtingSummary by remember { mutableStateOf("") }
    var missedPoints by remember { mutableStateOf("") }
    var capturedImagePaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var quickMinutes by remember { mutableIntStateOf(settings.quickRevisionMinutes) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        val saved = uris.mapNotNull { store.copyUriToOfflineNotes(it) }
        if (saved.isNotEmpty()) {
            capturedImagePaths = capturedImagePaths + saved
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok && pendingCameraUri != null) {
            store.copyUriToOfflineNotes(pendingCameraUri!!)?.let {
                capturedImagePaths = capturedImagePaths + it
            }
        }
    }

    val filteredChapters = selectedSubject.chapters.filter { ch ->
        val matchesSearch = searchQuery.isBlank() ||
            ch.title.contains(searchQuery, ignoreCase = true) ||
            ch.number.contains(searchQuery)
        val doneAll = (progress[ch.id]?.completedCount() ?: 0) == 4
        val matchesFilter = when (statusFilter) {
            "Pending" -> !doneAll
            "Done" -> doneAll
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        // Header + Search
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            NeonGlassText("Study Syllabus", fontSize = 23.sp, glowColor = AppColors.Cyan)
            Text(
                text = "All ${SscData.subjects.size} subjects • ${SscData.subjects.sumOf { it.chapters.size }} total chapters",
                color = AppColors.TextMuted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search chapter (e.g. গতি, 09, Trigonometry)", color = AppColors.TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.White,
                    unfocusedBorderColor = AppColors.Hairline,
                    focusedContainerColor = AppColors.Card,
                    unfocusedContainerColor = AppColors.Card,
                    focusedTextColor = AppColors.TextPrimary,
                    unfocusedTextColor = AppColors.TextPrimary
                )
            )
        }

        // Subject selector pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SscData.subjects.forEach { sub ->
                val active = sub.id == selectedSubject.id
                Box(
                    modifier = Modifier
                        .background(if (active) AppColors.Cyan else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (active) AppColors.Cyan else AppColors.Hairline, RoundedCornerShape(999.dp))
                        .clickable { selectedSubject = sub }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = sub.shortName,
                        color = if (active) Color(0xFF04131D) else AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        // Status filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${selectedSubject.name} (${selectedSubject.chapters.size})",
                color = AppColors.TextSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Pending", "Done").forEach { f ->
                    val sel = statusFilter == f
                    Text(
                        text = f,
                        color = if (sel) AppColors.Red else AppColors.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .clickable { statusFilter = f }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            filteredChapters.forEach { ch ->
                val cp = progress[ch.id] ?: ChapterProgress()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(AppColors.Card, RoundedCornerShape(18.dp))
                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(18.dp))
                        .padding(15.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF101929), RoundedCornerShape(10.dp))
                                .border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch.number,
                                color = if (cp.completedCount() == 4) AppColors.CheckGreen else AppColors.Red,
                                fontFamily = AppType.Mono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ch.title, color = AppColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${ch.estMinutes} min • ${cp.completedCount()}/4 stages",
                                color = AppColors.TextMuted,
                                fontFamily = AppType.Mono,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = ch.tip,
                        color = AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    )

                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        StageKey.entries.forEach { st ->
                            val done = when (st) {
                                StageKey.BASIC -> cp.basic
                                StageKey.SHORT_KQ -> cp.shortKq
                                StageKey.CONCEPT -> cp.concept
                                StageKey.CREATIVE_GD -> cp.creativeGd
                            }
                            Row(
                                modifier = Modifier
                                    .background(if (done) AppColors.CheckGreenSoft else Color(0xFF101929), RoundedCornerShape(10.dp))
                                    .border(1.dp, if (done) AppColors.CheckGreen else AppColors.Hairline, RoundedCornerShape(10.dp))
                                    .clickable {
                                        val updated = when (st) {
                                            StageKey.BASIC -> cp.copy(basic = !cp.basic)
                                            StageKey.SHORT_KQ -> cp.copy(shortKq = !cp.shortKq)
                                            StageKey.CONCEPT -> cp.copy(concept = !cp.concept)
                                            StageKey.CREATIVE_GD -> cp.copy(creativeGd = !cp.creativeGd)
                                        }
                                        onProgressChange(progress.toMutableMap().apply { put(ch.id, updated) })
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (done) AppColors.CheckGreen else AppColors.TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = st.shortLabel,
                                    color = if (done) AppColors.CheckGreen else AppColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                activeChapter = ch
                                partLabel = "Part 1"
                                blurtingSummary = ""
                                missedPoints = ""
                                capturedImagePaths = emptyList()
                                quickMinutes = settings.quickRevisionMinutes
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.CyanSoft, contentColor = AppColors.Cyan),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.Cyan.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Blurting Note", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(AppColors.RedSoft, RoundedCornerShape(12.dp))
                                .border(1.dp, AppColors.Red, RoundedCornerShape(12.dp))
                                .clickable {
                                    NotificationHelper.scheduleQuickReminder(context, selectedSubject.shortName, ch.title, settings.quickRevisionMinutes)
                                    Toast.makeText(context, "${settings.quickRevisionMinutes} min পর revise alert আসবে!", Toast.LENGTH_SHORT).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = AppColors.Red, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${settings.quickRevisionMinutes}m Alert",
                                    color = AppColors.Red,
                                    fontFamily = AppType.Mono,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    // Blurting Note Modal
    activeChapter?.let { ch ->
        Dialog(onDismissRequest = { activeChapter = null }) {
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
                        NeonGlassText("Add Blurting Note", fontSize = 18.sp, glowColor = AppColors.Cyan, blurRadius = 14f)
                        IconButton(onClick = { activeChapter = null }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = AppColors.TextPrimary)
                        }
                    }
                    Text("${selectedSubject.shortName} • Ch ${ch.number}: ${ch.title}", color = AppColors.Red, fontSize = 12.5.sp)
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = partLabel,
                        onValueChange = { partLabel = it },
                        label = { Text("Chapter part (e.g. Part 1 / Page 12-15)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Cyan,
                            unfocusedBorderColor = AppColors.Hairline,
                            focusedContainerColor = Color(0xFF131D2E),
                            unfocusedContainerColor = Color(0xFF101827),
                            focusedLabelColor = AppColors.Cyan,
                            unfocusedLabelColor = AppColors.TextMuted,
                            focusedTextColor = AppColors.TextPrimary,
                            unfocusedTextColor = AppColors.TextPrimary
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = blurtingSummary,
                        onValueChange = { blurtingSummary = it },
                        label = { Text("না দেখে যা বুঝেছ (Summary)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Cyan,
                            unfocusedBorderColor = AppColors.Hairline,
                            focusedContainerColor = Color(0xFF131D2E),
                            unfocusedContainerColor = Color(0xFF101827),
                            focusedLabelColor = AppColors.Cyan,
                            unfocusedLabelColor = AppColors.TextMuted,
                            focusedTextColor = AppColors.TextPrimary,
                            unfocusedTextColor = AppColors.TextPrimary
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = missedPoints,
                        onValueChange = { missedPoints = it },
                        label = { Text("যে points বাদ পড়েছে (Missed)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Red,
                            unfocusedBorderColor = AppColors.Hairline,
                            focusedContainerColor = Color(0xFF131D2E),
                            unfocusedContainerColor = Color(0xFF101827),
                            focusedLabelColor = AppColors.Red,
                            unfocusedLabelColor = AppColors.TextMuted,
                            focusedTextColor = AppColors.TextPrimary,
                            unfocusedTextColor = AppColors.TextPrimary
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF162235), RoundedCornerShape(12.dp))
                                .border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(12.dp))
                                .clickable {
                                    val temp = File(context.cacheDir, "note_${System.currentTimeMillis()}.jpg")
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", temp)
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = AppColors.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Camera", color = AppColors.White, fontSize = 13.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF162235), RoundedCornerShape(12.dp))
                                .border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(12.dp))
                                .clickable { galleryLauncher.launch("image/*") }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = AppColors.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Gallery", color = AppColors.White, fontSize = 13.sp)
                            }
                        }
                    }

                    if (capturedImagePaths.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${capturedImagePaths.size} photo(s) attached • tap X to remove",
                            color = AppColors.Cyan,
                            fontFamily = AppType.Mono,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            capturedImagePaths.forEachIndexed { idx, path ->
                                val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                                if (bmp != null) {
                                    Box(modifier = Modifier.size(88.dp)) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Photo ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                                .border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(10.dp))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(3.dp)
                                                .size(20.dp)
                                                .background(AppColors.Red, CircleShape)
                                                .clickable {
                                                    capturedImagePaths = capturedImagePaths.filterIndexed { i, _ -> i != idx }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("×", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("First quick reminder (minutes)", color = AppColors.TextMuted, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 10, 15, 20, 30).forEach { m ->
                            val sel = quickMinutes == m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (sel) AppColors.Red else Color(0xFF162235), RoundedCornerShape(8.dp))
                                    .border(1.dp, if (sel) AppColors.Red else AppColors.Hairline, RoundedCornerShape(8.dp))
                                    .clickable { quickMinutes = m }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${m}m", color = Color.White, fontFamily = AppType.Mono, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (blurtingSummary.isBlank() && capturedImagePaths.isEmpty()) {
                                Toast.makeText(context, "Summary লেখো বা note-এর ছবি দাও!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val note = StudyNote(
                                id = "note_${System.currentTimeMillis()}",
                                subjectName = selectedSubject.shortName,
                                chapterTitle = ch.title,
                                partLabel = partLabel.ifBlank { "Part 1" },
                                blurtingSummary = blurtingSummary.trim(),
                                missedPoints = missedPoints.trim(),
                                imagePath = capturedImagePaths.firstOrNull(),
                                imagePaths = capturedImagePaths
                            )
                            val newTasks = NotificationHelper.scheduleSpacedRepetitionForNote(context, note, quickMinutes)
                            store.saveNotes(listOf(note) + store.loadNotes())
                            store.saveRevisions(newTasks + store.loadRevisions())
                            onNoteSaved(note)
                            Toast.makeText(context, "Saved! ${quickMinutes}m & 1-3-7-14-30d adaptive alarms active.", Toast.LENGTH_LONG).show()
                            activeChapter = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color(0xFF04131D)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save & Schedule Alarms", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
