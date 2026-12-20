package com.ssccomeback.app.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.model.RevisionTask
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.ui.components.NeonGlassText
import com.ssccomeback.app.theme.AppType
import com.ssccomeback.app.ui.components.GlassCard
import com.ssccomeback.app.ui.components.PdfViewerDialog
import com.ssccomeback.app.ui.components.PhotoGalleryViewerDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RevisionScreen(
    revisions: List<RevisionTask>,
    onUpdateRevisions: (List<RevisionTask>) -> Unit
) {
    val context = LocalContext.current
    var showDone by remember { mutableStateOf(false) }
    var delayTarget by remember { mutableStateOf<RevisionTask?>(null) }

    // Built-in Photo Gallery Viewer state
    var viewerPaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var viewerIndex by remember { mutableIntStateOf(0) }
    var viewerTitle by remember { mutableStateOf("Note Photos") }

    // Built-in Offline PDF Viewer state
    var activePdfUri by remember { mutableStateOf<Uri?>(null) }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { activePdfUri = it }
    }

    val nowMs = System.currentTimeMillis()
    val filtered = revisions
        .filter { if (showDone) it.completed else !it.completed }
        .sortedBy { it.dueAtMs }
    val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.US) }

    fun applyAdaptiveRating(task: RevisionTask, rating: String) {
        val (nextLabel, nextDelayMs) = NotificationHelper.nextAdaptiveInterval(task.intervalLabel, rating)
        val updated = task.copy(
            intervalLabel = nextLabel,
            dueAtMs = System.currentTimeMillis() + nextDelayMs,
            completed = (rating == "easy" && task.intervalLabel == "30d")
        )
        onUpdateRevisions(revisions.map { if (it.id == task.id) updated else it })
        if (!updated.completed) {
            NotificationHelper.scheduleRevisionAlarm(context, updated)
        }
        val msg = when (rating) {
            "forgot" -> "Reset to +1d (Active recall retry)"
            "hard" -> "Scheduled sooner: +$nextLabel"
            "good" -> "Next step: +$nextLabel"
            else -> "Great! Jumped to +$nextLabel"
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    NeonGlassText("Revision Queue", fontSize = 23.sp, glowColor = AppColors.Cyan)
                    Text("Adaptive 1-3-7-14-30 • Multi-photo & PDF ready", color = AppColors.TextMuted, fontSize = 11.5.sp)
                }
                Box(
                    modifier = Modifier
                        .background(AppColors.CyanSoft, RoundedCornerShape(999.dp))
                        .border(1.dp, AppColors.Cyan.copy(0.6f), RoundedCornerShape(999.dp))
                        .clickable { pdfPicker.launch(arrayOf("application/pdf")) }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = AppColors.Cyan, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Open PDF", color = AppColors.Cyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (!showDone) AppColors.Cyan else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (!showDone) AppColors.Cyan else AppColors.Hairline, RoundedCornerShape(999.dp))
                        .clickable { showDone = false }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Pending (${revisions.count { !it.completed }})",
                        color = if (!showDone) Color(0xFF04131D) else AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (showDone) AppColors.CheckGreen else AppColors.Card, RoundedCornerShape(999.dp))
                        .border(1.dp, if (showDone) AppColors.CheckGreen else AppColors.Hairline, RoundedCornerShape(999.dp))
                        .clickable { showDone = true }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Done (${revisions.count { it.completed }})",
                        color = if (showDone) Color(0xFF04131D) else AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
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
            if (filtered.isEmpty()) {
                GlassCard(padding = 26.dp, modifier = Modifier.fillMaxWidth().padding(top = 18.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AppColors.CheckGreen, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (showDone) "No completed revisions yet" else "All caught up!",
                            color = AppColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Study tab থেকে যেকোনো chapter-এ একাধিক খাতার ছবি বা blurting note add করলে এখানে gallery সহ চলে আসবে।",
                            color = AppColors.TextMuted,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                filtered.forEach { task ->
                    val isDue = !task.completed && task.dueAtMs <= nowMs
                    val allPhotos = remember(task.id, task.imagePath, task.imagePaths) {
                        if (task.imagePaths.isNotEmpty()) task.imagePaths else listOfNotNull(task.imagePath)
                    }

                    GlassCard(
                        accentBorder = if (isDue) AppColors.Red else null,
                        padding = 15.dp,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).animateContentSize()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(if (isDue) AppColors.RedSoft else Color(0x33000000), RoundedCornerShape(999.dp))
                                    .border(1.dp, if (isDue) AppColors.Red else AppColors.Hairline, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = task.intervalLabel,
                                    color = if (isDue) AppColors.Red else AppColors.Cyan,
                                    fontFamily = AppType.Mono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isDue) "Due now" else fmt.format(Date(task.dueAtMs)),
                                color = if (isDue) AppColors.Red else AppColors.TextMuted,
                                fontFamily = AppType.Mono,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(task.subjectName, color = AppColors.TextMuted, fontSize = 12.sp)
                        Text("${task.chapterTitle} • ${task.partLabel}", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

                        if (task.blurtingSummary.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = task.blurtingSummary,
                                color = AppColors.TextSecondary,
                                fontSize = 12.5.sp,
                                modifier = Modifier.fillMaxWidth().background(Color(0x40000000), RoundedCornerShape(10.dp)).padding(10.dp)
                            )
                        }
                        if (task.missedPoints.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Missed: ${task.missedPoints}",
                                color = AppColors.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth().background(AppColors.RedSoft, RoundedCornerShape(10.dp)).padding(10.dp)
                            )
                        }

                        // Multi-photo gallery strip (tap any photo for full-screen pinch-to-zoom viewer)
                        if (allPhotos.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "${allPhotos.size} photo(s) • Tap to zoom & swipe",
                                color = AppColors.Cyan,
                                fontFamily = AppType.Mono,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                allPhotos.forEachIndexed { idx, path ->
                                    val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                                    if (bmp != null) {
                                        Box(
                                            modifier = Modifier
                                                .width(if (allPhotos.size == 1) 240.dp else 120.dp)
                                                .height(110.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(12.dp))
                                                .clickable {
                                                    viewerPaths = allPhotos
                                                    viewerIndex = idx
                                                    viewerTitle = "${task.subjectName} • ${task.partLabel}"
                                                }
                                        ) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "Note Photo ${idx + 1}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(4.dp)
                                                    .background(Color(0xAA000000), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${idx + 1}/${allPhotos.size}",
                                                    color = Color.White,
                                                    fontFamily = AppType.Mono,
                                                    fontSize = 9.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!task.completed) {
                            Spacer(Modifier.height(10.dp))
                            Text("How well did you recall? (Adaptive SM-2)", color = AppColors.TextMuted, fontSize = 11.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                RatingBtn("Forgot", AppColors.Red, Modifier.weight(1f)) { applyAdaptiveRating(task, "forgot") }
                                RatingBtn("Hard", AppColors.Amber, Modifier.weight(1f)) { applyAdaptiveRating(task, "hard") }
                                RatingBtn("Good", AppColors.Cyan, Modifier.weight(1f)) { applyAdaptiveRating(task, "good") }
                                RatingBtn("Easy", AppColors.CheckGreen, Modifier.weight(1f)) { applyAdaptiveRating(task, "easy") }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onUpdateRevisions(revisions.map { if (it.id == task.id) it.copy(completed = true) else it })
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.White, contentColor = Color(0xFF04131D)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Text("Mark Done", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .background(Color(0x33000000), RoundedCornerShape(12.dp))
                                        .border(1.dp, AppColors.HairlineStrong, RoundedCornerShape(12.dp))
                                        .clickable { delayTarget = task },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Alarm, contentDescription = null, tint = AppColors.White, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Delay", fontFamily = AppType.Mono, color = AppColors.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    delayTarget?.let { task ->
        AlertDialog(
            onDismissRequest = { delayTarget = null },
            containerColor = AppColors.CardSolid,
            title = { Text("Revision Delay (1-3-7-14-30)", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${task.subjectName} • ${task.chapterTitle} কত সময় পর আবার remind করবে?",
                        color = AppColors.TextSecondary,
                        fontSize = 12.5.sp
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NotificationHelper.INTERVAL_STEPS.forEach { (label, delayMs) ->
                            Box(
                                modifier = Modifier
                                    .background(if (label == task.intervalLabel) AppColors.RedSoft else Color(0x33000000), RoundedCornerShape(10.dp))
                                    .border(1.dp, if (label == task.intervalLabel) AppColors.Red else AppColors.HairlineStrong, RoundedCornerShape(10.dp))
                                    .clickable {
                                        val updatedTask = task.copy(intervalLabel = label, dueAtMs = System.currentTimeMillis() + delayMs)
                                        onUpdateRevisions(revisions.map { if (it.id == task.id) updatedTask else it })
                                        NotificationHelper.scheduleRevisionAlarm(context, updatedTask)
                                        Toast.makeText(context, "Delayed to +$label!", Toast.LENGTH_SHORT).show()
                                        delayTarget = null
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+$label", fontFamily = AppType.Mono, color = if (label == task.intervalLabel) AppColors.Red else AppColors.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { delayTarget = null }) { Text("Close", color = AppColors.TextMuted) } }
        )
    }

    if (viewerPaths.isNotEmpty()) {
        PhotoGalleryViewerDialog(
            paths = viewerPaths,
            initialIndex = viewerIndex,
            title = viewerTitle,
            onDismiss = { viewerPaths = emptyList() }
        )
    }

    activePdfUri?.let { uri ->
        PdfViewerDialog(
            pdfUri = uri,
            title = "Offline PDF Reader",
            onDismiss = { activePdfUri = null }
        )
    }
}

@Composable
private fun RatingBtn(label: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(Color(0x33000000), RoundedCornerShape(8.dp))
            .border(1.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
