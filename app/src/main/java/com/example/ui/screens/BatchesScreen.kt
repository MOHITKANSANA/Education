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
    onSelectLecture: (LectureEntity) -> Unit,
    onToggleEnroll: (BatchEntity) -> Unit = {},
    isAdmin: Boolean = false,
    onOpenAdminCms: () -> Unit = {},
    onSaveBatch: (BatchEntity) -> Unit = {},
    onDeleteBatch: (BatchEntity) -> Unit = {},
    onSaveLecture: (LectureEntity) -> Unit = {},
    onDeleteLecture: (LectureEntity) -> Unit = {}
) {
    var filterTab by remember { mutableStateOf("All") }
    var selectedBatchId by remember { mutableStateOf<Long?>(null) }
    var editingBatch by remember { mutableStateOf<Pair<Boolean, BatchEntity?>?>(null) }
    var editingLecture by remember { mutableStateOf<Triple<Boolean, Long, LectureEntity?>?>(null) }
    val ext = LocalSuperEduColors.current

    val displayedBatches = remember(batches, filterTab) {
        when (filterTab) {
            "Khazana" -> batches.filter { it.isKhazana }
            "Live" -> batches.filter { b -> lectures.any { it.batchId == b.id && it.isLive } }
            "Recorded" -> batches.filter { !it.isKhazana }
            else -> batches
        }
    }

    val displayedLectures = remember(lectures, selectedBatchId, filterTab) {
        lectures.filter { l ->
            val matchesBatch = selectedBatchId == null || l.batchId == selectedBatchId
            val matchesFilter = when (filterTab) {
                "Live" -> l.isLive
                "Khazana" -> batches.find { it.id == l.batchId }?.isKhazana == true
                else -> true
            }
            matchesBatch && matchesFilter
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("My Batches & Courses", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "100% Free Batches • Live & Recorded • YouTube + Clean Google Drive PDF",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.subtleText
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
                                    .background(SaffronGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Open Admin CMS",
                                    tint = SaffronGold,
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
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_add_batch_inline_btn")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ New Course", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                        if (batches.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    val targetId = selectedBatchId ?: batches.first().id
                                    editingLecture = Triple(true, targetId, null)
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_add_lecture_inline_btn")
                            ) {
                                Icon(Icons.Filled.VideoCall, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+ New Lecture", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                listOf("All", "Live", "Recorded", "Khazana").forEach { tab ->
                    val active = filterTab == tab
                    FilterChip(
                        selected = active,
                        onClick = {
                            filterTab = tab
                            selectedBatchId = null
                        },
                        label = { Text(tab, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("batch_filter_${tab.lowercase()}")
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

            GlassCard(
                cornerRadius = 20.dp,
                borderColor = if (isExpanded) SaffronGold else ext.glassBorder,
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
                            if (batch.isEnrolled) "✓ You are enrolled (100% Free)" else "All courses are FREE — enroll now",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (batch.isEnrolled) EmeraldNeon else ext.subtleText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onToggleEnroll(batch) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (batch.isEnrolled) EmeraldNeon.copy(alpha = 0.2f) else EmeraldNeon,
                                contentColor = if (batch.isEnrolled) EmeraldNeon else Color(0xFF052E16)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("enroll_batch_${batch.id}")
                        ) {
                            Icon(
                                if (batch.isEnrolled) Icons.Filled.CheckCircle else Icons.Filled.AddTask,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (batch.isEnrolled) "Enrolled ✓" else "Enroll Free", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    if (isAdmin && isExpanded) {
                        OutlinedButton(
                            onClick = { editingLecture = Triple(true, batch.id, null) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_add_lecture_batch_${batch.id}")
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Admin: Add Lecture / YouTube + Drive PDF", color = SaffronGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Lectures Section
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (selectedBatchId == null) "All Classes & YouTube Lectures" else "Selected Batch Lectures",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                if (selectedBatchId != null) {
                    TextButton(onClick = { selectedBatchId = null }) { Text("Show All") }
                }
            }
        }

        items(displayedLectures, key = { it.id }) { lecture ->
            GlassCard(
                cornerRadius = 18.dp,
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
                                if (lecture.isLive) Brush.linearGradient(listOf(RoseAlert, AmberFire))
                                else Brush.linearGradient(listOf(RoyalBlue, CyberViolet))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (lecture.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                            contentDescription = "Play Lecture",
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
                            if (lecture.youtubeId.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(6.dp), color = RoseAlert.copy(alpha = 0.16f)) {
                                    Text("YT", style = MaterialTheme.typography.labelSmall, color = RoseAlert, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                            if (lecture.pdfUrl.isNotBlank()) {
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
                                    contentDescription = "Edit Lecture",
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
        LectureInlineEditorDialog(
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
            onSave = { updated ->
                onSaveLecture(updated)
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
                Text("Save", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun LectureInlineEditorDialog(
    batches: List<BatchEntity>,
    defaultBatchId: Long,
    initial: LectureEntity?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)?,
    onSave: (LectureEntity) -> Unit
) {
    var selectedBatchId by remember { mutableStateOf(initial?.batchId ?: defaultBatchId) }
    var chapter by remember { mutableStateOf(initial?.chapterName ?: "") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var teacher by remember { mutableStateOf(initial?.teacherName ?: "Mohit Sir") }
    var videoUrl by remember { mutableStateOf(initial?.videoUrl ?: "") }
    var pdfTitle by remember { mutableStateOf(initial?.pdfTitle ?: "") }
    var pdfUrl by remember { mutableStateOf(initial?.pdfUrl ?: "") }
    var durationMinText by remember { mutableStateOf(((initial?.durationSec ?: 2700) / 60).coerceAtLeast(1).toString()) }
    var isLive by remember { mutableStateOf(initial?.isLive ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Add Lecture (YouTube + PDF)" else "Edit Lecture",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (batches.size > 1) {
                    Text("Course / Batch", style = MaterialTheme.typography.labelSmall, color = SaffronGold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        batches.forEach { b ->
                            FilterChip(
                                selected = selectedBatchId == b.id,
                                onClick = { selectedBatchId = b.id },
                                label = { Text(b.title.take(18), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = chapter,
                    onValueChange = { chapter = it },
                    label = { Text("Chapter / Topic") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Lecture Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inline_lecture_title")
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Teacher Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("YouTube Video Link / ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inline_lecture_url")
                )
                OutlinedTextField(
                    value = pdfTitle,
                    onValueChange = { pdfTitle = it },
                    label = { Text("PDF Notes Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pdfUrl,
                    onValueChange = { pdfUrl = it },
                    label = { Text("Google Drive PDF Link") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durationMinText,
                    onValueChange = { durationMinText = it.filter(Char::isDigit) },
                    label = { Text("Duration (Minutes)") },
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
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = RoseAlert),
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Lecture", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedUrl = videoUrl.trim()
                    val ytId = YouTubeUtils.extractVideoId(trimmedUrl) ?: initial?.youtubeId.orEmpty()
                    val mins = durationMinText.toIntOrNull()?.coerceAtLeast(1) ?: 45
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
                        chapterName = chapter.trim().ifEmpty { "General" },
                        title = title.trim().ifEmpty { "New Lecture" },
                        teacherName = teacher.trim().ifEmpty { "Mohit Sir" },
                        videoUrl = trimmedUrl,
                        youtubeId = ytId,
                        pdfTitle = pdfTitle.trim().ifEmpty { "Class Notes PDF" },
                        pdfUrl = pdfUrl.trim(),
                        durationSec = mins * 60,
                        isLive = isLive
                    )
                    onSave(entity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200)),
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
