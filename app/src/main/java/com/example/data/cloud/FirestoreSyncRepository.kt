package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val VALID_EXAM_IDS = setOf(
    "ras", "sainik", "rms", "rimc", "jnv",
    "class_8", "class_9", "class_10", "class_11", "class_12"
)

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    // Convenience constructor resolving the provisioned named database ID from resources
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // --- Real-Time Observers (only collected when auth-gated with valid UID) ---

    fun observeProfile(userId: String): Flow<CloudUserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeNotes(userId: String): Flow<List<CloudNote>> = flow {
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeProgress(userId: String): Flow<List<CloudProgress>> = flow {
        val path = "users/$userId/progress"
        emitAll(
            db.collection("users").document(userId).collection("progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMainsAnswers(userId: String): Flow<List<CloudMainsAnswer>> = flow {
        val path = "users/$userId/mains_answers"
        emitAll(
            db.collection("users").document(userId).collection("mains_answers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudMainsAnswer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeBookmarks(userId: String): Flow<List<CloudBookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        expectedUid: String,
        op: OperationType,
        path: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    // --- Profile Operations ---

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        photoUrl: String?,
        defaultExamId: String,
        defaultXp: Long,
        defaultStreak: Long,
        defaultTodayMinutes: Long,
        defaultGoalMinutes: Long,
    ): Result<CloudUserProfile?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            val safeName = displayName.trim().ifBlank { "Student" }.take(100)
            val safeEmail = email?.trim()?.take(200)?.takeIf { it.isNotEmpty() }
            val safePhoto = photoUrl?.trim()?.take(600)?.takeIf { it.isNotEmpty() }
            val safeExam = defaultExamId.takeIf { it in VALID_EXAM_IDS } ?: "ras"

            if (!snap.exists()) {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "selectedExamId" to safeExam,
                    "xpPoints" to defaultXp.coerceIn(0L, 100_000_000L),
                    "streakDays" to defaultStreak.coerceIn(1L, 36_500L),
                    "todayMinutes" to defaultTodayMinutes.coerceIn(0L, 14_400L),
                    "dailyGoalMinutes" to defaultGoalMinutes.coerceIn(10L, 1_440L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(payload).await()
                val created = ref.get().await()
                Result.success(
                    created.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                )
            } else {
                val updatePayload = mutableMapOf<String, Any?>(
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.update(updatePayload).await()
                Result.success(
                    snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedExam(examId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeExam = examId.takeIf { it in VALID_EXAM_IDS } ?: "ras"
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "selectedExamId" to safeExam,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStats(
        xpPoints: Long,
        streakDays: Long,
        todayMinutes: Long,
        dailyGoalMinutes: Long,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "xpPoints" to xpPoints.coerceIn(0L, 100_000_000L),
                    "streakDays" to streakDays.coerceIn(1L, 36_500L),
                    "todayMinutes" to todayMinutes.coerceIn(0L, 14_400L),
                    "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(10L, 1_440L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Lecture Notes ---

    suspend fun saveNote(lectureId: Long, timestampSec: Long, content: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
        return try {
            val uid = requireUserId()
            val cleanContent = content.trim().take(2000)
            require(cleanContent.isNotEmpty()) { "Note content cannot be empty" }
            val docRef = db.collection("users").document(uid).collection("notes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "lectureId" to lectureId.coerceIn(0L, 100_000_000L),
                "timestampSec" to timestampSec.coerceIn(0L, 86_400L),
                "content" to cleanContent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Video Progress ---

    suspend fun saveVideoProgress(
        lectureId: Long,
        lastPositionSec: Long,
        totalDurationSec: Long,
        completed: Boolean,
    ): Result<Unit> {
        val docKey = "lec_${lectureId.coerceAtLeast(0L)}"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/progress/$docKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("progress").document(docKey)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "lectureId" to lectureId.coerceIn(0L, 100_000_000L),
                    "lastPositionSec" to lastPositionSec.coerceIn(0L, 86_400L),
                    "totalDurationSec" to totalDurationSec.coerceIn(0L, 86_400L),
                    "completed" to completed,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "lastPositionSec" to lastPositionSec.coerceIn(0L, 86_400L),
                        "totalDurationSec" to totalDurationSec.coerceIn(0L, 86_400L),
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Daily Mains Answers ---

    suspend fun saveMainsAnswer(
        questionPrompt: String,
        userAnswer: String,
        modelAnswer: String,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/mains_answers"
        return try {
            val uid = requireUserId()
            val cleanPrompt = questionPrompt.trim().take(2000)
            val cleanAnswer = userAnswer.trim().take(10_000)
            val cleanModel = modelAnswer.trim().take(10_000)
            require(cleanPrompt.isNotEmpty() && cleanAnswer.isNotEmpty()) { "Answer fields cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("mains_answers").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "questionPrompt" to cleanPrompt,
                    "userAnswer" to cleanAnswer,
                    "modelAnswer" to cleanModel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Saved Vault Bookmarks & Mistakes ---

    suspend fun upsertBookmark(
        itemType: String,
        itemKey: String,
        saved: Boolean,
        title: String,
        subtitle: String,
    ): Result<Unit> {
        val safeType = itemType.takeIf { it in setOf("affair", "question", "mistake") } ?: "affair"
        val safeKey = itemKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "item" }
        val docKey = "${safeType}_$safeKey".take(128)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$docKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(docKey)
            docPath = docRef.path
            val snap = docRef.get().await()
            val safeTitle = title.trim().take(300)
            val safeSubtitle = subtitle.trim().take(500)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "itemType" to safeType,
                        "itemKey" to safeKey,
                        "saved" to saved,
                        "title" to safeTitle,
                        "subtitle" to safeSubtitle,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "saved" to saved,
                        "title" to safeTitle,
                        "subtitle" to safeSubtitle,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Shared CMS Lectures (Video + Google Drive PDF for ALL students) ---

    fun observePublishedLectures(): Flow<List<CloudLecture>> =
        db.collection("cms_lectures")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudLecture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "cms_lectures")
                }
                throw error
            }

    suspend fun saveCmsLecture(
        cloudId: String,
        batchId: Long,
        chapterName: String,
        title: String,
        teacherName: String,
        videoUrl: String,
        youtubeId: String,
        pdfTitle: String,
        pdfUrl: String,
        defaultSpeed: Float,
        durationSec: Int,
        live: Boolean,
        published: Boolean = true,
    ): Result<String> {
        var docPath = "cms_lectures"
        return try {
            val uid = requireUserId()
            val col = db.collection("cms_lectures")
            val docRef = if (cloudId.isNotBlank()) col.document(cloudId) else col.document()
            docPath = docRef.path
            val exists = cloudId.isNotBlank() && docRef.get().await().exists()
            val safeChapter = chapterName.trim().take(150).ifBlank { "Special Session" }
            val safeTitle = title.trim().take(250).ifBlank { "Untitled Lecture" }
            val safeTeacher = teacherName.trim().take(120).ifBlank { "SuperEdu Faculty" }
            val safeVideoUrl = videoUrl.trim().take(1000)
            val safeYtId = youtubeId.trim().take(64)
            val safePdfTitle = pdfTitle.trim().take(200).ifBlank { "Lecture_Notes.pdf" }
            val safePdfUrl = pdfUrl.trim().take(1200)
            val safeSpeed = defaultSpeed.toDouble().coerceIn(0.5, 4.0)
            val safeDuration = durationSec.toLong().coerceIn(0L, 86_400L)

            if (!exists) {
                docRef.set(
                    mapOf(
                        "ownerUid" to uid,
                        "batchId" to batchId.coerceIn(0L, 100_000L),
                        "chapterName" to safeChapter,
                        "title" to safeTitle,
                        "teacherName" to safeTeacher,
                        "videoUrl" to safeVideoUrl,
                        "youtubeId" to safeYtId,
                        "pdfTitle" to safePdfTitle,
                        "pdfUrl" to safePdfUrl,
                        "defaultSpeed" to safeSpeed,
                        "durationSec" to safeDuration,
                        "live" to live,
                        "published" to published,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "batchId" to batchId.coerceIn(0L, 100_000L),
                        "chapterName" to safeChapter,
                        "title" to safeTitle,
                        "teacherName" to safeTeacher,
                        "videoUrl" to safeVideoUrl,
                        "youtubeId" to safeYtId,
                        "pdfTitle" to safePdfTitle,
                        "pdfUrl" to safePdfUrl,
                        "defaultSpeed" to safeSpeed,
                        "durationSec" to safeDuration,
                        "live" to live,
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCmsLecture(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "cms_lectures/$cloudId"
        return try {
            requireUserId()
            db.collection("cms_lectures").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Shared Online OMR Tests (Admin Answer Key published to ALL students) ---

    fun observePublishedOmrTests(): Flow<List<CloudOmrTest>> =
        db.collection("cms_omr_tests")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudOmrTest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "cms_omr_tests")
                }
                throw error
            }

    suspend fun saveCmsOmrTest(
        cloudId: String,
        title: String,
        examTag: String,
        questionCount: Int,
        marksPerCorrect: Float,
        negativeMarks: Float,
        answerKey: String,
        published: Boolean,
    ): Result<String> {
        var docPath = "cms_omr_tests"
        return try {
            val uid = requireUserId()
            val col = db.collection("cms_omr_tests")
            val docRef = if (cloudId.isNotBlank()) col.document(cloudId) else col.document()
            docPath = docRef.path
            val exists = cloudId.isNotBlank() && docRef.get().await().exists()
            val safeTitle = title.trim().take(200).ifBlank { "OMR Mock Test" }
            val safeExam = examTag.trim().take(80).ifBlank { "RPSC RAS" }
            val safeCount = questionCount.toLong().coerceIn(1L, 300L)
            val safePos = marksPerCorrect.toDouble().coerceIn(0.25, 20.0)
            val safeNeg = negativeMarks.toDouble().coerceIn(0.0, 10.0)
            val safeKey = answerKey.uppercase().filter { it in "ABCD-" }.take(300)

            if (!exists) {
                docRef.set(
                    mapOf(
                        "ownerUid" to uid,
                        "title" to safeTitle,
                        "examTag" to safeExam,
                        "questionCount" to safeCount,
                        "marksPerCorrect" to safePos,
                        "negativeMarks" to safeNeg,
                        "answerKey" to safeKey,
                        "published" to published,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "examTag" to safeExam,
                        "questionCount" to safeCount,
                        "marksPerCorrect" to safePos,
                        "negativeMarks" to safeNeg,
                        "answerKey" to safeKey,
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCmsOmrTest(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "cms_omr_tests/$cloudId"
        return try {
            requireUserId()
            db.collection("cms_omr_tests").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
