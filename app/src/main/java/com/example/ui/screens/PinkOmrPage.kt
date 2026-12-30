package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OmrTestEntity
import com.example.ui.components.bounceClick
import com.example.ui.theme.*
import kotlinx.coroutines.delay

private val PINK_DEEP = Color(0xFFBE185D)
private val PINK_NEON = Color(0xFFEC4899)
private val PINK_SOFT = Color(0xFFF472B6)
private val PINK_SHEET_LIGHT = Color(0xFFFFF0F6)
private val PINK_SHEET_DARK = Color(0xFF230E20)

@Composable
fun PinkOmrPage(
    onlineTests: List<OmrTestEntity>,
    onBack: () -> Unit,
    onRewardXp: (Int, Int) -> Unit,
    onTriggerConfetti: () -> Unit
) {
    BackHandler { onBack() }

    val ext = LocalSuperEduColors.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = ONLINE, 1 = OFFLINE

    val pageBg = if (ext.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF1D0A1B), Color(0xFF120816), Color(0xFF0B0A18)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFE4EE), PINK_SHEET_LIGHT, Color(0xFFFDF2F8)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Glamorous Pink Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(PINK_DEEP, PINK_NEON, Color(0xFF9333EA))))
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("pink_omr_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Column {
                            Text(
                                "Pink OMR Studio",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                "ऑनलाइन (Admin Key) • ऑफलाइन (Self Check)",
                                fontFamily = DevanagariFontFamily,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.22f)) {
                        Text(
                            "✨ LIVE",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Online vs Offline Toggle Pills
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OmrModePill(
                        label = "🌐 ONLINE OMR",
                        selected = modeTab == 0,
                        onClick = { modeTab = 0 },
                        modifier = Modifier.weight(1f).testTag("omr_tab_online")
                    )
                    OmrModePill(
                        label = "📝 OFFLINE OMR",
                        selected = modeTab == 1,
                        onClick = { modeTab = 1 },
                        modifier = Modifier.weight(1f).testTag("omr_tab_offline")
                    )
                }
            }
        }

        AnimatedContent(
            targetState = modeTab,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "omrModeTransition"
        ) { tab ->
            if (tab == 0) {
                OnlineOmrSection(
                    tests = onlineTests,
                    onRewardXp = onRewardXp,
                    onTriggerConfetti = onTriggerConfetti
                )
            } else {
                OfflineOmrSection(
                    onRewardXp = onRewardXp,
                    onTriggerConfetti = onTriggerConfetti
                )
            }
        }
    }
}

@Composable
private fun OmrModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.bounceClick(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) Color.White else Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.5.dp, if (selected) Color.White else Color.White.copy(alpha = 0.35f))
    ) {
        Text(
            label,
            color = if (selected) PINK_DEEP else Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
        )
    }
}

