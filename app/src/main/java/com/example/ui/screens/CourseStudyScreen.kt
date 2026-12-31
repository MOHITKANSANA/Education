package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.ui.components.SmartImage

/**
 * Dedicated Course Study Room opened when a student taps "Study →" on an enrolled course.
 * Shows 3 clean tabs:
 * 1. Classes & PDFs (Video, Video+PDF, standalone PDF — tapping standalone PDF opens Player 3!)
 * 2. Tests (linked SeriesTestEntity items ready to attempt)
 * 3. Course Doubt (special student <-> teacher doubt chat scoped to this course!)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseStudyScreen(
    batch: BatchEntity,
    lectures: List<LectureEntity>,
    tests: List<SeriesTestEntity>,
    questions: List<SeriesQuestionEntity>,
    doubts: List<CourseDoubtEntity>,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onPlayLecture: (LectureEntity) -> Unit,
    onOpenFullPdf: (String, String) -> Unit,
    onStartTest: (SeriesTestEntity) -> Unit,
    onSendDoubt: (String, Boolean) -> Unit,
    onAdminOpenContentAdder: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Classes & PDF", "Tests", "Doubt Room")
    val batchCloudId = remember(batch) { batch.cloudId.ifBlank { "local_batch_${batch.id}" } }

    val courseLectures = remember(lectures, batch) {
        lectures.filter {
            (batch.cloudId.isNotBlank() && it.batchCloudId == batch.cloudId) || it.batchId == batch.id
        }
    }
    val courseTests = remember(tests, batchCloudId) {
        tests.filter { it.linkedBatchCloudId == batchCloudId }
    }
    val courseDoubts = remember(doubts, batchCloudId) {
        doubts.filter { it.batchCloudId == batchCloudId }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(batch.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${batch.targetExam} • ${batch.teacherName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("course_study_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isAdmin) {
                        TextButton(onClick = onAdminOpenContentAdder) {
                            Icon(Icons.Default.AddCircleOutline, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Content", fontSize = 12.sp)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Compact Hero Course Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF4F46E5), Color(0xFF9333EA), Color(0xFFEC4899))
                        )
                    )
            ) {
                if (batch.imageUrl.isNotBlank()) {
                    SmartImage(
                        model = batch.imageUrl,
                        contentDescription = batch.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f))
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = Color(0xFF22C55E),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "ENROLLED • ACTIVE",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${courseLectures.size} Lessons • ${courseTests.size} Tests • ${courseDoubts.size} Doubts",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    if (courseLectures.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.VideoLibrary, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                Text("No videos or PDFs added yet.", fontWeight = FontWeight.Bold)
                                Text(
                                    if (isAdmin) "Tap '+ Content' above to add Video, Video+PDF or PDF."
                                    else "Your teacher will upload classes here soon.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(courseLectures, key = { it.id }) { lec ->
                                val isPdfOnly = lec.contentType == "PDF" ||
                                    (lec.videoUrl.isBlank() && lec.youtubeId.isBlank() && lec.pdfUrl.isNotBlank())
                                val badgeColor = when {
                                    isPdfOnly -> Color(0xFFFB7185)
                                    lec.pdfUrl.isNotBlank() -> Color(0xFF38BDF8)
                                    else -> Color(0xFF22C55E)
                                }
                                val badgeLabel = when {
                                    isPdfOnly -> "PDF ONLY"
                                    lec.pdfUrl.isNotBlank() -> "VIDEO + PDF"
                                    else -> "VIDEO"
                                }
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, badgeColor.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                                        .clickable {
                                            if (isPdfOnly) onOpenFullPdf(lec.pdfTitle.ifBlank { lec.title }, lec.pdfUrl)
                                            else onPlayLecture(lec)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(badgeColor.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                if (isPdfOnly) Icons.Default.PictureAsPdf else Icons.Default.PlayCircle,
                                                contentDescription = null,
                                                tint = badgeColor,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Surface(
                                                color = badgeColor.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    badgeLabel,
                                                    color = badgeColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(lec.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2)
                                            Text(
                                                "${lec.chapterName} • ${lec.teacherName}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                        if (!isPdfOnly && lec.pdfUrl.isNotBlank()) {
                                            IconButton(
                                                onClick = { onOpenFullPdf(lec.pdfTitle.ifBlank { lec.title }, lec.pdfUrl) }
                                            ) {
                                                Icon(Icons.Default.PictureAsPdf, contentDescription = "Open PDF", tint = Color(0xFFFB7185))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (courseTests.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Quiz, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                Text("No tests linked to this course yet.", fontWeight = FontWeight.Bold)
                                Text(
                                    "Admin can link tests from Admin Panel → Test Series.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(courseTests, key = { it.id }) { test ->
                                val qCount = questions.count { it.testCloudId == test.cloudId }
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                        .clickable { onStartTest(test) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFF8B5CF6).copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Assignment, null, tint = Color(0xFFA78BFA))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(test.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(
                                                "$qCount Qs • ${test.durationMin} min • +${test.marksPerCorrect}/-${test.negativeMarks}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Button(
                                            onClick = { onStartTest(test) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Start", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    CourseDoubtChatTab(
                        doubts = courseDoubts,
                        isAdmin = isAdmin,
                        onSend = onSendDoubt
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseDoubtChatTab(
    doubts: List<CourseDoubtEntity>,
    isAdmin: Boolean,
    onSend: (String, Boolean) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var sendAsTeacher by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(doubts.size) {
        if (doubts.isNotEmpty()) listState.animateScrollToItem(doubts.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (doubts.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Ask your teacher any doubt about this course! Reply shows right here.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            items(doubts, key = { it.id }) { d ->
                val isTeacherMsg = d.isTeacher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isTeacherMsg) Arrangement.Start else Arrangement.End
                ) {
                    Surface(
                        color = if (isTeacherMsg) Color(0xFF1E3A8A) else Color(0xFF6D28D9),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (isTeacherMsg) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                                }
                                Text(
                                    d.senderName,
                                    color = if (isTeacherMsg) Color(0xFF93C5FD) else Color(0xFFE9D5FF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    d.timestampLabel,
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 9.sp
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(d.message, color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = sendAsTeacher,
                    onClick = { sendAsTeacher = !sendAsTeacher },
                    label = { Text(if (sendAsTeacher) "Replying as Teacher ✓" else "Reply as Teacher", fontSize = 11.sp) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Type your doubt for teacher...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = {
                    val clean = input.trim()
                    if (clean.isNotEmpty()) {
                        onSend(clean, sendAsTeacher && isAdmin)
                        input = ""
                    }
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send doubt")
            }
        }
    }
}
