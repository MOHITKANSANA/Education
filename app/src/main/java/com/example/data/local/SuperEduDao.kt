package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SuperEduDao {

    // Local Users (Name + Mobile Number)
    @Query("SELECT * FROM user_profiles ORDER BY joinedAt DESC")
    fun observeAllUsers(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles ORDER BY joinedAt DESC")
    suspend fun getAllUsersOnce(): List<UserProfileEntity>

    @Query("SELECT * FROM user_profiles WHERE isLoggedIn = 1 ORDER BY joinedAt DESC LIMIT 1")
    fun observeActiveUser(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE isLoggedIn = 1 ORDER BY joinedAt DESC LIMIT 1")
    suspend fun getActiveUserOnce(): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE mobileNumber = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserProfileEntity): Long

    @Update
    suspend fun updateUser(user: UserProfileEntity)

    @Delete
    suspend fun deleteUser(user: UserProfileEntity)

    @Query("UPDATE user_profiles SET isLoggedIn = 0")
    suspend fun logoutAllUsers()

    @Query("UPDATE user_profiles SET selectedExamId = :examId WHERE isLoggedIn = 1")
    suspend fun updateActiveUserExam(examId: String)

    @Query("DELETE FROM user_profiles")
    suspend fun clearUsers()

    // Batches
    @Query("SELECT * FROM batches ORDER BY id ASC")
    fun observeBatches(): Flow<List<BatchEntity>>

    @Query("SELECT * FROM batches ORDER BY id ASC")
    suspend fun getAllBatchesOnce(): List<BatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: BatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<BatchEntity>)

    @Update
    suspend fun updateBatch(batch: BatchEntity)

    @Delete
    suspend fun deleteBatch(batch: BatchEntity)

    @Query("DELETE FROM batches")
    suspend fun clearBatches()

    // Lectures
    @Query("SELECT * FROM admin_lectures ORDER BY isLive DESC, id ASC")
    fun observeLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM admin_lectures ORDER BY id ASC")
    suspend fun getAllLecturesOnce(): List<LectureEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecture(lecture: LectureEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLectures(lectures: List<LectureEntity>)

    @Update
    suspend fun updateLecture(lecture: LectureEntity)

    @Delete
    suspend fun deleteLecture(lecture: LectureEntity)

    @Query("UPDATE admin_lectures SET isCompleted = :completed WHERE id = :lectureId")
    suspend fun setLectureCompleted(lectureId: Long, completed: Boolean)

    @Query("DELETE FROM admin_lectures")
    suspend fun clearLectures()

    // Video Progress
    @Query("SELECT * FROM video_progress")
    fun observeAllProgress(): Flow<List<VideoProgressEntity>>

    @Query("SELECT * FROM video_progress")
    suspend fun getAllProgressOnce(): List<VideoProgressEntity>

    @Query("SELECT * FROM video_progress WHERE lectureId = :lectureId LIMIT 1")
    suspend fun getProgressForLecture(lectureId: Long): VideoProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: VideoProgressEntity)

    @Query("DELETE FROM video_progress")
    suspend fun clearProgress()

    // Current Affairs
    @Query("SELECT * FROM current_affairs ORDER BY id DESC")
    fun observeCurrentAffairs(): Flow<List<CurrentAffairEntity>>

    @Query("SELECT * FROM current_affairs ORDER BY id DESC")
    suspend fun getAllCurrentAffairsOnce(): List<CurrentAffairEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurrentAffair(item: CurrentAffairEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurrentAffairs(items: List<CurrentAffairEntity>)

    @Update
    suspend fun updateCurrentAffair(item: CurrentAffairEntity)

    @Query("UPDATE current_affairs SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setAffairBookmarked(id: Long, bookmarked: Boolean)

    @Delete
    suspend fun deleteCurrentAffair(item: CurrentAffairEntity)

    @Query("DELETE FROM current_affairs")
    suspend fun clearCurrentAffairs()

    // Questions
    @Query("SELECT * FROM questions ORDER BY id ASC")
    fun observeQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions ORDER BY id ASC")
    suspend fun getAllQuestionsOnce(): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setQuestionBookmarked(id: Long, bookmarked: Boolean)

    @Query("UPDATE questions SET isMistake = :mistake WHERE id = :id")
    suspend fun setQuestionMistake(id: Long, mistake: Boolean)

    @Delete
    suspend fun deleteQuestion(question: QuestionEntity)

    @Query("DELETE FROM questions")
    suspend fun clearQuestions()

    // Notes
    @Query("SELECT * FROM lecture_notes ORDER BY createdAt DESC")
    fun observeAllNotes(): Flow<List<LectureNoteEntity>>

    @Query("SELECT * FROM lecture_notes ORDER BY createdAt DESC")
    suspend fun getAllNotesOnce(): List<LectureNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: LectureNoteEntity): Long

    @Delete
    suspend fun deleteNote(note: LectureNoteEntity)

    @Query("DELETE FROM lecture_notes")
    suspend fun clearNotes()

    // Vocab
    @Query("SELECT * FROM vocab_cards ORDER BY id ASC")
    fun observeVocab(): Flow<List<VocabCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabList(items: List<VocabCardEntity>)

    @Query("UPDATE vocab_cards SET isMastered = :mastered WHERE id = :id")
    suspend fun setVocabMastered(id: Long, mastered: Boolean)

    @Query("DELETE FROM vocab_cards")
    suspend fun clearVocab()

    // Chat
    @Query("SELECT * FROM chat_messages ORDER BY id ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessages(msgs: List<ChatMessageEntity>)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()

    // Study Stats
    @Query("SELECT * FROM study_stats WHERE id = 1 LIMIT 1")
    fun observeStats(): Flow<StudyStatEntity?>

    @Query("SELECT * FROM study_stats WHERE id = 1 LIMIT 1")
    suspend fun getStatsOnce(): StudyStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stat: StudyStatEntity)

    // Mains Answers
    @Query("SELECT * FROM mains_answers ORDER BY savedAt DESC")
    fun observeMainsAnswers(): Flow<List<MainsAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMainsAnswer(answer: MainsAnswerEntity): Long

    @Query("DELETE FROM mains_answers")
    suspend fun clearMainsAnswers()

    // Custom Track
    @Query("SELECT * FROM custom_track_items ORDER BY id ASC")
    fun observeCustomTrack(): Flow<List<CustomTrackItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomTrackItems(items: List<CustomTrackItemEntity>)

    @Query("UPDATE custom_track_items SET isSelected = :selected WHERE id = :id")
    suspend fun setTrackItemSelected(id: Long, selected: Boolean)

    @Query("DELETE FROM custom_track_items")
    suspend fun clearCustomTrack()

    // PDF Library
    @Query("SELECT * FROM pdf_library ORDER BY id ASC")
    fun observePdfLibrary(): Flow<List<PdfResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdfResources(items: List<PdfResourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdfResource(item: PdfResourceEntity): Long

    @Query("UPDATE pdf_library SET isDownloaded = :downloaded WHERE id = :id")
    suspend fun setPdfDownloaded(id: Long, downloaded: Boolean)

    @Query("DELETE FROM pdf_library")
    suspend fun clearPdfLibrary()

    // Online OMR Tests (Admin Answer Key + Student Sync)
    @Query("SELECT * FROM omr_tests ORDER BY createdAt DESC")
    fun observeOmrTests(): Flow<List<OmrTestEntity>>

    @Query("SELECT * FROM omr_tests WHERE isPublished = 1 ORDER BY createdAt DESC")
    fun observePublishedOmrTests(): Flow<List<OmrTestEntity>>

    @Query("SELECT * FROM omr_tests WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getOmrTestByCloudId(cloudId: String): OmrTestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOmrTest(test: OmrTestEntity): Long

    @Update
    suspend fun updateOmrTest(test: OmrTestEntity)

    @Delete
    suspend fun deleteOmrTest(test: OmrTestEntity)

    @Query("SELECT * FROM admin_lectures WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getLectureByCloudId(cloudId: String): LectureEntity?

    @Query("UPDATE batches SET isEnrolled = :enrolled WHERE id = :batchId")
    suspend fun setBatchEnrolled(batchId: Long, enrolled: Boolean)

    @Query("SELECT * FROM current_affairs WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getCurrentAffairByCloudId(cloudId: String): CurrentAffairEntity?

    @Query("SELECT * FROM questions WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getQuestionByCloudId(cloudId: String): QuestionEntity?

    @Query("SELECT * FROM chat_messages WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getChatByCloudId(cloudId: String): ChatMessageEntity?

    @Delete
    suspend fun deleteChatMessage(msg: ChatMessageEntity)

    // Broadcast Notifications
    @Query("SELECT * FROM app_notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM app_notifications WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getNotificationByCloudId(cloudId: String): NotificationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Update
    suspend fun updateNotification(notification: NotificationEntity)

    @Delete
    suspend fun deleteNotification(notification: NotificationEntity)

    // Rajasthan 50-Fact Slider
    @Query("SELECT * FROM rajasthan_slides ORDER BY orderIndex ASC, id ASC")
    fun observeRajasthanSlides(): Flow<List<RajasthanSlideEntity>>

    @Query("SELECT * FROM rajasthan_slides ORDER BY orderIndex ASC, id ASC")
    suspend fun getRajasthanSlidesOnce(): List<RajasthanSlideEntity>

    @Query("SELECT * FROM rajasthan_slides WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getRajasthanSlideByCloudId(cloudId: String): RajasthanSlideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRajasthanSlide(slide: RajasthanSlideEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRajasthanSlides(slides: List<RajasthanSlideEntity>)

    @Update
    suspend fun updateRajasthanSlide(slide: RajasthanSlideEntity)

    @Delete
    suspend fun deleteRajasthanSlide(slide: RajasthanSlideEntity)

    @Query("DELETE FROM rajasthan_slides")
    suspend fun clearRajasthanSlides()

    // RAS Mains Red-Pen Scorecards
    @Query("SELECT * FROM mains_scorecards ORDER BY createdAt DESC")
    fun observeMainsScorecards(): Flow<List<MainsScorecardEntity>>

    @Query("SELECT * FROM mains_scorecards WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getScorecardByCloudId(cloudId: String): MainsScorecardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScorecard(card: MainsScorecardEntity): Long

    @Update
    suspend fun updateScorecard(card: MainsScorecardEntity)

    @Delete
    suspend fun deleteScorecard(card: MainsScorecardEntity)

    // Batch cloud lookup
    @Query("SELECT * FROM batches WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getBatchByCloudId(cloudId: String): BatchEntity?

    // Course Enrollments (Student enrolls once, Admin blocks/unblocks)
    @Query("SELECT * FROM course_enrollments ORDER BY enrolledAt DESC")
    fun observeEnrollments(): Flow<List<CourseEnrollmentEntity>>

    @Query("SELECT * FROM course_enrollments WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getEnrollmentByCloudId(cloudId: String): CourseEnrollmentEntity?

    @Query("SELECT * FROM course_enrollments WHERE studentUid = :uid AND batchCloudId = :batchCloudId LIMIT 1")
    suspend fun getEnrollmentForStudentBatch(uid: String, batchCloudId: String): CourseEnrollmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnrollment(enrollment: CourseEnrollmentEntity): Long

    @Update
    suspend fun updateEnrollment(enrollment: CourseEnrollmentEntity)

    @Delete
    suspend fun deleteEnrollment(enrollment: CourseEnrollmentEntity)

    // Course-specific Doubts
    @Query("SELECT * FROM course_doubts ORDER BY createdAt ASC")
    fun observeAllCourseDoubts(): Flow<List<CourseDoubtEntity>>

    @Query("SELECT * FROM course_doubts WHERE batchCloudId = :batchCloudId ORDER BY createdAt ASC")
    fun observeCourseDoubtsForBatch(batchCloudId: String): Flow<List<CourseDoubtEntity>>

    @Query("SELECT * FROM course_doubts WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getCourseDoubtByCloudId(cloudId: String): CourseDoubtEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourseDoubt(doubt: CourseDoubtEntity): Long

    @Delete
    suspend fun deleteCourseDoubt(doubt: CourseDoubtEntity)

    // Test Series
    @Query("SELECT * FROM test_series ORDER BY orderIndex ASC, createdAt DESC")
    fun observeTestSeries(): Flow<List<TestSeriesEntity>>

    @Query("SELECT * FROM test_series WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getTestSeriesByCloudId(cloudId: String): TestSeriesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestSeries(series: TestSeriesEntity): Long

    @Update
    suspend fun updateTestSeries(series: TestSeriesEntity)

    @Delete
    suspend fun deleteTestSeries(series: TestSeriesEntity)

    // Series Tests
    @Query("SELECT * FROM series_tests ORDER BY createdAt DESC")
    fun observeSeriesTests(): Flow<List<SeriesTestEntity>>

    @Query("SELECT * FROM series_tests WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getSeriesTestByCloudId(cloudId: String): SeriesTestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeriesTest(test: SeriesTestEntity): Long

    @Update
    suspend fun updateSeriesTest(test: SeriesTestEntity)

    @Delete
    suspend fun deleteSeriesTest(test: SeriesTestEntity)

    // Series Questions
    @Query("SELECT * FROM series_questions ORDER BY orderIndex ASC, id ASC")
    fun observeSeriesQuestions(): Flow<List<SeriesQuestionEntity>>

    @Query("SELECT * FROM series_questions WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getSeriesQuestionByCloudId(cloudId: String): SeriesQuestionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeriesQuestion(question: SeriesQuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeriesQuestions(questions: List<SeriesQuestionEntity>)

    @Update
    suspend fun updateSeriesQuestion(question: SeriesQuestionEntity)

    @Delete
    suspend fun deleteSeriesQuestion(question: SeriesQuestionEntity)

    @Query("DELETE FROM series_questions WHERE testCloudId = :testCloudId")
    suspend fun clearQuestionsForTest(testCloudId: String)
}
