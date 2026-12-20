package com.ssccomeback.app.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.data.SscData
import com.ssccomeback.app.model.TestPaperAsset
import com.ssccomeback.app.storage.OfflineStore
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.AppType
import com.ssccomeback.app.ui.components.PdfViewerDialog
import com.ssccomeback.app.ui.components.PhotoGalleryViewerDialog
import java.io.File

private val bdBoards = listOf(
    "Dhaka",
    "Rajshahi",
    "Chattogram",
    "Cumilla",
    "Jashore",
    "Sylhet",
    "Barishal",
    "Dinajpur",
    "Mymensingh",
    "Top Schools"
)

@Composable
fun TestPaperGuideSection(
    store: OfflineStore,
    solvedSet: Set<String>,
    assets: List<TestPaperAsset>,
    onUpdateSolved: (Set<String>) -> Unit,
    onUpdateAssets: (List<TestPaperAsset>) -> Unit
) {
    val context = LocalContext.current
    val subjects = remember { SscData.subjects.map { it.shortName } }
    var selectedSubj by remember { mutableStateOf(subjects.firstOrNull() ?: "Physics") }
    var customLabel by remember { mutableStateOf("") }

    var viewerPdfUri by remember { mutableStateOf<Uri?>(null) }
    var viewerPdfTitle by remember { mutableStateOf("") }
    var viewerPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var viewerPhotoTitle by remember { mutableStateOf("") }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val path = store.copyUriToOfflineTestPapers(uri, isPdf = true)
            if (path != null) {
                val item = TestPaperAsset(
                    id = "tp_${System.currentTimeMillis()}",
                    subjectName = selectedSubj,
                    label = customLabel.trim().ifBlank { "$selectedSubj Test Paper PDF" },
                    filePath = path,
                    isPdf = true
                )
                onUpdateAssets(listOf(item) + assets)
                customLabel = ""
                Toast.makeText(context, "PDF added offline!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not import PDF", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val added = uris.mapNotNull { uri ->
                store.copyUriToOfflineTestPapers(uri, isPdf = false)?.let { path ->
                    TestPaperAsset(
                        id = "tp_${System.currentTimeMillis()}_${(100..999).random()}",
                        subjectName = selectedSubj,
                        label = customLabel.trim().ifBlank { "$selectedSubj Guide Page" },
                        filePath = path,
                        isPdf = false
                    )
                }
            }
            if (added.isNotEmpty()) {
                onUpdateAssets(added + assets)
                customLabel = ""
                Toast.makeText(context, "${added.size} page(s) saved!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val subjectSolvedCount = remember(solvedSet, selectedSubj) {
        bdBoards.sumOf { b ->
            (if ("$selectedSubj|$b|CQ" in solvedSet) 1 else 0) +
                (if ("$selectedSubj|$b|MCQ" in solvedSet) 1 else 0)
        }
    }
    val totalTarget = bdBoards.size * 2
    val subjectAssets = remember(assets, selectedSubj) { assets.filter { it.subjectName == selectedSubj } }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Intro note
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.CyanSoft, RoundedCornerShape(16.dp))
                .border(1.dp, AppColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(13.dp)
        ) {
            Text("Panjaree / Test Paper Guide Shelf", color = AppColors.Cyan, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(
                "তোমার নিজের Panjaree / Test Paper PDF বা ছবি এখানে import করে রাখো। Offline-এ zoom করে পড়ো এবং 9 টি board + Top Schools solve progress track করো।",
                color = AppColors.TextPrimary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        // Subject selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            subjects.forEach { s ->
                val active = s == selectedSubj
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) AppColors.CyanSoft else AppColors.Card)
                        .border(1.dp, if (active) AppColors.Cyan else AppColors.Hairline, RoundedCornerShape(10.dp))
                        .clickable { selectedSubj = s }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text(
                        s,
                        color = if (active) AppColors.Cyan else AppColors.TextSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Import own Panjaree / Test Paper PDF or Photos
        OutlinedTextField(
            value = customLabel,
            onValueChange = { customLabel = it },
            label = { Text("Label (e.g., Dhaka Board 2024 CQ)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { pdfPicker.launch("application/pdf") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = Color(0xFF05070D)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Add PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { photoPicker.launch("image/*") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.CardElevated, contentColor = AppColors.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Add Pages", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (subjectAssets.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("$selectedSubj Saved Guides (${subjectAssets.size})", color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            subjectAssets.forEach { asset ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .background(AppColors.Card, RoundedCornerShape(14.dp))
                        .border(1.dp, AppColors.Hairline, RoundedCornerShape(14.dp))
                        .clickable {
                            val file = File(asset.filePath)
                            if (!file.exists()) {
                                Toast.makeText(context, "File missing", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }
                            if (asset.isPdf) {
                                viewerPdfUri = Uri.fromFile(file)
                                viewerPdfTitle = asset.label
                            } else {
                                val photoPaths = subjectAssets.filter { !it.isPdf }.map { it.filePath }
                                viewerPhotos = photoPaths
                                viewerPhotoTitle = asset.label
                            }
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            if (asset.isPdf) Icons.Default.PictureAsPdf else Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = if (asset.isPdf) AppColors.Red else AppColors.Cyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(asset.label, color = AppColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(if (asset.isPdf) "Tap to open PDF Viewer" else "Tap to open Zoom Gallery", color = AppColors.TextMuted, fontSize = 10.5.sp)
                        }
                    }
                    IconButton(onClick = {
                        onUpdateAssets(assets.filterNot { it.id == asset.id })
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AppColors.TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Board Question Paper Checklist
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$selectedSubj Board Paper Tracker", color = AppColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            Text(
                "$subjectSolvedCount/$totalTarget solved",
                color = AppColors.CheckGreen,
                fontFamily = AppType.Mono,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (subjectSolvedCount.toFloat() / totalTarget.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = AppColors.CheckGreen,
            trackColor = Color.White.copy(alpha = 0.10f)
        )
        Spacer(Modifier.height(10.dp))

        bdBoards.forEach { board ->
            val cqKey = "$selectedSubj|$board|CQ"
            val mcqKey = "$selectedSubj|$board|MCQ"
            val cqDone = cqKey in solvedSet
            val mcqDone = mcqKey in solvedSet

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .background(AppColors.Card, RoundedCornerShape(13.dp))
                    .border(1.dp, AppColors.Hairline, RoundedCornerShape(13.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(board, color = AppColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleBadge("CQ", cqDone) {
                        val next = if (cqDone) solvedSet - cqKey else solvedSet + cqKey
                        onUpdateSolved(next)
                    }
                    ToggleBadge("MCQ", mcqDone) {
                        val next = if (mcqDone) solvedSet - mcqKey else solvedSet + mcqKey
                        onUpdateSolved(next)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Teacher's High-Yield CQ Marking Rubric
        Text("Teacher's CQ Full-Marks Rubric (10 Marks)", color = AppColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Card, RoundedCornerShape(16.dp))
                .border(1.dp, AppColors.Hairline, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RubricLine("ক (1 mark • 2m)", "Direct 1-line definition/fact. No story!")
            RubricLine("খ (2 marks • 4m)", "1 line main answer + 3-4 lines logic/reason.")
            RubricLine("গ (3 marks • 6m)", "Formula + Data list + Step math + UNIT (Physics/Math) or labeled diagram (Bio).")
            RubricLine("ঘ (4 marks • 8m)", "Compare/evaluate BOTH sides from stem (উদ্দীপক) + crisp final decision.")
        }
    }

    viewerPdfUri?.let { uri ->
        PdfViewerDialog(pdfUri = uri, title = viewerPdfTitle, onDismiss = { viewerPdfUri = null })
    }
    if (viewerPhotos.isNotEmpty()) {
        PhotoGalleryViewerDialog(paths = viewerPhotos, title = viewerPhotoTitle, onDismiss = { viewerPhotos = emptyList() })
    }
}

@Composable
private fun ToggleBadge(label: String, done: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (done) AppColors.CheckGreenSoft else AppColors.CardElevated)
            .border(1.dp, if (done) AppColors.CheckGreen else AppColors.Hairline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (done) {
            Icon(Icons.Default.Check, contentDescription = null, tint = AppColors.CheckGreen, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
        }
        Text(label, color = if (done) AppColors.CheckGreen else AppColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RubricLine(head: String, body: String) {
    Column {
        Text(head, color = AppColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(body, color = AppColors.TextSecondary, fontSize = 11.5.sp, lineHeight = 16.sp)
    }
}
