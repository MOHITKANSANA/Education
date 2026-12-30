package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.local.PdfResourceEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.bounceClick
import com.example.ui.theme.*
import com.example.util.GoogleDriveUtils
import kotlinx.coroutines.delay

@Composable
fun LibraryScreen(
    pdfs: List<PdfResourceEntity>,
    onDownloadPdf: (PdfResourceEntity) -> Unit,
    batches: List<BatchEntity> = emptyList(),
    lectures: List<LectureEntity> = emptyList(),
    enrolledBatchIds: Set<Long> = emptySet(),
    onSelectLecture: (LectureEntity) -> Unit = {},
    onOpenFlowcharts: () -> Unit = {}
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0=My Enrolled, 1=PDF Notes, 2=Mind Maps, 3=RBSE vs NCERT, 4=Audio Notes
    var showRbseSide by remember { mutableStateOf(true) }
    var playingAudioId by remember { mutableStateOf<Long?>(null) }
    val ext = LocalSuperEduColors.current

    val enrolledBatches = remember(batches, enrolledBatchIds) {
        batches.filter { it.isEnrolled || it.id in enrolledBatchIds }
    }
    val enrolledBatchSet = remember(enrolledBatches) { enrolledBatches.map { it.id }.toSet() }
    val enrolledLectures = remember(lectures, enrolledBatchSet) {
        lectures.filter { it.batchId in enrolledBatchSet }
    }
    val freeLectures = remember(lectures) {
        lectures.filter { it.batchId == 0L }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 168.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Digital E-Library", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text(
                    "My Enrolled Courses • 156+ Flowcharts & Mind Maps • PDFs • RBSE vs NCERT",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.subtleText
                )
            }
        }

        item {
            ScrollableTabRow(selectedTabIndex = selectedSection, edgePadding = 0.dp, containerColor = Color.Transparent) {
                listOf("My Enrolled (${enrolledBatches.size})", "PDF Notes", "Mind Maps", "RBSE vs NCERT", "Audio Notes").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        text = { Text(label, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        when (selectedSection) {
            0 -> {
                // Enrolled Courses + their Videos & PDFs
                if (enrolledBatches.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0E7490))))
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Filled.School, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(30.dp))
                                    Text("No Enrolled Courses Yet", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.White)
                                }
                                Text(
                                    "Batches tab me jaakar kisi bhi course par 'Enroll Free' dabayein. Enroll hote hi uske saare videos aur Google Drive PDF notes hamesha ke liye yahan 'My Enrolled' me save ho jayenge!",
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                } else {
                    items(enrolledBatches, key = { "enrolled_batch_${it.id}" }) { batch ->
                        val batchLectures = enrolledLectures.filter { it.batchId == batch.id }
                        EnrolledBatchLibraryCard(
                            batch = batch,
                            lectures = batchLectures,
                            onSelectLecture = onSelectLecture
                        )
                    }
                }

                // Quick Jump to 156+ Flowcharts & Short Notes
                item {
                    FlowchartsPromoBanner(onClick = onOpenFlowcharts)
                }

                // Free Open Content (no course required)
                if (freeLectures.isNotEmpty()) {
                    item {
                        Text(
                            "Free Open Lectures & PDFs (${freeLectures.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    items(freeLectures, key = { "free_lec_${it.id}" }) { lec ->
                        LibraryLectureRow(lecture = lec, accent = EmeraldNeon, onClick = { onSelectLecture(lec) })
                    }
                }
            }
            1 -> {
                items(pdfs, key = { it.id }) { pdf ->
                    PdfCard(pdf = pdf, onDownload = { onDownloadPdf(pdf) })
                }
            }
            2 -> {
                item {
                    FlowchartsPromoBanner(onClick = onOpenFlowcharts)
                }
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
                        title = "1857 की क्रांति (राजस्थान की 6 छावनियाँ)",
                        centerNode = "1857\nक्रांति",
                        branches = listOf(
                            "नसीराबाद: 28 मई 1857 (प्रथम)" to RoseAlert,
                            "नीमच: 3 जून 1857" to SaffronGold,
                            "एरिनपुरा: चलो दिल्ली, मारो फिरंगी" to ElectricCyan,
                            "आवा: ठाकुर कुशाल सिंह (चेलावास)" to EmeraldNeon
                        )
                    )
                }
                item {
                    MindMapCard(
                        title = "मेवाड़ राजवंश एवं प्रमुख दुर्ग",
                        centerNode = "मेवाड़\nचित्तौड़",
                        branches = listOf(
                            "बप्पा रावल (कालभोज) • एकलिंगजी" to SaffronGold,
                            "महाराणा कुंभा • कुंभलगढ़ & विजय स्तंभ" to CyberViolet,
                            "महाराणा सांगा • खानवा (1527)" to RoseAlert,
                            "महाराणा प्रताप • हल्दीघाटी (1576)" to EmeraldNeon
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
                item {
                    MindMapCard(
                        title = "मौलिक अधिकार (Constitution Part-III)",
                        centerNode = "मौलिक\nअधिकार",
                        branches = listOf(
                            "समानता का अधिकार (Art. 14–18)" to ElectricCyan,
                            "स्वतंत्रता का अधिकार (Art. 19–22)" to EmeraldNeon,
                            "शोषण के विरुद्ध (Art. 23–24)" to RoseAlert,
                            "संवैधानिक उपचार (Art. 32)" to SaffronGold
                        )
                    )
                }
                item {
                    MindMapCard(
                        title = "सामान्य विज्ञान: विटामिन एवं कमी रोग",
                        centerNode = "Vitamins\nA B C D",
                        branches = listOf(
                            "Vit A (रेटिनॉल) • रतौंधी" to SaffronGold,
                            "Vit B1 (थायमिन) • बेरी-बेरी" to ElectricCyan,
                            "Vit C (एस्कॉर्बिक) • स्कर्वी" to EmeraldNeon,
                            "Vit D (कैल्सीफेरॉल) • रिकेट्स" to MagentaPulse
                        )
                    )
                }
            }
            3 -> {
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
private fun FlowchartsPromoBanner(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .testTag("library_open_flowcharts_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFFDB2777), Color(0xFFF59E0B))))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AccountTree, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "156+ Colorful Flowcharts & Short Notes",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
                Text(
                    "Tap to open full visual Mind Maps, Tricks & Hindi/English Revision Cards →",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
private fun EnrolledBatchLibraryCard(
    batch: BatchEntity,
    lectures: List<LectureEntity>,
    onSelectLecture: (LectureEntity) -> Unit
) {
    var expanded by remember(batch.id) { mutableStateOf(true) }
    val ext = LocalSuperEduColors.current

    GlassCard(
        cornerRadius = 20.dp,
        borderColor = EmeraldNeon.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = EmeraldNeon.copy(alpha = 0.18f)) {
                        Text(
                            "ENROLLED • ${batch.targetExam}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldNeon,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(batch.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(
                        "${batch.teacherName} • ${lectures.size} classes & PDFs",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.subtleText
                    )
                }
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Expand Course",
                    tint = EmeraldNeon
                )
            }

            if (expanded) {
                if (lectures.isEmpty()) {
                    Text(
                        "Classes will appear here as soon as Admin adds videos or PDFs to this course.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.subtleText
                    )
                } else {
                    lectures.forEach { lec ->
                        LibraryLectureRow(lecture = lec, accent = ElectricCyan, onClick = { onSelectLecture(lec) })
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryLectureRow(
    lecture: LectureEntity,
    accent: Color,
    onClick: () -> Unit
) {
    val ext = LocalSuperEduColors.current
    val hasPdf = GoogleDriveUtils.hasRemotePdf(lecture.pdfUrl)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.glassCardBg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().bounceClick(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (lecture.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                    contentDescription = "Open Class",
                    tint = if (lecture.isCompleted) EmeraldNeon else accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    lecture.title,
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    buildString {
                        append(lecture.teacherName)
                        if (hasPdf) append(" • Video + PDF")
                        else append(" • Video Class")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hasPdf) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = "Has PDF Notes", tint = RoseAlert, modifier = Modifier.size(18.dp))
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
