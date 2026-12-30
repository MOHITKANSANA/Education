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
