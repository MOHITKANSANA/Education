package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ai.MainsPaperQuestion
import com.example.data.local.MainsScorecardEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.SmartImage
import com.example.ui.theme.*
import com.example.viewmodel.MainsEvalUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainsEvaluationScreen(
    evalState: MainsEvalUiState,
    generatedPaper: MainsPaperQuestion?,
    isGeneratingPaper: Boolean,
    scorecards: List<MainsScorecardEntity>,
    onBack: () -> Unit,
    onGeneratePaper: (String, Int) -> Unit,
    onEvaluate: (String, Int, Bitmap?, String) -> Unit,
    onResetEval: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val ext = LocalSuperEduColors.current
    var topicInput by remember { mutableStateOf("Rajasthan Geography & Solar Energy") }
    var maxMarks by remember { mutableIntStateOf(10) }
    var questionText by remember { mutableStateOf("राजस्थान की भौगोलिक स्थिति का आर्थिक एवं ऊर्जा विकास में महत्व लिखें। (10 Marks)") }
    var typedAnswer by remember { mutableStateOf("") }
    var answerBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var permissionMsg by remember { mutableStateOf<String?>(null) }
    var tabIndex by remember { mutableIntStateOf(0) } // 0=Red-Pen Check, 1=My Scorecards

    LaunchedEffect(generatedPaper) {
        if (generatedPaper != null) {
            questionText = "${generatedPaper.questionPrompt} (${generatedPaper.wordLimit})"
            maxMarks = generatedPaper.maxMarks
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) answerBitmap = bmp
    }

    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) cameraLauncher.launch(null)
        else permissionMsg = "Camera denied — pick your answer sheet photo from Gallery!"
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching {
                answerBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
                        decoder.isMutableRequired = false
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    if (ext.isDark) listOf(Color(0xFF1A0918), Color(0xFF0A0F1D))
                    else listOf(Color(0xFFFFF1F2), Color(0xFFF8FAFC))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Royal Maroon Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFF9D174D), Color(0xFFB45309))))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("mains_eval_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("RAS Mains Red-Pen Checker", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("Gemini checks your copy with Red Pen & syncs Scorecard!", color = WarmGold, fontSize = 11.sp)
            }
            Surface(shape = RoundedCornerShape(50), color = Color.Black.copy(alpha = 0.28f)) {
                Text(
                    "${scorecards.size} Checked",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        TabRow(selectedTabIndex = tabIndex) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Check Answer Copy", fontWeight = FontWeight.Bold) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("My Scorecards (${scorecards.size})", fontWeight = FontWeight.Bold) })
        }

        if (tabIndex == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Step 1: Optional Gemini RAS Paper Generator
                item {
                    GlassCard(cornerRadius = 18.dp, borderColor = SaffronGold.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(18.dp))
                                Text("Step 1: Generate RAS Mains Question Paper", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            OutlinedTextField(
                                value = topicInput,
                                onValueChange = { topicInput = it },
                                label = { Text("Topic (e.g. Panchayati Raj, IGNP, Maratha, Ethics)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                listOf(2, 5, 10).forEach { m ->
                                    FilterChip(
                                        selected = maxMarks == m,
                                        onClick = { maxMarks = m },
                                        label = { Text("$m Marks", fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SaffronGold,
                                            selectedLabelColor = Color(0xFF1A0918)
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Button(
                                    onClick = { onGeneratePaper(topicInput, maxMarks) },
                                    enabled = !isGeneratingPaper && topicInput.isNotBlank(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("generate_mains_paper_btn")
                                ) {
                                    Text(if (isGeneratingPaper) "Creating..." else "Make Paper", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            generatedPaper?.rubricPoints?.takeIf { it.isNotEmpty() }?.let { rubrics ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ElectricCyan.copy(alpha = 0.12f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("Examiner Rubric Hints:", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                        rubrics.forEach { Text("• $it", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground) }
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 2: Question + Upload Copy Photo
                item {
                    GlassCard(cornerRadius = 18.dp, borderColor = RoseAlert.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Step 2: Upload Your Answer Sheet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = questionText,
                                onValueChange = { questionText = it },
                                label = { Text("Mains Question") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                FilledTonalButton(
                                    onClick = {
                                        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                        if (ok) cameraLauncher.launch(null) else camPermLauncher.launch(Manifest.permission.CAMERA)
                                    },
                                    modifier = Modifier.weight(1f).testTag("mains_camera_btn")
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Click Copy Photo", fontSize = 12.sp)
                                }
                                FilledTonalButton(
                                    onClick = { galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f).testTag("mains_gallery_btn")
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Upload Gallery", fontSize = 12.sp)
                                }
                            }
                            if (permissionMsg != null) {
                                Text(permissionMsg.orEmpty(), fontSize = 11.sp, color = SaffronGold)
                            }
                            if (answerBitmap != null) {
                                Box(modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp))) {
                                    Image(
                                        bitmap = answerBitmap!!.asImageBitmap(),
                                        contentDescription = "Uploaded Answer Copy",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    IconButton(
                                        onClick = { answerBitmap = null },
                                        modifier = Modifier.align(Alignment.TopEnd).background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove Photo", tint = Color.White)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = typedAnswer,
                                onValueChange = { typedAnswer = it },
                                label = { Text("Or type your answer here (optional if photo uploaded)") },
                                minLines = 2,
                                maxLines = 6,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { onEvaluate(questionText, maxMarks, answerBitmap, typedAnswer) },
                                enabled = (answerBitmap != null || typedAnswer.isNotBlank()) && evalState !is MainsEvalUiState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("mains_check_redpen_btn")
                            ) {
                                if (evalState is MainsEvalUiState.Loading) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp, color = Color.White)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Checking with Gemini Red Pen...", color = Color.White, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Filled.Edit, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Check Copy with Red Pen & Get Marks", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }

                // Result Red-Pen Marked Sheet!
                when (evalState) {
                    MainsEvalUiState.Idle -> {}
                    MainsEvalUiState.Loading -> {}
                    is MainsEvalUiState.Error -> {
                        item {
                            GlassCard(cornerRadius = 16.dp, borderColor = RoseAlert, modifier = Modifier.fillMaxWidth()) {
                                Text(evalState.message, color = RoseAlert, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                    is MainsEvalUiState.Success -> {
                        val card = evalState.scorecard
                        item {
                            GlassCard(cornerRadius = 22.dp, borderColor = Color(0xFFDC2626), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("RED-PEN RESULT SAVED ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldNeon)
                                            Text("Examiner Scorecard", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Surface(shape = CircleShape, color = Color(0xFFDC2626)) {
                                            Text(
                                                "${if (card.marksAwarded % 1f == 0f) card.marksAwarded.toInt() else String.format("%.1f", card.marksAwarded)}/${card.maxMarks.toInt()}",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            )
                                        }
                                    }

                                    if (card.markedImageDataUri.isNotBlank()) {
                                        SmartImage(
                                            model = card.markedImageDataUri,
                                            contentDescription = "Red-Pen Checked Answer Sheet",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(340.dp)
                                                .clip(RoundedCornerShape(16.dp)),
                                            contentScale = ContentScale.Fit
                                        )
                                    }

                                    Surface(shape = RoundedCornerShape(12.dp), color = SaffronGold.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            "Examiner Remark (${card.gradeLabel}): ${card.overallRemark}",
                                            fontFamily = DevanagariFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                    Text("✓ Strengths: ${card.strengths}", fontFamily = DevanagariFontFamily, fontSize = 12.sp, color = EmeraldNeon)
                                    Text("▲ Improvements: ${card.improvements}", fontFamily = DevanagariFontFamily, fontSize = 12.sp, color = RoseAlert)
                                    if (card.modelAnswer.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(12.dp), color = ElectricCyan.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("Topper Model Answer:", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                                Text(card.modelAnswer, fontFamily = DevanagariFontFamily, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                    TextButton(onClick = { onResetEval(); answerBitmap = null; typedAnswer = "" }) {
                                        Text("Evaluate Another Copy")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (scorecards.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(36.dp), contentAlignment = Alignment.Center) {
                            Text("No checked answer sheets yet. Upload one in the first tab!", color = ext.subtleText)
                        }
                    }
                } else {
                    items(scorecards, key = { it.id }) { card ->
                        ScorecardSlideCard(card = card, timestamp = fmt.format(Date(card.createdAt)))
                    }
                }
            }
        }
    }
}

@Composable
fun ScorecardSlideCard(card: MainsScorecardEntity, timestamp: String) {
    val pct = (card.marksAwarded / card.maxMarks.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val grad = when {
        pct >= 0.75f -> listOf(Color(0xFF065F46), Color(0xFF0891B2))
        pct >= 0.50f -> listOf(Color(0xFF7C2D12), Color(0xFFB45309))
        else -> listOf(Color(0xFF7F1D1D), Color(0xFF9D174D))
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(grad))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(card.studentName.ifBlank { "Student" }, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("${card.gradeLabel} • $timestamp", color = WarmGold, fontSize = 11.sp)
                }
                Surface(shape = CircleShape, color = Color.White) {
                    Text(
                        "${if (card.marksAwarded % 1f == 0f) card.marksAwarded.toInt() else String.format("%.1f", card.marksAwarded)}/${card.maxMarks.toInt()}",
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
            Text(card.questionPrompt, fontFamily = DevanagariFontFamily, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2)
            if (card.markedImageDataUri.isNotBlank()) {
                SmartImage(
                    model = card.markedImageDataUri,
                    contentDescription = "Checked copy",
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Text(card.overallRemark, fontFamily = DevanagariFontFamily, color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp)
        }
    }
}
