package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.configureAppCheck
import com.example.core.resolveBestGooglePhotoUrl
import com.example.core.signOutGoogle
import com.example.data.SuperEduRepository
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.local.SuperEduDatabase
import com.example.data.local.ThemePreferences
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.FloatingDoubtFab
import com.example.ui.components.FloatingPillBottomNav
import com.example.ui.components.StatusToastBanner
import com.example.ui.screens.*
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuperEduTheme
import com.example.util.AppNotificationHelper
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EXAM_CATALOG
import com.example.viewmodel.MainTab
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.ToolDestination
import kotlinx.coroutines.launch
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        runCatching { configureAppCheck(this, intent) }

        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val themePrefs = remember(context) { ThemePreferences(context.applicationContext) }
            val themeMode by themePrefs.themeMode.collectAsStateWithLifecycle(initialValue = AppThemeMode.DARK)
            val isLightBar = themeMode == AppThemeMode.LIGHT

            LaunchedEffect(isLightBar) {
                if (isLightBar) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                }
            }

            SuperEduTheme(themeMode = themeMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigationRoot(themePrefs = themePrefs)
                }
            }
        }
    }
}

@Composable
private fun AppNavigationRoot(themePrefs: ThemePreferences) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firebaseReady = remember(context) {
        runCatching {
            FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
        }.getOrDefault(false)
    }
    var splashDone by rememberSaveable { mutableStateOf(false) }
    var currentUser by remember(firebaseReady) {
        mutableStateOf(
            if (firebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
        )
    }

    DisposableEffect(firebaseReady) {
        if (!firebaseReady) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            val authInstance = runCatching { Firebase.auth }.getOrNull()
            currentUser = authInstance?.currentUser
            runCatching { authInstance?.addAuthStateListener(listener) }
            onDispose {
                runCatching { authInstance?.removeAuthStateListener(listener) }
            }
        }
    }

    when {
        !splashDone -> {
            SplashScreen(
                isReturningUser = currentUser != null,
                onFinished = { splashDone = true }
            )
        }
        currentUser == null -> {
            // Unauthenticated: NO feature ViewModels or Firestore listeners are composed here
            AuthSignUpScreen(
                firebaseReady = firebaseReady,
                onAuthSuccess = { signedInUser ->
                    currentUser = signedInUser
                    val bestName = signedInUser.displayName ?: signedInUser.email?.substringBefore("@")
                    val bestPhoto = resolveBestGooglePhotoUrl(signedInUser)
                    scope.launch {
                        themePrefs.setCachedAuthProfile(bestName, bestPhoto)
                    }
                }
            )
        }
        else -> {
            val user = currentUser!!
            key(user.uid) {
                AuthenticatedSuperEduHost(
                    user = user,
                    themePrefs = themePrefs,
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedSuperEduHost(
    user: FirebaseUser,
    themePrefs: ThemePreferences,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        AppNotificationHelper.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val initialPhoto = remember(user.uid) { resolveBestGooglePhotoUrl(user) }
    val initialName = remember(user.uid) {
        user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")
            ?: "Student"
    }

    // Keyed by user.uid so switching accounts tears down and recreates state cleanly
    val vm: MainViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val localDb = SuperEduDatabase.getInstance(app)
                MainViewModel(
                    repository = SuperEduRepository(localDb.dao()),
                    themePrefs = themePrefs,
                    cloudRepo = FirestoreSyncRepository(firestore),
                    currentUserId = user.uid,
                    authDisplayName = initialName,
                    authEmail = user.email,
                    initialPhotoUrl = initialPhoto,
                    onNewBroadcast = { n ->
                        AppNotificationHelper.showBroadcastNotification(
                            context = app,
                            notificationId = (n.cloudId.hashCode()).takeIf { it != 0 } ?: n.id.toInt(),
                            title = n.title,
                            body = n.message
                        )
                    }
                )
            }
        }
    )

    // Silently cache & refresh Google profile name/photo without ever logging out on offline errors
    LaunchedEffect(user.uid) {
        vm.updateAuthProfile(initialName, initialPhoto)
        runCatching {
            user.reload().await()
            val refreshed = Firebase.auth.currentUser
            if (refreshed != null && refreshed.uid == user.uid) {
                vm.updateAuthProfile(
                    displayName = refreshed.displayName ?: refreshed.email?.substringBefore("@"),
                    photoUrl = resolveBestGooglePhotoUrl(refreshed)
                )
            }
        }
    }

    SuperEduApp(
        vm = vm,
        onSignOut = {
            scope.launch { themePrefs.clearCachedAuthProfile() }
            signOutGoogle(credentialManager = credentialManager, scope = scope)
        }
    )
}

@Composable
private fun SuperEduApp(
    vm: MainViewModel,
    onSignOut: () -> Unit,
) {
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val selectedExamId by vm.selectedExamId.collectAsStateWithLifecycle()
    val selectedExamIds by vm.selectedExamIds.collectAsStateWithLifecycle()
    val toolDestination by vm.toolDestination.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()

    val studentName by vm.studentDisplayName.collectAsStateWithLifecycle()
    val userPhotoUrl by vm.userPhotoUrl.collectAsStateWithLifecycle()
    val cloudSyncLabel by vm.cloudSyncLabel.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val cloudUsers by vm.cloudUsers.collectAsStateWithLifecycle()
    val batches by vm.batches.collectAsStateWithLifecycle()
    val lectures by vm.lectures.collectAsStateWithLifecycle()
    val videoProgress by vm.videoProgress.collectAsStateWithLifecycle()
    val currentAffairs by vm.currentAffairs.collectAsStateWithLifecycle()
    val questions by vm.questions.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val vocabCards by vm.vocabCards.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val cloudChatMessages by vm.cloudChatMessages.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val customTrackItems by vm.customTrackItems.collectAsStateWithLifecycle()
    val enrolledBatchIds by vm.enrolledBatchIds.collectAsStateWithLifecycle()
    val customCourseLectureIds by vm.customCourseLectureIds.collectAsStateWithLifecycle()
    val aiTrickState by vm.aiTrickState.collectAsStateWithLifecycle()
    val savedTricks by vm.savedTricks.collectAsStateWithLifecycle()
    val pdfLibrary by vm.pdfLibrary.collectAsStateWithLifecycle()
    val omrTests by vm.omrTests.collectAsStateWithLifecycle()
    val publishedOmrTests by vm.publishedOmrTests.collectAsStateWithLifecycle()
    val rajasthanSlides by vm.rajasthanSlides.collectAsStateWithLifecycle()
    val mainsScorecards by vm.mainsScorecards.collectAsStateWithLifecycle()
    val cloudScorecards by vm.cloudScorecards.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    var showSmartTools by rememberSaveable { mutableStateOf(false) }

    val pendingLecture by vm.pendingLectureForSelector.collectAsStateWithLifecycle()
    val activeLecture by vm.activeLecture.collectAsStateWithLifecycle()
    val activeEngine by vm.activePlayerEngine.collectAsStateWithLifecycle()

    val showDoubtSheet by vm.showDoubtSheet.collectAsStateWithLifecycle()
    val showSavedVault by vm.showSavedVault.collectAsStateWithLifecycle()
    val showAdminPanel by vm.showAdminPanel.collectAsStateWithLifecycle()
    val showPinkOmrPage by vm.showPinkOmrPage.collectAsStateWithLifecycle()
    val showMainsEvalScreen by vm.showMainsEvalScreen.collectAsStateWithLifecycle()
    val showNotifications by vm.showNotificationsSheet.collectAsStateWithLifecycle()
    val showMainsDialog by vm.showMainsDialog.collectAsStateWithLifecycle()
    val omrOverride by vm.activeOmrOverride.collectAsStateWithLifecycle()
    val launchOmrNow by vm.launchOmrImmediately.collectAsStateWithLifecycle()

    val doubtState by vm.doubtState.collectAsStateWithLifecycle()
    val aiQuizState by vm.aiQuizState.collectAsStateWithLifecycle()
    val mainsEvalState by vm.mainsEvalState.collectAsStateWithLifecycle()
    val generatedPaper by vm.generatedPaper.collectAsStateWithLifecycle()
    val isGeneratingPaper by vm.isGeneratingPaper.collectAsStateWithLifecycle()
    val rajVisualInsight by vm.rajVisualInsight.collectAsStateWithLifecycle()
    val rajVisualLoading by vm.rajVisualLoading.collectAsStateWithLifecycle()
    val rajVisualError by vm.rajVisualError.collectAsStateWithLifecycle()
    val confettiBurstId by vm.confettiBurstId.collectAsStateWithLifecycle()
    val statusToast by vm.statusToast.collectAsStateWithLifecycle()
    val backupJson by vm.backupJsonPreview.collectAsStateWithLifecycle()

    LaunchedEffect(statusToast) {
        if (statusToast != null) {
            delay(2400)
            vm.clearToast()
        }
    }

    val activeExam = remember(selectedExamId) {
        EXAM_CATALOG.find { it.id == selectedExamId } ?: EXAM_CATALOG.first()
    }
    val activeExams = remember(selectedExamIds) {
        EXAM_CATALOG.filter { it.id in selectedExamIds }.ifEmpty { listOf(activeExam) }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            showAdminPanel -> {
                AdminPanelScreen(
                    users = allUsers,
                    cloudUsers = cloudUsers,
                    batches = batches,
                    lectures = lectures,
                    omrTests = omrTests,
                    currentAffairs = currentAffairs,
                    questions = questions,
                    notifications = notifications,
                    rajasthanSlides = rajasthanSlides,
                    adminScorecards = cloudScorecards,
                    localScorecards = mainsScorecards,
                    cloudChatMessages = cloudChatMessages,
                    localChatMessages = chatMessages,
                    pdfCount = pdfLibrary.size,
                    backupJson = backupJson,
                    onBack = { vm.setShowAdminPanel(false) },
                    onSaveBatch = vm::adminSaveBatch,
                    onDeleteBatch = vm::adminDeleteBatch,
                    onSaveLecture = { l -> vm.adminSaveLecture(l) },
                    onDeleteLecture = vm::adminDeleteLecture,
                    onSaveOmrTest = vm::adminSaveOmrTest,
                    onDeleteOmrTest = vm::adminDeleteOmrTest,
                    onSaveAffair = vm::adminSaveCurrentAffair,
                    onDeleteAffair = vm::adminDeleteCurrentAffair,
                    onSaveQuestion = vm::adminSaveQuestion,
                    onDeleteQuestion = vm::adminDeleteQuestion,
                    onSaveRajSlide = vm::adminSaveRajSlide,
                    onDeleteRajSlide = vm::adminDeleteRajSlide,
                    onRestore50Slides = vm::adminRestore50Slides,
                    onDeleteScorecard = vm::adminDeleteScorecard,
                    onSendBroadcast = vm::adminSendBroadcast,
                    onDeleteNotification = vm::adminDeleteNotification,
                    onDeleteCloudChat = vm::adminDeleteCloudChat,
                    onDeleteLocalChat = vm::adminDeleteLocalChat,
                    onDeleteUser = vm::adminDeleteUser,
                    onRefreshBackup = vm::refreshBackupPreview,
                    onGetExportJson = vm::getExportJson,
                    onImportJson = vm::importBackupJson,
                    onResetData = vm::resetAuthenticData
                )
            }
            showMainsEvalScreen -> {
                MainsEvaluationScreen(
                    evalState = mainsEvalState,
                    generatedPaper = generatedPaper,
                    isGeneratingPaper = isGeneratingPaper,
                    scorecards = mainsScorecards,
                    onBack = { vm.setShowMainsEval(false) },
                    onGeneratePaper = vm::generateMainsPaper,
                    onEvaluate = vm::evaluateMainsCopy,
                    onResetEval = vm::resetMainsEval
                )
            }
            showPinkOmrPage -> {
                PinkOmrPage(
                    onlineTests = publishedOmrTests,
                    onBack = { vm.setShowPinkOmrPage(false) },
                    onRewardXp = vm::rewardXp,
                    onTriggerConfetti = vm::triggerConfetti
                )
            }
            activeLecture != null -> {
                val lec = activeLecture!!
                VideoPlayerScreen(
                    lecture = lec,
                    engineMode = activeEngine,
                    savedProgress = videoProgress.find { it.lectureId == lec.id },
                    chatMessages = chatMessages.filter { it.lectureId == lec.id || it.lectureId == 1L },
                    lectureNotes = notes.filter { it.lectureId == lec.id },
                    onBack = vm::closeVideoPlayer,
                    onSwitchEngine = vm::switchPlayerEngine,
                    onToggleCompleted = { done -> vm.toggleLectureCompleted(lec, done) },
                    onSavePosition = { pos, dur -> vm.saveVideoPosition(lec.id, pos, dur) },
                    onSendChat = { msg, time -> vm.sendChat(lec.id, msg, time) },
                    onSaveNote = { sec, txt -> vm.saveTimestampNote(lec.id, sec, txt) },
                    onDeleteNote = vm::deleteNote
                )
            }
            else -> {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        (fadeIn(tween(300)) + slideInHorizontally { it / 6 }) togetherWith
                            (fadeOut(tween(240)) + slideOutHorizontally { -it / 6 })
                    },
                    label = "rootScreenTransition"
                ) { screen ->
                    when (screen) {
                        AppScreen.EXAM_CHOICE -> ExamChoiceScreen(
                            initialSelectedIds = selectedExamIds,
                            onContinueMulti = vm::confirmExamSelection
                        )
                        AppScreen.MAIN -> {
                            ModalNavigationDrawer(
                                drawerState = drawerState,
                                drawerContent = {
                                    ModalDrawerSheet(
                                        modifier = Modifier.widthIn(max = 310.dp),
                                        drawerContainerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth()
                                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                                                .verticalScroll(rememberScrollState())
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Student Profile Header Card
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = Color.Transparent,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Brush.linearGradient(listOf(Color(0xFF581C1C), Color(0xFF831843), Color(0xFFB45309))))
                                                        .padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                        val drawerCtx = LocalContext.current
                                                        val drawerPhotoData = userPhotoUrl?.takeIf { it.isNotBlank() } ?: R.drawable.img_student_avatar
                                                        AsyncImage(
                                                            model = remember(drawerPhotoData) {
                                                                ImageRequest.Builder(drawerCtx)
                                                                    .data(drawerPhotoData)
                                                                    .crossfade(true)
                                                                    .build()
                                                            },
                                                            contentDescription = "Student Avatar",
                                                            error = painterResource(R.drawable.img_student_avatar),
                                                            placeholder = painterResource(R.drawable.img_student_avatar),
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size(54.dp)
                                                                .clip(CircleShape)
                                                                .border(2.dp, SaffronGold, CircleShape)
                                                        )
                                                        Spacer(modifier = Modifier.weight(1f))
                                                        AsyncImage(
                                                            model = R.drawable.ic_super_ras_logo_v2,
                                                            contentDescription = "SUPER RAS RAJASTHAN",
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size(40.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .border(1.dp, SaffronGold, RoundedCornerShape(10.dp))
                                                        )
                                                    }
                                                    Text("SUPER RAS RAJASTHAN", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SaffronGold)
                                                    Text(studentName, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color.White)
                                                    if (!vm.authEmail.isNullOrBlank()) {
                                                        Text(vm.authEmail, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        activeExams.take(3).forEach { e ->
                                                            Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.22f)) {
                                                                Text(e.shortBadge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))

                                            NavigationDrawerItem(
                                                label = { Text("Home Dashboard") },
                                                icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                                                selected = selectedTab == MainTab.HOME,
                                                onClick = { vm.selectTab(MainTab.HOME); drawerScope.launch { drawerState.close() } }
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("Free Batches & Classes") },
                                                icon = { Icon(Icons.Filled.PlayCircleFilled, contentDescription = null, tint = EmeraldNeon) },
                                                selected = selectedTab == MainTab.BATCHES,
                                                onClick = { vm.selectTab(MainTab.BATCHES); drawerScope.launch { drawerState.close() } }
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("RAS Red-Pen Copy Checker") },
                                                icon = { Icon(Icons.Filled.EditNote, contentDescription = null, tint = Color(0xFFDC2626)) },
                                                selected = false,
                                                onClick = { vm.setShowMainsEval(true); drawerScope.launch { drawerState.close() } },
                                                modifier = Modifier.testTag("drawer_mains_eval_btn")
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("AI Trick Maker (Gemini)") },
                                                icon = { Icon(Icons.Filled.Psychology, contentDescription = null, tint = Color(0xFFEC4899)) },
                                                selected = selectedTab == MainTab.TOOLS && showSmartTools && toolDestination == ToolDestination.TRICK_MAKER,
                                                onClick = {
                                                    showSmartTools = true
                                                    vm.openTool(ToolDestination.TRICK_MAKER)
                                                    drawerScope.launch { drawerState.close() }
                                                },
                                                modifier = Modifier.testTag("drawer_trick_maker_btn")
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("Pink OMR Studio (Live)") },
                                                icon = { Icon(Icons.Filled.GridOn, contentDescription = null, tint = Color(0xFFEC4899)) },
                                                selected = false,
                                                onClick = { vm.openOmrShortcut(); drawerScope.launch { drawerState.close() } }
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("156 Flowcharts & Short Notes") },
                                                icon = { Icon(Icons.Filled.AccountTree, contentDescription = null, tint = SaffronGold) },
                                                selected = selectedTab == MainTab.TOOLS && !showSmartTools,
                                                onClick = { showSmartTools = false; vm.selectTab(MainTab.TOOLS); drawerScope.launch { drawerState.close() } },
                                                modifier = Modifier.testTag("drawer_flowcharts_btn")
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("Smart Tools & 1v1 Battle") },
                                                icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCyan) },
                                                selected = selectedTab == MainTab.TOOLS && showSmartTools,
                                                onClick = { showSmartTools = true; vm.selectTab(MainTab.TOOLS); drawerScope.launch { drawerState.close() } }
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("E-Library & Saved Vault") },
                                                icon = { Icon(Icons.Filled.Bookmarks, contentDescription = null) },
                                                selected = false,
                                                onClick = { vm.setShowSavedVault(true); drawerScope.launch { drawerState.close() } }
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("Notifications (${notifications.size})") },
                                                icon = { Icon(Icons.Filled.Notifications, contentDescription = null) },
                                                selected = false,
                                                onClick = { vm.setShowNotifications(true); drawerScope.launch { drawerState.close() } }
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("Switch Streams (${activeExams.size})") },
                                                icon = { Icon(Icons.Filled.Tune, contentDescription = null) },
                                                selected = false,
                                                onClick = { vm.openExamChoice(); drawerScope.launch { drawerState.close() } }
                                            )
                                            NavigationDrawerItem(
                                                label = { Text("Theme: ${themeMode.label}") },
                                                icon = { Icon(Icons.Filled.Brightness6, contentDescription = null, tint = SaffronGold) },
                                                selected = false,
                                                onClick = { vm.cycleThemeMode() }
                                            )

                                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                            // Admin CMS Panel Entry (PIN: 1234)
                                            NavigationDrawerItem(
                                                label = { Text("Admin CMS Panel (PIN)", fontWeight = FontWeight.Bold, color = SaffronGold) },
                                                icon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SaffronGold) },
                                                selected = false,
                                                onClick = { vm.setShowAdminPanel(true); drawerScope.launch { drawerState.close() } },
                                                modifier = Modifier.testTag("drawer_admin_btn")
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))

                                            NavigationDrawerItem(
                                                label = { Text("Sign Out", color = RoseAlert, fontWeight = FontWeight.SemiBold) },
                                                icon = { Icon(Icons.Filled.Logout, contentDescription = null, tint = RoseAlert) },
                                                selected = false,
                                                onClick = { drawerScope.launch { drawerState.close() }; onSignOut() },
                                                modifier = Modifier.testTag("drawer_logout_btn")
                                            )

                                            Spacer(modifier = Modifier.height(18.dp))
                                        }
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                                ) {
                                    AnimatedContent(
                                        targetState = selectedTab,
                                        transitionSpec = {
                                            fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                                        },
                                        label = "tabTransition"
                                    ) { tab ->
                                        when (tab) {
                                            MainTab.HOME -> HomeDashboardScreen(
                                                userName = studentName,
                                                userPhotoUrl = userPhotoUrl,
                                                cloudSyncLabel = cloudSyncLabel,
                                                activeExam = activeExam,
                                                selectedExams = activeExams,
                                                notificationCount = notifications.size,
                                                stats = stats,
                                                themeMode = themeMode,
                                                liveLecture = lectures.firstOrNull { it.isLive } ?: lectures.firstOrNull(),
                                                rajasthanSlides = rajasthanSlides,
                                                rajVisualInsight = rajVisualInsight,
                                                rajVisualLoading = rajVisualLoading,
                                                rajVisualError = rajVisualError,
                                                currentAffairs = currentAffairs,
                                                onOpenDrawer = { drawerScope.launch { drawerState.open() } },
                                                onSwitchExam = vm::openExamChoice,
                                                onCycleTheme = vm::cycleThemeMode,
                                                onOpenNotifications = { vm.setShowNotifications(true) },
                                                onOpenVault = { vm.setShowSavedVault(true) },
                                                onOpenAdmin = { vm.setShowAdminPanel(true) },
                                                onLogout = onSignOut,
                                                onJoinLiveClass = vm::requestPlayLecture,
                                                onOpenMainsDialog = { vm.setShowMainsDialog(true) },
                                                onOpenMainsEval = { vm.setShowMainsEval(true) },
                                                onSelectRajTopic = vm::refreshRajVisualInsight,
                                                onRefreshRajVisual = vm::refreshRajVisualInsight,
                                                onToggleAffairBookmark = vm::toggleAffairBookmark,
                                                onNavigateTab = vm::selectTab,
                                                onNavigateTool = { dest ->
                                                    showSmartTools = true
                                                    vm.openTool(dest)
                                                },
                                                onOpenOmr = vm::openOmrShortcut
                                            )
                                            MainTab.BATCHES -> BatchesScreen(
                                                batches = batches,
                                                lectures = lectures,
                                                enrolledBatchIds = enrolledBatchIds,
                                                onSelectLecture = vm::requestPlayLecture,
                                                onToggleEnroll = vm::toggleBatchEnrollment,
                                                isAdmin = vm.isRuntimeAdmin,
                                                onOpenAdminCms = { vm.setShowAdminPanel(true) },
                                                onSaveBatch = vm::adminSaveBatch,
                                                onDeleteBatch = vm::adminDeleteBatch,
                                                onSaveLecture = { l, addPdf -> vm.adminSaveLecture(l, alsoAddFreePdfToLibrary = addPdf) },
                                                onDeleteLecture = vm::adminDeleteLecture
                                            )
                                            MainTab.TOOLS -> {
                                                if (!showSmartTools) {
                                                    FlowchartsStudioScreen(
                                                        isAdmin = vm.isRuntimeAdmin,
                                                        onSwitchToTools = { showSmartTools = true },
                                                        onOpenCopyChecker = { vm.setShowMainsEval(true) },
                                                        onOpenTrickMaker = {
                                                            showSmartTools = true
                                                            vm.openTool(ToolDestination.TRICK_MAKER)
                                                        },
                                                        onShowToast = vm::showToast
                                                    )
                                                } else {
                                                    ToolsHubScreen(
                                                        destination = toolDestination,
                                                        vocabCards = vocabCards,
                                                        questions = questions,
                                                        customTrackItems = customTrackItems,
                                                        batches = batches,
                                                        lectures = lectures,
                                                        enrolledBatchIds = enrolledBatchIds,
                                                        customCourseLectureIds = customCourseLectureIds,
                                                        aiQuizState = aiQuizState,
                                                        aiTrickState = aiTrickState,
                                                        savedTricks = savedTricks,
                                                        activeExamTitle = activeExam.title,
                                                        onCheckLiveOpponent = vm::checkLiveOpponent,
                                                        onCancelWaitingMatch = vm::cancelWaitingMatch,
                                                        onNavigate = vm::openTool,
                                                        onToggleVocabMastered = vm::toggleVocabMastered,
                                                        onToggleTrackItem = vm::toggleTrackItem,
                                                        onToggleEnrollBatch = vm::toggleBatchEnrollment,
                                                        onToggleCustomCourseLecture = vm::toggleCustomCourseLecture,
                                                        onPlayLecture = vm::requestPlayLecture,
                                                        onOpenCopyChecker = { vm.setShowMainsEval(true) },
                                                        onGenerateAiTricks = vm::generateAiTricks,
                                                        onSaveAiTrick = vm::saveTrickCard,
                                                        onDeleteSavedTrick = vm::deleteSavedTrick,
                                                        onRewardXp = vm::rewardXp,
                                                        onTriggerConfetti = vm::triggerConfetti,
                                                        onGenerateAiTest = vm::generateAiTest,
                                                        onSaveAiQuestions = vm::saveAiQuestionsToBank,
                                                        onLaunchAiTest = vm::launchQuizWithQuestions,
                                                        onBackToCharts = { showSmartTools = false }
                                                    )
                                                }
                                            }
                                            MainTab.LIBRARY -> LibraryScreen(
                                                pdfs = pdfLibrary,
                                                onDownloadPdf = vm::markPdfDownloaded,
                                                batches = batches,
                                                lectures = lectures,
                                                enrolledBatchIds = enrolledBatchIds,
                                                onSelectLecture = vm::requestPlayLecture,
                                                onOpenFlowcharts = {
                                                    showSmartTools = false
                                                    vm.selectTab(MainTab.TOOLS)
                                                }
                                            )
                                            MainTab.TESTS -> TestsOmrScreen(
                                                allQuestions = questions,
                                                overrideQuestions = omrOverride,
                                                autoOpenOmr = launchOmrNow,
                                                onConsumeAutoOmr = vm::consumeOmrShortcut,
                                                onClearOverride = vm::clearOmrOverride,
                                                onToggleBookmark = vm::toggleQuestionBookmark,
                                                onMarkMistake = vm::markQuestionMistake,
                                                onRewardXp = vm::rewardXp,
                                                onTriggerConfetti = vm::triggerConfetti,
                                                onOpenPinkOmr = { vm.setShowPinkOmrPage(true) }
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .navigationBarsPadding(),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        FloatingDoubtFab(
                                            onClick = { vm.setShowDoubtSheet(true) },
                                            modifier = Modifier.padding(end = 16.dp, bottom = 4.dp)
                                        )
                                        FloatingPillBottomNav(
                                            selectedTab = selectedTab,
                                            onSelectTab = { tab ->
                                                if (tab == MainTab.TOOLS && selectedTab != MainTab.TOOLS) {
                                                    showSmartTools = false
                                                }
                                                vm.selectTab(tab)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        pendingLecture?.let { lec ->
            MultiPlayerSelectorModal(
                lecture = lec,
                onSelectEngine = vm::startLectureWithEngine,
                onDismiss = vm::dismissPlayerSelector
            )
        }

        if (showDoubtSheet) {
            DoubtEngineSheet(
                uiState = doubtState,
                onAsk = vm::askAiDoubt,
                onReset = vm::resetDoubtState,
                onDismiss = { vm.setShowDoubtSheet(false) }
            )
        }

        if (showSavedVault) {
            SavedVaultSheet(
                savedAffairs = currentAffairs.filter { it.isBookmarked },
                bookmarkedQuestions = questions.filter { it.isBookmarked },
                mistakeQuestions = questions.filter { it.isMistake },
                onDismiss = { vm.setShowSavedVault(false) }
            )
        }

        if (showMainsDialog) {
            DailyMainsDialog(
                onSave = vm::saveMainsAnswer,
                onDismiss = { vm.setShowMainsDialog(false) }
            )
        }

        if (showNotifications) {
            NotificationsSheet(
                notifications = notifications,
                onDismiss = { vm.setShowNotifications(false) }
            )
        }

        StatusToastBanner(
            message = statusToast,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(top = 12.dp)
        )

        ConfettiOverlay(burstId = confettiBurstId)
    }
}
