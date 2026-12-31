package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.cloud.CloudChatMessage
import com.example.data.cloud.CloudMainsScorecard
import com.example.data.cloud.CloudUserProfile
import com.example.data.local.*
import com.example.ui.components.GlassCard
import com.example.ui.components.SmartImage
import com.example.ui.theme.*
import com.example.util.GoogleDriveUtils
import com.example.util.ImageDataUtils
import com.example.util.YouTubeUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPanelScreen(
    users: List<UserProfileEntity>,
    cloudUsers: List<CloudUserProfile> = emptyList(),
    batches: List<BatchEntity>,
    lectures: List<LectureEntity>,
    omrTests: List<OmrTestEntity>,
    currentAffairs: List<CurrentAffairEntity>,
    questions: List<QuestionEntity>,
    notifications: List<NotificationEntity> = emptyList(),
    rajasthanSlides: List<RajasthanSlideEntity> = emptyList(),
    adminScorecards: List<CloudMainsScorecard> = emptyList(),
    localScorecards: List<MainsScorecardEntity> = emptyList(),
    cloudChatMessages: List<CloudChatMessage> = emptyList(),
    localChatMessages: List<ChatMessageEntity> = emptyList(),
    pdfCount: Int,
    backupJson: String,
    onBack: () -> Unit,
    onSaveBatch: (BatchEntity) -> Unit,
    onDeleteBatch: (BatchEntity) -> Unit,
    onSaveLecture: (LectureEntity) -> Unit,
    onDeleteLecture: (LectureEntity) -> Unit,
    onSaveOmrTest: (OmrTestEntity) -> Unit,
    onDeleteOmrTest: (OmrTestEntity) -> Unit,
    onSaveAffair: (CurrentAffairEntity) -> Unit,
    onDeleteAffair: (CurrentAffairEntity) -> Unit,
    onSaveQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit,
    onSaveRajSlide: (RajasthanSlideEntity) -> Unit = {},
    onDeleteRajSlide: (RajasthanSlideEntity) -> Unit = {},
    onRestore50Slides: () -> Unit = {},
    onDeleteScorecard: (String, MainsScorecardEntity?) -> Unit = { _, _ -> },
    onSendBroadcast: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteNotification: (NotificationEntity) -> Unit = {},
    onDeleteCloudChat: (CloudChatMessage) -> Unit = {},
    onDeleteLocalChat: (ChatMessageEntity) -> Unit = {},
    onDeleteUser: (UserProfileEntity) -> Unit,
    onRefreshBackup: () -> Unit,
    onGetExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetData: () -> Unit,
    enrollments: List<CourseEnrollmentEntity> = emptyList(),
    courseDoubts: List<CourseDoubtEntity> = emptyList(),
    testSeriesList: List<TestSeriesEntity> = emptyList(),
    seriesTestsList: List<SeriesTestEntity> = emptyList(),
    seriesQuestionsList: List<SeriesQuestionEntity> = emptyList(),
    onToggleBlockEnrollment: (CourseEnrollmentEntity, Boolean) -> Unit = { _, _ -> },
    onReplyCourseDoubt: (String, String) -> Unit = { _, _ -> },
    onSaveTestSeries: (TestSeriesEntity) -> Unit = {},
    onDeleteTestSeries: (TestSeriesEntity) -> Unit = {},
    onSaveSeriesTest: (SeriesTestEntity) -> Unit = {},
    onDeleteSeriesTest: (SeriesTestEntity) -> Unit = {},
    onSaveSeriesQuestion: (SeriesQuestionEntity) -> Unit = {},
    onDeleteSeriesQuestion: (SeriesQuestionEntity) -> Unit = {},
    onBulkImportQuestionsJson: (String, String, (String) -> Unit) -> Unit = { _, _, _ -> },
    onSyncAll50Slides: () -> Unit = {},
    isCloudAdminSignedIn: Boolean = true,
    onOpenGalleryVideoTrial: () -> Unit = {}
) {
    BackHandler { onBack() }

    var unlocked by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) }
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
                    Text("SUPER RAS RAJASTHAN CMS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(
                        if (unlocked) "Full CRUD Unlocked • Room + Cloud Sync" else "Protected • Enter Admin Password",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) EmeraldNeon else SaffronGold
                    )
                }
            }
            if (unlocked) {
                IconButton(onClick = { unlocked = false; passwordInput = "" }) {
                    Icon(Icons.Filled.Lock, contentDescription = "Lock Admin Panel", tint = SaffronGold)
                }
            }
        }

        if (!unlocked) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(74.dp).clip(CircleShape).background(Brush.linearGradient(listOf(SaffronGold, AmberFire))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Admin CMS Login", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("Enter your admin password to unlock", style = MaterialTheme.typography.bodySmall, color = ext.subtleText)
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it; passwordError = false },
                    label = { Text("Admin Password") },
                    leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null, tint = SaffronGold) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Show/Hide Password"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = passwordError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp).testTag("admin_password_input")
                )
                if (passwordError) {
                    Text(
                        "Incorrect password. Please try again.",
                        color = RoseAlert,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (passwordInput.trim() == "Learnx27") {
                            unlocked = true
                            passwordError = false
                        } else {
                            passwordError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp).height(50.dp).testTag("admin_unlock_btn")
                ) {
                    Icon(Icons.Filled.LockOpen, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Unlock Admin Panel", fontWeight = FontWeight.ExtraBold)
                }
            }
        } else {
            if (!isCloudAdminSignedIn) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SaffronGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("admin_test_mode_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CloudOff, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(18.dp))
                        Text(
                            "Test Mode (Local Only): Push notifications, slide photos, courses & content sabhi phones par bhejne ke liye Google Admin (mohitkansana82@gmail.com) se sign in karein.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
            val totalStudents = if (cloudUsers.isNotEmpty()) cloudUsers.size else users.size
            val totalChats = if (cloudChatMessages.isNotEmpty()) cloudChatMessages.size else localChatMessages.size
            val totalScorecards = if (adminScorecards.isNotEmpty()) adminScorecards.size else localScorecards.size
            ScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 12.dp) {
                listOf(
                    "Overview",
                    "Courses (${batches.size})",
                    "+ Content (${lectures.size})",
                    "Test Series (${testSeriesList.size})",
                    "Course Doubts (${courseDoubts.size})",
                    "Raj Slides (${rajasthanSlides.size})",
                    "Scorecards ($totalScorecards)",
                    "Students ($totalStudents)",
                    "Online OMR",
                    "CA & MCQs",
                    "Broadcast (${notifications.size})",
                    "Chat ($totalChats)",
                    "DB Backup"
                ).forEachIndexed { idx, label ->
                    Tab(selected = activeTab == idx, onClick = {
                        activeTab = idx
                        if (idx == 12) onRefreshBackup()
                    }, text = { Text(label, fontWeight = FontWeight.SemiBold) })
                }
            }

            when (activeTab) {
                0 -> AdminOverviewTab(totalStudents, batches.size, lectures.size, pdfCount, questions.size, lectures.count { it.isCompleted }, onOpenGalleryVideoTrial)
                1 -> AdminBatchesTab(batches, enrollments, onSaveBatch, onDeleteBatch, onToggleBlockEnrollment)
                2 -> AdminLecturesTab(batches, lectures, onSaveLecture, onDeleteLecture)
                3 -> AdminTestSeriesTab(
                    batches = batches,
                    testSeriesList = testSeriesList,
                    seriesTestsList = seriesTestsList,
                    seriesQuestionsList = seriesQuestionsList,
                    onSaveSeries = onSaveTestSeries,
                    onDeleteSeries = onDeleteTestSeries,
                    onSaveTest = onSaveSeriesTest,
                    onDeleteTest = onDeleteSeriesTest,
                    onSaveQuestion = onSaveSeriesQuestion,
                    onDeleteQuestion = onDeleteSeriesQuestion,
                    onBulkImportJson = onBulkImportQuestionsJson
                )
                4 -> AdminCourseDoubtsTab(batches, courseDoubts, onReplyCourseDoubt)
                5 -> AdminRajSlidesTab(rajasthanSlides, onSaveRajSlide, onDeleteRajSlide, onRestore50Slides, onSyncAll50Slides)
                6 -> AdminScorecardsTab(adminScorecards, localScorecards, onDeleteScorecard)
                7 -> AdminStudentsTab(cloudUsers, users, onDeleteUser)
                8 -> AdminOnlineOmrTab(omrTests, onSaveOmrTest, onDeleteOmrTest)
                9 -> AdminAffairsQuestionsTab(currentAffairs, questions, onSaveAffair, onDeleteAffair, onSaveQuestion, onDeleteQuestion)
                10 -> AdminBroadcastTab(notifications, onSendBroadcast, onDeleteNotification)
                11 -> AdminChatModerationTab(cloudChatMessages, localChatMessages, onDeleteCloudChat, onDeleteLocalChat)
                else -> AdminBackupTab(backupJson, onGetExportJson, onImportJson, onResetData)
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    userCount: Int,
    batchCount: Int,
    lectureCount: Int,
    pdfCount: Int,
    quizCount: Int,
    completedCount: Int,
    onOpenGalleryVideoTrial: () -> Unit
) {
    val stats = listOf(
        Triple("Local Students", "$userCount", ElectricCyan to RoyalBlue),
        Triple("Total Batches", "$batchCount", RoyalBlue to DeepIndigo),
        Triple("Lectures / YT", "$lectureCount", RoseAlert to AmberFire),
        Triple("PDF Notes", "$pdfCount", EmeraldNeon to TealGlow),
        Triple("MCQs / OMR", "$quizCount", CyberViolet to MagentaPulse),
        Triple("Completed Classes", "$completedCount", SaffronGold to AmberFire)
    )
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenGalleryVideoTrial)
                    .testTag("admin_open_gallery_video_trial_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0E7490), Color(0xFF4C1D95), Color(0xFFBE185D))))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Gallery Video Player (Admin Trial)", fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp, color = Color.White)
                        Text("Pick video from gallery • Watermark-free • Up to 4x speed", fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.White)
                }
            }
        }
        items(stats.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { (label, value, colors) ->
                    Surface(
                        modifier = Modifier.weight(1f).height(106.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(colors.first, colors.second))).padding(16.dp)) {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.9f))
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
private fun AdminStudentsTab(
    cloudUsers: List<CloudUserProfile>,
    users: List<UserProfileEntity>,
    onDeleteUser: (UserProfileEntity) -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val ext = LocalSuperEduColors.current
    val enrolledCount = cloudUsers.count { it.enrolledBatchIdsCsv.isNotBlank() }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            GlassCard(cornerRadius = 16.dp, borderColor = ElectricCyan.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Google Cloud Students", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${cloudUsers.size} synced • $enrolledCount enrolled • ${cloudUsers.size - enrolledCount} not enrolled", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                    Surface(shape = RoundedCornerShape(50), color = EmeraldNeon.copy(alpha = 0.2f)) {
                        Text("LIVE", style = MaterialTheme.typography.labelSmall, color = EmeraldNeon, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
        }

        if (cloudUsers.isNotEmpty()) {
            items(cloudUsers, key = { "cloud_${it.userId.ifBlank { it.id }}" }) { cu ->
                val enrolledList = cu.enrolledBatchIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val streams = cu.selectedExamsCsv.ifBlank { cu.selectedExamId }.uppercase().replace(",", ", ")
                GlassCard(
                    cornerRadius = 16.dp,
                    borderColor = if (enrolledList.isNotEmpty()) EmeraldNeon.copy(alpha = 0.55f) else ext.glassBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = cu.photoUrl?.takeIf { it.isNotBlank() } ?: R.drawable.img_student_avatar,
                            contentDescription = cu.displayName,
                            error = painterResource(R.drawable.img_student_avatar),
                            placeholder = painterResource(R.drawable.img_student_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(48.dp).clip(CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cu.displayName.ifBlank { "Student" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (enrolledList.isNotEmpty()) EmeraldNeon.copy(alpha = 0.2f) else RoseAlert.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        if (enrolledList.isNotEmpty()) "Enrolled (${enrolledList.size})" else "Not Enrolled",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (enrolledList.isNotEmpty()) EmeraldNeon else RoseAlert,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (!cu.email.isNullOrBlank()) {
                                Text(cu.email, style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                            }
                            Text("Streams: $streams • XP: ${cu.xpPoints} • Streak: ${cu.streakDays}d", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }
                }
            }
        } else if (users.isEmpty()) {
            item { Text("No students synced yet. Sign in with Google as a student to appear here.", color = ext.subtleText) }
        }

        if (users.isNotEmpty()) {
            item {
                Text("Local Device Profiles", style = MaterialTheme.typography.labelLarge, color = ext.subtleText, modifier = Modifier.padding(top = 6.dp))
            }
            items(users, key = { it.id }) { u ->
                GlassCard(cornerRadius = 16.dp, borderColor = if (u.isLoggedIn) EmeraldNeon.copy(alpha = 0.55f) else ext.glassBorder, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(u.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (u.isLoggedIn) {
                                    Surface(shape = RoundedCornerShape(50), color = EmeraldNeon.copy(alpha = 0.2f)) {
                                        Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = EmeraldNeon, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text("+91 ${u.mobileNumber} • Target: ${u.selectedExamId.uppercase()}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                            Text("Joined: ${formatter.format(Date(u.joinedAt))}", style = MaterialTheme.typography.labelSmall, color = ext.subtleText)
                        }
                        IconButton(onClick = { onDeleteUser(u) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove student", tint = RoseAlert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBatchesTab(
    batches: List<BatchEntity>,
    enrollments: List<CourseEnrollmentEntity>,
    onSave: (BatchEntity) -> Unit,
    onDelete: (BatchEntity) -> Unit,
    onToggleBlock: (CourseEnrollmentEntity, Boolean) -> Unit
) {
    val context = LocalContext.current
    var editingId by remember { mutableLongStateOf(0L) }
    var editingCloudId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var targetExam by remember { mutableStateOf("RPSC RAS") }
    var teacher by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var isKhazana by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) ImageDataUtils.uriToCompactDataUri(context, uri)?.let { imageUrl = it }
    }

    fun resetForm() {
        editingId = 0L; editingCloudId = ""; title = ""; targetExam = "RPSC RAS"; teacher = ""; description = ""; imageUrl = ""; isKhazana = false
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, borderColor = if (editingId > 0L) SaffronGold else LocalSuperEduColors.current.glassBorder, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (editingId > 0L) "Edit Course #$editingId" else "Add New Course (Firestore Sync)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (editingId > 0L) TextButton(onClick = ::resetForm) { Text("Cancel") }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = targetExam, onValueChange = { targetExam = it }, label = { Text("Target Exam (RAS/Sainik/RMS/RIMC/JNV/Class 8-12)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Teacher Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (imageUrl.isNotBlank()) "Banner Ready ✓" else "Upload Course Image", fontSize = 12.sp)
                        }
                        if (imageUrl.isNotBlank()) {
                            OutlinedButton(onClick = { imageUrl = "" }) { Text("Clear") }
                        }
                    }
                    if (imageUrl.isNotBlank()) {
                        SmartImage(model = imageUrl, contentDescription = "Course image", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(12.dp)))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Khazana Archive Course?")
                        Switch(checked = isKhazana, onCheckedChange = { isKhazana = it })
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    BatchEntity(
                                        id = editingId,
                                        cloudId = editingCloudId,
                                        title = title.trim(),
                                        targetExam = targetExam.ifBlank { "RPSC RAS" },
                                        teacherName = teacher.ifBlank { "SuperEdu Faculty" },
                                        description = description.ifBlank { "Complete syllabus course" },
                                        imageUrl = imageUrl,
                                        isKhazana = isKhazana,
                                        published = true
                                    )
                                )
                                resetForm()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (editingId > 0L) "Update Course" else "Publish Course") }
                }
            }
        }
        items(batches, key = { it.cloudId.ifBlank { "b_${it.id}" } }) { b ->
            GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (b.imageUrl.isNotBlank()) {
                        SmartImage(model = b.imageUrl, contentDescription = b.title, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(b.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${b.targetExam} • ${b.teacherName}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                    IconButton(onClick = {
                        editingId = b.id; editingCloudId = b.cloudId; title = b.title; targetExam = b.targetExam; teacher = b.teacherName; description = b.description; imageUrl = b.imageUrl; isKhazana = b.isKhazana
                    }) { Icon(Icons.Filled.Edit, contentDescription = "Edit Course", tint = SaffronGold) }
                    IconButton(onClick = { onDelete(b) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Course", tint = RoseAlert) }
                }
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Text("Enrolled Students — Block / Unblock (${enrollments.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = SaffronGold)
        }
        if (enrollments.isEmpty()) {
            item { Text("No student enrollments synced yet.", fontSize = 12.sp, color = LocalSuperEduColors.current.subtleText) }
        } else {
            items(enrollments, key = { "enr_${it.id}" }) { enr ->
                val courseTitle = batches.find { it.cloudId == enr.batchCloudId }?.title ?: enr.batchTitle.ifBlank { enr.batchCloudId }
                GlassCard(
                    cornerRadius = 14.dp,
                    borderColor = if (enr.blocked) RoseAlert.copy(alpha = 0.65f) else EmeraldNeon.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(enr.studentName.ifBlank { enr.studentEmail.ifBlank { enr.studentUid } }, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Course: $courseTitle", fontSize = 11.sp, color = ElectricCyan)
                            if (enr.studentEmail.isNotBlank()) Text(enr.studentEmail, fontSize = 10.sp, color = LocalSuperEduColors.current.subtleText)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (enr.blocked) "Blocked" else "Active", fontSize = 10.sp, color = if (enr.blocked) RoseAlert else EmeraldNeon, fontWeight = FontWeight.Bold)
                            Switch(checked = enr.blocked, onCheckedChange = { blocked -> onToggleBlock(enr, blocked) })
                        }
                    }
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
    var editingId by remember { mutableLongStateOf(0L) }
    var editingCloudId by remember { mutableStateOf("") }
    var contentType by remember { mutableStateOf("VIDEO_PDF") } // VIDEO, VIDEO_PDF, PDF
    var assignFree by remember { mutableStateOf(batches.isEmpty()) }
    var selectedBatch by remember(batches) { mutableStateOf(batches.firstOrNull()) }
    var chapter by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var youtubeUrl by remember { mutableStateOf("") }
    var pdfTitle by remember { mutableStateOf("") }
    var drivePdfUrl by remember { mutableStateOf("") }
    var isLive by remember { mutableStateOf(false) }
    var showBatchMenu by remember { mutableStateOf(false) }

    val extractedId = remember(youtubeUrl) { YouTubeUtils.extractVideoId(youtubeUrl) }
    val extractedDriveId = remember(drivePdfUrl) { GoogleDriveUtils.extractDriveFileId(drivePdfUrl) }

    fun resetForm() {
        editingId = 0L; editingCloudId = ""; chapter = ""; title = ""; youtubeUrl = ""; pdfTitle = ""; drivePdfUrl = ""; isLive = false
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, borderColor = if (editingId > 0L) SaffronGold else LocalSuperEduColors.current.glassBorder, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (editingId > 0L) "Edit Content #$editingId" else "Add Content (Video / Video+PDF / PDF)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (editingId > 0L) TextButton(onClick = ::resetForm) { Text("Cancel") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("VIDEO" to "Video Only", "VIDEO_PDF" to "Video + PDF", "PDF" to "PDF Only").forEach { (key, label) ->
                            FilterChip(selected = contentType == key, onClick = { contentType = key }, label = { Text(label, fontSize = 11.sp) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Free / Open Library (No Course)?")
                        Switch(checked = assignFree, onCheckedChange = { assignFree = it })
                    }
                    if (!assignFree && batches.isNotEmpty()) {
                        Box {
                            OutlinedButton(onClick = { showBatchMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Course: ${selectedBatch?.title ?: "Select Course"}")
                            }
                            DropdownMenu(expanded = showBatchMenu, onDismissRequest = { showBatchMenu = false }) {
                                batches.forEach { b ->
                                    DropdownMenuItem(text = { Text(b.title) }, onClick = { selectedBatch = b; showBatchMenu = false })
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Content Title") }, modifier = Modifier.fillMaxWidth().testTag("admin_lecture_title_input"))
                    if (contentType == "VIDEO" || contentType == "VIDEO_PDF") {
                        OutlinedTextField(
                            value = youtubeUrl,
                            onValueChange = { youtubeUrl = it },
                            label = { Text("YouTube URL (Duration auto-detected)") },
                            supportingText = {
                                if (youtubeUrl.isNotBlank()) {
                                    Text(
                                        if (extractedId != null) "✓ Valid YouTube ID: $extractedId (auto duration)" else "Saved as custom stream URL",
                                        color = if (extractedId != null) EmeraldNeon else SaffronGold
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_yt_url_input")
                        )
                    }
                    if (contentType == "VIDEO_PDF" || contentType == "PDF") {
                        OutlinedTextField(
                            value = pdfTitle,
                            onValueChange = { pdfTitle = it },
                            label = { Text("PDF Display Title") },
                            placeholder = { Text("e.g., Rajasthan Geography Notes.pdf") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = drivePdfUrl,
                            onValueChange = { drivePdfUrl = it },
                            label = { Text("Google Drive PDF Link (No Watermark)") },
                            placeholder = { Text("https://drive.google.com/file/d/.../view") },
                            supportingText = {
                                if (drivePdfUrl.isNotBlank()) {
                                    Text(
                                        when {
                                            extractedDriveId != null -> "✓ Clean Drive Embed Ready (ID: $extractedDriveId)"
                                            GoogleDriveUtils.hasRemotePdf(drivePdfUrl) -> "✓ Direct PDF Embed Ready"
                                            else -> "Paste a valid https:// Google Drive share link"
                                        },
                                        color = if (extractedDriveId != null || GoogleDriveUtils.hasRemotePdf(drivePdfUrl)) EmeraldNeon else RoseAlert
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("admin_drive_pdf_input")
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Mark as LIVE Class?")
                        Switch(checked = isLive, onCheckedChange = { isLive = it })
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val target = if (assignFree) null else selectedBatch
                                onSave(
                                    LectureEntity(
                                        id = editingId,
                                        cloudId = editingCloudId,
                                        batchId = target?.id ?: 0L,
                                        batchCloudId = target?.cloudId.orEmpty(),
                                        contentType = contentType,
                                        chapterName = chapter.ifBlank { "Special Session" },
                                        title = title.trim(),
                                        teacherName = target?.teacherName ?: "Faculty",
                                        videoUrl = if (contentType == "PDF") "" else youtubeUrl.trim(),
                                        youtubeId = if (contentType == "PDF") "" else extractedId.orEmpty(),
                                        pdfTitle = if (contentType == "VIDEO") "" else pdfTitle.ifBlank { "Class_Notes.pdf" },
                                        pdfUrl = if (contentType == "VIDEO") "" else drivePdfUrl.trim(),
                                        defaultSpeed = 1.0f,
                                        durationSec = 0, // auto-detected from YouTube
                                        isLive = isLive
                                    )
                                )
                                resetForm()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_lecture_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = Color(0xFF052E16)),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (editingId > 0L) "Update Content (Cloud Sync)" else "Publish Content", fontWeight = FontWeight.Bold) }
                }
            }
        }
        items(lectures, key = { it.cloudId.ifBlank { "lec_${it.id}" } }) { l ->
            GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(l.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "${l.contentType} • ${l.chapterName} • ${if (l.youtubeId.isNotBlank()) "YT: ${l.youtubeId}" else "No YT"} • ${if (GoogleDriveUtils.hasRemotePdf(l.pdfUrl)) "Drive PDF ✓" else "No PDF"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (GoogleDriveUtils.hasRemotePdf(l.pdfUrl)) EmeraldNeon else ElectricCyan
                        )
                    }
                    IconButton(onClick = {
                        editingId = l.id; editingCloudId = l.cloudId; contentType = l.contentType.ifBlank { "VIDEO_PDF" }
                        assignFree = l.batchId == 0L && l.batchCloudId.isBlank()
                        selectedBatch = batches.find { it.cloudId == l.batchCloudId || it.id == l.batchId }
                        chapter = l.chapterName; title = l.title; youtubeUrl = l.videoUrl; pdfTitle = l.pdfTitle; drivePdfUrl = l.pdfUrl; isLive = l.isLive
                    }) { Icon(Icons.Filled.Edit, contentDescription = "Edit Content", tint = SaffronGold) }
                    IconButton(onClick = { onDelete(l) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Content", tint = RoseAlert) }
                }
            }
        }
    }
}

@Composable
private fun AdminOnlineOmrTab(
    omrTests: List<OmrTestEntity>,
    onSave: (OmrTestEntity) -> Unit,
    onDelete: (OmrTestEntity) -> Unit
) {
    var editingId by remember { mutableLongStateOf(0L) }
    var editingCloudId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var examTag by remember { mutableStateOf("RPSC RAS") }
    var countText by remember { mutableStateOf("10") }
    var marksPos by remember { mutableStateOf("2.0") }
    var marksNeg by remember { mutableStateOf("0.66") }
    var answerKeyText by remember { mutableStateOf("") }
    var published by remember { mutableStateOf(true) }

    val qCount = (countText.toIntOrNull() ?: 10).coerceIn(1, 150)

    fun resetForm() {
        editingId = 0L; editingCloudId = ""; title = ""; examTag = "RPSC RAS"; countText = "10"; marksPos = "2.0"; marksNeg = "0.66"; answerKeyText = ""; published = true
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, borderColor = Color(0xFFEC4899), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (editingId > 0L) "Edit Online OMR #$editingId" else "Create & Publish Online OMR Test",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEC4899)
                        )
                        if (editingId > 0L) TextButton(onClick = ::resetForm) { Text("Cancel") }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("OMR Test Title") }, placeholder = { Text("e.g., RAS Prelims Mock #1") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = examTag, onValueChange = { examTag = it }, label = { Text("Exam Tag (RAS / Sainik / RMS / RIMC / JNV)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = countText, onValueChange = { countText = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Questions") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = marksPos, onValueChange = { marksPos = it }, label = { Text("+ Marks") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = marksNeg, onValueChange = { marksNeg = it }, label = { Text("- Neg") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = answerKeyText,
                        onValueChange = { answerKeyText = it.uppercase().filter { ch -> ch in "ABCD-" }.take(qCount) },
                        label = { Text("Answer Key String (A/B/C/D per Q)") },
                        placeholder = { Text("e.g., ABCDACBDAB") },
                        supportingText = { Text("Entered ${answerKeyText.length}/$qCount answers • Syncs live to Pink OMR Online Tab") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_omr_key_input")
                    )
                    // Quick Tap Bubble Key Builder (first 15 shown or up to qCount)
                    val previewCount = qCount.coerceAtMost(30)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Quick Bubble Key Builder (Q1–Q$previewCount):", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF472B6))
                        (0 until previewCount).forEach { qIdx ->
                            val currentChar = answerKeyText.getOrNull(qIdx) ?: '-'
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Q${qIdx + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf('A', 'B', 'C', 'D').forEach { opt ->
                                        val selected = currentChar == opt
                                        Surface(
                                            shape = CircleShape,
                                            color = if (selected) Color(0xFFEC4899) else Color.Transparent,
                                            border = BorderStroke(1.dp, Color(0xFFEC4899)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(28.dp)
                                                .clickable {
                                                    val padded = answerKeyText.padEnd(qCount, '-').toCharArray()
                                                    padded[qIdx] = opt
                                                    answerKeyText = String(padded).trimEnd('-')
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(opt.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Color(0xFFEC4899))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Publish Live to All Students?")
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && answerKeyText.isNotBlank()) {
                                onSave(
                                    OmrTestEntity(
                                        id = editingId,
                                        cloudId = editingCloudId,
                                        title = title.trim(),
                                        examTag = examTag.ifBlank { "RPSC RAS" },
                                        questionCount = qCount,
                                        marksPerCorrect = marksPos.toFloatOrNull() ?: 2f,
                                        negativeMarks = marksNeg.toFloatOrNull() ?: 0.66f,
                                        answerKey = answerKeyText.padEnd(qCount, '-'),
                                        isPublished = published
                                    )
                                )
                                resetForm()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_omr_btn")
                    ) {
                        Text(if (editingId > 0L) "Update Online OMR" else "Publish Online OMR Key", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(omrTests, key = { it.id }) { t ->
            GlassCard(cornerRadius = 14.dp, borderColor = if (t.isPublished) EmeraldNeon.copy(alpha = 0.55f) else LocalSuperEduColors.current.glassBorder, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${t.examTag} • ${t.questionCount} Qs • ${if (t.isPublished) "LIVE" else "DRAFT"}", style = MaterialTheme.typography.labelSmall, color = if (t.isPublished) EmeraldNeon else SaffronGold)
                    }
                    IconButton(onClick = {
                        editingId = t.id; editingCloudId = t.cloudId; title = t.title; examTag = t.examTag; countText = t.questionCount.toString(); marksPos = t.marksPerCorrect.toString(); marksNeg = t.negativeMarks.toString(); answerKeyText = t.answerKey; published = t.isPublished
                    }) { Icon(Icons.Filled.Edit, contentDescription = "Edit OMR Test", tint = SaffronGold) }
                    IconButton(onClick = { onDelete(t) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete OMR Test", tint = RoseAlert) }
                }
            }
        }
    }
}

@Composable
private fun AdminAffairsQuestionsTab(
    affairs: List<CurrentAffairEntity>,
    questions: List<QuestionEntity>,
    onSaveAffair: (CurrentAffairEntity) -> Unit,
    onDeleteAffair: (CurrentAffairEntity) -> Unit,
    onSaveQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit
) {
    val context = LocalContext.current
    var editingAffairId by remember { mutableLongStateOf(0L) }
    var editingAffairCloudId by remember { mutableStateOf("") }
    var headline by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var caCategory by remember { mutableStateOf("Rajasthan") }
    var caImageUrl by remember { mutableStateOf("") }

    var editingQId by remember { mutableLongStateOf(0L) }
    var editingQCloudId by remember { mutableStateOf("") }
    var qSubject by remember { mutableStateOf("Rajasthan GK") }
    var qExam by remember { mutableStateOf("RPSC RAS") }
    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }
    var qImageUrl by remember { mutableStateOf("") }

    val caGalleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            ImageDataUtils.uriToCompactDataUri(context, uri)?.let { dataUri ->
                caImageUrl = dataUri
            }
        }
    }

    val qGalleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            ImageDataUtils.uriToCompactDataUri(context, uri)?.let { dataUri ->
                qImageUrl = dataUri
            }
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, borderColor = if (editingAffairId > 0L) SaffronGold else LocalSuperEduColors.current.glassBorder, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (editingAffairId > 0L) "Edit Current Affair" else "Add Current Affair (Cloud + Image)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (editingAffairId > 0L) TextButton(onClick = { editingAffairId = 0L; editingAffairCloudId = ""; headline = ""; summary = ""; caImageUrl = "" }) { Text("Cancel") }
                    }
                    OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = if (ImageDataUtils.isDataUri(caImageUrl)) "[Gallery Photo Attached ✓]" else caImageUrl,
                        onValueChange = { if (!ImageDataUtils.isDataUri(it)) caImageUrl = it },
                        label = { Text("Image URL (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalButton(
                            onClick = { caGalleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f).testTag("ca_pick_gallery_btn")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick from Gallery", fontSize = 12.sp)
                        }
                        if (caImageUrl.isNotBlank()) {
                            OutlinedButton(onClick = { caImageUrl = "" }) { Text("Clear", fontSize = 12.sp) }
                        }
                    }
                    if (caImageUrl.isNotBlank()) {
                        SmartImage(
                            model = caImageUrl,
                            contentDescription = "Current Affair Preview",
                            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Rajasthan", "National").forEach { c ->
                            FilterChip(selected = caCategory == c, onClick = { caCategory = c }, label = { Text(c) })
                        }
                    }
                    Button(
                        onClick = {
                            if (headline.isNotBlank()) {
                                onSaveAffair(
                                    CurrentAffairEntity(
                                        id = editingAffairId,
                                        cloudId = editingAffairCloudId,
                                        headline = headline,
                                        date = "Updated • Admin",
                                        category = caCategory,
                                        summary = summary,
                                        imageUrl = caImageUrl
                                    )
                                )
                                editingAffairId = 0L; editingAffairCloudId = ""; headline = ""; summary = ""; caImageUrl = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (editingAffairId > 0L) "Update Affair (Cloud Sync)" else "Publish Current Affair") }
                }
            }
        }
        item {
            GlassCard(cornerRadius = 18.dp, borderColor = if (editingQId > 0L) SaffronGold else LocalSuperEduColors.current.glassBorder, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (editingQId > 0L) "Edit MCQ / OMR Question" else "Add MCQ / OMR Question (Cloud + Image)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (editingQId > 0L) TextButton(onClick = { editingQId = 0L; editingQCloudId = ""; qText = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""; qImageUrl = "" }) { Text("Cancel") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = qSubject, onValueChange = { qSubject = it }, label = { Text("Subject") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = qExam, onValueChange = { qExam = it }, label = { Text("Exam") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question Prompt") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = if (ImageDataUtils.isDataUri(qImageUrl)) "[Gallery Photo Attached ✓]" else qImageUrl,
                        onValueChange = { if (!ImageDataUtils.isDataUri(it)) qImageUrl = it },
                        label = { Text("Question Image URL (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalButton(
                            onClick = { qGalleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f).testTag("mcq_pick_gallery_btn")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pick from Gallery", fontSize = 12.sp)
                        }
                        if (qImageUrl.isNotBlank()) {
                            OutlinedButton(onClick = { qImageUrl = "" }) { Text("Clear", fontSize = 12.sp) }
                        }
                    }
                    if (qImageUrl.isNotBlank()) {
                        SmartImage(
                            model = qImageUrl,
                            contentDescription = "Question Image Preview",
                            modifier = Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }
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
                                onSaveQuestion(
                                    QuestionEntity(
                                        id = editingQId,
                                        cloudId = editingQCloudId,
                                        subjectTag = qSubject,
                                        examTag = qExam,
                                        category = "OMR",
                                        questionText = qText,
                                        optionA = optA,
                                        optionB = optB.ifBlank { "Option B" },
                                        optionC = optC.ifBlank { "Option C" },
                                        optionD = optD.ifBlank { "Option D" },
                                        correctIndex = correctIdx,
                                        explanation = explanation,
                                        imageUrl = qImageUrl
                                    )
                                )
                                editingQId = 0L; editingQCloudId = ""; qText = ""; optA = ""; optB = ""; optC = ""; optD = ""; explanation = ""; qImageUrl = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (editingQId > 0L) "Update Question (Cloud Sync)" else "Add Question to OMR Bank") }
                }
            }
        }
        items(affairs, key = { "ca_${it.id}" }) { a ->
            GlassCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (a.imageUrl.isNotBlank()) {
                        SmartImage(model = a.imageUrl, contentDescription = a.headline, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)))
                    }
                    Text(a.headline, fontFamily = DevanagariFontFamily, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { editingAffairId = a.id; editingAffairCloudId = a.cloudId; headline = a.headline; summary = a.summary; caCategory = a.category; caImageUrl = a.imageUrl }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = SaffronGold)
                    }
                    IconButton(onClick = { onDeleteAffair(a) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = RoseAlert) }
                }
            }
        }
        items(questions, key = { "q_${it.id}" }) { q ->
            GlassCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (q.imageUrl.isNotBlank()) {
                        SmartImage(model = q.imageUrl, contentDescription = null, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)))
                    }
                    Text(q.questionText, fontFamily = DevanagariFontFamily, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = {
                        editingQId = q.id; editingQCloudId = q.cloudId; qSubject = q.subjectTag; qExam = q.examTag; qText = q.questionText
                        optA = q.optionA; optB = q.optionB; optC = q.optionC; optD = q.optionD; correctIdx = q.correctIndex; explanation = q.explanation; qImageUrl = q.imageUrl
                    }) { Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = SaffronGold) }
                    IconButton(onClick = { onDeleteQuestion(q) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = RoseAlert) }
                }
            }
        }
    }
}

@Composable
private fun AdminBroadcastTab(
    notifications: List<NotificationEntity>,
    onSendBroadcast: (String, String, String) -> Unit,
    onDeleteNotification: (NotificationEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Live") }
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, borderColor = RoseAlert.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Send Real Phone + In-App Notification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Alert Title") }, placeholder = { Text("e.g., Live RAS Class Starting Now!") }, modifier = Modifier.fillMaxWidth().testTag("broadcast_title_input"))
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message Body") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth().testTag("broadcast_message_input"))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Live", "Notice", "OMR", "CA").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && message.isNotBlank()) {
                                onSendBroadcast(title.trim(), message.trim(), category)
                                title = ""; message = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseAlert),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("send_broadcast_btn")
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send to All Phones", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        items(notifications, key = { it.id }) { n ->
            GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${n.category.uppercase()} • ${fmt.format(Date(n.createdAt))}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        Text(n.title, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(n.message, fontFamily = DevanagariFontFamily, fontSize = 12.sp, color = LocalSuperEduColors.current.subtleText)
                    }
                    IconButton(onClick = { onDeleteNotification(n) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete alert", tint = RoseAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminChatModerationTab(
    cloudMessages: List<CloudChatMessage>,
    localMessages: List<ChatMessageEntity>,
    onDeleteCloudChat: (CloudChatMessage) -> Unit,
    onDeleteLocalChat: (ChatMessageEntity) -> Unit
) {
    val ext = LocalSuperEduColors.current
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (cloudMessages.isEmpty() && localMessages.isEmpty()) {
            item {
                Text("No student chat messages yet. Messages sent inside any lecture player appear here for moderation.", color = ext.subtleText)
            }
        } else if (cloudMessages.isNotEmpty()) {
            items(cloudMessages, key = { "cc_${it.id}" }) { m ->
                GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${m.senderName} • Lec #${m.lectureId} • ${m.timestampLabel}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                            Text(m.message, fontFamily = DevanagariFontFamily, fontSize = 13.sp)
                        }
                        IconButton(onClick = { onDeleteCloudChat(m) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete message", tint = RoseAlert)
                        }
                    }
                }
            }
        } else {
            items(localMessages, key = { "lc_${it.id}" }) { m ->
                GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${m.senderName} • Lec #${m.lectureId} • ${m.timestampLabel}", style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                            Text(m.message, fontFamily = DevanagariFontFamily, fontSize = 13.sp)
                        }
                        IconButton(onClick = { onDeleteLocalChat(m) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete message", tint = RoseAlert)
                        }
                    }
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
    onResetData: () -> Unit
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
                    onClick = onResetData,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseAlert),
                    border = BorderStroke(1.dp, RoseAlert),
                    modifier = Modifier.weight(1f)
                ) { Text("Reset Data") }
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

@Composable
private fun AdminRajSlidesTab(
    slides: List<RajasthanSlideEntity>,
    onSave: (RajasthanSlideEntity) -> Unit,
    onDelete: (RajasthanSlideEntity) -> Unit,
    onRestore50: () -> Unit,
    onSyncAll50: () -> Unit = {}
) {
    val context = LocalContext.current
    var editingId by remember { mutableLongStateOf(0L) }
    var editingCloudId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var factText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Geography") }
    var statBadge by remember { mutableStateOf("") }
    var imageSlot by remember { mutableIntStateOf(0) }
    var imageUrl by remember { mutableStateOf("") }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            ImageDataUtils.uriToCompactDataUri(context, uri)?.let { imageUrl = it }
        }
    }

    fun reset() {
        editingId = 0L; editingCloudId = ""; title = ""; factText = ""; category = "Geography"; statBadge = ""; imageSlot = 0; imageUrl = ""
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 18.dp, borderColor = SaffronGold.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (editingId > 0L) "Edit Rajasthan Slide #$editingId" else "Add Rajasthan Fact Slide (10s Loop)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SaffronGold
                        )
                        if (editingId > 0L) TextButton(onClick = ::reset) { Text("Cancel") }
                    }
                    Text("No banners exist on Home — only these colorful 50 Rajasthan exam slides rotate every 10 seconds!", fontSize = 11.sp, color = LocalSuperEduColors.current.subtleText)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Slide Heading (Hindi/English)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = factText, onValueChange = { factText = it }, label = { Text("Exam Fact Text (2–3 crisp lines)") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = statBadge, onValueChange = { statBadge = it }, label = { Text("Stat Badge") }, placeholder = { Text("e.g., 3,42,239 km²") }, modifier = Modifier.weight(1f))
                    }
                    Text("Select Built-in Rajasthan Photo:", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Jaipur", "Thar", "Udaipur", "Fort").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = imageSlot == idx,
                                onClick = { imageSlot = idx },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = if (ImageDataUtils.isDataUri(imageUrl)) "[Custom Gallery Photo Attached ✓]" else imageUrl,
                        onValueChange = { if (!ImageDataUtils.isDataUri(it)) imageUrl = it },
                        label = { Text("Or Custom Photo URL (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gallery Photo", fontSize = 12.sp)
                        }
                        if (imageUrl.isNotBlank()) {
                            OutlinedButton(onClick = { imageUrl = "" }) { Text("Clear", fontSize = 12.sp) }
                        }
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && factText.isNotBlank()) {
                                onSave(
                                    RajasthanSlideEntity(
                                        id = editingId,
                                        cloudId = editingCloudId,
                                        title = title.trim(),
                                        factText = factText.trim(),
                                        category = category.ifBlank { "Rajasthan GK" },
                                        statBadge = statBadge.trim(),
                                        imageSlot = imageSlot,
                                        imageUrl = imageUrl.trim(),
                                        orderIndex = if (editingId > 0L) (slides.find { it.id == editingId }?.orderIndex ?: 0) else (slides.size + 1)
                                    )
                                )
                                reset()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronGold, contentColor = Color(0xFF1F1200)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_raj_slide_btn")
                    ) {
                        Text(if (editingId > 0L) "Update Slide (Cloud Sync)" else "Publish Rajasthan Slide", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(onClick = onRestore50, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restore All 50 Authentic Rajasthan Slides")
                    }
                    Button(
                        onClick = onSyncAll50,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF06202B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync All 50 Slides to Firebase Cloud", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        items(slides, key = { "rs_${it.id}" }) { s ->
            val previewRes = when (s.imageSlot % 4) {
                0 -> R.drawable.img_raj_hero_jaipur
                1 -> R.drawable.img_raj_hero_thar
                2 -> R.drawable.img_raj_hero_udaipur
                else -> R.drawable.img_raj_hero_kumbhalgarh
            }
            GlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (s.imageUrl.isNotBlank()) {
                        SmartImage(model = s.imageUrl, contentDescription = s.title, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)))
                    } else {
                        AsyncImage(model = previewRes, contentDescription = s.title, contentScale = ContentScale.Crop, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${s.orderIndex}. ${s.title}", fontFamily = DevanagariFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                        Text("${s.category} • ${s.statBadge}", style = MaterialTheme.typography.labelSmall, color = SaffronGold, maxLines = 1)
                    }
                    if (s.imageUrl.isNotBlank()) {
                        IconButton(onClick = { onSave(s.copy(imageUrl = "")) }) {
                            Icon(Icons.Filled.HideImage, contentDescription = "Reset Default Image", tint = ElectricCyan)
                        }
                    }
                    IconButton(onClick = {
                        editingId = s.id; editingCloudId = s.cloudId; title = s.title; factText = s.factText
                        category = s.category; statBadge = s.statBadge; imageSlot = s.imageSlot; imageUrl = s.imageUrl
                    }) { Icon(Icons.Filled.Edit, contentDescription = "Edit Slide", tint = SaffronGold) }
                    IconButton(onClick = { onDelete(s) }) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Slide", tint = RoseAlert) }
                }
            }
        }
    }
}

