package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BatchEntity
import com.example.data.local.LectureEntity
import com.example.data.local.PdfResourceEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.bounceClick
import com.example.ui.theme.*
import com.example.util.GoogleDriveUtils
import kotlinx.coroutines.delay

@Composable
fun LibraryScreen(
    pdfs: List<PdfResourceEntity>,
    onDownloadPdf: (PdfResourceEntity) -> Unit,
    batches: List<BatchEntity> = emptyList(),
    lectures: List<LectureEntity> = emptyList(),
    enrolledBatchIds: Set<Long> = emptySet(),
    onSelectLecture: (LectureEntity) -> Unit = {},
    onOpenFlowcharts: () -> Unit = {}
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0=My Enrolled, 1=PDF Notes, 2=RBSE vs NCERT, 3=Audio Notes
    var showRbseSide by remember { mutableStateOf(true) }
    var playingAudioId by remember { mutableStateOf<Long?>(null) }
    val ext = LocalSuperEduColors.current

    val enrolledBatches = remember(batches, enrolledBatchIds) {
        batches.filter { it.isEnrolled || it.id in enrolledBatchIds }
    }
    val enrolledBatchSet = remember(enrolledBatches) { enrolledBatches.map { it.id }.toSet() }
    val enrolledLectures = remember(lectures, enrolledBatchSet) {
        lectures.filter { it.batchId in enrolledBatchSet }
    }
    val freeLectures = remember(lectures) {
        lectures.filter { it.batchId == 0L }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 168.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Digital E-Library", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "My Enrolled Courses • PDFs • RBSE vs NCERT • Audio Notes",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.subtleText
                )
            }
        }

        item {
            ScrollableTabRow(selectedTabIndex = selectedSection, edgePadding = 0.dp, containerColor = Color.Transparent) {
                listOf("My Enrolled (${enrolledBatches.size})", "PDF Notes", "RBSE vs NCERT", "Audio Notes").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        text = { Text(label, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        when (selectedSection) {
            0 -> {
                // Enrolled Courses + their Videos & PDFs
                if (enrolledBatches.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0E7490))))
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Filled.School, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(30.dp))
                                    Text("No Enrolled Courses Yet", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                                }
                                Text(
                                    "Batches tab me jaakar kisi bhi course par 'Enroll Free' dabayein. Enroll hote hi uske saare videos aur Google Drive PDF notes hamesha ke liye yahan 'My Enrolled' me save ho jayenge!",
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                } else {
                    items(enrolledBatches, key = { "enrolled_batch_${it.id}" }) { batch ->
                        val batchLectures = enrolledLectures.filter { it.batchId == batch.id }
                        EnrolledBatchLibraryCard(
                            batch = batch,
                            lectures = batchLectures,
                            onSelectLecture = onSelectLecture
                        )
                    }
                }

                // Free Open Content (no course required)
                if (freeLectures.isNotEmpty()) {
                    item {
                        Text(
                            "Free Open Lectures & PDFs (${freeLectures.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    items(freeLectures, key = { "free_lec_${it.id}" }) { lec ->
                        LibraryLectureRow(lecture = lec, accent = EmeraldNeon, onClick = { onSelectLecture(lec) })
                    }
                }
            }
            1 -> {
                items(pdfs, key = { it.id }) { pdf ->
                    PdfCard(pdf = pdf, onDownload = { onDownloadPdf(pdf) })
                }
            }
            2 -> {
                item {
                    GlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("RBSE vs NCERT Sync", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Switch(checked = showRbseSide, onCheckedChange = { showRbseSide = it })
                            }
                            Text(
                                text = if (showRbseSide) "Mode: Side-by-Side Comparison Active" else "Mode: Focused NCERT Only",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            HorizontalDivider(color = ext.glassBorder)
                            ComparisonRow(
                                topic = "Class 8 Polity: Parliament",
                                ncert = "Covers universal adult franchise, coalition government & law-making overview.",
                                rbse = "Adds Rajasthan Vidhan Sabha structure, local panchayati elections & state governor role.",
                                showRbse = showRbseSide
                            )
                            ComparisonRow(
                                topic = "Geography: Aravalli & Soil",
                                ncert = "Focuses on national physiographic divisions & Peninsular plateau.",
                                rbse = "Deep-dives into 41 updated districts, Thar desert regions & Mewar plateau.",
                                showRbse = showRbseSide
                            )
                        }
                    }
                }
            }
            else -> {
                val audioList = pdfs.filter { it.isAudioAvailable }
                items(audioList, key = { it.id }) { item ->
                    val isPlaying = playingAudioId == item.id
                    GlassCard(cornerRadius = 18.dp, borderColor = if (isPlaying) SaffronGold else ext.glassBorder, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FilledIconButton(
                                onClick = { playingAudioId = if (isPlaying) null else item.id },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (isPlaying) SaffronGold else RoyalBlue)
                            ) {
                                Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.Headphones, contentDescription = "Play Audio Note", tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(if (isPlaying) "Playing Audio Revision Podcast • 1.25x" else "${item.subject} • 8 min audio digest", style = MaterialTheme.typography.labelSmall, color = if (isPlaying) WarmGold else ext.subtleText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnrolledBatchLibraryCard(
    batch: BatchEntity,
    lectures: List<LectureEntity>,
    onSelectLecture: (LectureEntity) -> Unit
) {
    var expanded by remember(batch.id) { mutableStateOf(true) }
    val ext = LocalSuperEduColors.current

    GlassCard(
        cornerRadius = 20.dp,
        borderColor = EmeraldNeon.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = EmeraldNeon.copy(alpha = 0.18f)) {
                        Text(
                            "ENROLLED • ${batch.targetExam}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldNeon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(batch.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(
                        "${batch.teacherName} • ${lectures.size} classes & PDFs",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.subtleText
                    )
                }
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand Course",
                    tint = EmeraldNeon
                )
            }

            if (expanded) {
                if (lectures.isEmpty()) {
                    Text(
                        "Classes will appear here as soon as Admin adds videos or PDFs to this course.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.subtleText
                    )
                } else {
                    lectures.forEach { lec ->
                        LibraryLectureRow(lecture = lec, accent = ElectricCyan, onClick = { onSelectLecture(lec) })
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryLectureRow(
    lecture: LectureEntity,
    accent: Color,
    onClick: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    val hasPdf = GoogleDriveUtils.hasRemotePdf(lecture.pdfUrl)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.glassCardBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().bounceClick(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (lecture.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                    contentDescription = "Open Class",
                    tint = if (lecture.isCompleted) EmeraldNeon else accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    lecture.title,
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    buildString {
                        append(lecture.teacherName)
                        if (hasPdf) append(" • Video + PDF")
                        else append(" • Video Class")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hasPdf) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = "Has PDF Notes", tint = RoseAlert, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PdfCard(pdf: PdfResourceEntity, onDownload: () -> Unit) {
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(if (pdf.isDownloaded) 1f else 0f) }
    val ext = LocalSuperEduColors.current

    LaunchedEffect(downloading) {
        if (downloading) {
            while (progress < 1f) {
                delay(65)
                progress = (progress + 0.1f).coerceAtMost(1f)
            }
            downloading = false
            onDownload()
        }
    }

    GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = EmeraldNeon.copy(alpha = 0.16f)) {
                        Text("${pdf.subject} • ${pdf.examTag}", style = MaterialTheme.typography.labelSmall, color = EmeraldNeon, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                    Text(pdf.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${pdf.pages} Pages • Highlightable", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                }
                IconButton(onClick = { if (!pdf.isDownloaded) downloading = true }) {
                    Icon(
                        if (pdf.isDownloaded || progress >= 1f) Icons.Filled.CheckCircle else Icons.Filled.Download,
                        contentDescription = "Download PDF",
                        tint = if (pdf.isDownloaded || progress >= 1f) EmeraldNeon else ElectricCyan
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth().background(SaffronGold.copy(alpha = 0.14f), RoundedCornerShape(10.dp)).padding(10.dp)) {
                Text(pdf.summaryText, fontFamily = DevanagariFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground, lineHeight = 18.sp)
            }
            if (downloading) {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape), color = EmeraldNeon)
            }
        }
    }
}

@Composable
private fun ComparisonRow(topic: String, ncert: String, rbse: String, showRbse: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(topic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = WarmGold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = RoyalBlue.copy(alpha = 0.16f)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("NCERT", style = MaterialTheme.typography.labelSmall, color = RoyalBlueLight, fontWeight = FontWeight.Bold)
                    Text(ncert, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (showRbse) {
                Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = SaffronGold.copy(alpha = 0.16f)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("RBSE (Raj)", style = MaterialTheme.typography.labelSmall, color = SaffronGold, fontWeight = FontWeight.Bold)
                        Text(rbse, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
