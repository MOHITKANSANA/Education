package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PdfResourceEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun LibraryScreen(
    pdfs: List<PdfResourceEntity>,
    onDownloadPdf: (PdfResourceEntity) -> Unit
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0=PDFs, 1=Mind Maps, 2=RBSE vs NCERT, 3=Audio
    var showRbseSide by remember { mutableStateOf(true) }
    var playingAudioId by remember { mutableStateOf<Long?>(null) }
    val ext = LocalSuperEduColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Digital E-Library", style = MaterialTheme.typography.headlineMedium)
                Text("Utkarsh-Style Highlightable PDFs • Audio Notes • Mind Maps • RBSE vs NCERT", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
            }
        }

        item {
            ScrollableTabRow(selectedTabIndex = selectedSection, edgePadding = 0.dp, containerColor = Color.Transparent) {
                listOf("PDF Notes", "Mind Maps", "RBSE vs NCERT", "Audio Notes").forEachIndexed { idx, label ->
                    Tab(selected = selectedSection == idx, onClick = { selectedSection = idx }, text = { Text(label, fontWeight = FontWeight.SemiBold) })
                }
            }
        }

        when (selectedSection) {
            0 -> {
                items(pdfs, key = { it.id }) { pdf ->
                    PdfCard(pdf = pdf, onDownload = { onDownloadPdf(pdf) })
                }
            }
            1 -> {
                item {
                    MindMapCard(
                        title = "राजस्थान: स्थिति एवं विस्तार (41 Districts)",
                        centerNode = "राजस्थान\n3,42,239 km²",
                        branches = listOf(
                            "अक्षांशीय: 23°3' N – 30°12' N" to SaffronGold,
                            "देशांतरीय: 69°30' E – 78°17' E" to ElectricCyan,
                            "अंतर्राष्ट्रीय सीमा: 1,070 km (रेडक्लिफ)" to RoseAlert,
                            "अरावली सर्वोच्च: गुरु शिखर (1,722 m)" to EmeraldNeon
                        )
                    )
                }
                item {
                    MindMapCard(
                        title = "भारतीय संसद (Class 8 Polity NCERT)",
                        centerNode = "संसद\nArt. 79",
                        branches = listOf(
                            "राष्ट्रपति (अभिन्न अंग)" to SaffronGold,
                            "लोकसभा (निम्न सदन • 543 सीटें)" to RoyalBlueLight,
                            "राज्यसभा (उच्च सदन • स्थायी)" to CyberViolet,
                            "बहुमत: 272+ सीटें" to EmeraldNeon
                        )
                    )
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
private fun MindMapCard(title: String, centerNode: String, branches: List<Pair<String, Color>>) {
    GlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Surface(shape = CircleShape, color = RoyalBlue, border = BorderStroke(2.dp, ElectricCyan)) {
                Text(
                    centerNode,
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp)
                )
            }
            branches.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (label, color) ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = color.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, color.copy(alpha = 0.6f))
                        ) {
                            Text(label, fontFamily = DevanagariFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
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
