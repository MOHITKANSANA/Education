package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.bounceClick
import com.example.ui.theme.*
import com.example.viewmodel.EXAM_CATALOG
import com.example.viewmodel.ExamOption

@Composable
fun ExamChoiceScreen(
    initialSelectedIds: List<String>,
    onContinueMulti: (List<String>) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedIds by remember(initialSelectedIds) {
        mutableStateOf(initialSelectedIds.filter { id -> EXAM_CATALOG.any { it.id == id } }.ifEmpty { listOf("ras") }.toSet())
    }

    fun toggleExam(id: String) {
        selectedIds = if (id in selectedIds) {
            if (selectedIds.size > 1) selectedIds - id else selectedIds
        } else {
            selectedIds + id
        }
    }

    val goldGlow = rememberInfiniteTransition(label = "goldBorder")
    val borderAlpha by goldGlow.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "alpha"
    )

    val filteredExams = remember(searchQuery) {
        if (searchQuery.isBlank()) EXAM_CATALOG
        else EXAM_CATALOG.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true)
        }
    }
    val featuredExam = filteredExams.firstOrNull { it.isFeatured }
    val gridExams = filteredExams.filterNot { it.isFeatured }
    val ext = LocalSuperEduColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "अपना लक्ष्य चुनें",
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Choose 1 or MORE Target Exams • Selected: ${selectedIds.size}",
                        fontFamily = DevanagariFontFamily,
                        fontSize = 13.sp,
                        color = ElectricCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search RAS, Sainik, RMS, RIMC, JNV, Class 8–12...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Exams", tint = ElectricCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = ext.glassBorder,
                        focusedContainerColor = ext.glassCardBg,
                        unfocusedContainerColor = ext.glassCardBg
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("exam_search_input")
                )
            }

            if (featuredExam != null) {
                item {
                    val isSelected = featuredExam.id in selectedIds
                    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_rajasthan) else null
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        SaffronGold.copy(alpha = borderAlpha),
                                        AmberFire,
                                        WarmGold.copy(alpha = borderAlpha)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .bounceClick { toggleExam(featuredExam.id) }
                            .testTag("exam_card_ras")
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_rajasthan,
                            contentDescription = "RPSC RAS Banner",
                            placeholder = previewHero,
                            error = previewHero,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(196.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(196.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x660F172A), Color(0xBB1E1B4B), Color(0xEE7C2D12))
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HeroBadge("Most Popular", AmberFire)
                                        HeroBadge("Rajasthan GK + NCERT", RoyalBlue)
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldNeon),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "RPSC RAS",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "Foundation + Prelims + Mains",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WarmGold
                                    )
                                    Text(
                                        text = "Rajasthan GK • Polity • History • Daily Mains Q",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2-Column Exam Grid
            val chunked = gridExams.chunked(2)
            items(chunked.size) { rowIndex ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunked[rowIndex].forEach { exam ->
                        ExamGridCard(
                            exam = exam,
                            isSelected = exam.id in selectedIds,
                            onClick = { toggleExam(exam.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (chunked[rowIndex].size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Bottom Glowing Continue Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.background))
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            val btnBrush = if ("ras" in selectedIds) {
                Brush.horizontalGradient(listOf(SaffronGold, AmberFire))
            } else {
                Brush.horizontalGradient(listOf(RoyalBlue, CyberViolet))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(btnBrush)
                    .bounceClick { onContinueMulti(selectedIds.toList()) }
                    .testTag("exam_continue_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val summary = if (selectedIds.size == 1) {
                        EXAM_CATALOG.find { it.id == selectedIds.first() }?.shortBadge ?: "RAS"
                    } else {
                        "${selectedIds.size} Streams Selected"
                    }
                    Text(
                        text = "Continue ($summary)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Continue",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBadge(text: String, bg: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg.copy(alpha = 0.92f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ExamGridCard(
    exam: ExamOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when (exam.id) {
        "sainik" -> Icons.Filled.MilitaryTech
        "rms" -> Icons.Filled.Shield
        "rimc" -> Icons.Filled.WorkspacePremium
        "jnv" -> Icons.Filled.School
        "class_8", "class_9", "class_10", "class_11", "class_12" -> Icons.Filled.MenuBook
        else -> Icons.Filled.AutoAwesome
    }
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) EmeraldNeon else Color.White.copy(alpha = 0.16f),
        label = "examBorder"
    )

    Surface(
        modifier = modifier
            .height(132.dp)
            .bounceClick(onClick = onClick)
            .testTag("exam_card_${exam.id}"),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(exam.colorStart), Color(exam.colorEnd))))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = exam.title, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    if (isSelected) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(22.dp))
                    } else if (exam.id == "sainik") {
                        Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.25f)) {
                            Text("OMR", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = exam.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = exam.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
