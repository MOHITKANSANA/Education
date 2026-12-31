package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobileNumber: String,
    val selectedExamId: String = "ras",
    val isLoggedIn: Boolean = true,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetExam: String,
    val teacherName: String,
    val bannerColorHex: String = "#6C3DF5",
    val bannerSecondaryHex: String = "#1D1142",
    val description: String,
    val isKhazana: Boolean = false,
    val isEnrolled: Boolean = false,
    val imageUrl: String = "",
    val published: Boolean = true,
    val cloudId: String = ""
)

@Entity(tableName = "admin_lectures")
data class LectureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val chapterName: String,
    val title: String,
    val teacherName: String,
    val videoUrl: String,
    val youtubeId: String,
    val pdfTitle: String,
    val pdfUrl: String,
    val defaultSpeed: Float = 1.0f,
    val durationSec: Int = 2700,
    val isLive: Boolean = false,
    val liveViewers: Int = 0,
    val isCompleted: Boolean = false,
    val cloudId: String = "",
    val batchCloudId: String = "",
    val contentType: String = "VIDEO_PDF" // "VIDEO", "VIDEO_PDF", "PDF"
)

@Entity(tableName = "omr_tests")
data class OmrTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val title: String,
    val examTag: String = "RPSC RAS",
    val questionCount: Int = 10,
    val marksPerCorrect: Float = 2.0f,
    val negativeMarks: Float = 0.66f,
    val answerKey: String = "", // e.g. "ABCDAB..." (A/B/C/D per question)
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_progress")
data class VideoProgressEntity(
    @PrimaryKey val lectureId: Long,
    val lastPositionSec: Int = 0,
    val totalDurationSec: Int = 2700,
    val isCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "current_affairs")
data class CurrentAffairEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val headline: String,
    val date: String,
    val category: String, // "Rajasthan" or "National"
    val summary: String,
    val tag: String = "RAS Pre/Mains",
    val isBookmarked: Boolean = false,
    val imageUrl: String = "",
    val cloudId: String = ""
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectTag: String,
    val examTag: String,
    val category: String, // "DPP", "Chapter", "Sectional", "PYQ", "OMR", "AI"
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int, // 0..3
    val explanation: String,
    val isBookmarked: Boolean = false,
    val isMistake: Boolean = false,
    val imageUrl: String = "",
    val cloudId: String = ""
)

@Entity(tableName = "lecture_notes")
data class LectureNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lectureId: Long,
    val timestampSec: Int,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocab_cards")
data class VocabCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val examTag: String,
    val hindiMeaning: String,
    val synonyms: String,
    val antonyms: String,
    val exampleSentence: String,
    val isMastered: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lectureId: Long,
    val senderName: String,
    val isTeacher: Boolean,
    val message: String,
    val timestampLabel: String,
    val cloudId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_stats")
data class StudyStatEntity(
    @PrimaryKey val id: Int = 1,
    val streakDays: Int = 1,
    val todayMinutes: Int = 0,
    val dailyGoalMinutes: Int = 180,
    val xpPoints: Int = 0,
    val selectedExamId: String = "ras",
    val selectedExamsCsv: String = "ras"
)

@Entity(tableName = "mains_answers")
data class MainsAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionPrompt: String,
    val userAnswer: String,
    val modelAnswer: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_track_items")
data class CustomTrackItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val teacherName: String,
    val isSelected: Boolean = false
)

@Entity(tableName = "pdf_library")
data class PdfResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val examTag: String,
    val pages: Int,
    val isDownloaded: Boolean = false,
    val isAudioAvailable: Boolean = false,
    val summaryText: String
)

@Entity(tableName = "app_notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val title: String,
    val message: String,
    val category: String = "Notice",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "rajasthan_slides")
data class RajasthanSlideEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val title: String,
    val factText: String,
    val category: String = "Geography",
    val statBadge: String = "RAS Special",
    val imageSlot: Int = 0, // 0=Jaipur, 1=Thar, 2=Udaipur, 3=Kumbhalgarh
    val imageUrl: String = "",
    val orderIndex: Int = 0
)

@Entity(tableName = "mains_scorecards")
data class MainsScorecardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val ownerUid: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val studentPhotoUrl: String = "",
    val questionPrompt: String = "",
    val marksAwarded: Float = 0f,
    val maxMarks: Float = 10f,
    val gradeLabel: String = "Good",
    val overallRemark: String = "",
    val strengths: String = "",
    val improvements: String = "",
    val modelAnswer: String = "",
    val markedImageDataUri: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "course_enrollments")
data class CourseEnrollmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val batchCloudId: String = "",
    val batchTitle: String = "",
    val blocked: Boolean = false,
    val enrolledAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "course_doubts")
data class CourseDoubtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val batchCloudId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val isTeacher: Boolean = false,
    val message: String = "",
    val timestampLabel: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_series")
data class TestSeriesEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val title: String = "",
    val examTag: String = "RPSC RAS",
    val description: String = "",
    val imageUrl: String = "",
    val linkedBatchCloudId: String = "",
    val orderIndex: Int = 0,
    val published: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "series_tests")
data class SeriesTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val seriesCloudId: String = "",
    val linkedBatchCloudId: String = "",
    val title: String = "",
    val durationMin: Int = 30,
    val marksPerCorrect: Float = 2.0f,
    val negativeMarks: Float = 0.66f,
    val published: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "series_questions")
data class SeriesQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloudId: String = "",
    val testCloudId: String = "",
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Int = 0,
    val explanation: String = "",
    val imageUrl: String = "",
    val orderIndex: Int = 0
)
