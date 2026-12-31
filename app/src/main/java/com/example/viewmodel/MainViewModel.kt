package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SuperEduRepository
import com.example.data.ai.AiTrickCard
import com.example.data.ai.AiTrickResult
import com.example.data.ai.MainsPaperQuestion
import com.example.data.ai.RajasthanVisualInsight
import com.example.data.ai.SuperEduAiRepository
import org.json.JSONArray
import org.json.JSONObject
import com.example.data.cloud.CloudChatMessage
import com.example.data.cloud.CloudMainsScorecard
import com.example.data.cloud.CloudUserProfile
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.local.*
import com.example.ui.components.defaultRajasthanInsight
import com.example.ui.theme.AppThemeMode
import com.example.util.RedPenAnnotator
import com.example.util.YouTubeUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    EXAM_CHOICE,
    MAIN
}

enum class MainTab(val label: String) {
    HOME("Home"),
    BATCHES("Courses"),
    TOOLS("Charts"),
    LIBRARY("Library"),
    TESTS("Test Series")
}

enum class ToolDestination {
    HUB,
    SPEED_MATHS,
    VOCAB,
    CHALLENGER,
    COURSE_BUILDER,
    AI_TEST_GEN,
    TRICK_MAKER
}

enum class PlayerEngineMode(val title: String, val shortLabel: String, val subtitle: String) {
    VIDEO_PLUS_PDF("Player 1: Video + PDF", "P1 Video+PDF", "YouTube video + Clean PDF (auto Video-only if no PDF)"),
    PDF_NOTES_AUDIO("Player 2: Audio + PDF", "P2 Studio", "Thin animated Audio bar + PDF + Notes")
}

data class FullScreenPdfRequest(
    val title: String,
    val url: String
)

sealed interface AiDoubtUiState {
    data object Idle : AiDoubtUiState
    data object Loading : AiDoubtUiState
    data class Streaming(val text: String) : AiDoubtUiState
    data class Success(val text: String) : AiDoubtUiState
    data class Error(val message: String) : AiDoubtUiState
}

sealed interface AiQuizUiState {
    data object Idle : AiQuizUiState
    data object Loading : AiQuizUiState
    data class Success(val questions: List<QuestionEntity>) : AiQuizUiState
    data class Error(val message: String) : AiQuizUiState
}

sealed interface MainsEvalUiState {
    data object Idle : MainsEvalUiState
    data object Loading : MainsEvalUiState
    data class Success(val scorecard: MainsScorecardEntity) : MainsEvalUiState
    data class Error(val message: String) : MainsEvalUiState
}

sealed interface AiTrickUiState {
    data object Idle : AiTrickUiState
    data object Loading : AiTrickUiState
    data class Success(val result: AiTrickResult) : AiTrickUiState
    data class Error(val message: String) : AiTrickUiState
}

data class SavedTrickItem(
    val topic: String,
    val title: String,
    val shortTrick: String,
    val breakdown: List<String>,
    val explanation: String,
    val examTip: String,
    val savedAt: Long = System.currentTimeMillis()
)

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

data class ExamOption(
    val id: String,
    val title: String,
    val shortBadge: String,
    val subtitle: String,
    val colorStart: Long,
    val colorEnd: Long,
    val isFeatured: Boolean = false
)

val EXAM_CATALOG = listOf(
    ExamOption("ras", "RPSC RAS", "RAS", "Prelims + Mains • Rajasthan GK, Polity & History", 0xFFF59E0B, 0xFFEA580C, true),
    ExamOption("sainik", "Sainik School (AISSEE)", "SAINIK", "Class 6 & 9 • Maths, Reasoning & OMR", 0xFF2563EB, 0xFF06B6D4),
    ExamOption("rms", "RMS (राष्ट्रीय मिलिट्री स्कूल)", "RMS", "Chail, Ajmer, Belgaum, Bengaluru, Dholpur", 0xFF10B981, 0xFF0D9488),
    ExamOption("rimc", "RIMC (Dehradun)", "RIMC", "राष्ट्रीय इंडियन मिलिट्री कॉलेज • Maths & English", 0xFF7C3AED, 0xFF4338CA),
    ExamOption("jnv", "JNV (नवोदय विद्यालय)", "JNV", "जवाहर नवोदय • JNVST Class 6 & 9", 0xFFE11D48, 0xFFF59E0B),
    ExamOption("class_8", "Class 8 (NCERT / RBSE)", "Class 8", "Polity, Science, Maths & Hamara Rajasthan", 0xFF0EA5E9, 0xFF1E3A8A),
    ExamOption("class_9", "Class 9 (NCERT / RBSE)", "Class 9", "Board Foundation & RAS Base", 0xFF14B8A6, 0xFF0F766E),
    ExamOption("class_10", "Class 10 (Board Special)", "Class 10", "RBSE / CBSE Complete Syllabus", 0xFFEA580C, 0xFFDC2626),
    ExamOption("class_11", "Class 11 (Arts / Sci)", "Class 11", "Polity, Geography, History & Core", 0xFF8B5CF6, 0xFFEC4899),
    ExamOption("class_12", "Class 12 (Board + RAS)", "Class 12", "Board Mastery + Competitive Foundation", 0xFF1E293B, 0xFF22C55E)
)