// =====================================================================
// MODE 1: ONLINE OMR (Admin Published Answer Keys)
// =====================================================================
@Composable
private fun OnlineOmrSection(
    tests: List<OmrTestEntity>,
    onRewardXp: (Int, Int) -> Unit,
    onTriggerConfetti: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    var activeTest by remember { mutableStateOf<OmrTestEntity?>(null) }

    if (activeTest != null) {
        val test = activeTest!!
        val keyMap = remember(test.answerKey) { parseAnswerKeyString(test.answerKey) }
        PinkBubbleSheetRunner(
            title = test.title,
            subtitle = "${test.examTag} • +${test.marksPerCorrect} / -${test.negativeMarks}",
            questionCount = test.questionCount,
            marksPerCorrect = test.marksPerCorrect,
            negativeMarks = test.negativeMarks,
            preloadedKey = keyMap,
            requireSelfKeyEntry = false,
            onExit = { activeTest = null },
            onRewardXp = onRewardXp,
            onTriggerConfetti = onTriggerConfetti
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (ext.isDark) PINK_SHEET_DARK else Color.White,
                    border = BorderStroke(1.5.dp, PINK_NEON.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(PINK_NEON, Color(0xFF9333EA)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CloudDone, contentDescription = null, tint = Color.White)
                        }
                        Column {
                            Text("Admin Published Tests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            Text(
                                "Admin Panel से Answer Key पब्लिश होते ही टेस्ट यहाँ लाइव दिखेगा।",
                                fontFamily = DevanagariFontFamily,
                                fontSize = 12.sp,
                                color = ext.subtleText
                            )
                        }
                    }
                }
            }

            if (tests.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (ext.isDark) PINK_SHEET_DARK else Color.White,
                        border = BorderStroke(1.5.dp, PINK_SOFT.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.GridOn, contentDescription = null, tint = PINK_NEON, modifier = Modifier.size(54.dp))
                            Text(
                                "अभी कोई Online OMR टेस्ट पब्लिश नहीं है",
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Admin Panel → Online OMR टैब से टेस्ट और Answer Key पब्लिश करें, या अभी OFFLINE OMR मोड में अपना टेस्ट चेक करें!",
                                fontFamily = DevanagariFontFamily,
                                fontSize = 13.sp,
                                color = ext.subtleText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(tests, key = { "${it.id}_${it.cloudId}" }) { test ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().bounceClick { activeTest = test },
                        shape = RoundedCornerShape(20.dp),
                        color = if (ext.isDark) PINK_SHEET_DARK else Color.White,
                        border = BorderStroke(1.5.dp, PINK_NEON.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(50), color = PINK_NEON) {
                                        Text(
                                            test.examTag,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(50), color = EmeraldNeon.copy(alpha = 0.18f)) {
                                        Text(
                                            "${test.questionCount} Qs • Key Ready",
                                            color = EmeraldNeon,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(test.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                Text(
                                    "+${test.marksPerCorrect} correct • -${test.negativeMarks} negative marking",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.subtleText
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(PINK_NEON, PINK_DEEP))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Start OMR", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// MODE 2: OFFLINE OMR (Student fills sheet, enters Answer Key, instant check!)
// =====================================================================
@Composable
private fun OfflineOmrSection(
    onRewardXp: (Int, Int) -> Unit,
    onTriggerConfetti: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    var started by remember { mutableStateOf(false) }
    var testTitle by remember { mutableStateOf("") }
    var questionCount by remember { mutableIntStateOf(20) }
    var marksCorrect by remember { mutableFloatStateOf(2.0f) }
    var marksNegative by remember { mutableFloatStateOf(0.66f) }

    if (started) {
        PinkBubbleSheetRunner(
            title = testTitle.ifBlank { "Offline OMR Practice ($questionCount Qs)" },
            subtitle = "Self Check • +$marksCorrect / -$marksNegative",
            questionCount = questionCount,
            marksPerCorrect = marksCorrect,
            negativeMarks = marksNegative,
            preloadedKey = null,
            requireSelfKeyEntry = true,
            onExit = { started = false },
            onRewardXp = onRewardXp,
            onTriggerConfetti = onTriggerConfetti
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (ext.isDark) PINK_SHEET_DARK else Color.White,
                    border = BorderStroke(2.dp, Brush.horizontalGradient(listOf(PINK_NEON, Color(0xFF9333EA)))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            "अपनी Pink OMR शीट तैयार करें",
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = PINK_NEON
                        )
                        Text(
                            "1. पहले अपने Answers भरें → 2. Answer Key डालें → 3. तुरंत कलरफुल रिज़ल्ट देखें!",
                            fontFamily = DevanagariFontFamily,
                            fontSize = 13.sp,
                            color = ext.subtleText
                        )

                        OutlinedTextField(
                            value = testTitle,
                            onValueChange = { testTitle = it },
                            label = { Text("Test Name (Optional)") },
                            placeholder = { Text("e.g., RAS Pre Mock #1") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Number of Questions: $questionCount", fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(10, 20, 30, 50, 100, 150).forEach { count ->
                                FilterChip(
                                    selected = questionCount == count,
                                    onClick = { questionCount = count },
                                    label = { Text("$count Qs", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PINK_NEON,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text("Correct Marks: +$marksCorrect", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1f, 2f, 3f, 4f).forEach { m ->
                                FilterChip(
                                    selected = marksCorrect == m,
                                    onClick = { marksCorrect = m },
                                    label = { Text("+${m.toInt()}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldNeon,
                                        selectedLabelColor = Color(0xFF052E16)
                                    )
                                )
                            }
                        }

                        Text("Negative Marking: -$marksNegative", fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0f, 0.25f, 0.33f, 0.5f, 0.66f, 1f).forEach { n ->
                                FilterChip(
                                    selected = marksNegative == n,
                                    onClick = { marksNegative = n },
                                    label = { Text(if (n == 0f) "None" else "-$n") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoseAlert,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.horizontalGradient(listOf(PINK_DEEP, PINK_NEON, Color(0xFF9333EA))))
                                .bounceClick { started = true }
                                .testTag("start_offline_pink_omr"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = Color.White)
                                Text("Open Pink OMR Sheet", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// SHARED ANIMATED PINK BUBBLE SHEET RUNNER (Fill -> Key -> Result!)
// =====================================================================
private enum class OmrStage {
    FILL_STUDENT,
    ENTER_ANSWER_KEY,
    RESULT_VIEW
}

@Composable
private fun PinkBubbleSheetRunner(
    title: String,
    subtitle: String,
    questionCount: Int,
    marksPerCorrect: Float,
    negativeMarks: Float,
    preloadedKey: Map<Int, Int>?,
    requireSelfKeyEntry: Boolean,
    onExit: () -> Unit,
    onRewardXp: (Int, Int) -> Unit,
    onTriggerConfetti: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    var stage by remember { mutableStateOf(OmrStage.FILL_STUDENT) }
    var studentAns by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var answerKey by remember { mutableStateOf<Map<Int, Int>>(preloadedKey ?: emptyMap()) }
    var pasteKeyText by remember { mutableStateOf("") }
    var elapsedSec by remember { mutableIntStateOf(0) }

    LaunchedEffect(stage) {
        if (stage == OmrStage.FILL_STUDENT) {
            while (true) {
                delay(1000L)
                elapsedSec += 1
            }
        }
    }

    val gradedKey = preloadedKey ?: answerKey
    val correctCount = (0 until questionCount).count { i ->
        val k = gradedKey[i]
        k != null && studentAns[i] == k
    }
    val wrongCount = (0 until questionCount).count { i ->
        val k = gradedKey[i]
        val s = studentAns[i]
        k != null && s != null && s != k
    }
    val skippedCount = (questionCount - correctCount - wrongCount).coerceAtLeast(0)
    val score = (correctCount * marksPerCorrect - wrongCount * negativeMarks)
    val maxScore = questionCount * marksPerCorrect
    val accuracy = if (correctCount + wrongCount > 0) (correctCount * 100f / (correctCount + wrongCount)) else 0f

    Column(modifier = Modifier.fillMaxSize()) {
        // Pink Sheet Header Info Bar
        Surface(
            color = if (ext.isDark) Color(0xFF2D1229) else Color(0xFFFCE7F3),
            border = BorderStroke(1.dp, PINK_NEON.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 1)
                    Text(
                        when (stage) {
                            OmrStage.FILL_STUDENT -> "Step 1: Fill Bubbles • ${studentAns.size}/$questionCount • ${formatTimer(elapsedSec)}"
                            OmrStage.ENTER_ANSWER_KEY -> "Step 2: Enter Answer Key • ${answerKey.size}/$questionCount"
                            OmrStage.RESULT_VIEW -> "Result Declared! • $subtitle"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = PINK_NEON,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onExit) { Text("Exit", color = PINK_DEEP, fontWeight = FontWeight.Bold) }
            }
        }

        // Animated Paste Answer Key bar during Offline Key Entry
        if (stage == OmrStage.ENTER_ANSWER_KEY) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = pasteKeyText,
                    onValueChange = { pasteKeyText = it.uppercase().filter { ch -> ch in "ABCD-" } },
                    label = { Text("Paste Key (e.g. ABCDAC...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        answerKey = parseAnswerKeyString(pasteKeyText)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA)),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Apply", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }

        // Main Pink OMR Grid
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (stage == OmrStage.RESULT_VIEW) {
                item {
                    PinkCelebrationScoreCard(
                        score = score,
                        maxScore = maxScore,
                        correct = correctCount,
                        wrong = wrongCount,
                        skipped = skippedCount,
                        accuracy = accuracy,
                        negative = wrongCount * negativeMarks,
                        onRetry = {
                            studentAns = emptyMap()
                            stage = OmrStage.FILL_STUDENT
                            elapsedSec = 0
                        }
                    )
                }
            }

            items(questionCount) { idx ->
                val studentChoice = studentAns[idx]
                val keyChoice = gradedKey[idx]
                val rowBg = when {
                    stage != OmrStage.RESULT_VIEW -> if (ext.isDark) PINK_SHEET_DARK else Color.White
                    studentChoice == null -> SaffronGold.copy(alpha = if (ext.isDark) 0.16f else 0.12f)
                    studentChoice == keyChoice -> EmeraldNeon.copy(alpha = if (ext.isDark) 0.18f else 0.14f)
                    else -> RoseAlert.copy(alpha = if (ext.isDark) 0.18f else 0.12f)
                }
                val rowBorder = when {
                    stage != OmrStage.RESULT_VIEW -> PINK_SOFT.copy(alpha = 0.55f)
                    studentChoice == null -> SaffronGold.copy(alpha = 0.55f)
                    studentChoice == keyChoice -> EmeraldNeon
                    else -> RoseAlert
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = rowBg,
                    border = BorderStroke(1.2.dp, rowBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            if (stage == OmrStage.ENTER_ANSWER_KEY) listOf(Color(0xFF9333EA), PINK_NEON)
                                            else listOf(PINK_DEEP, PINK_NEON)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${idx + 1}",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                            if (stage == OmrStage.RESULT_VIEW && keyChoice != null) {
                                Text(
                                    when {
                                        studentChoice == null -> "Key: ${"ABCD"[keyChoice]}"
                                        studentChoice == keyChoice -> "✓ Right"
                                        else -> "✗ Key: ${"ABCD"[keyChoice]}"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        studentChoice == null -> SaffronGold
                                        studentChoice == keyChoice -> EmeraldNeon
                                        else -> RoseAlert
                                    }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("A", "B", "C", "D").forEachIndexed { optIdx, letter ->
                                val isSelected = when (stage) {
                                    OmrStage.FILL_STUDENT -> studentChoice == optIdx
                                    OmrStage.ENTER_ANSWER_KEY -> answerKey[idx] == optIdx
                                    OmrStage.RESULT_VIEW -> studentChoice == optIdx
                                }
                                val isCorrectOpt = stage == OmrStage.RESULT_VIEW && keyChoice == optIdx

                                val fillColor by animateColorAsState(
                                    targetValue = when {
                                        stage == OmrStage.RESULT_VIEW && isCorrectOpt -> EmeraldNeon
                                        stage == OmrStage.RESULT_VIEW && isSelected && !isCorrectOpt -> RoseAlert
                                        stage == OmrStage.ENTER_ANSWER_KEY && isSelected -> Color(0xFF9333EA)
                                        isSelected -> PINK_NEON
                                        else -> Color.Transparent
                                    },
                                    animationSpec = tween(220),
                                    label = "bubbleColor"
                                )
                                val scale by animateFloatAsState(
                                    targetValue = if (isSelected || isCorrectOpt) 1.12f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "bubbleScale"
                                )

                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(38.dp)
                                        .scale(scale)
                                        .clip(CircleShape)
                                        .background(fillColor)
                                        .border(
                                            width = 2.dp,
                                            color = when {
                                                stage == OmrStage.RESULT_VIEW && isCorrectOpt -> EmeraldNeon
                                                isSelected -> fillColor
                                                stage == OmrStage.ENTER_ANSWER_KEY -> Color(0xFFA855F7)
                                                else -> PINK_NEON
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable(enabled = stage != OmrStage.RESULT_VIEW) {
                                            when (stage) {
                                                OmrStage.FILL_STUDENT -> {
                                                    studentAns = if (studentAns[idx] == optIdx) studentAns - idx else studentAns + (idx to optIdx)
                                                }
                                                OmrStage.ENTER_ANSWER_KEY -> {
                                                    answerKey = if (answerKey[idx] == optIdx) answerKey - idx else answerKey + (idx to optIdx)
                                                }
                                                OmrStage.RESULT_VIEW -> Unit
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        letter,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = if (isSelected || isCorrectOpt) Color.White else if (ext.isDark) PINK_SOFT else PINK_DEEP
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sticky Pink CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            when (stage) {
                OmrStage.FILL_STUDENT -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(PINK_DEEP, PINK_NEON, Color(0xFF9333EA))))
                            .bounceClick {
                                if (requireSelfKeyEntry) {
                                    stage = OmrStage.ENTER_ANSWER_KEY
                                } else {
                                    stage = OmrStage.RESULT_VIEW
                                    onRewardXp(30 + correctCount * 5, 10)
                                    onTriggerConfetti()
                                }
                            }
                            .testTag("pink_omr_primary_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (requireSelfKeyEntry) "Next: Enter Answer Key →" else "Submit & Check Online OMR ✨",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
                OmrStage.ENTER_ANSWER_KEY -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { stage = OmrStage.FILL_STUDENT },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) { Text("← Edit Sheet", color = PINK_DEEP, fontWeight = FontWeight.Bold) }
                        Box(
                            modifier = Modifier
                                .weight(1.6f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(EmeraldNeon, Color(0xFF06B6D4))))
                                .bounceClick {
                                    stage = OmrStage.RESULT_VIEW
                                    onRewardXp(35 + correctCount * 5, 10)
                                    onTriggerConfetti()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Check Result 🎉", color = Color(0xFF052E16), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                    }
                }
                OmrStage.RESULT_VIEW -> {
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = PINK_NEON),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text("Done • Back to OMR Hub", color = Color.White, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }
}

@Composable
private fun PinkCelebrationScoreCard(
    score: Float,
    maxScore: Float,
    correct: Int,
    wrong: Int,
    skipped: Int,
    accuracy: Float,
    negative: Float,
    onRetry: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(PINK_DEEP, PINK_NEON, Color(0xFF7C3AED))))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("OMR SCORECARD 🎉", color = Color(0xFFFDE047), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text(
                        "${"%.2f".format(score)} / ${"%.1f".format(maxScore)}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp
                    )
                    Text(
                        "Accuracy: ${"%.1f".format(accuracy)}% • Negative: -${"%.2f".format(negative)}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )
                }

                // Animated Ring Pie Chart
                val total = (correct + wrong + skipped).coerceAtLeast(1).toFloat()
                Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Butt)
                        val cSweep = (correct / total) * 360f
                        val wSweep = (wrong / total) * 360f
                        val sSweep = (skipped / total) * 360f
                        drawArc(EmeraldNeon, -90f, cSweep, false, style = stroke)
                        drawArc(Color(0xFFFF6B6B), -90f + cSweep, wSweep, false, style = stroke)
                        drawArc(Color(0xFFFDE047), -90f + cSweep + wSweep, sSweep, false, style = stroke)
                    }
                    Text("${accuracy.toInt()}%", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip("✓ $correct Right", EmeraldNeon, Color(0xFF052E16), Modifier.weight(1f))
                StatChip("✗ $wrong Wrong", Color(0xFFFF6B6B), Color.White, Modifier.weight(1f))
                StatChip("— $skipped Blank", Color(0xFFFDE047), Color(0xFF1F1200), Modifier.weight(1f))
            }

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PINK_DEEP),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry OMR Sheet", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun StatChip(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(12.dp), color = bg, modifier = modifier) {
        Text(
            text,
            color = fg,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        )
    }
}

private fun parseAnswerKeyString(raw: String): Map<Int, Int> {
    val map = mutableMapOf<Int, Int>()
    raw.uppercase().forEachIndexed { idx, ch ->
        when (ch) {
            'A' -> map[idx] = 0
            'B' -> map[idx] = 1
            'C' -> map[idx] = 2
            'D' -> map[idx] = 3
        }
    }
    return map
}

private fun formatTimer(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "%02d:%02d".format(m, s)
}