@Composable
private fun AdminScorecardsTab(
    cloudCards: List<CloudMainsScorecard>,
    localCards: List<MainsScorecardEntity>,
    onDelete: (String, MainsScorecardEntity?) -> Unit
) {
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val ext = LocalSuperEduColors.current
    val merged = remember(cloudCards, localCards) {
        if (cloudCards.isNotEmpty()) {
            cloudCards.map { sc ->
                MainsScorecardEntity(
                    id = sc.id.hashCode().toLong(),
                    cloudId = sc.id,
                    studentName = sc.studentName,
                    studentEmail = sc.studentEmail,
                    studentPhotoUrl = sc.studentPhotoUrl,
                    questionPrompt = sc.questionPrompt,
                    marksAwarded = sc.marksAwarded.toFloat(),
                    maxMarks = sc.maxMarks.toFloat(),
                    gradeLabel = sc.gradeLabel,
                    overallRemark = sc.overallRemark,
                    strengths = sc.strengths,
                    improvements = sc.improvements,
                    modelAnswer = sc.modelAnswer,
                    markedImageDataUri = sc.markedImageDataUri,
                    createdAt = sc.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                ) to (null as MainsScorecardEntity?)
            }
        } else {
            localCards.map { it to it }
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(cornerRadius = 16.dp, borderColor = Color(0xFFDC2626).copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("RAS Mains Red-Pen Scorecards", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        Text("${merged.size} evaluated copies shown as colorful slides", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    }
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFFDC2626)) {
                        Text("LIVE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
        }
        if (merged.isEmpty()) {
            item {
                Text("No students have uploaded a Mains copy yet. Checked answer sheets appear here automatically!", color = ext.subtleText, modifier = Modifier.padding(16.dp))
            }
        } else {
            items(merged, key = { (card, _) -> "sc_${card.cloudId.ifBlank { card.id.toString() }}" }) { (card, localRef) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ScorecardSlideCard(card = card, timestamp = fmt.format(Date(card.createdAt)))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { onDelete(card.cloudId, localRef) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Scorecard", tint = RoseAlert, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove", color = RoseAlert, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