class MainViewModel(
    private val repository: SuperEduRepository,
    private val themePrefs: ThemePreferences,
    private val cloudRepo: FirestoreSyncRepository,
    private val currentUserId: String,
    private val authDisplayName: String,
    val authEmail: String?,
    initialPhotoUrl: String?,
    val isTestingMode: Boolean = false,
    private val onNewBroadcast: (NotificationEntity) -> Unit = {},
) : ViewModel() {

    val isRuntimeAdmin: Boolean =
        isTestingMode || authEmail?.equals("mohitkansana82@gmail.com", ignoreCase = true) == true

    private val aiRepository = SuperEduAiRepository()
    private var lastChatSentKey = ""
    private var lastChatSentAt = 0L
    private var lastBroadcastSentKey = ""
    private var lastBroadcastSentAt = 0L
    private var lastLectureSaveKey = ""
    private var lastLectureSaveAt = 0L
    private var lastDoubtSentKey = ""
    private var lastDoubtSentAt = 0L

    val themeMode: StateFlow<AppThemeMode> = themePrefs.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), AppThemeMode.DARK
    )

    // Two-tier error-safe Firestore stream for authenticated user profile
    val cloudProfileState: StateFlow<CloudUiState<CloudUserProfile?>> =
        if (isTestingMode) {
            MutableStateFlow<CloudUiState<CloudUserProfile?>>(CloudUiState.Success(null)).asStateFlow()
        } else {
            cloudRepo.observeProfile(currentUserId)
                .map<CloudUserProfile?, CloudUiState<CloudUserProfile?>> { CloudUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w("MainViewModel", "Error observing cloud profile", rootError)
                    emit(CloudUiState.Error(rootError.message ?: "Cloud sync unavailable"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading
                )
        }

    val allUsers: StateFlow<List<UserProfileEntity>> = repository.allUsers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val batches: StateFlow<List<BatchEntity>> = repository.batches.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val lectures: StateFlow<List<LectureEntity>> = repository.lectures.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val videoProgress: StateFlow<List<VideoProgressEntity>> = repository.videoProgress.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val currentAffairs: StateFlow<List<CurrentAffairEntity>> = repository.currentAffairs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val questions: StateFlow<List<QuestionEntity>> = repository.questions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val notes: StateFlow<List<LectureNoteEntity>> = repository.notes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val vocabCards: StateFlow<List<VocabCardEntity>> = repository.vocab.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val stats: StateFlow<StudyStatEntity> = repository.stats
        .map { it ?: StudyStatEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StudyStatEntity())

    val customTrackItems: StateFlow<List<CustomTrackItemEntity>> = repository.customTrack.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val pdfLibrary: StateFlow<List<PdfResourceEntity>> = repository.pdfLibrary.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val enrolledBatchIds: StateFlow<Set<Long>> = themePrefs.enrolledBatchIds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet()
    )

    val customCourseLectureIds: StateFlow<Set<Long>> = themePrefs.customCourseLectureIds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet()
    )

    val savedTricks: StateFlow<List<SavedTrickItem>> = themePrefs.savedTricksJson
        .map { raw -> parseSavedTricksJson(raw) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val omrTests: StateFlow<List<OmrTestEntity>> = repository.omrTests.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val publishedOmrTests: StateFlow<List<OmrTestEntity>> = repository.publishedOmrTests.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val rajasthanSlides: StateFlow<List<RajasthanSlideEntity>> = repository.rajasthanSlides.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val mainsScorecards: StateFlow<List<MainsScorecardEntity>> = repository.mainsScorecards.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val enrollments: StateFlow<List<CourseEnrollmentEntity>> = repository.enrollments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val courseDoubts: StateFlow<List<CourseDoubtEntity>> = repository.courseDoubts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val testSeriesList: StateFlow<List<TestSeriesEntity>> = repository.testSeries.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val seriesTestsList: StateFlow<List<SeriesTestEntity>> = repository.seriesTests.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val seriesQuestionsList: StateFlow<List<SeriesQuestionEntity>> = repository.seriesQuestions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList()
    )

    val currentUid: String get() = currentUserId

    private val _cloudUsers = MutableStateFlow<List<CloudUserProfile>>(emptyList())
    val cloudUsers: StateFlow<List<CloudUserProfile>> = _cloudUsers.asStateFlow()

    private val _cloudChatMessages = MutableStateFlow<List<CloudChatMessage>>(emptyList())
    val cloudChatMessages: StateFlow<List<CloudChatMessage>> = _cloudChatMessages.asStateFlow()

    private val _cloudScorecards = MutableStateFlow<List<CloudMainsScorecard>>(emptyList())
    val cloudScorecards: StateFlow<List<CloudMainsScorecard>> = _cloudScorecards.asStateFlow()

    private var activeWaitingMatchId: String = ""

    private val _liveAuthName = MutableStateFlow(authDisplayName.ifBlank { "Student" })
    private val _liveAuthPhoto = MutableStateFlow(initialPhotoUrl?.takeIf { it.isNotBlank() })

    val studentDisplayName: StateFlow<String> = combine(
        cloudProfileState,
        _liveAuthName,
        themePrefs.cachedUserName
    ) { state, liveName, cachedName ->
        val cloudName = (state as? CloudUiState.Success)?.data?.displayName
        liveName.takeIf { it.isNotBlank() && it != "Student" }
            ?: cloudName?.takeIf { it.isNotBlank() }
            ?: cachedName.takeIf { it.isNotBlank() }
            ?: "Student"
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), authDisplayName.ifBlank { "Student" })

    val userPhotoUrl: StateFlow<String?> = combine(
        cloudProfileState,
        _liveAuthPhoto,
        themePrefs.cachedUserPhotoUrl
    ) { state, livePhoto, cachedPhoto ->
        val cloudPhoto = (state as? CloudUiState.Success)?.data?.photoUrl
        livePhoto?.takeIf { it.isNotBlank() }
            ?: cloudPhoto?.takeIf { it.isNotBlank() }
            ?: cachedPhoto.takeIf { it.isNotBlank() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initialPhotoUrl?.takeIf { it.isNotBlank() })

    fun updateAuthProfile(displayName: String?, photoUrl: String?) {
        val cleanName = displayName?.trim()?.takeIf { it.isNotBlank() }
        val cleanPhoto = photoUrl?.trim()?.takeIf { it.isNotBlank() }
        if (cleanName != null) _liveAuthName.value = cleanName
        if (cleanPhoto != null) _liveAuthPhoto.value = cleanPhoto
        if (cleanName != null || cleanPhoto != null) {
            viewModelScope.launch {
                themePrefs.setCachedAuthProfile(cleanName, cleanPhoto)
            }
        }
    }

    val cloudSyncLabel: StateFlow<String> = cloudProfileState
        .map { state ->
            if (isTestingMode) "Test Mode (Local)"
            else when (state) {
                is CloudUiState.Loading -> "Syncing..."
                is CloudUiState.Success -> "Cloud Synced"
                is CloudUiState.Error -> "Offline Cache"
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), if (isTestingMode) "Test Mode (Local)" else "Syncing...")

    // Navigation & UI state (only authenticated screens live here)
    private val _currentScreen = MutableStateFlow(AppScreen.MAIN)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedExamId = MutableStateFlow("ras")
    val selectedExamId: StateFlow<String> = _selectedExamId.asStateFlow()

    private val _selectedExamIds = MutableStateFlow(listOf("ras"))
    val selectedExamIds: StateFlow<List<String>> = _selectedExamIds.asStateFlow()

    private val _toolDestination = MutableStateFlow(ToolDestination.HUB)
    val toolDestination: StateFlow<ToolDestination> = _toolDestination.asStateFlow()

    // Classroom Video Player state
    private val _pendingLectureForSelector = MutableStateFlow<LectureEntity?>(null)
    val pendingLectureForSelector: StateFlow<LectureEntity?> = _pendingLectureForSelector.asStateFlow()

    private val _activeLecture = MutableStateFlow<LectureEntity?>(null)
    val activeLecture: StateFlow<LectureEntity?> = _activeLecture.asStateFlow()

    private val _activePlayerEngine = MutableStateFlow(PlayerEngineMode.VIDEO_PLUS_PDF)
    val activePlayerEngine: StateFlow<PlayerEngineMode> = _activePlayerEngine.asStateFlow()

    // Global sheets & modals
    private val _showDoubtSheet = MutableStateFlow(false)
    val showDoubtSheet: StateFlow<Boolean> = _showDoubtSheet.asStateFlow()

    private val _showSavedVault = MutableStateFlow(false)
    val showSavedVault: StateFlow<Boolean> = _showSavedVault.asStateFlow()

    private val _showAdminPanel = MutableStateFlow(false)
    val showAdminPanel: StateFlow<Boolean> = _showAdminPanel.asStateFlow()

    private val _showNotificationsSheet = MutableStateFlow(false)
    val showNotificationsSheet: StateFlow<Boolean> = _showNotificationsSheet.asStateFlow()

    private val _showMainsDialog = MutableStateFlow(false)
    val showMainsDialog: StateFlow<Boolean> = _showMainsDialog.asStateFlow()

    private val _showPinkOmrPage = MutableStateFlow(false)
    val showPinkOmrPage: StateFlow<Boolean> = _showPinkOmrPage.asStateFlow()

    private val _showMainsEvalScreen = MutableStateFlow(false)
    val showMainsEvalScreen: StateFlow<Boolean> = _showMainsEvalScreen.asStateFlow()

    // Dedicated sub-screens (Course Study, Fullscreen PDF, Current Affairs, Live Series Test Runner)
    private val _activeCourseStudy = MutableStateFlow<BatchEntity?>(null)
    val activeCourseStudy: StateFlow<BatchEntity?> = _activeCourseStudy.asStateFlow()

    private val _activeFullScreenPdf = MutableStateFlow<FullScreenPdfRequest?>(null)
    val activeFullScreenPdf: StateFlow<FullScreenPdfRequest?> = _activeFullScreenPdf.asStateFlow()

    private val _showCurrentAffairsScreen = MutableStateFlow(false)
    val showCurrentAffairsScreen: StateFlow<Boolean> = _showCurrentAffairsScreen.asStateFlow()

    private val _activeSeriesTestRunner = MutableStateFlow<SeriesTestEntity?>(null)
    val activeSeriesTestRunner: StateFlow<SeriesTestEntity?> = _activeSeriesTestRunner.asStateFlow()

    // Tests override (for launching AI generated questions directly)
    private val _activeOmrOverride = MutableStateFlow<List<QuestionEntity>?>(null)
    val activeOmrOverride: StateFlow<List<QuestionEntity>?> = _activeOmrOverride.asStateFlow()

    private val _launchOmrImmediately = MutableStateFlow(false)
    val launchOmrImmediately: StateFlow<Boolean> = _launchOmrImmediately.asStateFlow()

    // Confetti trigger counter
    private val _confettiBurstId = MutableStateFlow(0)
    val confettiBurstId: StateFlow<Int> = _confettiBurstId.asStateFlow()

    // Toast / Banner message
    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    // AI States
    private val _doubtState = MutableStateFlow<AiDoubtUiState>(AiDoubtUiState.Idle)
    val doubtState: StateFlow<AiDoubtUiState> = _doubtState.asStateFlow()

    private val _aiQuizState = MutableStateFlow<AiQuizUiState>(AiQuizUiState.Idle)
    val aiQuizState: StateFlow<AiQuizUiState> = _aiQuizState.asStateFlow()

    private val _mainsEvalState = MutableStateFlow<MainsEvalUiState>(MainsEvalUiState.Idle)
    val mainsEvalState: StateFlow<MainsEvalUiState> = _mainsEvalState.asStateFlow()

    private val _generatedPaper = MutableStateFlow<MainsPaperQuestion?>(null)
    val generatedPaper: StateFlow<MainsPaperQuestion?> = _generatedPaper.asStateFlow()

    private val _isGeneratingPaper = MutableStateFlow(false)
    val isGeneratingPaper: StateFlow<Boolean> = _isGeneratingPaper.asStateFlow()

    private val _rajVisualInsight = MutableStateFlow(defaultRajasthanInsight("Physical Divisions"))
    val rajVisualInsight: StateFlow<RajasthanVisualInsight> = _rajVisualInsight.asStateFlow()

    private val _rajVisualLoading = MutableStateFlow(false)
    val rajVisualLoading: StateFlow<Boolean> = _rajVisualLoading.asStateFlow()

    private val _rajVisualError = MutableStateFlow<String?>(null)
    val rajVisualError: StateFlow<String?> = _rajVisualError.asStateFlow()

    private val _aiTrickState = MutableStateFlow<AiTrickUiState>(AiTrickUiState.Idle)
    val aiTrickState: StateFlow<AiTrickUiState> = _aiTrickState.asStateFlow()

    // Backup preview
    private val _backupJsonPreview = MutableStateFlow("")
    val backupJsonPreview: StateFlow<String> = _backupJsonPreview.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val savedExams = themePrefs.selectedExams.first()
            val savedExam = themePrefs.selectedExam.first()
            val initialExams = savedExams.filter { id -> EXAM_CATALOG.any { it.id == id } }.ifEmpty {
                if (savedExam.isNotBlank() && EXAM_CATALOG.any { it.id == savedExam }) listOf(savedExam) else emptyList()
            }
            val initialExam = if (initialExams.isNotEmpty()) {
                _selectedExamIds.value = initialExams
                _selectedExamId.value = initialExams.first()
                initialExams.first()
            } else {
                _currentScreen.value = AppScreen.EXAM_CHOICE
                "ras"
            }

            if (!isTestingMode) {
                val localStats = repository.stats.first() ?: StudyStatEntity()
                val bestPhoto = _liveAuthPhoto.value ?: themePrefs.cachedUserPhotoUrl.first().takeIf { it.isNotBlank() }
                val profileResult = cloudRepo.ensureUserProfile(
                    displayName = _liveAuthName.value.ifBlank { authDisplayName },
                    email = authEmail,
                    photoUrl = bestPhoto,
                    defaultExamId = initialExam,
                    defaultXp = localStats.xpPoints.toLong(),
                    defaultStreak = localStats.streakDays.toLong().coerceAtLeast(1L),
                    defaultTodayMinutes = localStats.todayMinutes.toLong(),
                    defaultGoalMinutes = localStats.dailyGoalMinutes.toLong().coerceIn(10L, 1440L),
                )
                profileResult.onSuccess { cloud ->
                    if (cloud != null) {
                        val cloudList = cloud.selectedExamsCsv.split(",")
                            .map { it.trim() }
                            .filter { id -> EXAM_CATALOG.any { it.id == id } }
                            .ifEmpty {
                                listOfNotNull(cloud.selectedExamId.takeIf { id -> EXAM_CATALOG.any { it.id == id } })
                            }
                        if (cloudList.isNotEmpty()) {
                            _selectedExamIds.value = cloudList
                            _selectedExamId.value = cloudList.first()
                            themePrefs.setSelectedExams(cloudList)
                        }
                        val cloudEnrolled = cloud.enrolledBatchIdsCsv.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
                        val localEnrolled = themePrefs.enrolledBatchIds.first()
                        val mergedEnrolled = cloudEnrolled + localEnrolled
                        if (mergedEnrolled.isNotEmpty()) {
                            themePrefs.setEnrolledBatchIds(mergedEnrolled)
                            repository.batches.first().forEach { b ->
                                if (b.id in mergedEnrolled && !b.isEnrolled) {
                                    repository.setBatchEnrolled(b.id, true)
                                }
                            }
                            if (localEnrolled.isNotEmpty() && !cloudEnrolled.containsAll(localEnrolled)) {
                                cloudRepo.updateEnrolledBatches(mergedEnrolled.sorted().joinToString(","))
                            }
                        }
                    }
                }.onFailure { err ->
                    Log.w("MainViewModel", "Initial cloud profile sync deferred: ${err.message}")
                }
            }
            val offlineEnrolled = themePrefs.enrolledBatchIds.first()
            if (offlineEnrolled.isNotEmpty()) {
                repository.batches.first().forEach { b ->
                    if (b.id in offlineEnrolled && !b.isEnrolled) {
                        repository.setBatchEnrolled(b.id, true)
                    }
                }
            }
        }

        // Public CMS Read Listeners (run on ALL devices, including Test Login)
        // Real-time sync of Admin-created Courses / Batches
        viewModelScope.launch {
            cloudRepo.observePublishedBatches()
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    Log.w("MainViewModel", "CMS batches stream error", fe ?: error)
                }
                .collect { cloudBatches ->
                    cloudBatches.forEach { cb ->
                        if (cb.id.isNotBlank()) {
                            repository.upsertBatchFromCloud(
                                cloudId = cb.id,
                                incoming = BatchEntity(
                                    cloudId = cb.id,
                                    title = cb.title,
                                    targetExam = cb.targetExam,
                                    teacherName = cb.teacherName,
                                    bannerColorHex = cb.bannerColorHex,
                                    bannerSecondaryHex = cb.bannerSecondaryHex,
                                    description = cb.description,
                                    imageUrl = cb.imageUrl,
                                    isKhazana = cb.khazana,
                                    published = cb.published
                                )
                            )
                        }
                    }
                }
        }

        // Real-time sync of Test Series, Series Tests & Questions
        viewModelScope.launch {
            cloudRepo.observePublishedTestSeries().collect { list ->
                list.forEach { ts ->
                    if (ts.id.isNotBlank()) {
                        repository.upsertTestSeriesFromCloud(
                            ts.id,
                            TestSeriesEntity(
                                cloudId = ts.id,
                                title = ts.title,
                                examTag = ts.examTag,
                                description = ts.description,
                                imageUrl = ts.imageUrl,
                                linkedBatchCloudId = ts.linkedBatchCloudId,
                                orderIndex = ts.orderIndex.toInt(),
                                published = ts.published
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            cloudRepo.observePublishedSeriesTests().collect { list ->
                list.forEach { st ->
                    if (st.id.isNotBlank()) {
                        repository.upsertSeriesTestFromCloud(
                            st.id,
                            SeriesTestEntity(
                                cloudId = st.id,
                                seriesCloudId = st.seriesCloudId,
                                linkedBatchCloudId = st.linkedBatchCloudId,
                                title = st.title,
                                durationMin = st.durationMin.toInt(),
                                marksPerCorrect = st.marksPerCorrect.toFloat(),
                                negativeMarks = st.negativeMarks.toFloat(),
                                published = st.published
                            )
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            cloudRepo.observeAllSeriesQuestions().collect { list ->
                list.forEach { sq ->
                    if (sq.id.isNotBlank()) {
                        repository.upsertSeriesQuestionFromCloud(
                            sq.id,
                            SeriesQuestionEntity(
                                cloudId = sq.id,
                                testCloudId = sq.testCloudId,
                                questionText = sq.questionText,
                                optionA = sq.optionA,
                                optionB = sq.optionB,
                                optionC = sq.optionC,
                                optionD = sq.optionD,
                                correctIndex = sq.correctIndex.toInt().coerceIn(0, 3),
                                explanation = sq.explanation,
                                imageUrl = sq.imageUrl,
                                orderIndex = sq.orderIndex.toInt()
                            )
                        )
                    }
                }
            }
        }

        // Real-time sync of admin-published lectures (Video + Google Drive PDF) for all students
        viewModelScope.launch {
            cloudRepo.observePublishedLectures()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("MainViewModel", "CMS lectures stream error", firestoreError ?: error)
                }
                .collect { cloudLectures ->
                    cloudLectures.forEach { cl ->
                        if (cl.id.isNotBlank()) {
                            repository.upsertLectureFromCloud(
                                cloudId = cl.id,
                                incoming = LectureEntity(
                                    cloudId = cl.id,
                                    batchId = cl.batchId,
                                    chapterName = cl.chapterName,
                                    title = cl.title,
                                    teacherName = cl.teacherName,
                                    videoUrl = cl.videoUrl,
                                    youtubeId = cl.youtubeId,
                                    pdfTitle = cl.pdfTitle,
                                    pdfUrl = cl.pdfUrl,
                                    defaultSpeed = cl.defaultSpeed.toFloat(),
                                    durationSec = cl.durationSec.toInt(),
                                    isLive = cl.live,
                                    batchCloudId = cl.batchCloudId,
                                    contentType = cl.contentType.ifBlank {
                                        when {
                                            cl.videoUrl.isBlank() && cl.youtubeId.isBlank() && cl.pdfUrl.isNotBlank() -> "PDF"
                                            cl.pdfUrl.isBlank() -> "VIDEO"
                                            else -> "VIDEO_PDF"
                                        }
                                    }
                                )
                            )
                        }
                    }
                }
        }

        // Real-time sync of admin-published Online OMR tests for all students
        viewModelScope.launch {
            cloudRepo.observePublishedOmrTests()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("MainViewModel", "CMS OMR tests stream error", firestoreError ?: error)
                }
                .collect { cloudTests ->
                    cloudTests.forEach { ct ->
                        if (ct.id.isNotBlank()) {
                            repository.upsertOmrFromCloud(
                                cloudId = ct.id,
                                incoming = OmrTestEntity(
                                    cloudId = ct.id,
                                    title = ct.title,
                                    examTag = ct.examTag,
                                    questionCount = ct.questionCount.toInt(),
                                    marksPerCorrect = ct.marksPerCorrect.toFloat(),
                                    negativeMarks = ct.negativeMarks.toFloat(),
                                    answerKey = ct.answerKey,
                                    isPublished = ct.published
                                )
                            )
                        }
                    }
                }
        }

        // Real-time sync of Admin broadcast notifications -> triggers Android status bar alerts
        viewModelScope.launch {
            cloudRepo.observePublishedNotifications()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("MainViewModel", "CMS notifications stream error", firestoreError ?: error)
                }
                .collect { cloudNotes ->
                    val lastSeenId = themePrefs.lastNotifiedCloudId.first()
                    val sorted = cloudNotes
                        .filter { it.id.isNotBlank() }
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                    var newestNewEntity: NotificationEntity? = null
                    sorted.forEach { cn ->
                        val createdMs = cn.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                        val entity = NotificationEntity(
                            cloudId = cn.id,
                            title = cn.title,
                            message = cn.message,
                            category = cn.category,
                            createdAt = createdMs
                        )
                        val insertedNew = repository.upsertNotificationFromCloud(cn.id, entity)
                        if (insertedNew && cn.id != lastSeenId) {
                            newestNewEntity = entity
                        }
                    }
                    newestNewEntity?.let { latest ->
                        onNewBroadcast(latest)
                        themePrefs.setLastNotifiedCloudId(latest.cloudId)
                    }
                }
        }

        // Real-time sync of Admin-published Daily Current Affairs (with images)
        viewModelScope.launch {
            cloudRepo.observePublishedAffairs()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("MainViewModel", "CMS affairs stream error", firestoreError ?: error)
                }
                .collect { cloudAffairs ->
                    cloudAffairs.forEach { ca ->
                        if (ca.id.isNotBlank()) {
                            repository.upsertCurrentAffairFromCloud(
                                cloudId = ca.id,
                                incoming = CurrentAffairEntity(
                                    cloudId = ca.id,
                                    headline = ca.headline,
                                    date = ca.dateLabel.ifBlank { "Today" },
                                    category = ca.category.ifBlank { "Rajasthan" },
                                    summary = ca.summary,
                                    tag = ca.tag,
                                    imageUrl = ca.imageUrl
                                )
                            )
                        }
                    }
                }
        }

        // Real-time sync of Admin-published MCQs (with optional images)
        viewModelScope.launch {
            cloudRepo.observePublishedQuestions()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("MainViewModel", "CMS questions stream error", firestoreError ?: error)
                }
                .collect { cloudQuestions ->
                    cloudQuestions.forEach { cq ->
                        if (cq.id.isNotBlank()) {
                            repository.upsertQuestionFromCloud(
                                cloudId = cq.id,
                                incoming = QuestionEntity(
                                    cloudId = cq.id,
                                    subjectTag = cq.subjectTag,
                                    examTag = cq.examTag,
                                    category = cq.category,
                                    questionText = cq.questionText,
                                    optionA = cq.optionA,
                                    optionB = cq.optionB,
                                    optionC = cq.optionC,
                                    optionD = cq.optionD,
                                    correctIndex = cq.correctIndex.toInt().coerceIn(0, 3),
                                    explanation = cq.explanation,
                                    imageUrl = cq.imageUrl
                                )
                            )
                        }
                    }
                }
        }

        // Real-time sync of Admin-published Rajasthan 50-Fact Slider cards
        viewModelScope.launch {
            cloudRepo.observePublishedRajSlides()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("MainViewModel", "CMS Rajasthan slides stream error", firestoreError ?: error)
                }
                .collect { cloudSlides ->
                    cloudSlides.forEach { cs ->
                        if (cs.id.isNotBlank()) {
                            repository.upsertRajasthanSlideFromCloud(
                                cloudId = cs.id,
                                incoming = RajasthanSlideEntity(
                                    cloudId = cs.id,
                                    title = cs.title,
                                    factText = cs.factText,
                                    category = cs.category.ifBlank { "Geography" },
                                    statBadge = cs.statBadge,
                                    imageSlot = cs.imageSlot.toInt().coerceIn(0, 3),
                                    imageUrl = cs.imageUrl,
                                    orderIndex = cs.orderIndex.toInt()
                                )
                            )
                        }
                    }
                }
        }

        // Auth-scoped listeners (require signed-in Google account)
        if (!isTestingMode) {
            // Real-time sync of Course Enrollments (Student sees own; Admin sees all!)
            viewModelScope.launch {
                val enrollFlow = if (isRuntimeAdmin) cloudRepo.observeAllEnrollmentsForAdmin()
                else cloudRepo.observeMyEnrollments(currentUserId)
                enrollFlow.catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                }.collect { cloudList ->
                    cloudList.forEach { ce ->
                        if (ce.id.isNotBlank()) {
                            repository.upsertEnrollment(
                                CourseEnrollmentEntity(
                                    cloudId = ce.id,
                                    studentUid = ce.studentUid,
                                    studentName = ce.studentName,
                                    studentEmail = ce.studentEmail,
                                    batchCloudId = ce.batchCloudId,
                                    batchTitle = ce.batchTitle,
                                    blocked = ce.blocked,
                                    enrolledAt = ce.enrolledAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
            }

            // Real-time sync of Course Doubts
            viewModelScope.launch {
                cloudRepo.observeAllCourseDoubts()
                    .catch { error ->
                        val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                        if (fe == null && error is CancellationException) throw error
                    }
                    .collect { cloudList ->
                        cloudList.forEach { cd ->
                            if (cd.id.isNotBlank()) {
                                repository.saveCourseDoubt(
                                    CourseDoubtEntity(
                                        cloudId = cd.id,
                                        batchCloudId = cd.batchCloudId,
                                        senderUid = cd.senderUid,
                                        senderName = cd.senderName,
                                        isTeacher = cd.teacher,
                                        message = cd.message,
                                        timestampLabel = cd.timestampLabel,
                                        createdAt = cd.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                    }
            }

            // Real-time sync of Lecture Live Chat for ALL signed-in students (synced into Room!)
            viewModelScope.launch {
                cloudRepo.observeAllChatMessagesForAdmin()
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w("MainViewModel", "Live chat stream error", firestoreError ?: error)
                    }
                    .collect { msgs ->
                        _cloudChatMessages.value = msgs
                        msgs.forEach { cm ->
                            if (cm.id.isNotBlank()) {
                                repository.upsertChatFromCloud(
                                    cloudId = cm.id,
                                    incoming = ChatMessageEntity(
                                        cloudId = cm.id,
                                        lectureId = cm.lectureId,
                                        senderName = cm.senderName,
                                        isTeacher = cm.teacher,
                                        message = cm.message,
                                        timestampLabel = cm.timestampLabel,
                                        createdAt = cm.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                    }
            }

            // Real-time sync of the student's own Red-Pen checked Mains Scorecards
            viewModelScope.launch {
                cloudRepo.observeMyScorecards(currentUserId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w("MainViewModel", "My scorecards stream error", firestoreError ?: error)
                    }
                    .collect { cards ->
                        cards.forEach { sc ->
                            if (sc.id.isNotBlank()) {
                                repository.upsertScorecardFromCloud(
                                    cloudId = sc.id,
                                    incoming = MainsScorecardEntity(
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
                                    )
                                )
                            }
                        }
                    }
            }

            // Admin-only real-time streams: Google students directory & ALL Mains scorecards
            if (isRuntimeAdmin) {
                viewModelScope.launch {
                    cloudRepo.observeAllUsersForAdmin()
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            Log.w("MainViewModel", "Admin users stream error", firestoreError ?: error)
                        }
                        .collect { users ->
                            _cloudUsers.value = users.sortedByDescending { it.xpPoints }
                        }
                }

                viewModelScope.launch {
                    cloudRepo.observeScorecardsForAdmin()
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            Log.w("MainViewModel", "Admin scorecards stream error", firestoreError ?: error)
                        }
                        .collect { cards ->
                            _cloudScorecards.value = cards
                            cards.forEach { sc ->
                                if (sc.id.isNotBlank()) {
                                    repository.upsertScorecardFromCloud(
                                        cloudId = sc.id,
                                        incoming = MainsScorecardEntity(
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
                                        )
                                    )
                                }
                            }
                        }
                }
            }
        }
    }

    fun triggerConfetti() {
        _confettiBurstId.value += 1
    }

    fun showToast(message: String) {
        _statusToast.value = message
    }

    fun clearToast() {
        _statusToast.value = null
    }

    fun openExamChoice() {
        _currentScreen.value = AppScreen.EXAM_CHOICE
    }

    fun confirmExamSelection(examIds: List<String>) {
        val clean = examIds.filter { id -> EXAM_CATALOG.any { it.id == id } }.ifEmpty { listOf("ras") }
        val primary = clean.first()
        val csv = clean.joinToString(",")
        _selectedExamIds.value = clean
        _selectedExamId.value = primary
        viewModelScope.launch {
            themePrefs.setSelectedExams(clean)
            repository.saveSelectedExamsCsv(csv, primary)
            cloudRepo.updateSelectedExam(primary, csv)
        }
        if ("ras" in clean) {
            triggerConfetti()
        }
        _currentScreen.value = AppScreen.MAIN
        val summary = if (clean.size == 1) (EXAM_CATALOG.find { it.id == primary }?.title ?: "SuperEdu") else "${clean.size} streams"
        showToast("Synced for $summary!")
    }

    // ONE-WAY Course Enrollment: once enrolled, students CANNOT unenroll! Only Admin can block/unblock.
    fun enrollInCourse(batch: BatchEntity) {
        val bCloudId = batch.cloudId.ifBlank { "local_batch_${batch.id}" }
        val existing = enrollments.value.firstOrNull {
            it.studentUid == currentUserId && it.batchCloudId == bCloudId
        }
        if (existing?.blocked == true) {
            showToast("Access blocked by Admin. Contact support.")
            return
        }
        if (batch.isEnrolled || batch.id in enrolledBatchIds.value || existing != null) {
            openCourseStudy(batch)
            return
        }
        viewModelScope.launch {
            repository.setBatchEnrolled(batch.id, true)
            val updatedSet = (themePrefs.enrolledBatchIds.first() + batch.id).toMutableSet()
            themePrefs.setEnrolledBatchIds(updatedSet)
            val enrollDocId = "${currentUserId}_$bCloudId".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            repository.upsertEnrollment(
                CourseEnrollmentEntity(
                    cloudId = enrollDocId,
                    studentUid = currentUserId,
                    studentName = studentDisplayName.value.ifBlank { "Student" },
                    studentEmail = authEmail.orEmpty(),
                    batchCloudId = bCloudId,
                    batchTitle = batch.title,
                    blocked = false
                )
            )
            if (!isTestingMode) {
                cloudRepo.updateEnrolledBatches(updatedSet.sorted().joinToString(","))
                cloudRepo.createCmsEnrollment(
                    forcedDocId = enrollDocId,
                    studentName = studentDisplayName.value.ifBlank { "Student" },
                    studentEmail = authEmail.orEmpty(),
                    batchCloudId = bCloudId,
                    batchTitle = batch.title
                )
            }
            triggerConfetti()
            showToast("✓ Enrolled in ${batch.title}! Tap Study to start.")
        }
    }

    fun isEnrollmentBlocked(batch: BatchEntity): Boolean {
        val bCloudId = batch.cloudId.ifBlank { "local_batch_${batch.id}" }
        return enrollments.value.any {
            it.studentUid == currentUserId && it.batchCloudId == bCloudId && it.blocked
        }
    }

    fun adminToggleBlockEnrollment(enrollment: CourseEnrollmentEntity, blocked: Boolean) {
        viewModelScope.launch {
            repository.setEnrollmentBlockedLocal(enrollment, blocked)
            if (!isTestingMode && enrollment.cloudId.isNotBlank()) {
                cloudRepo.adminSetEnrollmentBlocked(enrollment.cloudId, blocked)
            }
            showToast(if (blocked) "🚫 Blocked ${enrollment.studentName}" else "✓ Unblocked ${enrollment.studentName}")
        }
    }

    fun openCourseStudy(batch: BatchEntity) {
        if (isEnrollmentBlocked(batch) && !isRuntimeAdmin) {
            showToast("Access blocked by Admin for ${batch.title}")
            return
        }
        _activeCourseStudy.value = batch
    }

    fun closeCourseStudy() {
        _activeCourseStudy.value = null
    }

    fun openFullScreenPdf(title: String, url: String) {
        if (url.isBlank()) {
            showToast("PDF link is empty")
            return
        }
        _activeFullScreenPdf.value = FullScreenPdfRequest(title.ifBlank { "Document.pdf" }, url)
    }

    fun closeFullScreenPdf() {
        _activeFullScreenPdf.value = null
    }

    fun setShowCurrentAffairs(show: Boolean) {
        _showCurrentAffairsScreen.value = show
    }

    fun openSeriesTestRunner(test: SeriesTestEntity) {
        _activeSeriesTestRunner.value = test
    }

    fun closeSeriesTestRunner() {
        _activeSeriesTestRunner.value = null
    }

    fun sendCourseDoubt(batchCloudId: String, message: String, isTeacher: Boolean = false) {
        val clean = message.trim()
        if (clean.isEmpty() || batchCloudId.isBlank()) return
        val now = System.currentTimeMillis()
        val key = "$batchCloudId|$clean|$isTeacher"
        if (key == lastDoubtSentKey && now - lastDoubtSentAt < 1500L) return
        lastDoubtSentKey = key
        lastDoubtSentAt = now

        val sender = if (isTeacher) "Teacher / Admin" else studentDisplayName.value.ifBlank { "Student" }
        val timeLabel = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        val preId = cloudRepo.newDocId("cms_course_doubts").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") }
        viewModelScope.launch {
            repository.saveCourseDoubt(
                CourseDoubtEntity(
                    cloudId = preId,
                    batchCloudId = batchCloudId,
                    senderUid = currentUserId,
                    senderName = sender,
                    isTeacher = isTeacher,
                    message = clean,
                    timestampLabel = timeLabel
                )
            )
            if (!isTestingMode) {
                cloudRepo.sendCmsCourseDoubt(
                    forcedDocId = preId,
                    batchCloudId = batchCloudId,
                    senderName = sender,
                    isTeacher = isTeacher,
                    message = clean,
                    timestampLabel = timeLabel
                )
            }
        }
    }

    fun toggleCustomCourseLecture(lectureId: Long) {
        viewModelScope.launch {
            val current = themePrefs.customCourseLectureIds.first().toMutableSet()
            val added = if (lectureId in current) {
                current.remove(lectureId)
                false
            } else {
                current.add(lectureId)
                true
            }
            themePrefs.setCustomCourseLectureIds(current)
            showToast(if (added) "Added to My Personal Course ✓" else "Removed from My Course")
        }
    }

    fun activeExamOption(): ExamOption =
        EXAM_CATALOG.find { it.id == _selectedExamId.value } ?: EXAM_CATALOG.first()

    fun cycleThemeMode() {
        val next = when (themeMode.value) {
            AppThemeMode.DARK -> AppThemeMode.LIGHT
            AppThemeMode.LIGHT -> AppThemeMode.SYSTEM
            AppThemeMode.SYSTEM -> AppThemeMode.DARK
        }
        viewModelScope.launch { themePrefs.setThemeMode(next) }
        showToast("Theme: ${next.label} Mode")
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        if (tab != MainTab.TOOLS) {
            _toolDestination.value = ToolDestination.HUB
        }
    }

    fun openTool(destination: ToolDestination) {
        _selectedTab.value = MainTab.TOOLS
        _toolDestination.value = destination
    }

    fun openOmrShortcut() {
        _showPinkOmrPage.value = true
    }

    fun setShowPinkOmrPage(show: Boolean) {
        _showPinkOmrPage.value = show
    }

    fun consumeOmrShortcut() {
        _launchOmrImmediately.value = false
    }

    fun launchQuizWithQuestions(list: List<QuestionEntity>, omrMode: Boolean = false) {
        _activeOmrOverride.value = list
        _launchOmrImmediately.value = omrMode
        _selectedTab.value = MainTab.TESTS
    }

    fun clearOmrOverride() {
        _activeOmrOverride.value = null
    }

    // Video / Standalone PDF Player flow
    fun requestPlayLecture(lecture: LectureEntity) {
        val isStandalonePdf = lecture.contentType == "PDF" ||
            (lecture.videoUrl.isBlank() && lecture.youtubeId.isBlank() && lecture.pdfUrl.isNotBlank())
        if (isStandalonePdf && lecture.pdfUrl.isNotBlank()) {
            openFullScreenPdf(lecture.pdfTitle.ifBlank { lecture.title }, lecture.pdfUrl)
            return
        }
        _pendingLectureForSelector.value = lecture
    }

    fun dismissPlayerSelector() {
        _pendingLectureForSelector.value = null
    }

    fun startLectureWithEngine(engine: PlayerEngineMode) {
        val lecture = _pendingLectureForSelector.value ?: return
        _pendingLectureForSelector.value = null
        _activePlayerEngine.value = engine
        _activeLecture.value = lecture
    }

    fun closeVideoPlayer() {
        _activeLecture.value = null
    }

    fun switchPlayerEngine(engine: PlayerEngineMode) {
        _activePlayerEngine.value = engine
    }

    fun toggleLectureCompleted(lecture: LectureEntity, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleLectureCompleted(lecture.id, completed, lecture.durationSec)
            cloudRepo.saveVideoProgress(
                lectureId = lecture.id,
                lastPositionSec = (if (completed) lecture.durationSec else 0).toLong(),
                totalDurationSec = lecture.durationSec.toLong(),
                completed = completed,
            )
            syncStatsToCloud()
            _activeLecture.value = _activeLecture.value?.takeIf { it.id == lecture.id }?.copy(isCompleted = completed)
            if (completed) {
                triggerConfetti()
                showToast("Class completed! +40 XP synced to Cloud")
            }
        }
    }

    fun saveVideoPosition(lectureId: Long, positionSec: Int, totalDurationSec: Int) {
        viewModelScope.launch {
            repository.saveVideoPosition(lectureId, positionSec, totalDurationSec)
            val existingCompleted = videoProgress.value.find { it.lectureId == lectureId }?.isCompleted ?: false
            cloudRepo.saveVideoProgress(
                lectureId = lectureId,
                lastPositionSec = positionSec.toLong(),
                totalDurationSec = totalDurationSec.toLong(),
                completed = existingCompleted,
            )
        }
    }

    fun saveTimestampNote(lectureId: Long, timestampSec: Int, text: String) {
        if (text.isBlank()) return
        val clean = text.trim()
        viewModelScope.launch {
            repository.saveNote(lectureId, timestampSec, clean)
            cloudRepo.saveNote(lectureId, timestampSec.toLong(), clean)
            syncStatsToCloud()
            showToast("Note synced at [${YouTubeUtils.formatTimestamp(timestampSec)}]")
        }
    }

    fun deleteNote(note: LectureNoteEntity) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    fun sendChat(lectureId: Long, message: String, timeLabel: String) {
        if (message.isBlank()) return
        val clean = message.trim()
        val now = System.currentTimeMillis()
        val key = "$lectureId|$clean"
        if (key == lastChatSentKey && now - lastChatSentAt < 1500L) return
        lastChatSentKey = key
        lastChatSentAt = now

        val senderName = studentDisplayName.value.ifBlank { "Student" }
        val preId = cloudRepo.newDocId("cms_chat_messages")
            .ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") }
        viewModelScope.launch {
            // Save locally WITH pre-allocated cloudId so Firestore listener never creates a 2nd copy
            repository.sendChatMessage(lectureId, senderName, clean, timeLabel, cloudId = preId)
            if (isTestingMode) {
                showToast("Chat sirf local save hua — sabhi phones par bhejne ke liye Google se login karein.")
            } else {
                cloudRepo.sendCmsChatMessage(
                    lectureId = lectureId,
                    senderName = senderName,
                    message = clean,
                    timestampLabel = timeLabel,
                    forcedDocId = preId
                ).onFailure {
                    showToast("Chat cloud sync fail — internet ya Google login check karein.")
                }
            }
        }
    }

    suspend fun checkLiveOpponent(examTag: String): String? {
        val found = cloudRepo.findWaitingOpponent(examTag).getOrNull()
        if (found != null) {
            return found.hostName.ifBlank { "Live Student" }
        }
        val created = cloudRepo.createWaitingMatch(studentDisplayName.value, examTag).getOrNull()
        if (!created.isNullOrBlank()) {
            activeWaitingMatchId = created
        }
        return null
    }

    fun cancelWaitingMatch() {
        val id = activeWaitingMatchId
        activeWaitingMatchId = ""
        if (id.isNotBlank()) {
            viewModelScope.launch { cloudRepo.deleteLiveMatch(id) }
        }
    }

    // Overlays
    fun setShowDoubtSheet(show: Boolean) {
        _showDoubtSheet.value = show
    }

    fun setShowSavedVault(show: Boolean) {
        _showSavedVault.value = show
    }

    fun setShowAdminPanel(show: Boolean) {
        _showAdminPanel.value = show
        if (show) refreshBackupPreview()
    }

    fun setShowNotifications(show: Boolean) {
        _showNotificationsSheet.value = show
    }

    fun setShowMainsDialog(show: Boolean) {
        _showMainsDialog.value = show
    }

    fun setShowMainsEval(show: Boolean) {
        _showMainsEvalScreen.value = show
    }

    // Bookmarks, Mistakes, XP
    fun toggleAffairBookmark(item: CurrentAffairEntity) {
        val next = !item.isBookmarked
        viewModelScope.launch {
            repository.toggleAffairBookmark(item.id, next)
            cloudRepo.upsertBookmark("affair", item.id.toString(), next, item.headline, item.tag)
            showToast(if (next) "Saved & synced to Vault" else "Removed from Vault")
        }
    }

    fun toggleQuestionBookmark(q: QuestionEntity) {
        val next = !q.isBookmarked
        viewModelScope.launch {
            repository.toggleQuestionBookmark(q.id, next)
            cloudRepo.upsertBookmark("question", q.id.toString(), next, q.questionText, q.examTag)
        }
    }

    fun markQuestionMistake(q: QuestionEntity, isMistake: Boolean) {
        viewModelScope.launch {
            repository.markQuestionMistake(q.id, isMistake)
            cloudRepo.upsertBookmark("mistake", q.id.toString(), isMistake, q.questionText, q.subjectTag)
        }
    }

    fun toggleVocabMastered(card: VocabCardEntity) {
        viewModelScope.launch {
            repository.toggleVocabMastered(card.id, !card.isMastered)
        }
    }

    fun toggleTrackItem(item: CustomTrackItemEntity) {
        viewModelScope.launch {
            repository.toggleTrackItem(item.id, !item.isSelected)
        }
    }

    fun markPdfDownloaded(pdf: PdfResourceEntity) {
        viewModelScope.launch {
            repository.markPdfDownloaded(pdf.id)
            showToast("${pdf.title} saved offline!")
        }
    }

    fun rewardXp(xp: Int, minutes: Int = 0) {
        viewModelScope.launch {
            repository.addXpAndMinutes(xp, minutes)
            syncStatsToCloud()
        }
    }

    private suspend fun syncStatsToCloud() {
        val s = repository.stats.first() ?: StudyStatEntity()
        cloudRepo.updateStats(
            xpPoints = s.xpPoints.toLong(),
            streakDays = s.streakDays.toLong().coerceAtLeast(1L),
            todayMinutes = s.todayMinutes.toLong(),
            dailyGoalMinutes = s.dailyGoalMinutes.toLong().coerceIn(10L, 1440L),
        )
    }

    fun saveMainsAnswer(prompt: String, userAnswer: String, modelAnswer: String) {
        viewModelScope.launch {
            repository.saveMainsAnswer(prompt, userAnswer, modelAnswer)
            cloudRepo.saveMainsAnswer(prompt, userAnswer, modelAnswer)
            syncStatsToCloud()
            triggerConfetti()
            showToast("Mains answer saved to Cloud! +50 XP")
        }
    }

    // AI Doubt Engine
    fun askAiDoubt(question: String, image: Bitmap?) {
        viewModelScope.launch {
            _doubtState.value = AiDoubtUiState.Loading
            try {
                val full = aiRepository.solveDoubtStream(
                    question = question,
                    image = image,
                    examTag = activeExamOption().title
                ) { partial ->
                    _doubtState.value = AiDoubtUiState.Streaming(partial)
                }
                if (full.isNotBlank()) {
                    _doubtState.value = AiDoubtUiState.Success(full)
                    repository.addXpAndMinutes(15, 5)
                    syncStatsToCloud()
                } else {
                    _doubtState.value = AiDoubtUiState.Error("Empty response received. Please rephrase your doubt.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "Doubt AI timeout", e)
                _doubtState.value = AiDoubtUiState.Error("AI Mentor timed out. Check connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Doubt AI failed", e)
                _doubtState.value = AiDoubtUiState.Error(e.localizedMessage ?: "Failed to solve doubt.")
            }
        }
    }

    fun resetDoubtState() {
        _doubtState.value = AiDoubtUiState.Idle
    }

    // AI Test Generator
    fun generateAiTest(topic: String, examTag: String, count: Int, difficulty: String) {
        viewModelScope.launch {
            _aiQuizState.value = AiQuizUiState.Loading
            try {
                val generated = aiRepository.generateTestQuestions(topic, examTag, count, difficulty)
                _aiQuizState.value = AiQuizUiState.Success(generated)
                triggerConfetti()
                repository.addXpAndMinutes(25, 5)
                syncStatsToCloud()
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "AI Quiz timeout", e)
                _aiQuizState.value = AiQuizUiState.Error("Test generation timed out. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "AI Quiz failed", e)
                _aiQuizState.value = AiQuizUiState.Error(e.localizedMessage ?: "Failed to generate test.")
            }
        }
    }

    fun saveAiQuestionsToBank(list: List<QuestionEntity>) {
        viewModelScope.launch {
            repository.addQuestions(list)
            showToast("Saved ${list.size} AI questions to Question Bank!")
        }
    }

    // Gemini RAS Mains Question Paper Generator
    fun generateMainsPaper(topic: String, maxMarks: Int) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _isGeneratingPaper.value = true
            try {
                val paper = aiRepository.generateMainsQuestionPaper(topic.trim(), maxMarks)
                _generatedPaper.value = paper
                showToast("RAS Mains paper generated ($maxMarks Marks)!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Mains paper gen failed", e)
                showToast("Could not generate paper: ${e.localizedMessage ?: "Retry"}")
            } finally {
                _isGeneratingPaper.value = false
            }
        }
    }

    // Gemini Red-Pen RAS Mains Copy Evaluator + Room & Firestore Scorecard Sync
    fun evaluateMainsCopy(
        questionPrompt: String,
        maxMarks: Int,
        answerBitmap: Bitmap?,
        typedAnswer: String
    ) {
        if (answerBitmap == null && typedAnswer.isBlank()) {
            showToast("Upload a copy photo or type your answer first.")
            return
        }
        viewModelScope.launch {
            _mainsEvalState.value = MainsEvalUiState.Loading
            try {
                val eval = aiRepository.evaluateMainsAnswerWithRedPen(
                    questionPrompt = questionPrompt.ifBlank { "RAS Mains Practice Question" },
                    maxMarks = maxMarks,
                    answerBitmap = answerBitmap,
                    typedAnswer = typedAnswer
                )
                val markedDataUri = withContext(Dispatchers.Default) {
                    val annotated = RedPenAnnotator.renderCheckedSheet(
                        source = answerBitmap,
                        typedText = typedAnswer,
                        marksAwarded = eval.marksAwarded,
                        maxMarks = eval.maxMarks,
                        gradeLabel = eval.gradeLabel,
                        annotations = eval.annotations
                    )
                    RedPenAnnotator.bitmapToCompactDataUri(annotated)
                }
                val sName = studentDisplayName.value.ifBlank { "Student" }
                val localCard = repository.saveScorecard(
                    MainsScorecardEntity(
                        studentName = sName,
                        studentEmail = authEmail.orEmpty(),
                        studentPhotoUrl = userPhotoUrl.value.orEmpty(),
                        questionPrompt = questionPrompt,
                        marksAwarded = eval.marksAwarded,
                        maxMarks = eval.maxMarks,
                        gradeLabel = eval.gradeLabel,
                        overallRemark = eval.overallRemark,
                        strengths = eval.strengths,
                        improvements = eval.improvements,
                        modelAnswer = eval.modelAnswer,
                        markedImageDataUri = markedDataUri
                    )
                )
                val cloudRes = cloudRepo.saveMainsScorecard(
                    studentName = localCard.studentName,
                    studentEmail = localCard.studentEmail,
                    studentPhotoUrl = localCard.studentPhotoUrl,
                    questionPrompt = localCard.questionPrompt,
                    marksAwarded = localCard.marksAwarded,
                    maxMarks = localCard.maxMarks,
                    gradeLabel = localCard.gradeLabel,
                    overallRemark = localCard.overallRemark,
                    strengths = localCard.strengths,
                    improvements = localCard.improvements,
                    modelAnswer = localCard.modelAnswer,
                    markedImageDataUri = localCard.markedImageDataUri
                )
                val finalCard = cloudRes.getOrNull()?.let { cid ->
                    repository.saveScorecard(localCard.copy(cloudId = cid))
                } ?: localCard

                _mainsEvalState.value = MainsEvalUiState.Success(finalCard)
                repository.addXpAndMinutes(60, 15)
                syncStatsToCloud()
                triggerConfetti()
                showToast("Red-Pen Scorecard saved! +60 XP")
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "Red-pen evaluation timeout", e)
                _mainsEvalState.value = MainsEvalUiState.Error("Evaluation timed out. Check network and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Red-pen evaluation failed", e)
                _mainsEvalState.value = MainsEvalUiState.Error(e.localizedMessage ?: "Evaluation failed. Please retry.")
            }
        }
    }

    fun resetMainsEval() {
        _mainsEvalState.value = MainsEvalUiState.Idle
    }

    // Dynamic Gemini Rajasthan Flowchart & Pie Chart Studio
    fun refreshRajVisualInsight(topic: String) {
        viewModelScope.launch {
            _rajVisualLoading.value = true
            _rajVisualError.value = null
            try {
                val insight = aiRepository.generateRajasthanVisualInsight(topic)
                if (insight.flowchartSteps.isNotEmpty() || insight.pieSlices.isNotEmpty()) {
                    _rajVisualInsight.value = insight
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("MainViewModel", "Visual insight refresh failed", e)
                _rajVisualError.value = "Showing cached chart — tap ✨ to refresh online."
            } finally {
                _rajVisualLoading.value = false
            }
        }
    }

    // AI Trick Maker (Gemini Mnemonics & Shortcuts)
    fun generateAiTricks(topic: String, examTag: String, style: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isBlank()) {
            _aiTrickState.value = AiTrickUiState.Error("Please enter a topic first (e.g. Rajasthan 41 Districts).")
            return
        }
        viewModelScope.launch {
            _aiTrickState.value = AiTrickUiState.Loading
            try {
                val res = aiRepository.generateMemoryTricks(cleanTopic, examTag, style)
                if (res.cards.isEmpty()) {
                    _aiTrickState.value = AiTrickUiState.Error("No tricks returned. Try a clearer topic.")
                } else {
                    _aiTrickState.value = AiTrickUiState.Success(res)
                    repository.addXpAndMinutes(20, 3)
                    syncStatsToCloud()
                    showToast("3 AI Memory Tricks Ready! +20 XP")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("MainViewModel", "Trick maker timed out", e)
                _aiTrickState.value = AiTrickUiState.Error("Request timed out. Check internet and tap Generate again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MainViewModel", "Trick maker failed", e)
                _aiTrickState.value = AiTrickUiState.Error(e.localizedMessage ?: "Failed to generate AI tricks.")
            }
        }
    }

    fun resetAiTricks() {
        _aiTrickState.value = AiTrickUiState.Idle
    }

    fun saveTrickCard(topic: String, card: AiTrickCard) {
        viewModelScope.launch {
            val current = parseSavedTricksJson(themePrefs.savedTricksJson.first()).toMutableList()
            if (current.any { it.shortTrick == card.shortTrick && it.title == card.title }) {
                showToast("Already saved in Tricks Vault!")
                return@launch
            }
            current.add(
                0,
                SavedTrickItem(
                    topic = topic,
                    title = card.title,
                    shortTrick = card.shortTrick,
                    breakdown = card.breakdown,
                    explanation = card.explanation,
                    examTip = card.examTip
                )
            )
            themePrefs.setSavedTricksJson(encodeSavedTricksJson(current.take(60)))
            showToast("Trick saved to Vault! ✓")
        }
    }

    fun deleteSavedTrick(item: SavedTrickItem) {
        viewModelScope.launch {
            val current = parseSavedTricksJson(themePrefs.savedTricksJson.first())
                .filterNot { it.savedAt == item.savedAt && it.shortTrick == item.shortTrick }
            themePrefs.setSavedTricksJson(encodeSavedTricksJson(current))
            showToast("Saved trick removed")
        }
    }

    private fun parseSavedTricksJson(raw: String): List<SavedTrickItem> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val brArr = o.optJSONArray("breakdown")
                val breakdown = buildList {
                    if (brArr != null) {
                        for (j in 0 until brArr.length()) add(brArr.optString(j))
                    }
                }
                add(
                    SavedTrickItem(
                        topic = o.optString("topic", ""),
                        title = o.optString("title", ""),
                        shortTrick = o.optString("shortTrick", ""),
                        breakdown = breakdown,
                        explanation = o.optString("explanation", ""),
                        examTip = o.optString("examTip", ""),
                        savedAt = o.optLong("savedAt", 0L)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun encodeSavedTricksJson(items: List<SavedTrickItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("topic", item.topic)
                put("title", item.title)
                put("shortTrick", item.shortTrick)
                put("breakdown", JSONArray(item.breakdown))
                put("explanation", item.explanation)
                put("examTip", item.examTip)
                put("savedAt", item.savedAt)
            })
        }
        return arr.toString()
    }

    // Admin Full CRUD (Courses synced to Firestore)
    fun adminSaveBatch(batch: BatchEntity) {
        viewModelScope.launch {
            val prepared = if (batch.cloudId.isBlank()) {
                val preId = cloudRepo.newDocId("cms_batches").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") }
                batch.copy(cloudId = preId)
            } else batch
            val saved = repository.saveBatchWithId(prepared)
            if (!isTestingMode) {
                cloudRepo.saveCmsBatch(
                    cloudId = saved.cloudId,
                    title = saved.title,
                    targetExam = saved.targetExam,
                    teacherName = saved.teacherName,
                    description = saved.description,
                    bannerColorHex = saved.bannerColorHex,
                    bannerSecondaryHex = saved.bannerSecondaryHex,
                    imageUrl = saved.imageUrl,
                    khazana = saved.isKhazana,
                    published = saved.published
                ).onSuccess {
                    showToast(if (batch.id == 0L) "✓ Course published to Cloud!" else "✓ Course updated!")
                }.onFailure {
                    showToast("Course saved locally (Cloud needs admin Google login)")
                }
            } else {
                showToast("⚠️ Sirf is phone par save hua! Sabhi phones par bhejne ke liye Google Admin (mohitkansana82@gmail.com) se login karein.")
            }
            refreshBackupPreview()
        }
    }

    fun adminDeleteBatch(batch: BatchEntity) {
        viewModelScope.launch {
            repository.deleteBatch(batch)
            if (!isTestingMode && batch.cloudId.isNotBlank()) {
                cloudRepo.deleteCmsBatch(batch.cloudId)
            }
            showToast("Course deleted")
            refreshBackupPreview()
        }
    }

    fun adminSaveLecture(lecture: LectureEntity, alsoAddFreePdfToLibrary: Boolean = false, onDone: (Boolean) -> Unit = {}) {
        val now = System.currentTimeMillis()
        val dedupeKey = "${lecture.id}|${lecture.batchId}|${lecture.title.trim()}|${lecture.videoUrl.trim()}|${lecture.pdfUrl.trim()}"
        if (lecture.id == 0L && dedupeKey == lastLectureSaveKey && now - lastLectureSaveAt < 2000L) {
            onDone(true)
            return
        }
        lastLectureSaveKey = dedupeKey
        lastLectureSaveAt = now

        viewModelScope.launch {
            val prepared = if (lecture.cloudId.isBlank()) {
                val preId = cloudRepo.newDocId("cms_lectures")
                    .ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") }
                lecture.copy(cloudId = preId)
            } else {
                lecture
            }
            val saved = repository.saveLectureWithId(prepared)
            if (alsoAddFreePdfToLibrary && saved.pdfUrl.isNotBlank()) {
                repository.savePdfResource(
                    PdfResourceEntity(
                        title = saved.pdfTitle.ifBlank { saved.title },
                        subject = saved.chapterName.ifBlank { "Free Notes" },
                        examTag = if (saved.batchId == 0L && saved.batchCloudId.isBlank()) "FREE OPEN" else "COURSE PDF",
                        pages = 12,
                        isDownloaded = false,
                        isAudioAvailable = false,
                        summaryText = "${saved.title} • ${saved.teacherName}\nDrive Link: ${saved.pdfUrl}"
                    )
                )
            }
            if (!isTestingMode) {
                val syncRes = cloudRepo.saveCmsLecture(
                    cloudId = saved.cloudId,
                    batchId = saved.batchId,
                    chapterName = saved.chapterName,
                    title = saved.title,
                    teacherName = saved.teacherName,
                    videoUrl = saved.videoUrl,
                    youtubeId = saved.youtubeId,
                    pdfTitle = saved.pdfTitle,
                    pdfUrl = saved.pdfUrl,
                    defaultSpeed = saved.defaultSpeed,
                    durationSec = saved.durationSec,
                    live = saved.isLive,
                    published = true,
                    batchCloudId = saved.batchCloudId,
                    contentType = saved.contentType
                )
                syncRes.onSuccess {
                    val scopeLabel = if (saved.batchId == 0L && saved.batchCloudId.isBlank()) "Free Open" else "Course"
                    showToast("✓ $scopeLabel content synced to Cloud!")
                }.onFailure { err ->
                    Log.w("MainViewModel", "Cloud lecture sync failed", err)
                    showToast("Saved locally (Cloud sync error: ${err.message?.take(42) ?: "Check admin login"})")
                }
            } else {
                showToast("⚠️ Sirf is phone par save hua! Sabhi phones par sync karne ke liye Google Admin se login karein.")
            }
            refreshBackupPreview()
            onDone(true)
        }
    }

    fun adminDeleteLecture(lecture: LectureEntity) {
        viewModelScope.launch {
            repository.deleteLecture(lecture)
            if (!isTestingMode && lecture.cloudId.isNotBlank()) {
                cloudRepo.deleteCmsLecture(lecture.cloudId)
            }
            showToast("Content deleted")
            refreshBackupPreview()
        }
    }

    // Admin Test Series + Tests + Questions (Manual & JSON Bulk Import)
    fun adminSaveTestSeries(series: TestSeriesEntity) {
        viewModelScope.launch {
            val prepared = if (series.cloudId.isBlank()) {
                series.copy(cloudId = cloudRepo.newDocId("cms_test_series").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") })
            } else series
            val saved = repository.saveTestSeries(prepared)
            if (!isTestingMode) {
                cloudRepo.saveCmsTestSeries(
                    cloudId = saved.cloudId,
                    title = saved.title,
                    examTag = saved.examTag,
                    description = saved.description,
                    imageUrl = saved.imageUrl,
                    linkedBatchCloudId = saved.linkedBatchCloudId,
                    orderIndex = saved.orderIndex,
                    published = saved.published
                ).onSuccess {
                    showToast("✓ Test Series synced to Cloud!")
                }.onFailure {
                    showToast("Saved locally (Cloud needs admin Google login)")
                }
            } else {
                showToast("✓ Test Series saved (Test Mode)")
            }
        }
    }

    fun adminDeleteTestSeries(series: TestSeriesEntity) {
        viewModelScope.launch {
            repository.deleteTestSeries(series)
            if (!isTestingMode && series.cloudId.isNotBlank()) cloudRepo.deleteCmsTestSeries(series.cloudId)
            showToast("Test Series deleted")
        }
    }

    fun adminSaveSeriesTest(test: SeriesTestEntity) {
        viewModelScope.launch {
            val prepared = if (test.cloudId.isBlank()) {
                test.copy(cloudId = cloudRepo.newDocId("cms_series_tests").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") })
            } else test
            val saved = repository.saveSeriesTest(prepared)
            if (!isTestingMode) {
                cloudRepo.saveCmsSeriesTest(
                    cloudId = saved.cloudId,
                    seriesCloudId = saved.seriesCloudId,
                    linkedBatchCloudId = saved.linkedBatchCloudId,
                    title = saved.title,
                    durationMin = saved.durationMin,
                    marksPerCorrect = saved.marksPerCorrect,
                    negativeMarks = saved.negativeMarks,
                    published = saved.published
                ).onSuccess {
                    showToast("✓ Test saved & synced!")
                }.onFailure {
                    showToast("Test saved locally (Cloud needs admin Google login)")
                }
            } else {
                showToast("✓ Test saved (Test Mode)")
            }
        }
    }

    fun adminDeleteSeriesTest(test: SeriesTestEntity) {
        viewModelScope.launch {
            repository.deleteSeriesTest(test)
            if (!isTestingMode && test.cloudId.isNotBlank()) cloudRepo.deleteCmsSeriesTest(test.cloudId)
            showToast("Test deleted")
        }
    }

    fun adminSaveSeriesQuestion(q: SeriesQuestionEntity) {
        viewModelScope.launch {
            val prepared = if (q.cloudId.isBlank()) {
                q.copy(cloudId = cloudRepo.newDocId("cms_series_questions").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") })
            } else q
            val saved = repository.saveSeriesQuestion(prepared)
            if (!isTestingMode) {
                cloudRepo.saveCmsSeriesQuestion(
                    cloudId = saved.cloudId,
                    testCloudId = saved.testCloudId,
                    questionText = saved.questionText,
                    optionA = saved.optionA,
                    optionB = saved.optionB,
                    optionC = saved.optionC,
                    optionD = saved.optionD,
                    correctIndex = saved.correctIndex,
                    explanation = saved.explanation,
                    imageUrl = saved.imageUrl,
                    orderIndex = saved.orderIndex
                ).onSuccess {
                    showToast("✓ Question synced!")
                }.onFailure {
                    showToast("Saved locally (Cloud needs admin Google login)")
                }
            } else {
                showToast("✓ Question saved (Test Mode)")
            }
        }
    }

    fun adminDeleteSeriesQuestion(q: SeriesQuestionEntity) {
        viewModelScope.launch {
            repository.deleteSeriesQuestion(q)
            if (!isTestingMode && q.cloudId.isNotBlank()) cloudRepo.deleteCmsSeriesQuestion(q.cloudId)
            showToast("Question removed")
        }
    }

    fun adminBulkImportQuestionsJson(testCloudId: String, rawJson: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val res = runCatching {
                val arr = JSONArray(rawJson.trim())
                var count = 0
                val existingCount = seriesQuestionsList.value.count { it.testCloudId == testCloudId }
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val qText = o.optString("question", o.optString("questionText", "")).trim()
                    if (qText.isBlank()) continue
                    val optsArr = o.optJSONArray("options")
                    val optA = if (optsArr != null && optsArr.length() > 0) optsArr.optString(0) else o.optString("optionA", o.optString("a", ""))
                    val optB = if (optsArr != null && optsArr.length() > 1) optsArr.optString(1) else o.optString("optionB", o.optString("b", ""))
                    val optC = if (optsArr != null && optsArr.length() > 2) optsArr.optString(2) else o.optString("optionC", o.optString("c", ""))
                    val optD = if (optsArr != null && optsArr.length() > 3) optsArr.optString(3) else o.optString("optionD", o.optString("d", ""))
                    val rawCorrect = o.opt("correctIndex") ?: o.opt("answer") ?: 0
                    val correctIdx = when (rawCorrect) {
                        is Number -> rawCorrect.toInt().coerceIn(0, 3)
                        is String -> when (rawCorrect.trim().uppercase()) {
                            "A", "0" -> 0
                            "B", "1" -> 1
                            "C", "2" -> 2
                            "D", "3" -> 3
                            else -> 0
                        }
                        else -> 0
                    }
                    val exp = o.optString("explanation", "")
                    val preId = cloudRepo.newDocId("cms_series_questions").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") }
                    val entity = SeriesQuestionEntity(
                        cloudId = preId,
                        testCloudId = testCloudId,
                        questionText = qText,
                        optionA = optA,
                        optionB = optB,
                        optionC = optC,
                        optionD = optD,
                        correctIndex = correctIdx,
                        explanation = exp,
                        orderIndex = existingCount + count
                    )
                    val saved = repository.saveSeriesQuestion(entity)
                    if (!isTestingMode) {
                        cloudRepo.saveCmsSeriesQuestion(
                            cloudId = saved.cloudId,
                            testCloudId = saved.testCloudId,
                            questionText = saved.questionText,
                            optionA = saved.optionA,
                            optionB = saved.optionB,
                            optionC = saved.optionC,
                            optionD = saved.optionD,
                            correctIndex = saved.correctIndex,
                            explanation = saved.explanation,
                            imageUrl = saved.imageUrl,
                            orderIndex = saved.orderIndex
                        )
                    }
                    count++
                }
                count
            }
            res.onSuccess { count ->
                val msg = "✓ Imported $count questions!"
                showToast(msg)
                onResult(msg)
            }.onFailure { err ->
                val msg = "JSON error: ${err.localizedMessage?.take(60)}"
                showToast(msg)
                onResult(msg)
            }
        }
    }

    fun adminSaveOmrTest(test: OmrTestEntity) {
        viewModelScope.launch {
            val prepared = if (test.cloudId.isBlank()) {
                test.copy(cloudId = cloudRepo.newDocId("cms_omr_tests").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") })
            } else test
            val saved = repository.saveOmrTest(prepared)
            val syncRes = cloudRepo.saveCmsOmrTest(
                cloudId = saved.cloudId,
                title = saved.title,
                examTag = saved.examTag,
                questionCount = saved.questionCount,
                marksPerCorrect = saved.marksPerCorrect,
                negativeMarks = saved.negativeMarks,
                answerKey = saved.answerKey,
                published = saved.isPublished
            )
            syncRes.onSuccess {
                showToast(if (test.id == 0L) "Online OMR Test synced to Cloud!" else "Online OMR Test updated!")
            }.onFailure {
                showToast("OMR saved locally (Cloud requires admin Google account)")
            }
            refreshBackupPreview()
        }
    }

    fun adminDeleteOmrTest(test: OmrTestEntity) {
        viewModelScope.launch {
            repository.deleteOmrTest(test)
            if (test.cloudId.isNotBlank()) {
                cloudRepo.deleteCmsOmrTest(test.cloudId)
            }
            showToast("OMR Test deleted")
            refreshBackupPreview()
        }
    }

    fun adminSaveCurrentAffair(item: CurrentAffairEntity) {
        viewModelScope.launch {
            val prepared = if (item.cloudId.isBlank()) {
                item.copy(cloudId = cloudRepo.newDocId("cms_affairs").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") })
            } else item
            val saved = repository.saveCurrentAffair(prepared)
            cloudRepo.saveCmsAffair(
                cloudId = saved.cloudId,
                headline = saved.headline,
                dateLabel = saved.date,
                category = saved.category,
                summary = saved.summary,
                tag = saved.tag,
                imageUrl = saved.imageUrl
            ).onSuccess {
                showToast(if (item.id == 0L) "Current Affair synced to Cloud!" else "Cloud Affair updated!")
            }.onFailure {
                showToast("Saved locally (Cloud requires admin Google account)")
            }
            refreshBackupPreview()
        }
    }

    fun adminDeleteCurrentAffair(item: CurrentAffairEntity) {
        viewModelScope.launch {
            repository.deleteCurrentAffair(item)
            if (item.cloudId.isNotBlank()) cloudRepo.deleteCmsAffair(item.cloudId)
            showToast("Current Affair deleted")
            refreshBackupPreview()
        }
    }

    fun adminSaveQuestion(q: QuestionEntity) {
        viewModelScope.launch {
            val prepared = if (q.cloudId.isBlank()) {
                q.copy(cloudId = cloudRepo.newDocId("cms_questions").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") })
            } else q
            val saved = repository.saveQuestion(prepared)
            cloudRepo.saveCmsQuestion(
                cloudId = saved.cloudId,
                subjectTag = saved.subjectTag,
                examTag = saved.examTag,
                category = saved.category,
                questionText = saved.questionText,
                optionA = saved.optionA,
                optionB = saved.optionB,
                optionC = saved.optionC,
                optionD = saved.optionD,
                correctIndex = saved.correctIndex,
                explanation = saved.explanation,
                imageUrl = saved.imageUrl
            ).onSuccess {
                showToast(if (q.id == 0L) "MCQ synced to Cloud Bank!" else "Cloud MCQ updated!")
            }.onFailure {
                showToast("Saved locally (Cloud requires admin Google account)")
            }
            refreshBackupPreview()
        }
    }

    fun adminDeleteQuestion(q: QuestionEntity) {
        viewModelScope.launch {
            repository.deleteQuestion(q)
            if (q.cloudId.isNotBlank()) cloudRepo.deleteCmsQuestion(q.cloudId)
            showToast("Question deleted")
            refreshBackupPreview()
        }
    }

    fun adminSendBroadcast(title: String, message: String, category: String) {
        val now = System.currentTimeMillis()
        val dedupeKey = "${title.trim()}|${message.trim()}|${category.trim()}"
        if (dedupeKey == lastBroadcastSentKey && now - lastBroadcastSentAt < 2500L) return
        lastBroadcastSentKey = dedupeKey
        lastBroadcastSentAt = now

        val preId = cloudRepo.newDocId("cms_notifications")
            .ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") }
        viewModelScope.launch {
            // Mark preId as seen AND save in Room BEFORE Firestore write so listener never fires a 2nd alert
            themePrefs.setLastNotifiedCloudId(preId)
            val local = repository.saveNotification(
                NotificationEntity(cloudId = preId, title = title, message = message, category = category)
            )
            onNewBroadcast(local)
            if (isTestingMode) {
                showToast("⚠️ Alert sirf isi phone par dikha! Sabhi phones par push notification bhejne ke liye Google Admin (mohitkansana82@gmail.com) se login karein.")
            } else {
                cloudRepo.sendBroadcastNotification(title, message, category, forcedDocId = preId)
                    .onSuccess {
                        showToast("✓ Broadcast pushed to ALL student phones!")
                    }.onFailure {
                        showToast("⚠️ Alert sirf local dikha! Push bhejne ke liye Google Admin (mohitkansana82@gmail.com) se login karein.")
                    }
            }
        }
    }

    fun adminDeleteNotification(notification: NotificationEntity) {
        viewModelScope.launch {
            repository.deleteNotification(notification)
            if (notification.cloudId.isNotBlank()) cloudRepo.deleteBroadcastNotification(notification.cloudId)
            showToast("Alert deleted")
        }
    }

    fun adminDeleteCloudChat(msg: CloudChatMessage) {
        viewModelScope.launch {
            cloudRepo.deleteCmsChatMessage(msg.id)
            showToast("Chat message removed")
        }
    }

    fun adminDeleteLocalChat(msg: ChatMessageEntity) {
        viewModelScope.launch {
            repository.deleteChatMessage(msg)
            showToast("Chat message removed")
        }
    }

    fun adminDeleteUser(user: UserProfileEntity) {
        viewModelScope.launch {
            repository.deleteUser(user)
            showToast("Removed ${user.name}")
            refreshBackupPreview()
        }
    }

    fun adminSaveRajSlide(slide: RajasthanSlideEntity) {
        viewModelScope.launch {
            val prepared = if (slide.cloudId.isBlank()) {
                slide.copy(cloudId = cloudRepo.newDocId("cms_raj_slides").ifBlank { java.util.UUID.randomUUID().toString().replace("-", "") })
            } else slide
            val saved = repository.saveRajasthanSlide(prepared)
            if (isTestingMode) {
                showToast("⚠️ Slide photo sirf isi phone par badli! Sabhi phones par dikhane ke liye Google Admin (mohitkansana82@gmail.com) se login karein.")
            } else {
                cloudRepo.saveCmsRajSlide(
                    cloudId = saved.cloudId,
                    title = saved.title,
                    factText = saved.factText,
                    category = saved.category,
                    statBadge = saved.statBadge,
                    imageSlot = saved.imageSlot,
                    imageUrl = saved.imageUrl,
                    orderIndex = saved.orderIndex
                ).onSuccess {
                    showToast(if (slide.id == 0L) "✓ Rajasthan Slide synced to ALL phones!" else "✓ Slide updated on ALL phones!")
                }.onFailure {
                    showToast("⚠️ Slide sirf local save hui! Sabhi phones ke liye Google Admin se login karein.")
                }
            }
        }
    }

    fun adminDeleteRajSlide(slide: RajasthanSlideEntity) {
        viewModelScope.launch {
            repository.deleteRajasthanSlide(slide)
            if (slide.cloudId.isNotBlank()) cloudRepo.deleteCmsRajSlide(slide.cloudId)
            showToast("Slide removed")
        }
    }

    fun adminRestore50Slides() {
        viewModelScope.launch {
            repository.restoreDefault50Slides()
            triggerConfetti()
            showToast("All 50 authentic Rajasthan GK slides restored!")
        }
    }

    fun adminSyncAll50SlidesToCloud() {
        if (isTestingMode) {
            showToast("⚠️ Sabhi 50 slides push karne ke liye Google Admin (mohitkansana82@gmail.com) se login karein.")
            return
        }
        viewModelScope.launch {
            val slides = rajasthanSlides.value.ifEmpty { RajasthanFactsSeed.all50Slides() }
            var ok = 0
            slides.forEachIndexed { idx, s ->
                val cid = s.cloudId.ifBlank { "raj_slide_${idx + 1}" }
                val prepared = s.copy(cloudId = cid, orderIndex = idx)
                repository.saveRajasthanSlide(prepared)
                val res = cloudRepo.saveCmsRajSlide(
                    cloudId = cid,
                    title = prepared.title,
                    factText = prepared.factText,
                    category = prepared.category,
                    statBadge = prepared.statBadge,
                    imageSlot = prepared.imageSlot,
                    imageUrl = prepared.imageUrl,
                    orderIndex = idx
                )
                if (res.isSuccess) ok++
            }
            showToast("✓ Synced $ok / ${slides.size} Rajasthan slides to Firebase Cloud!")
        }
    }

    fun adminDeleteScorecard(cloudId: String, localEntity: MainsScorecardEntity?) {
        viewModelScope.launch {
            if (localEntity != null) repository.deleteScorecard(localEntity)
            if (cloudId.isNotBlank()) cloudRepo.deleteMainsScorecard(cloudId)
            showToast("Scorecard removed")
        }
    }

    fun refreshBackupPreview() {
        viewModelScope.launch {
            _backupJsonPreview.value = repository.exportBackupJson()
        }
    }

    suspend fun getExportJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(json)
            result.onSuccess { msg ->
                showToast(msg)
                triggerConfetti()
                refreshBackupPreview()
            }.onFailure { err ->
                showToast("Import error: ${err.localizedMessage}")
            }
        }
    }

    fun resetAuthenticData() {
        viewModelScope.launch {
            repository.resetAllAuthenticData()
            showToast("Authentic syllabus data restored!")
            refreshBackupPreview()
        }
    }
}
