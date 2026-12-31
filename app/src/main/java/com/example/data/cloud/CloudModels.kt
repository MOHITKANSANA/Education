package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val selectedExamId: String = "ras",
    val selectedExamsCsv: String = "ras",
    val enrolledBatchIdsCsv: String = "",
    val xpPoints: Long = 0L,
    val streakDays: Long = 1L,
    val todayMinutes: Long = 0L,
    val dailyGoalMinutes: Long = 180L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lectureId: Long = 0L,
    val timestampSec: Long = 0L,
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lectureId: Long = 0L,
    val lastPositionSec: Long = 0L,
    val totalDurationSec: Long = 2700L,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudMainsAnswer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionPrompt: String = "",
    val userAnswer: String = "",
    val modelAnswer: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "affair",
    val itemKey: String = "",
    val saved: Boolean = true,
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudLecture(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val batchId: Long = 1L,
    val batchCloudId: String = "",
    val contentType: String = "VIDEO_PDF",
    val chapterName: String = "",
    val title: String = "",
    val teacherName: String = "",
    val videoUrl: String = "",
    val youtubeId: String = "",
    val pdfTitle: String = "",
    val pdfUrl: String = "",
    val defaultSpeed: Double = 1.0,
    val durationSec: Long = 2700L,
    val live: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudOmrTest(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val title: String = "",
    val examTag: String = "RPSC RAS",
    val questionCount: Long = 10L,
    val marksPerCorrect: Double = 2.0,
    val negativeMarks: Double = 0.66,
    val answerKey: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudNotification(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "Notice",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudCurrentAffair(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val headline: String = "",
    val dateLabel: String = "",
    val category: String = "Rajasthan",
    val summary: String = "",
    val tag: String = "RAS Pre/Mains",
    val imageUrl: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudQuestion(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val subjectTag: String = "Rajasthan GK",
    val examTag: String = "RPSC RAS",
    val category: String = "OMR",
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val imageUrl: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudChatMessage(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val lectureId: Long = 0L,
    val senderName: String = "",
    val teacher: Boolean = false,
    val message: String = "",
    val timestampLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudLiveMatch(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val examTag: String = "RPSC RAS",
    val status: String = "waiting", // "waiting", "active", "finished"
    val hostScore: Long = 0L,
    val guestScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudRajasthanSlide(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val title: String = "",
    val factText: String = "",
    val category: String = "Geography",
    val statBadge: String = "",
    val imageSlot: Long = 0L,
    val imageUrl: String = "",
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudMainsScorecard(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val studentPhotoUrl: String = "",
    val questionPrompt: String = "",
    val marksAwarded: Double = 0.0,
    val maxMarks: Double = 10.0,
    val gradeLabel: String = "Good",
    val overallRemark: String = "",
    val strengths: String = "",
    val improvements: String = "",
    val modelAnswer: String = "",
    val markedImageDataUri: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudBatch(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val title: String = "",
    val targetExam: String = "RPSC RAS",
    val teacherName: String = "Expert Faculty",
    val description: String = "",
    val bannerColorHex: String = "#6C3DF5",
    val bannerSecondaryHex: String = "#1D1142",
    val imageUrl: String = "",
    val khazana: Boolean = false,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudEnrollment(
    @DocumentId val id: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val batchCloudId: String = "",
    val batchTitle: String = "",
    val blocked: Boolean = false,
    @ServerTimestamp val enrolledAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudCourseDoubt(
    @DocumentId val id: String = "",
    val batchCloudId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val teacher: Boolean = false,
    val message: String = "",
    val timestampLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudTestSeries(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val title: String = "",
    val examTag: String = "RPSC RAS",
    val description: String = "",
    val imageUrl: String = "",
    val linkedBatchCloudId: String = "",
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudSeriesTest(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val seriesCloudId: String = "",
    val linkedBatchCloudId: String = "",
    val title: String = "",
    val durationMin: Long = 30L,
    val marksPerCorrect: Double = 2.0,
    val negativeMarks: Double = 0.66,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudSeriesQuestion(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val testCloudId: String = "",
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val imageUrl: String = "",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
