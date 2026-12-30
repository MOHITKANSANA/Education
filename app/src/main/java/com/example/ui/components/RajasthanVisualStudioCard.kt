package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.RajasthanFlowStep
import com.example.data.ai.RajasthanPieSlice
import com.example.data.ai.RajasthanVisualInsight
import com.example.ui.theme.*

private val RAJ_TOPICS = listOf(
    "Physical Divisions",
    "Solar & Energy",
    "Rajasthan Rivers",
    "Minerals & Economy",
    "UNESCO Heritage",
    "41 Districts Polity"
)

fun defaultRajasthanInsight(topic: String = "Physical Divisions"): RajasthanVisualInsight =
    RajasthanVisualInsight(
        topic = topic,
        title = "राजस्थान के भौतिक प्रदेश (4 Divisions)",
        subtitle = "3,42,239 km² • RAS Prelims & Mains Most Asked Chart",
        category = "Geography",
        examTip = "थार मरुस्थल (61.11% क्षेत्र) में 40% जनसंख्या और अरावली (9% क्षेत्र) में सर्वाधिक खनिज संपदा है।",
        flowchartSteps = listOf(
            RajasthanFlowStep(1, "पश्चिमी मरुस्थल (Thar)", "61.11% area • 40% pop • Luni & IGNP", "#F59E0B"),
            RajasthanFlowStep(2, "अरावली पर्वतमाला", "9% area • Guru Shikhar 1,722 m", "#10B981"),
            RajasthanFlowStep(3, "पूर्वी मैदानी प्रदेश", "23% area • 39% pop • Banas & Chambal", "#06B6D4"),
            RajasthanFlowStep(4, "हाड़ौती का पठार (SE)", "6.89% area • Black soil • Cotton & Soy", "#EC4899")
        ),
        pieSlices = listOf(
            RajasthanPieSlice("Thar Desert", 61.11f, "61.1%", "#F59E0B"),
            RajasthanPieSlice("Eastern Plains", 23.0f, "23.0%", "#06B6D4"),
            RajasthanPieSlice("Aravalli Hills", 9.0f, "9.0%", "#10B981"),
            RajasthanPieSlice("Hadoti Plateau", 6.89f, "6.9%", "#EC4899")
        ),
        highlights = listOf(
            "Total Area: 3,42,239 km² (10.41% of India)",
            "Radcliffe Border: 1,070 km | Inter-state: 4,850 km",
            "Tropic of Cancer passes through Banswara & Dungarpur (26 km)"
        )
    )

private fun parseSafeColor(hex: String, fallback: Color): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)

@Composable
fun RajasthanVisualStudioCard(
    insight: RajasthanVisualInsight,
    isLoading: Boolean,
    errorMessage: String?,
    onSelectTopic: (String) -> Unit,
    onRefresh: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSuperEduColors.current
    var showMode by remember { mutableIntStateOf(0) } // 0 = Flowchart, 1 = Pie Chart

    val sweepProgress by animateFloatAsState(
        targetValue = if (isLoading) 0.15f else 1f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "pieSweep"
    )

    GlassCard(
        cornerRadius = 24.dp,
        borderColor = SaffronGold.copy(alpha = 0.55f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        if (ext.isDark) listOf(Color(0xFF230E29), Color(0xFF10172A))
                        else listOf(Color(0xFFFFF7ED), Color(0xFFF5F3FF))
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Brush.linearGradient(listOf(SaffronGold, Color(0xFFEC4899)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AutoGraph, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            "Gemini Rajasthan Visual Studio",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SaffronGold
                        )
                        Text(
                            insight.title,
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = { onRefresh(insight.topic) },
                    enabled = !isLoading,
                    modifier = Modifier.testTag("raj_visual_refresh_btn")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SaffronGold)
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Refresh with Gemini", tint = SaffronGold)
                    }
                }
            }

            // Topic Pills
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RAJ_TOPICS.forEach { topic ->
                    val selected = insight.topic.equals(topic, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTopic(topic) },
                        label = { Text(topic, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronGold,
                            selectedLabelColor = Color(0xFF1A0918)
                        )
                    )
                }
            }

            // Flowchart vs Pie Chart Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Flowchart View", "Pie Chart View").forEachIndexed { idx, label ->
                    val active = showMode == idx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) Color(0xFFEC4899) else ext.glassCardBg,
                        border = BorderStroke(1.dp, if (active) Color(0xFFF472B6) else ext.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { showMode = idx }
                            .testTag("raj_visual_tab_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (idx == 0) Icons.Filled.AccountTree else Icons.Filled.PieChart,
                                contentDescription = null,
                                tint = if (active) Color.White else ext.subtleText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Text(errorMessage, style = MaterialTheme.typography.labelSmall, color = RoseAlert)
            }

            AnimatedVisibility(visible = showMode == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    insight.flowchartSteps.forEachIndexed { idx, step ->
                        val col = parseSafeColor(step.colorHex, ElectricCyan)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(col),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${step.stepNumber}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = col.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, col.copy(alpha = 0.55f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        step.label,
                                        fontFamily = DevanagariFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (ext.isDark) Color.White else Color(0xFF0F172A)
                                    )
                                    Text(
                                        step.detail,
                                        fontFamily = DevanagariFontFamily,
                                        fontSize = 11.sp,
                                        color = ext.subtleText
                                    )
                                }
                            }
                        }
                        if (idx < insight.flowchartSteps.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 15.dp)
                                    .width(3.dp)
                                    .height(14.dp)
                                    .background(Brush.verticalGradient(listOf(col, ElectricCyan)))
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showMode == 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val total = insight.pieSlices.sumOf { it.percent.toDouble() }.toFloat().coerceAtLeast(1f)
                    Box(modifier = Modifier.size(142.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                            val strokeW = 24.dp.toPx()
                            var startAngle = -90f
                            insight.pieSlices.forEach { slice ->
                                val sweep = (slice.percent / total) * 360f * sweepProgress
                                drawArc(
                                    color = parseSafeColor(slice.colorHex, ElectricCyan),
                                    startAngle = startAngle,
                                    sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                    useCenter = false,
                                    topLeft = Offset(strokeW / 2f, strokeW / 2f),
                                    size = Size(size.width - strokeW, size.height - strokeW),
                                    style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                insight.category.uppercase().take(9),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaffronGold
                            )
                            Text(
                                "100%",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        insight.pieSlices.forEach { slice ->
                            val col = parseSafeColor(slice.colorHex, ElectricCyan)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(col))
                                    Text(
                                        slice.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    slice.valueText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = col
                                )
                            }
                        }
                    }
                }
            }

            // Key Exam Tip Banner
            if (insight.examTip.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldNeon.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = EmeraldNeon, modifier = Modifier.size(18.dp))
                        Text(
                            insight.examTip,
                            fontFamily = DevanagariFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }
    }
}
