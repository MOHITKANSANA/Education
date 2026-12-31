package com.example.data

import com.example.data.local.*
import com.example.util.YouTubeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class SuperEduRepository(private val dao: SuperEduDao) {

    val allUsers: Flow<List<UserProfileEntity>> = dao.observeAllUsers()
    val activeUser: Flow<UserProfileEntity?> = dao.observeActiveUser()
    val batches: Flow<List<BatchEntity>> = dao.observeBatches()
    val lectures: Flow<List<LectureEntity>> = dao.observeLectures()
    val videoProgress: Flow<List<VideoProgressEntity>> = dao.observeAllProgress()
    val currentAffairs: Flow<List<CurrentAffairEntity>> = dao.observeCurrentAffairs()
    val questions: Flow<List<QuestionEntity>> = dao.observeQuestions()
    val notes: Flow<List<LectureNoteEntity>> = dao.observeAllNotes()
    val vocab: Flow<List<VocabCardEntity>> = dao.observeVocab()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()
    val stats: Flow<StudyStatEntity?> = dao.observeStats()
    val mainsAnswers: Flow<List<MainsAnswerEntity>> = dao.observeMainsAnswers()
    val customTrack: Flow<List<CustomTrackItemEntity>> = dao.observeCustomTrack()
    val pdfLibrary: Flow<List<PdfResourceEntity>> = dao.observePdfLibrary()
    val omrTests: Flow<List<OmrTestEntity>> = dao.observeOmrTests()
    val publishedOmrTests: Flow<List<OmrTestEntity>> = dao.observePublishedOmrTests()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val rajasthanSlides: Flow<List<RajasthanSlideEntity>> = dao.observeRajasthanSlides()
    val mainsScorecards: Flow<List<MainsScorecardEntity>> = dao.observeMainsScorecards()
    val enrollments: Flow<List<CourseEnrollmentEntity>> = dao.observeEnrollments()
    val courseDoubts: Flow<List<CourseDoubtEntity>> = dao.observeAllCourseDoubts()
    val testSeries: Flow<List<TestSeriesEntity>> = dao.observeTestSeries()
    val seriesTests: Flow<List<SeriesTestEntity>> = dao.observeSeriesTests()
    val seriesQuestions: Flow<List<SeriesQuestionEntity>> = dao.observeSeriesQuestions()

    suspend fun ensureSeeded() {
        // NOTE: Courses & Lectures are now managed 100% from Admin Panel + Firebase Firestore (no old hardcoded batches!)
        if (dao.getAllCurrentAffairsOnce().isEmpty()) {
            dao.insertCurrentAffairs(SeedData.initialCurrentAffairs())
        }
        if (dao.getRajasthanSlidesOnce().isEmpty()) {
            dao.insertRajasthanSlides(RajasthanFactsSeed.all50Slides())
        }
        if (dao.getStatsOnce() == null) {
            dao.upsertStats(StudyStatEntity())
        }
        if (dao.observeVocab().first().isEmpty()) {
            dao.insertVocabList(SeedData.initialVocab())
        }
        if (dao.observePdfLibrary().first().isEmpty()) {
            dao.insertPdfResources(SeedData.initialPdfLibrary())
        }
        if (dao.observeCustomTrack().first().isEmpty()) {
            dao.insertCustomTrackItems(SeedData.initialCustomTrack())
        }
    }

    suspend fun seedAuthenticData() {
        dao.insertCurrentAffairs(SeedData.initialCurrentAffairs())
        dao.insertQuestions(SeedData.initialQuestions())
        dao.insertVocabList(SeedData.initialVocab())
        dao.insertCustomTrackItems(SeedData.initialCustomTrack())
        dao.insertPdfResources(SeedData.initialPdfLibrary())
        dao.upsertStats(StudyStatEntity())
    }

    suspend fun resetAllAuthenticData() {
        dao.clearBatches()
        dao.clearLectures()
        dao.clearProgress()
        dao.clearCurrentAffairs()
        dao.clearQuestions()
        dao.clearNotes()
        dao.clearVocab()
        dao.clearChat()
        dao.clearMainsAnswers()
        dao.clearCustomTrack()
        dao.clearPdfLibrary()
        seedAuthenticData()
    }

    // Local Auth (Name + Mobile Number — Cloud Firebase Auth to be connected later)
    suspend fun signUpOrLoginLocal(name: String, mobile: String): UserProfileEntity {
        val cleanMobile = mobile.filter { it.isDigit() }.take(10)
        val cleanName = name.trim()
        dao.logoutAllUsers()
        val existing = dao.getUserByMobile(cleanMobile)
        return if (existing != null) {
            val updated = existing.copy(name = cleanName.ifBlank { existing.name }, isLoggedIn = true)
            dao.updateUser(updated)
            updated
        } else {
            val newUser = UserProfileEntity(
                name = cleanName,
                mobileNumber = cleanMobile,
                selectedExamId = "ras",
                isLoggedIn = true
            )
            val id = dao.insertUser(newUser)
            newUser.copy(id = id)
        }
    }

    suspend fun logoutLocal() {
        dao.logoutAllUsers()
    }

    suspend fun deleteUser(user: UserProfileEntity) = dao.deleteUser(user)

    suspend fun addXpAndMinutes(xpDelta: Int, minutesDelta: Int = 0) {
        val current = dao.getStatsOnce() ?: StudyStatEntity()
        dao.upsertStats(
            current.copy(
                xpPoints = (current.xpPoints + xpDelta).coerceAtLeast(0),
                todayMinutes = (current.todayMinutes + minutesDelta).coerceAtLeast(0)
            )
        )
    }

    suspend fun saveSelectedExam(examId: String) {
        val current = dao.getStatsOnce() ?: StudyStatEntity()
        dao.upsertStats(current.copy(selectedExamId = examId))
        dao.updateActiveUserExam(examId)
    }

    suspend fun saveSelectedExamsCsv(csv: String, primaryId: String) {
        val current = dao.getStatsOnce() ?: StudyStatEntity()
        dao.upsertStats(current.copy(selectedExamId = primaryId, selectedExamsCsv = csv))
        dao.updateActiveUserExam(primaryId)
    }

    // Batches CRUD
    suspend fun saveBatch(batch: BatchEntity) {
        if (batch.id == 0L) dao.insertBatch(batch) else dao.updateBatch(batch)
    }

    suspend fun saveBatchWithId(batch: BatchEntity): BatchEntity {
        return if (batch.id == 0L) {
            val newId = dao.insertBatch(batch)
            batch.copy(id = newId)
        } else {
            dao.updateBatch(batch)
            batch
        }
    }

    suspend fun upsertBatchFromCloud(cloudId: String, incoming: BatchEntity): BatchEntity {
        val existing = dao.getBatchByCloudId(cloudId)
        return if (existing != null) {
            val updated = incoming.copy(id = existing.id, cloudId = cloudId, isEnrolled = existing.isEnrolled)
            dao.updateBatch(updated)
            updated
        } else {
            val newId = dao.insertBatch(incoming.copy(id = 0L, cloudId = cloudId))
            incoming.copy(id = newId, cloudId = cloudId)
        }
    }

    suspend fun setBatchEnrolled(batchId: Long, enrolled: Boolean) {
        dao.setBatchEnrolled(batchId, enrolled)
    }

    suspend fun deleteBatch(batch: BatchEntity) = dao.deleteBatch(batch)

    // Lectures CRUD
    suspend fun saveLecture(lecture: LectureEntity): Boolean {
        val ytId = YouTubeUtils.extractVideoId(lecture.videoUrl) ?: YouTubeUtils.extractVideoId(lecture.youtubeId)
        val normalized = lecture.copy(youtubeId = ytId ?: lecture.youtubeId)
        if (normalized.id == 0L) dao.insertLecture(normalized) else dao.updateLecture(normalized)
        return ytId != null || lecture.videoUrl.isNotBlank()
    }

    suspend fun saveLectureWithId(lecture: LectureEntity): LectureEntity {
        val ytId = YouTubeUtils.extractVideoId(lecture.videoUrl) ?: YouTubeUtils.extractVideoId(lecture.youtubeId)
        val normalized = lecture.copy(youtubeId = ytId ?: lecture.youtubeId)
        return if (normalized.id == 0L) {
            val newId = dao.insertLecture(normalized)
            normalized.copy(id = newId)
        } else {
            dao.updateLecture(normalized)
            normalized
        }
    }

    suspend fun upsertLectureFromCloud(cloudId: String, incoming: LectureEntity) {
        val existing = dao.getLectureByCloudId(cloudId)
        if (existing != null) {
            dao.updateLecture(incoming.copy(id = existing.id, cloudId = cloudId, isCompleted = existing.isCompleted))
        } else {
            dao.insertLecture(incoming.copy(id = 0L, cloudId = cloudId))
        }
    }

    suspend fun deleteLecture(lecture: LectureEntity) = dao.deleteLecture(lecture)

    // Online OMR Tests CRUD
    suspend fun saveOmrTest(test: OmrTestEntity): OmrTestEntity {
        return if (test.id == 0L) {
            val id = dao.insertOmrTest(test)
            test.copy(id = id)
        } else {
            dao.updateOmrTest(test)
            test
        }
    }

    suspend fun upsertOmrFromCloud(cloudId: String, incoming: OmrTestEntity) {
        val existing = dao.getOmrTestByCloudId(cloudId)
        if (existing != null) {
            dao.updateOmrTest(incoming.copy(id = existing.id, cloudId = cloudId))
        } else {
            dao.insertOmrTest(incoming.copy(id = 0L, cloudId = cloudId))
        }
    }

    suspend fun deleteOmrTest(test: OmrTestEntity) = dao.deleteOmrTest(test)

    suspend fun toggleLectureCompleted(lectureId: Long, completed: Boolean, durationSec: Int) {
        dao.setLectureCompleted(lectureId, completed)
        val existing = dao.getProgressForLecture(lectureId)
        dao.upsertProgress(
            VideoProgressEntity(
                lectureId = lectureId,
                lastPositionSec = existing?.lastPositionSec ?: 0,
                totalDurationSec = durationSec,
                isCompleted = completed,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (completed) addXpAndMinutes(xpDelta = 40, minutesDelta = 15)
    }

    suspend fun saveVideoPosition(lectureId: Long, positionSec: Int, totalDurationSec: Int) {
        val existing = dao.getProgressForLecture(lectureId)
        dao.upsertProgress(
            VideoProgressEntity(
                lectureId = lectureId,
                lastPositionSec = positionSec,
                totalDurationSec = totalDurationSec,
                isCompleted = existing?.isCompleted ?: false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // Current Affairs CRUD
    suspend fun toggleAffairBookmark(id: Long, bookmarked: Boolean) = dao.setAffairBookmarked(id, bookmarked)
    suspend fun saveCurrentAffair(item: CurrentAffairEntity): CurrentAffairEntity {
        return if (item.id == 0L) {
            val id = dao.insertCurrentAffair(item)
            item.copy(id = id)
        } else {
            dao.updateCurrentAffair(item)
            item
        }
    }
    suspend fun upsertCurrentAffairFromCloud(cloudId: String, incoming: CurrentAffairEntity) {
        val existing = dao.getCurrentAffairByCloudId(cloudId)
        if (existing != null) {
            dao.updateCurrentAffair(incoming.copy(id = existing.id, cloudId = cloudId, isBookmarked = existing.isBookmarked))
        } else {
            dao.insertCurrentAffair(incoming.copy(id = 0L, cloudId = cloudId))
        }
    }
    suspend fun deleteCurrentAffair(item: CurrentAffairEntity) = dao.deleteCurrentAffair(item)

    // Questions CRUD
    suspend fun saveQuestion(question: QuestionEntity): QuestionEntity {
        return if (question.id == 0L) {
            val id = dao.insertQuestion(question)
            question.copy(id = id)
        } else {
            dao.updateQuestion(question)
            question
        }
    }
    suspend fun upsertQuestionFromCloud(cloudId: String, incoming: QuestionEntity) {
        val existing = dao.getQuestionByCloudId(cloudId)
        if (existing != null) {
            dao.updateQuestion(incoming.copy(id = existing.id, cloudId = cloudId, isBookmarked = existing.isBookmarked, isMistake = existing.isMistake))
        } else {
            dao.insertQuestion(incoming.copy(id = 0L, cloudId = cloudId))
        }
    }
    suspend fun addQuestions(list: List<QuestionEntity>) = dao.insertQuestions(list)
    suspend fun toggleQuestionBookmark(id: Long, bookmarked: Boolean) = dao.setQuestionBookmarked(id, bookmarked)
    suspend fun markQuestionMistake(id: Long, isMistake: Boolean) = dao.setQuestionMistake(id, isMistake)
    suspend fun deleteQuestion(question: QuestionEntity) = dao.deleteQuestion(question)

    // Notes
    suspend fun saveNote(lectureId: Long, timestampSec: Int, content: String) {
        dao.insertNote(LectureNoteEntity(lectureId = lectureId, timestampSec = timestampSec, content = content))
        addXpAndMinutes(10)
    }

    suspend fun deleteNote(note: LectureNoteEntity) = dao.deleteNote(note)

    // Chat (synced cleanly with Admin panel)
    suspend fun sendChatMessage(lectureId: Long, sender: String, message: String, timeLabel: String, cloudId: String = ""): ChatMessageEntity {
        val msg = ChatMessageEntity(
            lectureId = lectureId,
            senderName = sender,
            isTeacher = false,
            message = message,
            timestampLabel = timeLabel,
            cloudId = cloudId
        )
        val id = dao.insertChatMessage(msg)
        return msg.copy(id = id)
    }

    suspend fun upsertChatFromCloud(cloudId: String, incoming: ChatMessageEntity) {
        val existing = dao.getChatByCloudId(cloudId)
        if (existing == null) {
            dao.insertChatMessage(incoming.copy(id = 0L, cloudId = cloudId))
        }
    }

    suspend fun deleteChatMessage(msg: ChatMessageEntity) = dao.deleteChatMessage(msg)

    // Broadcast Notifications
    suspend fun saveNotification(notification: NotificationEntity): NotificationEntity {
        return if (notification.id == 0L) {
            val id = dao.insertNotification(notification)
            notification.copy(id = id)
        } else {
            dao.updateNotification(notification)
            notification
        }
    }

    suspend fun upsertNotificationFromCloud(cloudId: String, incoming: NotificationEntity): Boolean {
        val existing = dao.getNotificationByCloudId(cloudId)
        return if (existing == null) {
            dao.insertNotification(incoming.copy(id = 0L, cloudId = cloudId))
            true
        } else {
            dao.updateNotification(incoming.copy(id = existing.id, cloudId = cloudId))
            false
        }
    }

    suspend fun deleteNotification(notification: NotificationEntity) = dao.deleteNotification(notification)

    // Rajasthan 50-Fact Slides
    suspend fun saveRajasthanSlide(slide: RajasthanSlideEntity): RajasthanSlideEntity {
        return if (slide.id == 0L) {
            val id = dao.insertRajasthanSlide(slide)
            slide.copy(id = id)
        } else {
            dao.updateRajasthanSlide(slide)
            slide
        }
    }

    suspend fun upsertRajasthanSlideFromCloud(cloudId: String, incoming: RajasthanSlideEntity) {
        val existing = dao.getRajasthanSlideByCloudId(cloudId)
        if (existing != null) {
            dao.updateRajasthanSlide(incoming.copy(id = existing.id, cloudId = cloudId))
        } else {
            dao.insertRajasthanSlide(incoming.copy(id = 0L, cloudId = cloudId))
        }
    }

    suspend fun deleteRajasthanSlide(slide: RajasthanSlideEntity) = dao.deleteRajasthanSlide(slide)

    suspend fun restoreDefault50Slides() {
        dao.clearRajasthanSlides()
        dao.insertRajasthanSlides(RajasthanFactsSeed.all50Slides())
    }

    // RAS Mains Red-Pen Scorecards
    suspend fun saveScorecard(card: MainsScorecardEntity): MainsScorecardEntity {
        return if (card.id == 0L) {
            val id = dao.insertScorecard(card)
            card.copy(id = id)
        } else {
            dao.updateScorecard(card)
            card
        }
    }

    suspend fun upsertScorecardFromCloud(cloudId: String, incoming: MainsScorecardEntity) {
        val existing = dao.getScorecardByCloudId(cloudId)
        if (existing != null) {
            dao.updateScorecard(incoming.copy(id = existing.id, cloudId = cloudId))
        } else {
            dao.insertScorecard(incoming.copy(id = 0L, cloudId = cloudId))
        }
    }

    suspend fun deleteScorecard(card: MainsScorecardEntity) = dao.deleteScorecard(card)

    // Course Enrollments
    suspend fun upsertEnrollment(enrollment: CourseEnrollmentEntity): CourseEnrollmentEntity {
        val existing = if (enrollment.cloudId.isNotBlank()) dao.getEnrollmentByCloudId(enrollment.cloudId)
        else dao.getEnrollmentForStudentBatch(enrollment.studentUid, enrollment.batchCloudId)
        return if (existing != null) {
            val updated = enrollment.copy(id = existing.id, cloudId = enrollment.cloudId.ifBlank { existing.cloudId })
            dao.updateEnrollment(updated)
            updated
        } else {
            val newId = dao.insertEnrollment(enrollment.copy(id = 0L))
            enrollment.copy(id = newId)
        }
    }

    suspend fun setEnrollmentBlockedLocal(enrollment: CourseEnrollmentEntity, blocked: Boolean) {
        dao.updateEnrollment(enrollment.copy(blocked = blocked))
    }

    // Course-Specific Doubts
    suspend fun saveCourseDoubt(doubt: CourseDoubtEntity): CourseDoubtEntity {
        val existing = if (doubt.cloudId.isNotBlank()) dao.getCourseDoubtByCloudId(doubt.cloudId) else null
        if (existing != null) return existing
        val id = dao.insertCourseDoubt(doubt)
        return doubt.copy(id = id)
    }

    suspend fun deleteCourseDoubt(doubt: CourseDoubtEntity) = dao.deleteCourseDoubt(doubt)

    // Test Series
    suspend fun saveTestSeries(series: TestSeriesEntity): TestSeriesEntity {
        return if (series.id == 0L) {
            val id = dao.insertTestSeries(series)
            series.copy(id = id)
        } else {
            dao.updateTestSeries(series)
            series
        }
    }

    suspend fun upsertTestSeriesFromCloud(cloudId: String, incoming: TestSeriesEntity) {
        val existing = dao.getTestSeriesByCloudId(cloudId)
        if (existing != null) dao.updateTestSeries(incoming.copy(id = existing.id, cloudId = cloudId))
        else dao.insertTestSeries(incoming.copy(id = 0L, cloudId = cloudId))
    }

    suspend fun deleteTestSeries(series: TestSeriesEntity) = dao.deleteTestSeries(series)

    // Series Tests
    suspend fun saveSeriesTest(test: SeriesTestEntity): SeriesTestEntity {
        return if (test.id == 0L) {
            val id = dao.insertSeriesTest(test)
            test.copy(id = id)
        } else {
            dao.updateSeriesTest(test)
            test
        }
    }

    suspend fun upsertSeriesTestFromCloud(cloudId: String, incoming: SeriesTestEntity) {
        val existing = dao.getSeriesTestByCloudId(cloudId)
        if (existing != null) dao.updateSeriesTest(incoming.copy(id = existing.id, cloudId = cloudId))
        else dao.insertSeriesTest(incoming.copy(id = 0L, cloudId = cloudId))
    }

    suspend fun deleteSeriesTest(test: SeriesTestEntity) = dao.deleteSeriesTest(test)

    // Series Questions
    suspend fun saveSeriesQuestion(question: SeriesQuestionEntity): SeriesQuestionEntity {
        return if (question.id == 0L) {
            val id = dao.insertSeriesQuestion(question)
            question.copy(id = id)
        } else {
            dao.updateSeriesQuestion(question)
            question
        }
    }

    suspend fun upsertSeriesQuestionFromCloud(cloudId: String, incoming: SeriesQuestionEntity) {
        val existing = dao.getSeriesQuestionByCloudId(cloudId)
        if (existing != null) dao.updateSeriesQuestion(incoming.copy(id = existing.id, cloudId = cloudId))
        else dao.insertSeriesQuestion(incoming.copy(id = 0L, cloudId = cloudId))
    }

    suspend fun deleteSeriesQuestion(question: SeriesQuestionEntity) = dao.deleteSeriesQuestion(question)

    // Vocab
    suspend fun toggleVocabMastered(id: Long, mastered: Boolean) {
        dao.setVocabMastered(id, mastered)
        if (mastered) addXpAndMinutes(15)
    }

    // Mains Answer
    suspend fun saveMainsAnswer(prompt: String, userAnswer: String, modelAnswer: String) {
        dao.insertMainsAnswer(
            MainsAnswerEntity(questionPrompt = prompt, userAnswer = userAnswer, modelAnswer = modelAnswer)
        )
        addXpAndMinutes(xpDelta = 50, minutesDelta = 15)
    }

    // Custom Track
    suspend fun toggleTrackItem(id: Long, selected: Boolean) = dao.setTrackItemSelected(id, selected)

    // PDF Library
    suspend fun savePdfResource(item: PdfResourceEntity): PdfResourceEntity {
        val id = dao.insertPdfResource(item)
        return item.copy(id = id)
    }

    suspend fun markPdfDownloaded(id: Long) {
        dao.setPdfDownloaded(id, true)
        addXpAndMinutes(10)
    }

    // Full JSON Backup Export
    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "SuperEdu PRO MAX")
        root.put("exportedAt", System.currentTimeMillis())

        val usersArr = JSONArray()
        dao.getAllUsersOnce().forEach { u ->
            usersArr.put(JSONObject().apply {
                put("id", u.id)
                put("name", u.name)
                put("mobileNumber", u.mobileNumber)
                put("selectedExamId", u.selectedExamId)
                put("isLoggedIn", u.isLoggedIn)
                put("joinedAt", u.joinedAt)
            })
        }
        root.put("user_profiles", usersArr)

        val batchesArr = JSONArray()
        dao.getAllBatchesOnce().forEach { b ->
            batchesArr.put(JSONObject().apply {
                put("id", b.id)
                put("title", b.title)
                put("targetExam", b.targetExam)
                put("teacherName", b.teacherName)
                put("bannerColorHex", b.bannerColorHex)
                put("bannerSecondaryHex", b.bannerSecondaryHex)
                put("description", b.description)
                put("isKhazana", b.isKhazana)
            })
        }
        root.put("batches", batchesArr)

        val lecturesArr = JSONArray()
        dao.getAllLecturesOnce().forEach { l ->
            lecturesArr.put(JSONObject().apply {
                put("id", l.id)
                put("batchId", l.batchId)
                put("chapterName", l.chapterName)
                put("title", l.title)
                put("teacherName", l.teacherName)
                put("videoUrl", l.videoUrl)
                put("youtubeId", l.youtubeId)
                put("pdfTitle", l.pdfTitle)
                put("pdfUrl", l.pdfUrl)
                put("defaultSpeed", l.defaultSpeed.toDouble())
                put("durationSec", l.durationSec)
                put("isLive", l.isLive)
                put("liveViewers", l.liveViewers)
                put("isCompleted", l.isCompleted)
            })
        }
        root.put("admin_lectures", lecturesArr)

        val affairsArr = JSONArray()
        dao.getAllCurrentAffairsOnce().forEach { a ->
            affairsArr.put(JSONObject().apply {
                put("headline", a.headline)
                put("date", a.date)
                put("category", a.category)
                put("summary", a.summary)
                put("tag", a.tag)
                put("isBookmarked", a.isBookmarked)
            })
        }
        root.put("current_affairs", affairsArr)

        val questionsArr = JSONArray()
        dao.getAllQuestionsOnce().forEach { q ->
            questionsArr.put(JSONObject().apply {
                put("subjectTag", q.subjectTag)
                put("examTag", q.examTag)
                put("category", q.category)
                put("questionText", q.questionText)
                put("optionA", q.optionA)
                put("optionB", q.optionB)
                put("optionC", q.optionC)
                put("optionD", q.optionD)
                put("correctIndex", q.correctIndex)
                put("explanation", q.explanation)
                put("isBookmarked", q.isBookmarked)
                put("isMistake", q.isMistake)
            })
        }
        root.put("questions", questionsArr)

        val notesArr = JSONArray()
        dao.getAllNotesOnce().forEach { n ->
            notesArr.put(JSONObject().apply {
                put("lectureId", n.lectureId)
                put("timestampSec", n.timestampSec)
                put("content", n.content)
                put("createdAt", n.createdAt)
            })
        }
        root.put("lecture_notes", notesArr)

        val progressArr = JSONArray()
        dao.getAllProgressOnce().forEach { p ->
            progressArr.put(JSONObject().apply {
                put("lectureId", p.lectureId)
                put("lastPositionSec", p.lastPositionSec)
                put("totalDurationSec", p.totalDurationSec)
                put("isCompleted", p.isCompleted)
                put("updatedAt", p.updatedAt)
            })
        }
        root.put("video_progress", progressArr)

        return root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Result<String> {
        return runCatching {
            val root = JSONObject(jsonString)
            var importedCount = 0

            root.optJSONArray("user_profiles")?.let { arr ->
                dao.clearUsers()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertUser(
                        UserProfileEntity(
                            name = o.getString("name"),
                            mobileNumber = o.getString("mobileNumber"),
                            selectedExamId = o.optString("selectedExamId", "ras"),
                            isLoggedIn = o.optBoolean("isLoggedIn", false),
                            joinedAt = o.optLong("joinedAt", System.currentTimeMillis())
                        )
                    )
                    importedCount++
                }
            }

            root.optJSONArray("batches")?.let { arr ->
                dao.clearBatches()
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    BatchEntity(
                        id = o.optLong("id", 0L),
                        title = o.getString("title"),
                        targetExam = o.optString("targetExam", "RPSC RAS"),
                        teacherName = o.optString("teacherName", "Faculty"),
                        bannerColorHex = o.optString("bannerColorHex", "#2563EB"),
                        bannerSecondaryHex = o.optString("bannerSecondaryHex", "#1E1B4B"),
                        description = o.optString("description", ""),
                        isKhazana = o.optBoolean("isKhazana", false)
                    )
                }
                dao.insertBatches(list)
                importedCount += list.size
            }

            root.optJSONArray("admin_lectures")?.let { arr ->
                dao.clearLectures()
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    LectureEntity(
                        id = o.optLong("id", 0L),
                        batchId = o.optLong("batchId", 1L),
                        chapterName = o.optString("chapterName", "Chapter"),
                        title = o.getString("title"),
                        teacherName = o.optString("teacherName", "Faculty"),
                        videoUrl = o.optString("videoUrl", ""),
                        youtubeId = o.optString("youtubeId", ""),
                        pdfTitle = o.optString("pdfTitle", ""),
                        pdfUrl = o.optString("pdfUrl", ""),
                        defaultSpeed = o.optDouble("defaultSpeed", 1.0).toFloat(),
                        durationSec = o.optInt("durationSec", 1800),
                        isLive = o.optBoolean("isLive", false),
                        liveViewers = o.optInt("liveViewers", 0),
                        isCompleted = o.optBoolean("isCompleted", false)
                    )
                }
                dao.insertLectures(list)
                importedCount += list.size
            }

            root.optJSONArray("current_affairs")?.let { arr ->
                dao.clearCurrentAffairs()
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    CurrentAffairEntity(
                        headline = o.getString("headline"),
                        date = o.optString("date", "Today"),
                        category = o.optString("category", "Rajasthan"),
                        summary = o.optString("summary", ""),
                        tag = o.optString("tag", "GK"),
                        isBookmarked = o.optBoolean("isBookmarked", false)
                    )
                }
                dao.insertCurrentAffairs(list)
                importedCount += list.size
            }

            root.optJSONArray("questions")?.let { arr ->
                dao.clearQuestions()
                val list = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    QuestionEntity(
                        subjectTag = o.optString("subjectTag", "GK"),
                        examTag = o.optString("examTag", "RPSC RAS"),
                        category = o.optString("category", "OMR"),
                        questionText = o.getString("questionText"),
                        optionA = o.getString("optionA"),
                        optionB = o.getString("optionB"),
                        optionC = o.optString("optionC"),
                        optionD = o.optString("optionD"),
                        correctIndex = o.optInt("correctIndex", 0),
                        explanation = o.optString("explanation", ""),
                        isBookmarked = o.optBoolean("isBookmarked", false),
                        isMistake = o.optBoolean("isMistake", false)
                    )
                }
                dao.insertQuestions(list)
                importedCount += list.size
            }

            "Restored $importedCount records from backup!"
        }
    }
}
