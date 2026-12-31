package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.ui.components.GlassCard
import com.example.ui.components.SmartImage
import com.example.ui.theme.*
import com.example.util.ImageDataUtils

/**
 * Modular Admin Panel tabs:
 * 1. Test Series Manager (Series w/ Photo Picker + Tests + Questions via Manual Form & JSON Bulk Import!)
 * 2. Course Doubts Manager (Teacher replies per course!)
 * 3. Enrolled Students Block/Unblock Section (reusable inside Courses tab!)
 */
@Composable
fun AdminTestSeriesTab(
    batches: List<BatchEntity>,
    testSeriesList: List<TestSeriesEntity>,
    seriesTestsList: List<SeriesTestEntity>,
    seriesQuestionsList: List<SeriesQuestionEntity>,
    onSaveSeries: (TestSeriesEntity) -> Unit,
    onDeleteSeries: (TestSeriesEntity) -> Unit,
    onSaveTest: (SeriesTestEntity) -> Unit,
    onDeleteTest: (SeriesTestEntity) -> Unit,
    onSaveQuestion: (SeriesQuestionEntity) -> Unit,
    onDeleteQuestion: (SeriesQuestionEntity) -> Unit,
    onBulkImportJson: (String, String, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var section by remember { mutableIntStateOf(0) } // 0=Series, 1=Tests, 2=Questions

    // Series form
    var sEditingCloudId by remember { mutableStateOf("") }
    var sEditingId by remember { mutableLongStateOf(0L) }
    var sTitle by remember { mutableStateOf("") }
    var sExam by remember { mutableStateOf("RPSC RAS") }
    var sDesc by remember { mutableStateOf("") }
    var sImageUrl by remember { mutableStateOf("") }
    var sBatchCloudId by remember { mutableStateOf("") }
    var sBatchMenu by remember { mutableStateOf(false) }

    val seriesPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) ImageDataUtils.uriToCompactDataUri(context, uri)?.let { sImageUrl = it }
    }

    // Test form
    var selectedSeries by remember(testSeriesList) { mutableStateOf(testSeriesList.firstOrNull()) }
    var showSeriesMenu by remember { mutableStateOf(false) }
    var tTitle by remember { mutableStateOf("") }
    var tDurationMin by remember { mutableStateOf("30") }
    var tMarksPos by remember { mutableStateOf("2.0") }
    var tMarksNeg by remember { mutableStateOf("0.66") }
    var tBatchCloudId by remember { mutableStateOf("") }
    var tBatchMenu by remember { mutableStateOf(false) }

    // Question form (Manual + JSON!)
    var selectedTest by remember(seriesTestsList) { mutableStateOf(seriesTestsList.firstOrNull()) }
    var showTestMenu by remember { mutableStateOf(false) }
    var useJsonMode by remember { mutableStateOf(false) }
    var jsonInput by remember { mutableStateOf("") }
    var jsonStatus by remember { mutableStateOf<String?>(null) }

    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var exp by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Series (${testSeriesList.size})", "Tests (${seriesTestsList.size})", "Questions (${seriesQuestionsList.size})").forEachIndexed { idx, label ->
                FilterChip(
                    selected = section == idx,
                    onClick = { section = idx },
                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (section) {
            0 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    GlassCard(cornerRadius = 18.dp, borderColor = SaffronGold.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (sEditingId > 0L) "Edit Test Series" else "Create Test Series (Firestore Image)", fontWeight = FontWeight.Bold, color = SaffronGold)
                            OutlinedTextField(value = sTitle, onValueChange = { sTitle = it }, label = { Text("Series Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = sExam, onValueChange = { sExam = it }, label = { Text("Exam Tag (RAS / Sainik / RIMC)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = sDesc, onValueChange = { sDesc = it }, label = { Text("Short Description") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                            Box {
                                OutlinedButton(onClick = { sBatchMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(batches.find { it.cloudId == sBatchCloudId }?.title ?: "Linked Course: Open / Free")
                                }
                                DropdownMenu(expanded = sBatchMenu, onDismissRequest = { sBatchMenu = false }) {
                                    DropdownMenuItem(text = { Text("Open / Free") }, onClick = { sBatchCloudId = ""; sBatchMenu = false })
                                    batches.forEach { b ->
                                        DropdownMenuItem(text = { Text(b.title) }, onClick = { sBatchCloudId = b.cloudId; sBatchMenu = false })
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = { seriesPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (sImageUrl.isNotBlank()) "Image Ready ✓" else "Upload Series Image", fontSize = 12.sp)
                                }
                                if (sImageUrl.isNotBlank()) {
                                    OutlinedButton(onClick = { sImageUrl = "" }) { Text("Clear") }
                                }
                            }
                            if (sImageUrl.isNotBlank()) {
                                SmartImage(
                                    model = sImageUrl,
                                    contentDescription = "Series preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Button(
                                onClick = {
                                    if (sTitle.isNotBlank()) {
                                        onSaveSeries(
                                            TestSeriesEntity(
                                                id = sEditingId,
                                                cloudId = sEditingCloudId,
                                                title = sTitle.trim(),
                                                examTag = sExam.ifBlank { "RPSC RAS" },
                                                description = sDesc.trim(),
                                                imageUrl = sImageUrl,
                                                linkedBatchCloudId = sBatchCloudId,
                                                published = true
                                            )
                                        )
                                        sEditingId = 0L; sEditingCloudId = ""; sTitle = ""; sDesc = ""; sImageUrl = ""; sBatchCloudId = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (sEditingId > 0L) "Update Series" else "Publish Test Series") }
                        }
                    }
                }
                items(testSeriesList, key = { it.cloudId.ifBlank { "ts_${it.id}" } }) { s ->
                    GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (s.imageUrl.isNotBlank()) {
                                SmartImage(model = s.imageUrl, contentDescription = s.title, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                Text(s.examTag, fontSize = 11.sp, color = ElectricCyan)
                            }
                            IconButton(onClick = {
                                sEditingId = s.id; sEditingCloudId = s.cloudId; sTitle = s.title; sExam = s.examTag; sDesc = s.description; sImageUrl = s.imageUrl; sBatchCloudId = s.linkedBatchCloudId
                            }) { Icon(Icons.Filled.Edit, null, tint = SaffronGold) }
                            IconButton(onClick = { onDeleteSeries(s) }) { Icon(Icons.Filled.DeleteOutline, null, tint = RoseAlert) }
                        }
                    }
                }
            }

            1 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    GlassCard(cornerRadius = 18.dp, borderColor = ElectricCyan.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Add Test Inside Series or Course", fontWeight = FontWeight.Bold, color = ElectricCyan)
                            Box {
                                OutlinedButton(onClick = { showSeriesMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Series: ${selectedSeries?.title ?: "None (Pick/Create)"}")
                                }
                                DropdownMenu(expanded = showSeriesMenu, onDismissRequest = { showSeriesMenu = false }) {
                                    testSeriesList.forEach { s ->
                                        DropdownMenuItem(text = { Text(s.title) }, onClick = { selectedSeries = s; showSeriesMenu = false })
                                    }
                                }
                            }
                            Box {
                                OutlinedButton(onClick = { tBatchMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Also Show in Course: ${batches.find { it.cloudId == tBatchCloudId }?.title ?: "None"}")
                                }
                                DropdownMenu(expanded = tBatchMenu, onDismissRequest = { tBatchMenu = false }) {
                                    DropdownMenuItem(text = { Text("None") }, onClick = { tBatchCloudId = ""; tBatchMenu = false })
                                    batches.forEach { b ->
                                        DropdownMenuItem(text = { Text(b.title) }, onClick = { tBatchCloudId = b.cloudId; tBatchMenu = false })
                                    }
                                }
                            }
                            OutlinedTextField(value = tTitle, onValueChange = { tTitle = it }, label = { Text("Test Title (e.g., Mock Test #1)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = tDurationMin, onValueChange = { tDurationMin = it.filter { c -> c.isDigit() } }, label = { Text("Min") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = tMarksPos, onValueChange = { tMarksPos = it }, label = { Text("+Marks") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = tMarksNeg, onValueChange = { tMarksNeg = it }, label = { Text("-Neg") }, modifier = Modifier.weight(1f))
                            }
                            Button(
                                onClick = {
                                    if (tTitle.isNotBlank()) {
                                        onSaveTest(
                                            SeriesTestEntity(
                                                seriesCloudId = selectedSeries?.cloudId.orEmpty(),
                                                linkedBatchCloudId = tBatchCloudId,
                                                title = tTitle.trim(),
                                                durationMin = tDurationMin.toIntOrNull() ?: 30,
                                                marksPerCorrect = tMarksPos.toFloatOrNull() ?: 2f,
                                                negativeMarks = tMarksNeg.toFloatOrNull() ?: 0.66f,
                                                published = true
                                            )
                                        )
                                        tTitle = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Create Test") }
                        }
                    }
                }
                items(seriesTestsList, key = { it.cloudId.ifBlank { "st_${it.id}" } }) { t ->
                    GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                val qCount = seriesQuestionsList.count { it.testCloudId == t.cloudId }
                                Text("${t.durationMin} min • +${t.marksPerCorrect}/-${t.negativeMarks} • $qCount Qs", fontSize = 11.sp, color = ElectricCyan)
                            }
                            IconButton(onClick = { onDeleteTest(t) }) { Icon(Icons.Filled.DeleteOutline, null, tint = RoseAlert) }
                        }
                    }
                }
            }

            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    GlassCard(cornerRadius = 18.dp, borderColor = EmeraldNeon.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box {
                                OutlinedButton(onClick = { showTestMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Target Test: ${selectedTest?.title ?: "Select a Test"}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                DropdownMenu(expanded = showTestMenu, onDismissRequest = { showTestMenu = false }) {
                                    seriesTestsList.forEach { t ->
                                        DropdownMenuItem(text = { Text(t.title) }, onClick = { selectedTest = t; showTestMenu = false })
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = !useJsonMode, onClick = { useJsonMode = false }, label = { Text("Manual Form") })
                                FilterChip(selected = useJsonMode, onClick = { useJsonMode = true }, label = { Text("JSON Bulk Import") })
                            }
                            if (useJsonMode) {
                                Text(
                                    text = """Format: [{"question":"...","options":["A","B","C","D"],"correctIndex":0,"explanation":"..."}]""",
                                    fontSize = 10.sp,
                                    color = ElectricCyan
                                )
                                OutlinedTextField(
                                    value = jsonInput,
                                    onValueChange = { jsonInput = it },
                                    label = { Text("Paste JSON Array of Questions") },
                                    minLines = 5,
                                    maxLines = 10,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (!jsonStatus.isNullOrBlank()) {
                                    Text(jsonStatus.orEmpty(), fontSize = 12.sp, color = if (jsonStatus!!.startsWith("✓")) EmeraldNeon else RoseAlert, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        val tc = selectedTest?.cloudId.orEmpty()
                                        if (tc.isNotBlank() && jsonInput.isNotBlank()) {
                                            onBulkImportJson(tc, jsonInput) { msg ->
                                                jsonStatus = msg
                                                if (msg.startsWith("✓")) jsonInput = ""
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = Color(0xFF052E16)),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Import JSON Questions", fontWeight = FontWeight.ExtraBold) }
                            } else {
                                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question Prompt") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("A") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("B") }, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("C") }, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("D") }, modifier = Modifier.weight(1f))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("A", "B", "C", "D").forEachIndexed { idx, l ->
                                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans $l") })
                                    }
                                }
                                OutlinedTextField(value = exp, onValueChange = { exp = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        val tc = selectedTest?.cloudId.orEmpty()
                                        if (tc.isNotBlank() && qText.isNotBlank() && optA.isNotBlank()) {
                                            onSaveQuestion(
                                                SeriesQuestionEntity(
                                                    testCloudId = tc,
                                                    questionText = qText.trim(),
                                                    optionA = optA.trim(),
                                                    optionB = optB.ifBlank { "Option B" },
                                                    optionC = optC.ifBlank { "Option C" },
                                                    optionD = optD.ifBlank { "Option D" },
                                                    correctIndex = correctIdx,
                                                    explanation = exp.trim()
                                                )
                                            )
                                            qText = ""; optA = ""; optB = ""; optC = ""; optD = ""; exp = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Add Question") }
                            }
                        }
                    }
                }
                val activeQs = seriesQuestionsList.filter { selectedTest == null || it.testCloudId == selectedTest?.cloudId }
                items(activeQs, key = { it.cloudId.ifBlank { "sq_${it.id}" } }) { q ->
                    GlassCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(q.questionText, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Text("Ans: ${listOf("A", "B", "C", "D").getOrElse(q.correctIndex) { "A" }}", fontSize = 10.sp, color = EmeraldNeon)
                            }
                            IconButton(onClick = { onDeleteQuestion(q) }) { Icon(Icons.Filled.DeleteOutline, null, tint = RoseAlert) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCourseDoubtsTab(
    batches: List<BatchEntity>,
    doubts: List<CourseDoubtEntity>,
    onReplyDoubt: (String, String) -> Unit
) {
    var replyText by remember { mutableStateOf("") }
    var targetBatchCloudId by remember(batches) { mutableStateOf(batches.firstOrNull()?.cloudId.orEmpty()) }
    var showMenu by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box {
            OutlinedButton(onClick = { showMenu = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Course: ${batches.find { it.cloudId == targetBatchCloudId }?.title ?: "All Courses"}")
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                batches.forEach { b ->
                    DropdownMenuItem(text = { Text(b.title) }, onClick = { targetBatchCloudId = b.cloudId; showMenu = false })
                }
            }
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val filtered = doubts.filter { targetBatchCloudId.isBlank() || it.batchCloudId == targetBatchCloudId }
            if (filtered.isEmpty()) {
                item { Text("No student doubts yet for this course.", color = LocalSuperEduColors.current.subtleText) }
            }
            items(filtered, key = { it.cloudId.ifBlank { "cd_${it.id}" } }) { d ->
                GlassCard(
                    cornerRadius = 14.dp,
                    borderColor = if (d.isTeacher) SaffronGold.copy(alpha = 0.7f) else ElectricCyan.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (d.isTeacher) "TEACHER / ADMIN" else d.senderName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (d.isTeacher) SaffronGold else ElectricCyan
                        )
                        Text(d.message, fontSize = 13.sp)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = replyText,
                onValueChange = { replyText = it },
                placeholder = { Text("Reply as Teacher / Admin...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (replyText.isNotBlank() && targetBatchCloudId.isNotBlank()) {
                        onReplyDoubt(targetBatchCloudId, replyText.trim())
                        replyText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200)),
                modifier = Modifier.height(50.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Reply")
            }
        }
    }
}
