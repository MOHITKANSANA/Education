package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SeriesQuestionEntity
import com.example.data.local.SeriesTestEntity
import com.example.data.local.TestSeriesEntity
import com.example.ui.components.SmartImage
import kotlinx.coroutines.delay

/**
 * 5th Bottom Navigation Tab: TEST SERIES
 * Displays Admin-created Test Series cards with uploaded Firestore image & subtle animated glowing border shimmer.
 * Tapping a series opens its tests; tapping a test launches the live interactive SeriesTestRunnerScreen!
 */
@Composable
fun TestSeriesScreen(
    testSeriesList: List<TestSeriesEntity>,
    seriesTests: List<SeriesTestEntity>,
    seriesQuestions: List<SeriesQuestionEntity>,
    isAdmin: Boolean,
    onStartTest: (SeriesTestEntity) -> Unit,
    onOpenAdminTestSeries: () -> Unit
) {
    var selectedSeries by remember { mutableStateOf<TestSeriesEntity?>(null) }

    val infinite = rememberInfiniteTransition(label = "series_glow")
    val shimmerShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    if (selectedSeries != null) {
        val series = selectedSeries!!
        val testsInSeries = remember(seriesTests, series) {
            seriesTests.filter { it.seriesCloudId == series.cloudId }
        }
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedSeries = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Test Series")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(series.title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${series.examTag} • ${testsInSeries.size} Tests", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (testsInSeries.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "No tests added in this series yet. Admin can add tests & import JSON questions from Admin Panel.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(testsInSeries, key = { it.id }) { test ->
                        val qCount = seriesQuestions.count { it.testCloudId == test.cloudId }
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
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF7C3AED).copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Quiz, null, tint = Color(0xFFC4B5FD))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(test.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        "$qCount Questions • ${test.durationMin} min • +${test.marksPerCorrect} / -${test.negativeMarks}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onStartTest(test) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Attempt", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Test Series",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Full-length Mock Tests • Live Timer • Negative Marking",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdmin) {
                    FilledTonalButton(
                        onClick = onOpenAdminTestSeries,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("admin_add_series_btn")
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Manage", fontSize = 12.sp)
                    }
                }
            }
        }

        if (testSeriesList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "No Test Series published yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (isAdmin) "Tap 'Manage' above to add a Test Series with cover image & JSON questions!"
                            else "New RPSC RAS, Sainik & RMS Test Series will appear here soon.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(testSeriesList, key = { it.id }) { series ->
                val testCount = seriesTests.count { it.seriesCloudId == series.cloudId }
                val animatedBorderBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = glowAlpha),
                        Color(0xFFA855F7).copy(alpha = glowAlpha),
                        Color(0xFFF59E0B).copy(alpha = glowAlpha),
                        Color(0xFF38BDF8).copy(alpha = glowAlpha)
                    ),
                    start = Offset(shimmerShift - 400f, 0f),
                    end = Offset(shimmerShift, 220f)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .border(width = 2.dp, brush = animatedBorderBrush, shape = RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { selectedSeries = series }
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF312E81), Color(0xFF6D28D9), Color(0xFFDB2777))
                                    )
                                )
                        ) {
                            if (series.imageUrl.isNotBlank()) {
                                SmartImage(
                                    model = series.imageUrl,
                                    contentDescription = series.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            // Subtle animated highlight sheen over image
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.14f),
                                                Color.Transparent
                                            ),
                                            start = Offset(shimmerShift - 250f, 0f),
                                            end = Offset(shimmerShift + 120f, 200f)
                                        )
                                    )
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                            ) {
                                Text(
                                    series.examTag,
                                    color = Color(0xFFFDE047),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = Color(0xFF22C55E),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                            ) {
                                Text(
                                    "$testCount Tests",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    series.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (series.description.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        series.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = { selectedSeries = series },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Open →", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Live Test Runner for any SeriesTestEntity with countdown timer,
 * Q navigation palette, negative marking, instant scorecard & explanations!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesTestRunnerScreen(
    test: SeriesTestEntity,
    questions: List<SeriesQuestionEntity>,
    onFinishRewardXp: (Int) -> Unit,
    onClose: () -> Unit
) {
    val sortedQs = remember(questions, test) {
        questions.filter { it.testCloudId == test.cloudId }.sortedBy { it.orderIndex }
    }
    var currentIdx by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var submitted by remember { mutableStateOf(false) }
    var remainingSec by remember(test.durationMin) { mutableIntStateOf((test.durationMin * 60).coerceAtLeast(60)) }

    LaunchedEffect(submitted) {
        while (!submitted && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
            if (remainingSec == 0) submitted = true
        }
    }

    val mins = remainingSec / 60
    val secs = remainingSec % 60

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(test.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (!submitted) {
                            Text(
                                "⏱ %02d:%02d left • ${answers.size}/${sortedQs.size} answered".format(mins, secs),
                                fontSize = 11.sp,
                                color = if (remainingSec < 60) Color(0xFFFB7185) else Color(0xFF22C55E),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit test")
                    }
                },
                actions = {
                    if (!submitted && sortedQs.isNotEmpty()) {
                        Button(
                            onClick = {
                                submitted = true
                                val correct = sortedQs.indices.count { answers[it] == sortedQs[it].correctIndex }
                                onFinishRewardXp((correct * 10).coerceAtLeast(15))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Submit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (sortedQs.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding).padding(28.dp), contentAlignment = Alignment.Center) {
                Text("No questions added to this test yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }

        if (submitted) {
            val correct = sortedQs.indices.count { answers[it] == sortedQs[it].correctIndex }
            val wrong = sortedQs.indices.count { answers[it] != null && answers[it] != sortedQs[it].correctIndex }
            val unattempted = sortedQs.size - correct - wrong
            val totalScore = (correct * test.marksPerCorrect) - (wrong * test.negativeMarks)
            val maxScore = sortedQs.size * test.marksPerCorrect

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFFACC15), modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("Test Result Scorecard", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text(
                                "%.2f / %.2f".format(totalScore, maxScore),
                                color = Color(0xFF4ADE80),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("✓ $correct Right", color = Color(0xFF4ADE80), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("✗ $wrong Wrong", color = Color(0xFFFB7185), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("— $unattempted Skip", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                            }
                        }
                    }
                }
                items(sortedQs.indices.toList()) { idx ->
                    val q = sortedQs[idx]
                    val picked = answers[idx]
                    val ok = picked == q.correctIndex
                    val opts = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                when {
                                    picked == null -> Color(0xFF64748B)
                                    ok -> Color(0xFF22C55E)
                                    else -> Color(0xFFEF4444)
                                },
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Q${idx + 1}. ${q.questionText}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Correct: ${('A' + q.correctIndex)}. ${opts.getOrElse(q.correctIndex) { "" }}",
                                color = Color(0xFF22C55E),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            if (picked != null && !ok) {
                                Text(
                                    "Your Answer: ${('A' + picked)}. ${opts.getOrElse(picked) { "" }}",
                                    color = Color(0xFFEF4444),
                                    fontSize = 12.sp
                                )
                            }
                            if (q.explanation.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text("💡 ${q.explanation}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            return@Scaffold
        }

        val q = sortedQs[currentIdx]
        val opts = listOf(q.optionA, q.optionB, q.optionC, q.optionD)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Compact Question Progress dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Question ${currentIdx + 1} / ${sortedQs.size}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text("+${test.marksPerCorrect} / -${test.negativeMarks}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (currentIdx + 1).toFloat() / sortedQs.size.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
            )
            Spacer(Modifier.height(16.dp))

            if (q.imageUrl.isNotBlank()) {
                SmartImage(
                    model = q.imageUrl,
                    contentDescription = "Question image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(10.dp))
            }

            Text(q.questionText, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 23.sp)
            Spacer(Modifier.height(14.dp))

            opts.forEachIndexed { oIdx, optText ->
                val isSelected = answers[currentIdx] == oIdx
                Surface(
                    color = if (isSelected) Color(0xFF4F46E5).copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(0xFF6366F1) else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { answers[currentIdx] = oIdx }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFF6366F1) else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                ('A' + oIdx).toString(),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(optText, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { if (currentIdx > 0) currentIdx -= 1 },
                    enabled = currentIdx > 0,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Previous")
                }
                if (currentIdx < sortedQs.lastIndex) {
                    Button(
                        onClick = { currentIdx += 1 },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Next →")
                    }
                } else {
                    Button(
                        onClick = {
                            submitted = true
                            val correct = sortedQs.indices.count { answers[it] == sortedQs[it].correctIndex }
                            onFinishRewardXp((correct * 10).coerceAtLeast(15))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Finish & Score ✓")
                    }
                }
            }
        }
    }
}
