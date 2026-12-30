package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.example.ui.components.GlassCard
import com.example.ui.components.bounceClick
import com.example.ui.theme.*
import com.example.util.YouTubeUtils

@Composable
fun BatchesScreen(
    batches: List<BatchEntity>,
    lectures: List<LectureEntity>,
    onSelectLecture: (LectureEntity) -> Unit,
    onToggleEnroll: (BatchEntity) -> Unit = {}
) {
    var filterTab by remember { mutableStateOf("All") }
    var selectedBatchId by remember { mutableStateOf<Long?>(null) }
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("My Batches & Khazana", style = MaterialTheme.typography.headlineMedium)
                Text("PW-Style Live, Recorded & Master Archive • Click any lecture to pick Player Speed", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
            }
        }

        // Filter Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Icon(
                            if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Expand batch",
                            tint = Color.White
                        )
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
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = { onToggleEnroll(batch) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (batch.isEnrolled) EmeraldNeon.copy(alpha = 0.2f) else EmeraldNeon,
                                contentColor = if (batch.isEnrolled) EmeraldNeon else Color(0xFF052E16)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 36.dp).testTag("enroll_batch_${batch.id}")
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
                }
            }
        }

        // Lectures Section
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (selectedBatchId == null) "All Classes & YouTube Lectures" else "Selected Batch Lectures",
                    style = MaterialTheme.typography.titleLarge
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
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
                            modifier = Modifier.size(28.dp)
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
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${lecture.teacherName} • ${YouTubeUtils.formatTimestamp(lecture.durationSec)}", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                            if (lecture.youtubeId.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(6.dp), color = RoseAlert.copy(alpha = 0.16f)) {
                                    Text("YT", style = MaterialTheme.typography.labelSmall, color = RoseAlert, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                            if (lecture.isCompleted) {
                                Text("✓ Done", style = MaterialTheme.typography.labelSmall, color = EmeraldNeon, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = EmeraldNeon.copy(alpha = 0.15f)) {
                        Text(
                            "${lecture.defaultSpeed}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldNeon,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun parseHexColor(hex: String, fallback: Color): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}
