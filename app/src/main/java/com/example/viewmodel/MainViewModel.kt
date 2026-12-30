package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SuperEduRepository
import com.example.data.ai.SuperEduAiRepository
import com.example.data.local.*
import com.example.ui.theme.AppThemeMode
import com.example.util.YouTubeUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    AUTH,
    EXAM_CHOICE,
    MAIN
}

enum class MainTab(val label: String) {
    HOME("Home"),
    BATCHES("Batches"),
    TOOLS("Tools"),
    LIBRARY("Library"),
    TESTS("Tests")
}

enum class ToolDestination {
    HUB,
    SPEED_MATHS,
    VOCAB,
    CHALLENGER,
    RANK_CALC,
    COURSE_BUILDER,
    AI_TEST_GEN
}

enum class PlayerEngineMode(val title: String, val subtitle: String) {
    ULTRA_HD("Player 1 (Ultra HD)", "Full 0.5x–4x Speed Engine • Adaptive Bitrate"),
    DATA_SAVER("Player 2 (Data Saver)", "Low Data Podcast & Slide Mode • 4x Speed"),
    YOUTUBE_EMBED("YouTube Embedded", "Official IFrame Player API • Up to 2x native")
}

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

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SuperEduDatabase.getInstance(application)
    private val repository = SuperEduRepository(database.dao())
    private val themePrefs = ThemePreferences(application)
    private val aiRepository = SuperEduAiRepository()

    val themeMode: StateFlow<AppThemeMode> = themePrefs.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), AppThemeMode.DARK
    )

    val allUsers: StateFlow<List<UserProfileEntity>> = repository.allUsers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val activeUser: StateFlow<UserProfileEntity?> = repository.activeUser.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val batches: StateFlow<List<BatchEntity>> = repository.batches.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val lectures: StateFlow<List<LectureEntity>> = repository.lectures.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val videoProgress: StateFlow<List<VideoProgressEntity>> = repository.videoProgress.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val currentAffairs: StateFlow<List<CurrentAffairEntity>> = repository.currentAffairs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val questions: StateFlow<List<QuestionEntity>> = repository.questions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val notes: StateFlow<List<LectureNoteEntity>> = repository.notes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val vocabCards: StateFlow<List<VocabCardEntity>> = repository.vocab.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val stats: StateFlow<StudyStatEntity> = repository.stats
        .map { it ?: StudyStatEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyStatEntity())

    val mainsAnswers: StateFlow<List<MainsAnswerEntity>> = repository.mainsAnswers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val customTrackItems: StateFlow<List<CustomTrackItemEntity>> = repository.customTrack.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val pdfLibrary: StateFlow<List<PdfResourceEntity>> = repository.pdfLibrary.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Navigation & UI state
    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedExamId = MutableStateFlow("ras")
    val selectedExamId: StateFlow<String> = _selectedExamId.asStateFlow()

    private val _toolDestination = MutableStateFlow(ToolDestination.HUB)
    val toolDestination: StateFlow<ToolDestination> = _toolDestination.asStateFlow()

    // Classroom Video Player state
    private val _pendingLectureForSelector = MutableStateFlow<LectureEntity?>(null)
    val pendingLectureForSelector: StateFlow<LectureEntity?> = _pendingLectureForSelector.asStateFlow()

    private val _activeLecture = MutableStateFlow<LectureEntity?>(null)
    val activeLecture: StateFlow<LectureEntity?> = _activeLecture.asStateFlow()

    private val _activePlayerEngine = MutableStateFlow(PlayerEngineMode.ULTRA_HD)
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

    // Backup preview
    private val _backupJsonPreview = MutableStateFlow("")
    val backupJsonPreview: StateFlow<String> = _backupJsonPreview.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val savedExam = themePrefs.selectedExam.first()
            if (savedExam.isNotBlank() && EXAM_CATALOG.any { it.id == savedExam }) {
                _selectedExamId.value = savedExam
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

    fun finishSplash() {
        viewModelScope.launch {
            val user = repository.activeUser.first()
            val savedExam = themePrefs.selectedExam.first()
            if (user != null) {
                if (savedExam.isNotBlank() && EXAM_CATALOG.any { it.id == savedExam }) {
                    _selectedExamId.value = savedExam
                    _currentScreen.value = AppScreen.MAIN
                } else {
                    _currentScreen.value = AppScreen.EXAM_CHOICE
                }
            } else {
                _currentScreen.value = AppScreen.AUTH
            }
        }
    }

    fun signUpLocal(name: String, mobile: String) {
        viewModelScope.launch {
            val user = repository.signUpOrLoginLocal(name, mobile)
            _selectedExamId.value = user.selectedExamId.takeIf { id -> EXAM_CATALOG.any { it.id == id } } ?: "ras"
            triggerConfetti()
            showToast("स्वागत है, ${user.name}! Saved locally.")
            _currentScreen.value = AppScreen.EXAM_CHOICE
        }
    }

    fun logoutLocal() {
        viewModelScope.launch {
            repository.logoutLocal()
            _showAdminPanel.value = false
            _activeLecture.value = null
            _currentScreen.value = AppScreen.AUTH
            showToast("Logged out of local account")
        }
    }

    fun openExamChoice() {
        _currentScreen.value = AppScreen.EXAM_CHOICE
    }

    fun confirmExamSelection(examId: String) {
        _selectedExamId.value = examId
        viewModelScope.launch {
            themePrefs.setSelectedExam(examId)
            repository.saveSelectedExam(examId)
        }
        if (examId == "ras") {
            triggerConfetti()
        }
        _currentScreen.value = AppScreen.MAIN
        val name = EXAM_CATALOG.find { it.id == examId }?.title ?: "SuperEdu"
        showToast("Personalized for $name!")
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
        _activeOmrOverride.value = null
        _launchOmrImmediately.value = true
        _selectedTab.value = MainTab.TESTS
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

    // Video Player flow
    fun requestPlayLecture(lecture: LectureEntity) {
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
            _activeLecture.value = _activeLecture.value?.takeIf { it.id == lecture.id }?.copy(isCompleted = completed)
            if (completed) {
                triggerConfetti()
                showToast("Class completed! +40 XP earned")
            }
        }
    }

    fun saveVideoPosition(lectureId: Long, positionSec: Int, totalDurationSec: Int) {
        viewModelScope.launch {
            repository.saveVideoPosition(lectureId, positionSec, totalDurationSec)
        }
    }

    fun saveTimestampNote(lectureId: Long, timestampSec: Int, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.saveNote(lectureId, timestampSec, text.trim())
            showToast("Note saved at [${YouTubeUtils.formatTimestamp(timestampSec)}]")
        }
    }

    fun deleteNote(note: LectureNoteEntity) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    fun sendChat(lectureId: Long, message: String, timeLabel: String) {
        if (message.isBlank()) return
        val senderName = activeUser.value?.name?.ifBlank { "Student" } ?: "Student"
        viewModelScope.launch {
            repository.sendChatMessage(lectureId, senderName, message.trim(), timeLabel)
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

    // Bookmarks, Mistakes, XP
    fun toggleAffairBookmark(item: CurrentAffairEntity) {
        viewModelScope.launch {
            repository.toggleAffairBookmark(item.id, !item.isBookmarked)
            showToast(if (!item.isBookmarked) "Saved to Vault" else "Removed from Vault")
        }
    }

    fun toggleQuestionBookmark(q: QuestionEntity) {
        viewModelScope.launch {
            repository.toggleQuestionBookmark(q.id, !q.isBookmarked)
        }
    }

    fun markQuestionMistake(q: QuestionEntity, isMistake: Boolean) {
        viewModelScope.launch {
            repository.markQuestionMistake(q.id, isMistake)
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
        }
    }

    fun saveMainsAnswer(prompt: String, userAnswer: String, modelAnswer: String) {
        viewModelScope.launch {
            repository.saveMainsAnswer(prompt, userAnswer, modelAnswer)
            triggerConfetti()
            showToast("Mains answer saved! +50 XP")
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

    // Admin Full CRUD
    fun adminSaveBatch(batch: BatchEntity) {
        viewModelScope.launch {
            repository.saveBatch(batch)
            showToast(if (batch.id == 0L) "Batch added!" else "Batch updated!")
            refreshBackupPreview()
        }
    }

    fun adminDeleteBatch(batch: BatchEntity) {
        viewModelScope.launch {
            repository.deleteBatch(batch)
            showToast("Batch deleted")
            refreshBackupPreview()
        }
    }

    fun adminSaveLecture(lecture: LectureEntity, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repository.saveLecture(lecture)
            showToast(if (lecture.id == 0L) "Lecture published!" else "Lecture updated!")
            refreshBackupPreview()
            onDone(ok)
        }
    }

    fun adminDeleteLecture(lecture: LectureEntity) {
        viewModelScope.launch {
            repository.deleteLecture(lecture)
            showToast("Lecture deleted")
            refreshBackupPreview()
        }
    }

    fun adminSaveCurrentAffair(item: CurrentAffairEntity) {
        viewModelScope.launch {
            repository.saveCurrentAffair(item)
            showToast(if (item.id == 0L) "Current Affair published!" else "Current Affair updated!")
            refreshBackupPreview()
        }
    }

    fun adminDeleteCurrentAffair(item: CurrentAffairEntity) {
        viewModelScope.launch {
            repository.deleteCurrentAffair(item)
            showToast("Current Affair deleted")
            refreshBackupPreview()
        }
    }

    fun adminSaveQuestion(q: QuestionEntity) {
        viewModelScope.launch {
            repository.saveQuestion(q)
            showToast(if (q.id == 0L) "MCQ added to OMR Bank!" else "MCQ updated!")
            refreshBackupPreview()
        }
    }

    fun adminDeleteQuestion(q: QuestionEntity) {
        viewModelScope.launch {
            repository.deleteQuestion(q)
            showToast("Question deleted")
            refreshBackupPreview()
        }
    }

    fun adminDeleteUser(user: UserProfileEntity) {
        viewModelScope.launch {
            repository.deleteUser(user)
            showToast("Removed ${user.name}")
            refreshBackupPreview()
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
