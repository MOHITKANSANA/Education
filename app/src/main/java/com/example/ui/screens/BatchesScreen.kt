package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.util.YouTubeUtils

@Composable
fun BatchesScreen(
    batches: List<BatchEntity>,
    lectures: List<LectureEntity>,
    enrolledBatchIds: Set<Long> = emptySet(),
    onSelectLecture: (LectureEntity) -> Unit,
    onToggleEnroll: (BatchEntity) -> Unit = {},
    isAdmin: Boolean = false,
    onOpenAdminCms: () -> Unit = {},
    onSaveBatch: (BatchEntity) -> Unit = {},
    onDeleteBatch: (BatchEntity) -> Unit = {},
    onSaveLecture: (LectureEntity, Boolean) -> Unit = { _, _ -> },
    onDeleteLecture: (LectureEntity) -> Unit = {}
) {
    var filterTab by remember { mutableStateOf("All") }
    var selectedBatchId by remember { mutableStateOf<Long?>(null) }
    var editingBatch by remember { mutableStateOf<Pair<Boolean, BatchEntity?>?>(null) }
    var editingLecture by remember { mutableStateOf<Triple<Boolean, Long, LectureEntity?>?>(null) }
    val ext = LocalSuperEduColors.current

    val enrolledBatches = remember(batches, enrolledBatchIds) {
        batches.filter { it.isEnrolled || it.id in enrolledBatchIds }
    }
    val freeOpenLectures = remember(lectures) {
        lectures.filter { it.batchId == 0L }
    }

    val displayedBatches = remember(batches, filterTab, enrolledBatchIds) {
        when (filterTab) {
            "Enrolled" -> batches.filter { it.isEnrolled || it.id in enrolledBatchIds }
            "Khazana" -> batches.filter { it.isKhazana }
            "Live" -> batches.filter { b -> lectures.any { it.batchId == b.id && it.isLive } }
            "Free Open" -> emptyList()
            else -> batches
        }
    }

    val displayedLectures = remember(lectures, selectedBatchId, filterTab, enrolledBatchIds) {
        lectures.filter { l ->
            when {
                selectedBatchId != null -> l.batchId == selectedBatchId
                filterTab == "Free Open" -> l.batchId == 0L
                filterTab == "Enrolled" -> {
                    val eIds = batches.filter { it.isEnrolled || it.id in enrolledBatchIds }.map { it.id }.toSet()
                    l.batchId in eIds || l.batchId == 0L
                }
                filterTab == "Live" -> l.isLive
                filterTab == "Khazana" -> batches.find { it.id == l.batchId }?.isKhazana == true
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Colorful Header Banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1E3A8A), Color(0xFF6D28D9), Color(0xFFBE185D))
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("🎓 My Batches & Free Content", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(
                                "100% Free • YouTube + Clean Google Drive PDF • Saved Forever",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFEF08A)
                            )
                        }
                        if (isAdmin) {
                            IconButton(
                                onClick = onOpenAdminCms,
                                modifier = Modifier.testTag("batches_open_admin_cms_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SaffronGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Open Admin CMS",
                                        tint = Color(0xFF1F1200),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isAdmin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { editingBatch = true to null },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SaffronGold,
                                    contentColor = Color(0xFF1F1200)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_add_batch_inline_btn")
                            ) {
                                Icon(Icons.Filled.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("+ New Course", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    val defaultTarget = selectedBatchId ?: 0L // 0L = Free without course!
                                    editingLecture = Triple(true, defaultTarget, null)
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldNeon,
                                    contentColor = Color(0xFF052E16)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_add_content_inline_btn")
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("+ Video / PDF", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Persistent "My Enrolled Study" Quick Strip
        if (enrolledBatches.isNotEmpty() && selectedBatchId == null && filterTab == "All") {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "📌 My Enrolled Study (${enrolledBatches.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldNeon
                        )
                        Text("Saved Forever ✓", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        enrolledBatches.forEach { batch ->
                            val cnt = lectures.count { it.batchId == batch.id }
                            Surface(
                                onClick = { selectedBatchId = batch.id },
                                shape = RoundedCornerShape(18.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.5.dp, EmeraldNeon.copy(alpha = 0.7f)),
                                modifier = Modifier.width(210.dp).testTag("enrolled_quick_${batch.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .background(Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF0F766E))))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("✓ ENROLLED", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6EE7B7))
                                    Text(batch.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("$cnt Videos/PDFs • Tap to Study →", fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Enrolled", "Free Open", "Live", "Khazana").forEach { tab ->
                    val active = filterTab == tab
                    val label = when (tab) {
                        "Enrolled" -> "Enrolled (${enrolledBatches.size})"
                        "Free Open" -> "Free Open (${freeOpenLectures.size})"
                        else -> tab
                    }
                    FilterChip(
                        selected = active,
                        onClick = {
                            filterTab = tab
                            selectedBatchId = null
                        },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (tab == "Free Open") EmeraldNeon else RoyalBlue,
                            selectedLabelColor = if (tab == "Free Open") Color(0xFF052E16) else Color.White
                        ),
                        modifier = Modifier.testTag("batch_filter_${tab.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        // Batch Cards
        items(displayedBatches, key = { it.id }) { batch ->
            val batchLectures = lectures.filter { it.batchId == batch.id }
            val completedCount = batchLectures.count { it.isCompleted }
            val progress = if (batchLectures.isEmpty()) 0f else completedCount.toFloat() / batchLectures.size
            val c1 = parseHexColor(batch.bannerColorHex, RoyalBlue)
            val c2 = parseHexColor(batch.bannerSecondaryHex, DeepIndigo)
            val isExpanded = selectedBatchId == batch.id
            val isEnrolled = batch.isEnrolled || batch.id in enrolledBatchIds

            GlassCard(
                cornerRadius = 20.dp,
                borderColor = if (isExpanded) SaffronGold else if (isEnrolled) EmeraldNeon.copy(alpha = 0.65f) else ext.glassBorder,
                onClick = { selectedBatchId = if (isExpanded) null else batch.id },
                modifier = Modifier.fillMaxWidth().testTag("batch_card_${batch.id}")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(c1, c2)))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.22f)) {
                                    Text(batch.targetExam, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                                Surface(shape = RoundedCornerShape(50), color = EmeraldNeon) {
                                    Text("FREE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF052E16), fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                }
                                if (batch.isKhazana) {
                                    Surface(shape = RoundedCornerShape(50), color = WarmGold) {
                                        Text("KHAZANA", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1F1200), fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text(batch.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("By ${batch.teacherName}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isAdmin) {
                                IconButton(
                                    onClick = { editingBatch = true to batch },
                                    modifier = Modifier.testTag("admin_edit_batch_${batch.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.24f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.Edit,
                                            contentDescription = "Edit Course",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Icon(
                                if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Expand batch",
                                tint = Color.White
                            )
                        }
                    }
                }
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(batch.description, style = MaterialTheme.typography.bodySmall, color = ext.subtleText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Batch Progress: $completedCount/${batchLectures.size} completed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground)
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = EmeraldNeon, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color = EmeraldNeon,
                        trackColor = ext.glassBorder
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEnrolled) "✓ Enrolled (Saved Permanently)" else "100% FREE — enroll once, study anytime",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isEnrolled) EmeraldNeon else ext.subtleText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onToggleEnroll(batch) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEnrolled) EmeraldNeon.copy(alpha = 0.2f) else EmeraldNeon,
                                contentColor = if (isEnrolled) EmeraldNeon else Color(0xFF052E16)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("enroll_batch_${batch.id}")
                        ) {
                            Icon(
                                if (isEnrolled) Icons.Filled.CheckCircle else Icons.Filled.AddTask,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (isEnrolled) "Enrolled ✓" else "Enroll Free", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    if (isAdmin && isExpanded) {
                        OutlinedButton(
                            onClick = { editingLecture = Triple(true, batch.id, null) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_add_lecture_batch_${batch.id}")
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Admin: Add Video / PDF in this Course", color = SaffronGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Lectures & Free Content Section Header
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val heading = when {
                    selectedBatchId != null -> "Course Videos & PDFs"
                    filterTab == "Free Open" -> "🆓 Free Open Classes & PDFs"
                    filterTab == "Enrolled" -> "My Enrolled Study Content"
                    else -> "All Videos, PDFs & Free Classes"
                }
                Text(text = heading, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                if (selectedBatchId != null) {
                    TextButton(onClick = { selectedBatchId = null }) { Text("Show All") }
                }
            }
        }

        if (displayedLectures.isEmpty()) {
            item {
                GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = ext.subtleText, modifier = Modifier.size(32.dp))
                        Text(
                            if (isAdmin) "Abhi yahan koi Video/PDF nahi hai. Upar '+ Video / PDF' dabayein!" else "No content in this filter yet.",
                            fontFamily = DevanagariFontFamily,
                            color = ext.subtleText
                        )
                    }
                }
            }
        } else {
            items(displayedLectures, key = { it.id }) { lecture ->
                val isFreeOpen = lecture.batchId == 0L
                val hasVideo = lecture.youtubeId.isNotBlank() || lecture.videoUrl.isNotBlank()
                val hasPdf = lecture.pdfUrl.isNotBlank()
                GlassCard(
                    cornerRadius = 18.dp,
                    borderColor = if (isFreeOpen) EmeraldNeon.copy(alpha = 0.45f) else ext.glassBorder,
                    onClick = { onSelectLecture(lecture) },
                    modifier = Modifier.fillMaxWidth().testTag("lecture_card_${lecture.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        lecture.isLive -> Brush.linearGradient(listOf(RoseAlert, AmberFire))
                                        !hasVideo && hasPdf -> Brush.linearGradient(listOf(Color(0xFF0E7490), Color(0xFF10B981)))
                                        isFreeOpen -> Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF06B6D4)))
                                        else -> Brush.linearGradient(listOf(RoyalBlue, CyberViolet))
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                when {
                                    lecture.isCompleted -> Icons.Filled.CheckCircle
                                    !hasVideo && hasPdf -> Icons.Filled.PictureAsPdf
                                    else -> Icons.Filled.PlayArrow
                                },
                                contentDescription = "Open Content",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (lecture.isLive) {
                                    Surface(shape = RoundedCornerShape(50), color = RoseAlert) {
                                        Text("LIVE", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                if (isFreeOpen) {
                                    Surface(shape = RoundedCornerShape(50), color = EmeraldNeon) {
                                        Text("FREE OPEN", fontSize = 9.sp, color = Color(0xFF052E16), fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp))
                                    }
                                }
                                Text(
                                    lecture.chapterName,
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 11.sp,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                lecture.title,
                                fontFamily = DevanagariFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${lecture.teacherName} • ${YouTubeUtils.formatTimestamp(lecture.durationSec)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.subtleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (hasVideo) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = RoseAlert.copy(alpha = 0.16f)) {
                                        Text("YT", style = MaterialTheme.typography.labelSmall, color = RoseAlert, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                                if (hasPdf) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = ElectricCyan.copy(alpha = 0.16f)) {
                                        Text("PDF", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Surface(shape = RoundedCornerShape(10.dp), color = EmeraldNeon.copy(alpha = 0.15f)) {
                                Text(
                                    "${lecture.defaultSpeed}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldNeon,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                            if (isAdmin) {
                                IconButton(
                                    onClick = { editingLecture = Triple(true, lecture.batchId, lecture) },
                                    modifier = Modifier.testTag("admin_edit_lecture_${lecture.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.Edit,
                                        contentDescription = "Edit Content",
                                        tint = SaffronGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingBatch?.let { (_, initial) ->
        BatchInlineEditorDialog(
            initial = initial,
            onDismiss = { editingBatch = null },
            onDelete = if (initial != null) {
                {
                    onDeleteBatch(initial)
                    if (selectedBatchId == initial.id) selectedBatchId = null
                    editingBatch = null
                }
            } else null,
            onSave = { updated ->
                onSaveBatch(updated)
                editingBatch = null
            }
        )
    }

    editingLecture?.let { (_, defaultBatchId, initial) ->
        AdminContentUploaderDialog(
            batches = batches,
            defaultBatchId = defaultBatchId,
            initial = initial,
            onDismiss = { editingLecture = null },
            onDelete = if (initial != null) {
                {
                    onDeleteLecture(initial)
                    editingLecture = null
                }
            } else null,
            onSave = { updated, addPdfToLibrary ->
                onSaveLecture(updated, addPdfToLibrary)
                editingLecture = null
            }
        )
    }
}

@Composable
private fun BatchInlineEditorDialog(
    initial: BatchEntity?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)?,
    onSave: (BatchEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var targetExam by remember { mutableStateOf(initial?.targetExam ?: "RPSC RAS") }
    var teacher by remember { mutableStateOf(initial?.teacherName ?: "Mohit Sir") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var isKhazana by remember { mutableStateOf(initial?.isKhazana ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Add New Course / Batch" else "Edit Course / Batch",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Course Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inline_batch_title")
                )
                OutlinedTextField(
                    value = targetExam,
                    onValueChange = { targetExam = it },
                    label = { Text("Target Exam (RAS, Sainik, RMS, JNV...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Faculty / Teacher") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mark as Khazana Archive", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isKhazana, onCheckedChange = { isKhazana = it })
                }
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = RoseAlert),
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Course", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = (initial ?: BatchEntity(
                        title = "",
                        targetExam = "RPSC RAS",
                        teacherName = "",
                        description = ""
                    )).copy(
                        title = title.trim().ifEmpty { "Untitled Course" },
                        targetExam = targetExam.trim().ifEmpty { "RPSC RAS" },
                        teacherName = teacher.trim().ifEmpty { "Mohit Sir" },
                        description = description.trim().ifEmpty { "100% Free Course on SUPER RAS RAJASTHAN" },
                        isKhazana = isKhazana
                    )
                    onSave(entity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200)),
                modifier = Modifier.testTag("inline_batch_save_btn")
            ) {
                Text("Save Course", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AdminContentUploaderDialog(
    batches: List<BatchEntity>,
    defaultBatchId: Long,
    initial: LectureEntity?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)?,
    onSave: (LectureEntity, Boolean) -> Unit
) {
    // 0 = Video + PDF, 1 = Video Only, 2 = PDF Only
    val initialType = when {
        initial == null -> 0
        initial.videoUrl.isNotBlank() && initial.pdfUrl.isNotBlank() -> 0
        initial.videoUrl.isNotBlank() || initial.youtubeId.isNotBlank() -> 1
        else -> 2
    }
    var contentType by remember { mutableIntStateOf(initialType) }
    var selectedBatchId by remember { mutableStateOf(initial?.batchId ?: defaultBatchId) } // 0L = Free Without Course
    var chapter by remember { mutableStateOf(initial?.chapterName ?: "") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var teacher by remember { mutableStateOf(initial?.teacherName ?: "Mohit Sir") }
    var videoUrl by remember { mutableStateOf(initial?.videoUrl ?: "") }
    var pdfTitle by remember { mutableStateOf(initial?.pdfTitle ?: "") }
    var pdfUrl by remember { mutableStateOf(initial?.pdfUrl ?: "") }
    var durationMinText by remember { mutableStateOf(((initial?.durationSec ?: 2700) / 60).coerceAtLeast(1).toString()) }
    var isLive by remember { mutableStateOf(initial?.isLive ?: false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val includeVideo = contentType == 0 || contentType == 1
    val includePdf = contentType == 0 || contentType == 2
    val isFreeWithoutCourse = selectedBatchId == 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Admin: Add Video / PDF" else "Admin: Edit Content",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Step 1: Content Type
                Text("1. Content Type", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0 to "Video + PDF", 1 to "Only Video", 2 to "Only PDF").forEach { (idx, label) ->
                        FilterChip(
                            selected = contentType == idx,
                            onClick = { contentType = idx; validationError = null },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                // Step 2: Destination (Free Without Course vs Specific Batch)
                Text("2. Kahan Jodna Hai? (Where to Add)", style = MaterialTheme.typography.labelSmall, color = SaffronGold, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = isFreeWithoutCourse,
                        onClick = { selectedBatchId = 0L },
                        label = { Text("🆓 Free (No Course)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldNeon,
                            selectedLabelColor = Color(0xFF052E16)
                        )
                    )
                    batches.forEach { b ->
                        FilterChip(
                            selected = selectedBatchId == b.id,
                            onClick = { selectedBatchId = b.id },
                            label = { Text(b.title.take(18), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = { Text("Title (Video / PDF Name) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inline_lecture_title")
                )
                OutlinedTextField(
                    value = chapter,
                    onValueChange = { chapter = it },
                    label = { Text("Subject / Chapter") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Teacher Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (includeVideo) {
                    OutlinedTextField(
                        value = videoUrl,
                        onValueChange = { videoUrl = it; validationError = null },
                        label = { Text("YouTube Video Link / ID *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("inline_lecture_url")
                    )
                    OutlinedTextField(
                        value = durationMinText,
                        onValueChange = { durationMinText = it.filter(Char::isDigit) },
                        label = { Text("Video Duration (Minutes)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mark as LIVE Class", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = isLive, onCheckedChange = { isLive = it })
                    }
                }

                if (includePdf) {
                    OutlinedTextField(
                        value = pdfTitle,
                        onValueChange = { pdfTitle = it },
                        label = { Text("PDF Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pdfUrl,
                        onValueChange = { pdfUrl = it; validationError = null },
                        label = { Text("Google Drive PDF Link *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("inline_pdf_url")
                    )
                    if (isFreeWithoutCourse) {
                        Text(
                            "ℹ️ Free PDF E-Library aur Free Open Classes dono me dikhegi!",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNeon
                        )
                    }
                }

                validationError?.let { msg ->
                    Text(msg, color = RoseAlert, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }

                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = RoseAlert),
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Content", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanVid = if (includeVideo) videoUrl.trim() else ""
                    val cleanPdf = if (includePdf) pdfUrl.trim() else ""
                    if (cleanTitle.isBlank()) {
                        validationError = "Please enter a title first."
                        return@Button
                    }
                    if (includeVideo && cleanVid.isBlank()) {
                        validationError = "Please paste a YouTube video link or ID."
                        return@Button
                    }
                    if (includePdf && cleanPdf.isBlank()) {
                        validationError = "Please paste a Google Drive PDF link."
                        return@Button
                    }
                    val ytId = if (includeVideo) YouTubeUtils.extractVideoId(cleanVid) ?: cleanVid.take(20) else ""
                    val mins = durationMinText.toIntOrNull()?.coerceAtLeast(1) ?: 30
                    val entity = (initial ?: LectureEntity(
                        batchId = selectedBatchId,
                        chapterName = "",
                        title = "",
                        teacherName = "",
                        videoUrl = "",
                        youtubeId = "",
                        pdfTitle = "",
                        pdfUrl = ""
                    )).copy(
                        batchId = selectedBatchId,
                        chapterName = chapter.trim().ifEmpty { if (isFreeWithoutCourse) "Free Special" else "General" },
                        title = cleanTitle,
                        teacherName = teacher.trim().ifEmpty { "Mohit Sir" },
                        videoUrl = cleanVid,
                        youtubeId = ytId,
                        pdfTitle = if (includePdf) pdfTitle.trim().ifEmpty { cleanTitle } else "",
                        pdfUrl = cleanPdf,
                        durationSec = if (includeVideo) mins * 60 else 0,
                        isLive = includeVideo && isLive
                    )
                    onSave(entity, includePdf && initial == null)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = Color(0xFF052E16)),
                modifier = Modifier.testTag("inline_lecture_save_btn")
            ) {
                Text("Save & Sync", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}
