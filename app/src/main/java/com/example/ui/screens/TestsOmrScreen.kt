package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuestionEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun TestsOmrScreen(
    allQuestions: List<QuestionEntity>,
    overrideQuestions: List<QuestionEntity>?,
    autoOpenOmr: Boolean,
    onConsumeAutoOmr: () -> Unit,
    onClearOverride: () -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onMarkMistake: (QuestionEntity, Boolean) -> Unit,
    onRewardXp: (Int, Int) -> Unit,
    onTriggerConfetti: () -> Unit,
    onOpenPinkOmr: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var isOmrMode by remember { mutableStateOf(true) }
    var responses by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var submitted by remember { mutableStateOf(false) }

    LaunchedEffect(autoOpenOmr) {
        if (autoOpenOmr) {
            isOmrMode = true
            responses = emptyMap()
            submitted = false
            onConsumeAutoOmr()
        }
    }

    val activeList = remember(allQuestions, overrideQuestions, selectedCategory) {
        if (!overrideQuestions.isNullOrEmpty()) overrideQuestions
        else if (selectedCategory == "All") allQuestions
        else allQuestions.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val ext = LocalSuperEduColors.current

    // Compute grading
    val correctCount = activeList.withIndex().count { (i, q) -> responses[i] == q.correctIndex }
    val wrongCount = activeList.withIndex().count { (i, q) -> responses.containsKey(i) && responses[i] != q.correctIndex }
    val skippedCount = (activeList.size - correctCount - wrongCount).coerceAtLeast(0)
    val positiveMarks = correctCount * 2.0f
    val negativeDeduction = wrongCount * 0.66f
    val finalMarks = (positiveMarks - negativeDeduction).coerceAtLeast(0f)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 156.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Tests & OMR Simulator", style = MaterialTheme.typography.headlineMedium)
                    Text("Sainik School & RAS Prelims Ink-Pen Bubble Mode", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                }
                if (!overrideQuestions.isNullOrEmpty()) {
                    TextButton(onClick = { onClearOverride(); responses = emptyMap(); submitted = false }) { Text("Exit AI Test") }
                }
            }
        }

        // Featured Pink OMR Studio Banner (Online Admin Key + Offline Self-Check)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenPinkOmr)
                    .testTag("open_pink_omr_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFBE185D), Color(0xFFEC4899), Color(0xFF9333EA))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    "NEW • ANIMATED",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                "Open New Pink OMR Studio",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                "Online (Admin Answer Key) • Offline (Self Check)",
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.GridOn,
                                    contentDescription = "Open Pink OMR Studio",
                                    tint = Color(0xFFBE185D),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category filter + OMR Mode toggle
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    listOf("All", "OMR", "DPP", "PYQ").forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat; responses = emptyMap(); submitted = false },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
                FilterChip(
                    selected = isOmrMode,
                    onClick = { isOmrMode = !isOmrMode },
                    label = { Text("OMR Sheet", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(Icons.Filled.GridOn, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("toggle_omr_mode")
                )
            }
        }

        // Results Summary Card with Animated Pie Chart
        if (submitted) {
            item {
                OmrResultAnalyticsCard(
                    correct = correctCount,
                    wrong = wrongCount,
                    skipped = skippedCount,
                    totalMarks = finalMarks,
                    negative = negativeDeduction,
                    onRetry = { responses = emptyMap(); submitted = false }
                )
            }
        }

        // Questions + OMR Ink-pen Bubbles
        itemsIndexed(activeList, key = { idx, q -> "${q.id}_$idx" }) { idx, q ->
            val chosen = responses[idx]
            val borderCol = when {
                !submitted -> ext.glassBorder
                chosen == q.correctIndex -> EmeraldNeon
                chosen != null -> RoseAlert
                else -> SaffronGold.copy(alpha = 0.5f)
            }

            GlassCard(cornerRadius = 18.dp, borderColor = borderCol, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = CircleShape, color = RoyalBlue) {
                                Text(
                                    "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(50), color = SaffronGold.copy(alpha = 0.16f)) {
                                Text(q.subjectTag, style = MaterialTheme.typography.labelSmall, color = SaffronGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        if (q.id > 0) {
                            IconButton(onClick = { onToggleBookmark(q) }) {
                                Icon(
                                    if (q.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark Question",
                                    tint = if (q.isBookmarked) WarmGold else ext.subtleText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Text(q.questionText, fontFamily = DevanagariFontFamily, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

                    val opts = listOf("A" to q.optionA, "B" to q.optionB, "C" to q.optionC, "D" to q.optionD)
                    if (isOmrMode) {
                        // Compact option legend
                        opts.forEach { (letter, text) ->
                            Text("$letter. $text", fontFamily = DevanagariFontFamily, fontSize = 12.sp, color = ext.subtleText)
                        }
                        // Realistic OMR Ink-Pen Bubble Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (ext.isDark) Color(0xFF0F172A) else Color(0xFFFEF3C7).copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            opts.forEachIndexed { optIdx, (letter, _) ->
                                val isFilled = chosen == optIdx
                                val isCorrectOpt = optIdx == q.correctIndex
                                val bubbleColor by animateColorAsState(
                                    targetValue = when {
                                        submitted && isCorrectOpt -> EmeraldNeon
                                        submitted && isFilled && !isCorrectOpt -> RoseAlert
                                        isFilled -> InkBlue
                                        else -> Color.Transparent
                                    },
                                    animationSpec = tween(260),
                                    label = "inkFill"
                                )
                                val fillScale by animateFloatAsState(
                                    targetValue = if (isFilled || (submitted && isCorrectOpt)) 1.08f else 1f,
                                    animationSpec = tween(220),
                                    label = "bubbleScale"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .scale(fillScale)
                                        .clip(CircleShape)
                                        .clickable(enabled = !submitted) {
                                            responses = responses + (idx to optIdx)
                                        }
                                        .testTag("omr_q${idx}_opt$letter"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = CircleShape,
                                        color = bubbleColor,
                                        border = BorderStroke(
                                            2.dp,
                                            if (submitted && isCorrectOpt) EmeraldNeon else if (isFilled) InkDark else ext.subtleText
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                letter,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isFilled || (submitted && isCorrectOpt)) Color.White else MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Standard Quiz Button Cards
                        opts.forEachIndexed { optIdx, (letter, text) ->
                            val isSelected = chosen == optIdx
                            val isCorrectOpt = optIdx == q.correctIndex
                            val bg = when {
                                submitted && isCorrectOpt -> EmeraldNeon.copy(alpha = 0.25f)
                                submitted && isSelected && !isCorrectOpt -> RoseAlert.copy(alpha = 0.25f)
                                isSelected -> RoyalBlue.copy(alpha = 0.25f)
                                else -> ext.glassCardBg
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, if (isSelected) RoyalBlueLight else ext.glassBorder),
                                modifier = Modifier.fillMaxWidth().clickable(enabled = !submitted) { responses = responses + (idx to optIdx) }
                            ) {
                                Text("$letter) $text", fontFamily = DevanagariFontFamily, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }

                    if (submitted) {
                        Text(
                            "Explanation: ${q.explanation}",
                            fontFamily = DevanagariFontFamily,
                            fontSize = 12.sp,
                            color = EmeraldNeon
                        )
                    }
                }
            }
        }

        if (!submitted && activeList.isNotEmpty()) {
            item {
                Button(
                    onClick = {
                        submitted = true
                        activeList.forEachIndexed { idx, q ->
                            if (q.id > 0 && responses.containsKey(idx) && responses[idx] != q.correctIndex) {
                                onMarkMistake(q, true)
                            }
                        }
                        if (correctCount >= (activeList.size / 2)) onTriggerConfetti()
                        onRewardXp(correctCount * 10 + 20, 12)
                    },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = Color(0xFF052E16)),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("submit_omr_btn")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit & Auto-Grade (${responses.size}/${activeList.size} answered)", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun OmrResultAnalyticsCard(
    correct: Int,
    wrong: Int,
    skipped: Int,
    totalMarks: Float,
    negative: Float,
    onRetry: () -> Unit
) {
    val total = (correct + wrong + skipped).coerceAtLeast(1).toFloat()
    val correctSweep by animateFloatAsState(correct / total * 360f, tween(800), label = "cSweep")
    val wrongSweep by animateFloatAsState(wrong / total * 360f, tween(800), label = "wSweep")

    GlassCard(cornerRadius = 22.dp, borderColor = EmeraldNeon, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Instant OMR Score Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        drawArc(Color(0xFF475569), 0f, 360f, false, style = Stroke(12.dp.toPx()))
                        drawArc(EmeraldNeon, -90f, correctSweep, false, style = Stroke(12.dp.toPx()))
                        drawArc(RoseAlert, -90f + correctSweep, wrongSweep, false, style = Stroke(12.dp.toPx()))
                    }
                    Text(String.format("%.1f", totalMarks), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = WarmGold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("✓ Right: $correct  (+${correct * 2})", color = EmeraldNeon, fontWeight = FontWeight.Bold)
                    Text("✗ Wrong: $wrong  (-${String.format("%.2f", negative)})", color = RoseAlert, fontWeight = FontWeight.Bold)
                    Text("○ Skipped: $skipped", color = LocalSuperEduColors.current.subtleText)
                    Text("Mistakes saved to Vault!", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                }
            }
            OutlinedButton(onClick = onRetry, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Retake Sheet")
            }
        }
    }
}
