package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.ui.components.GlassCard
import com.example.ui.theme.*
import com.example.util.YouTubeUtils
import kotlinx.coroutines.launch

@Composable
fun AdminPanelScreen(
    batches: List<BatchEntity>,
    lectures: List<LectureEntity>,
    currentAffairs: List<CurrentAffairEntity>,
    questions: List<QuestionEntity>,
    pdfCount: Int,
    backupJson: String,
    onBack: () -> Unit,
    onSaveBatch: (BatchEntity) -> Unit,
    onDeleteBatch: (BatchEntity) -> Unit,
    onSaveLecture: (LectureEntity) -> Unit,
    onDeleteLecture: (LectureEntity) -> Unit,
    onAddAffair: (CurrentAffairEntity) -> Unit,
    onDeleteAffair: (CurrentAffairEntity) -> Unit,
    onAddQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit,
    onRefreshBackup: () -> Unit,
    onGetExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetDemo: () -> Unit
) {
    BackHandler { onBack() }

    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0=Stats, 1=Batches, 2=Lectures, 3=CA & MCQ, 4=DB Backup
    val ext = LocalSuperEduColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Admin")
                }
                Column {
                    Text("Admin CMS Panel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(if (unlocked) "Unlocked • Local Room DB Active" else "Protected • Demo PIN: 1234", style = MaterialTheme.typography.labelSmall, color = if (unlocked) EmeraldNeon else SaffronGold)
                }
            }
            if (unlocked) {
                IconButton(onClick = { unlocked = false; pinInput = "" }) {
                    Icon(Icons.Filled.Lock, contentDescription = "Lock Admin Panel", tint = SaffronGold)
                }
            }
        }

        if (!unlocked) {
            // PIN Lock Pad
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(Brush.linearGradient(listOf(SaffronGold, AmberFire))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Enter Admin PIN", style = MaterialTheme.typography.headlineMedium)
                Text("Use demo PIN: 1234", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    repeat(4) { i ->
                        Box(
                            modifier = Modifier.size(20.dp).clip(CircleShape).background(
                                if (i < pinInput.length) (if (pinError) RoseAlert else EmeraldNeon) else ext.glassBorder
                            )
                        )
                    }
                }
                if (pinError) {
                    Text("Incorrect PIN. Try 1234.", color = RoseAlert, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(modifier = Modifier.height(24.dp))
                val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("C", "0", "OK"))
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        row.forEach { key ->
                            Surface(
                                shape = CircleShape,
                                color = if (key == "OK") EmeraldNeon else ext.glassCardBg,
                                border = BorderStroke(1.dp, ext.glassBorder),
                                modifier = Modifier.size(66.dp).clickable {
                                    pinError = false
                                    when (key) {
                                        "C" -> pinInput = ""
                                        "OK" -> {
                                            if (pinInput == "1234") unlocked = true
                                            else { pinError = true; pinInput = "" }
                                        }
                                        else -> if (pinInput.length < 4) {
                                            pinInput += key
                                            if (pinInput == "1234") unlocked = true
                                        }
                                    }
                                }.testTag("pin_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        key,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (key == "OK") Color(0xFF052E16) else MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            ScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 12.dp) {
                listOf("Overview", "Batches", "YT Lectures", "CA & MCQs", "DB Backup").forEachIndexed { idx, label ->
                    Tab(selected = activeTab == idx, onClick = {
                        activeTab = idx
                        if (idx == 4) onRefreshBackup()
                    }, text = { Text(label, fontWeight = FontWeight.SemiBold) })
                }
            }

            when (activeTab) {
                0 -> AdminOverviewTab(batches.size, lectures.size, pdfCount, questions.size, lectures.count { it.isCompleted })
                1 -> AdminBatchesTab(batches, onSaveBatch, onDeleteBatch)
                2 -> AdminLecturesTab(batches, lectures, onSaveLecture, onDeleteLecture)
                3 -> AdminAffairsQuestionsTab(currentAffairs, questions, onAddAffair, onDeleteAffair, onAddQuestion, onDeleteQuestion)
                else -> AdminBackupTab(backupJson, onGetExportJson, onImportJson, onResetDemo)
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(batchCount: Int, lectureCount: Int, pdfCount: Int, quizCount: Int, completedCount: Int) {
    val stats = listOf(
        Triple("Total Batches", "$batchCount", RoyalBlue to DeepIndigo),
        Triple("YouTube Lectures", "$lectureCount", RoseAlert to AmberFire),
        Triple("PDFs / Notes", "$pdfCount", EmeraldNeon to TealGlow),
        Triple("Total MCQs / OMR", "$quizCount", CyberViolet to MagentaPulse),
        Triple("Completed Classes", "$completedCount", SaffronGold to AmberFire)
    )
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(stats.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { (label, value, colors) ->
                    Surface(
                        modifier = Modifier.weight(1f).height(110.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(colors.first, colors.second))).padding(16.dp)) {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.88f))
                                Text(value, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AdminBatchesTab(batches: List<BatchEntity>, onSave: (BatchEntity) -> Unit, onDelete: (BatchEntity) -> Unit) {
    var title by remember { mutableStateOf("") }
    var targetExam by remember { mutableStateOf("RPSC RAS") }
    var teacher by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isKhazana by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add New Course / Batch", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Batch Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = targetExam, onValueChange = { targetExam = it }, label = { Text("Target Exam") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Teacher Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Khazana Archive Batch?")
                        Switch(checked = isKhazana, onCheckedChange = { isKhazana = it })
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(BatchEntity(title = title, targetExam = targetExam, teacherName = teacher.ifBlank { "SuperEdu Faculty" }, description = description.ifBlank { "Complete exam batch" }, isKhazana = isKhazana))
                                title = ""; teacher = ""; description = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Save Batch") }
                }
            }
        }
        items(batches, key = { it.id }) { b ->
            GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(b.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${b.targetExam} • ${b.teacherName}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                    IconButton(onClick = { onDelete(b) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Batch", tint = RoseAlert) }
                }
            }
        }
    }
}

@Composable
private fun AdminLecturesTab(
    batches: List<BatchEntity>,
    lectures: List<LectureEntity>,
    onSave: (LectureEntity) -> Unit,
    onDelete: (LectureEntity) -> Unit
) {
    var selectedBatchId by remember { mutableLongStateOf(batches.firstOrNull()?.id ?: 1L) }
    var chapter by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var youtubeUrl by remember { mutableStateOf("") }
    var pdfLink by remember { mutableStateOf("") }
    var speedText by remember { mutableStateOf("1.25") }
    var durationMin by remember { mutableStateOf("45") }
    var showBatchMenu by remember { mutableStateOf(false) }

    val extractedId = remember(youtubeUrl) { YouTubeUtils.extractVideoId(youtubeUrl) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add YouTube Video Lecture", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Box {
                        OutlinedButton(onClick = { showBatchMenu = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Batch: ${batches.find { it.id == selectedBatchId }?.title ?: "Select Batch"}")
                        }
                        DropdownMenu(expanded = showBatchMenu, onDismissRequest = { showBatchMenu = false }) {
                            batches.forEach { b ->
                                DropdownMenuItem(text = { Text(b.title) }, onClick = { selectedBatchId = b.id; showBatchMenu = false })
                            }
                        }
                    }
                    OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lecture Title") }, modifier = Modifier.fillMaxWidth().testTag("admin_lecture_title_input"))
                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("YouTube URL / Live Link") },
                        supportingText = {
                            if (youtubeUrl.isNotBlank()) {
                                Text(
                                    if (extractedId != null) "Valid YouTube ID: $extractedId" else "Could not detect standard YT ID (saved as custom URL)",
                                    color = if (extractedId != null) EmeraldNeon else SaffronGold
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_yt_url_input")
                    )
                    OutlinedTextField(value = pdfLink, onValueChange = { pdfLink = it }, label = { Text("Annotated PDF Link / Title") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = speedText, onValueChange = { speedText = it }, label = { Text("Default Speed") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = durationMin, onValueChange = { durationMin = it }, label = { Text("Duration (min)") }, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    LectureEntity(
                                        batchId = selectedBatchId,
                                        chapterName = chapter.ifBlank { "Special Session" },
                                        title = title,
                                        teacherName = batches.find { it.id == selectedBatchId }?.teacherName ?: "Faculty",
                                        videoUrl = youtubeUrl,
                                        youtubeId = extractedId.orEmpty(),
                                        pdfTitle = pdfLink.ifBlank { "Lecture_Notes.pdf" },
                                        pdfUrl = pdfLink.ifBlank { "local://notes.pdf" },
                                        defaultSpeed = speedText.toFloatOrNull()?.coerceIn(0.5f, 4.0f) ?: 1.0f,
                                        durationSec = (durationMin.toIntOrNull() ?: 45) * 60
                                    )
                                )
                                chapter = ""; title = ""; youtubeUrl = ""; pdfLink = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_lecture_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = Color(0xFF052E16)),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Save Lecture (Live Immediately)", fontWeight = FontWeight.Bold) }
                }
            }
        }
        items(lectures, key = { it.id }) { l ->
            GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(l.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${l.chapterName} • YT: ${l.youtubeId.ifBlank { "Custom" }}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                    IconButton(onClick = { onDelete(l) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Lecture", tint = RoseAlert) }
                }
            }
        }
    }
}

@Composable
private fun AdminAffairsQuestionsTab(
    affairs: List<CurrentAffairEntity>,
    questions: List<QuestionEntity>,
    onAddAffair: (CurrentAffairEntity) -> Unit,
    onDeleteAffair: (CurrentAffairEntity) -> Unit,
    onAddQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit
) {
    var headline by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add Daily Current Affair", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("1-line Summary") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (headline.isNotBlank()) {
                                onAddAffair(CurrentAffairEntity(headline = headline, date = "Today • Admin", category = "Rajasthan", summary = summary))
                                headline = ""; summary = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Publish Current Affair") }
                }
            }
        }
        item {
            GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add MCQ / OMR Question", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question Prompt") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("A", "B", "C", "D").forEachIndexed { idx, l ->
                            FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans: $l") })
                        }
                    }
                    OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (qText.isNotBlank() && optA.isNotBlank()) {
                                onAddQuestion(
                                    QuestionEntity(
                                        subjectTag = "Admin GK",
                                        examTag = "RAS/OMR",
                                        category = "OMR",
                                        questionText = qText,
                                        optionA = optA,
                                        optionB = optB.ifBlank { "Option B" },
                                        optionC = optC.ifBlank { "Option C" },
                                        optionD = optD.ifBlank { "Option D" },
                                        correctIndex = correctIdx,
                                        explanation = explanation
                                    )
                                )
                                qText = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Add Question to OMR Bank") }
                }
            }
        }
        items(affairs, key = { "ca_${it.id}" }) { a ->
            GlassCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(a.headline, fontFamily = DevanagariFontFamily, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteAffair(a) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = RoseAlert) }
                }
            }
        }
        items(questions.take(6), key = { "q_${it.id}" }) { q ->
            GlassCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(q.questionText, fontFamily = DevanagariFontFamily, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteQuestion(q) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = RoseAlert) }
                }
            }
        }
    }
}

@Composable
private fun AdminBackupTab(
    backupJson: String,
    onGetExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetDemo: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var importText by remember { mutableStateOf("") }

    val exportFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onGetExportJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray())
                }
            }
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                onImportJson(reader.readText())
            }
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { exportFileLauncher.launch("superedu_backup.json") }, modifier = Modifier.weight(1f)) {
                    Text("Export .json")
                }
                FilledTonalButton(onClick = { importFileLauncher.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.weight(1f)) {
                    Text("Import .json")
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val json = onGetExportJson()
                            clipboard.setText(AnnotatedString(json))
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(share, "Share Backup JSON"))
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Copy / Share") }
                OutlinedButton(
                    onClick = onResetDemo,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseAlert),
                    border = BorderStroke(1.dp, RoseAlert),
                    modifier = Modifier.weight(1f)
                ) { Text("Reset Demo") }
            }
        }
        item {
            GlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Paste JSON Backup to Restore", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = importText, onValueChange = { importText = it }, minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { if (importText.isNotBlank()) { onImportJson(importText); importText = "" } }, modifier = Modifier.fillMaxWidth()) {
                        Text("Restore from Pasted JSON")
                    }
                }
            }
        }
        item {
            GlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Live Room Database JSON Preview", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ElectricCyan)
                    Text(
                        text = backupJson.take(1800) + if (backupJson.length > 1800) "\n... (truncated preview)" else "",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = LocalSuperEduColors.current.subtleText
                    )
                }
            }
        }
    }
}
