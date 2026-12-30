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

    fun newDocId(collectionName: String): String =
        runCatching { db.collection(collectionName).document().id }.getOrDefault("")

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
                    "selectedExamsCsv" to safeExam,
                    "enrolledBatchIdsCsv" to "",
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

    suspend fun updateSelectedExam(examId: String, examsCsv: String = examId): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeExam = examId.takeIf { it in VALID_EXAM_IDS } ?: "ras"
            val safeCsv = examsCsv.split(",")
                .map { it.trim() }
                .filter { it in VALID_EXAM_IDS }
                .distinct()
                .ifEmpty { listOf(safeExam) }
                .joinToString(",")
                .take(200)
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "selectedExamId" to safeExam,
                    "selectedExamsCsv" to safeCsv,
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

    suspend fun updateEnrolledBatches(enrolledIdsCsv: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeCsv = enrolledIdsCsv.split(",")
                .map { it.trim() }
                .filter { it.all(Char::isDigit) && it.isNotEmpty() }
                .distinct()
                .joinToString(",")
                .take(300)
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "enrolledBatchIdsCsv" to safeCsv,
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

    fun observeAllUsersForAdmin(): Flow<List<CloudUserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "users")
                }
                emit(emptyList())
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
            val exists = cloudId.isNotBlank() && runCatching { docRef.get().await().exists() }.getOrDefault(false)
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

    // --- Shared Broadcast Notifications (Admin -> All Student Phones) ---

    fun observePublishedNotifications(): Flow<List<CloudNotification>> =
        db.collection("cms_notifications")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "cms_notifications")
                }
                emit(emptyList())
            }

    suspend fun sendBroadcastNotification(
        title: String,
        message: String,
        category: String = "Notice",
        forcedDocId: String = "",
    ): Result<String> {
        var docPath = "cms_notifications"
        return try {
            val uid = requireUserId()
            val col = db.collection("cms_notifications")
            val ref = if (forcedDocId.isNotBlank()) col.document(forcedDocId) else col.document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "ownerUid" to uid,
                    "title" to title.trim().take(160).ifBlank { "SuperEdu Alert" },
                    "message" to message.trim().take(1000).ifBlank { "New update available!" },
                    "category" to category.trim().take(40).ifBlank { "Notice" },
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBroadcastNotification(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "cms_notifications/$cloudId"
        return try {
            requireUserId()
            db.collection("cms_notifications").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Shared Daily Current Affairs (with Image URL or Gallery Data URI) ---

    fun observePublishedAffairs(): Flow<List<CloudCurrentAffair>> =
        db.collection("cms_affairs")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudCurrentAffair::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "cms_affairs")
                }
                emit(emptyList())
            }

    suspend fun saveCmsAffair(
        cloudId: String,
        headline: String,
        dateLabel: String,
        category: String,
        summary: String,
        tag: String,
        imageUrl: String,
    ): Result<String> {
        var docPath = "cms_affairs"
        return try {
            val uid = requireUserId()
            val col = db.collection("cms_affairs")
            val ref = if (cloudId.isNotBlank()) col.document(cloudId) else col.document()
            docPath = ref.path
            val exists = cloudId.isNotBlank() && ref.get().await().exists()
            val safeImage = imageUrl.trim().take(650_000)
            if (!exists) {
                ref.set(
                    mapOf(
                        "ownerUid" to uid,
                        "headline" to headline.trim().take(300).ifBlank { "Current Affair" },
                        "dateLabel" to dateLabel.trim().take(80),
                        "category" to category.trim().take(40).ifBlank { "Rajasthan" },
                        "summary" to summary.trim().take(2000),
                        "tag" to tag.trim().take(60),
                        "imageUrl" to safeImage,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "headline" to headline.trim().take(300).ifBlank { "Current Affair" },
                        "dateLabel" to dateLabel.trim().take(80),
                        "category" to category.trim().take(40).ifBlank { "Rajasthan" },
                        "summary" to summary.trim().take(2000),
                        "tag" to tag.trim().take(60),
                        "imageUrl" to safeImage,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCmsAffair(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "cms_affairs/$cloudId"
        return try {
            requireUserId()
            db.collection("cms_affairs").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Shared MCQ Bank (with Optional Gallery/URL Image) ---

    fun observePublishedQuestions(): Flow<List<CloudQuestion>> =
        db.collection("cms_questions")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "cms_questions")
                }
                emit(emptyList())
            }

    suspend fun saveCmsQuestion(
        cloudId: String,
        subjectTag: String,
        examTag: String,
        category: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String,
        imageUrl: String,
    ): Result<String> {
        var docPath = "cms_questions"
        return try {
            val uid = requireUserId()
            val col = db.collection("cms_questions")
            val ref = if (cloudId.isNotBlank()) col.document(cloudId) else col.document()
            docPath = ref.path
            val exists = cloudId.isNotBlank() && ref.get().await().exists()
            val safeImage = imageUrl.trim().take(650_000)
            if (!exists) {
                ref.set(
                    mapOf(
                        "ownerUid" to uid,
                        "subjectTag" to subjectTag.trim().take(80),
                        "examTag" to examTag.trim().take(80),
                        "category" to category.trim().take(40).ifBlank { "OMR" },
                        "questionText" to questionText.trim().take(1000).ifBlank { "Question" },
                        "optionA" to optionA.trim().take(400),
                        "optionB" to optionB.trim().take(400),
                        "optionC" to optionC.trim().take(400),
                        "optionD" to optionD.trim().take(400),
                        "correctIndex" to correctIndex.coerceIn(0, 3).toLong(),
                        "explanation" to explanation.trim().take(2000),
                        "imageUrl" to safeImage,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "subjectTag" to subjectTag.trim().take(80),
                        "examTag" to examTag.trim().take(80),
                        "category" to category.trim().take(40).ifBlank { "OMR" },
                        "questionText" to questionText.trim().take(1000).ifBlank { "Question" },
                        "optionA" to optionA.trim().take(400),
                        "optionB" to optionB.trim().take(400),
                        "optionC" to optionC.trim().take(400),
                        "optionD" to optionD.trim().take(400),
                        "correctIndex" to correctIndex.coerceIn(0, 3).toLong(),
                        "explanation" to explanation.trim().take(2000),
                        "imageUrl" to safeImage,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCmsQuestion(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "cms_questions/$cloudId"
        return try {
            requireUserId()
            db.collection("cms_questions").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Shared Chat Messages (Students send; Admin sees & moderates all!) ---

    fun observeAllChatMessagesForAdmin(): Flow<List<CloudChatMessage>> =
        db.collection("cms_chat_messages")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "cms_chat_messages")
                }
                emit(emptyList())
            }

    suspend fun sendCmsChatMessage(
        lectureId: Long,
        senderName: String,
        message: String,
        timestampLabel: String,
        forcedDocId: String = "",
    ): Result<String> {
        var docPath = "cms_chat_messages"
        return try {
            val uid = requireUserId()
            val col = db.collection("cms_chat_messages")
            val ref = if (forcedDocId.isNotBlank()) col.document(forcedDocId) else col.document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "senderUid" to uid,
                    "lectureId" to lectureId.coerceIn(0L, 100_000_000L),
                    "senderName" to senderName.trim().take(100).ifBlank { "Student" },
                    "teacher" to false,
                    "message" to message.trim().take(1000),
                    "timestampLabel" to timestampLabel.trim().take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCmsChatMessage(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "cms_chat_messages/$cloudId"
        return try {
            requireUserId()
            db.collection("cms_chat_messages").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Real-Time 1v1 Live Match Check (If no opponent found, prompt Play vs Computer) ---

    suspend fun findWaitingOpponent(examTag: String): Result<CloudLiveMatch?> {
        return try {
            val uid = requireUserId()
            val snap = db.collection("live_matches")
                .whereEqualTo("status", "waiting")
                .get()
                .await()
            val matches = snap.toObjects(CloudLiveMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val candidate = matches.firstOrNull {
                it.hostUid != uid && it.guestUid.isBlank() &&
                    (examTag.isBlank() || it.examTag.equals(examTag, ignoreCase = true) || matches.size == 1)
            }
            Result.success(candidate)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "live_matches")
            Result.failure(e)
        }
    }

    suspend fun createWaitingMatch(hostName: String, examTag: String): Result<String> {
        return try {
            val uid = requireUserId()
            val ref = db.collection("live_matches").document()
            ref.set(
                mapOf(
                    "hostUid" to uid,
                    "hostName" to hostName.trim().take(100).ifBlank { "Player" },
                    "guestUid" to "",
                    "guestName" to "",
                    "examTag" to examTag.trim().take(80).ifBlank { "RPSC RAS" },
                    "status" to "waiting",
                    "hostScore" to 0L,
                    "guestScore" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "live_matches")
            Result.failure(e)
        }
    }

    suspend fun deleteLiveMatch(matchId: String) {
        if (matchId.isBlank()) return
        runCatching {
            db.collection("live_matches").document(matchId).delete().await()
        }
    }

    // --- Shared Rajasthan 50-Fact Slides (Admin CRUD -> All Students Continuous Slider) ---

    fun observePublishedRajSlides(): Flow<List<CloudRajasthanSlide>> =
        db.collection("cms_raj_slides")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudRajasthanSlide::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.orderIndex }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "cms_raj_slides")
                }
                emit(emptyList())
            }

    suspend fun saveCmsRajSlide(
        cloudId: String,
        title: String,
        factText: String,
        category: String,
        statBadge: String,
        imageSlot: Int,
        imageUrl: String,
        orderIndex: Int,
    ): Result<String> {
        var docPath = "cms_raj_slides"
        return try {
            val uid = requireUserId()
            val col = db.collection("cms_raj_slides")
            val ref = if (cloudId.isNotBlank()) col.document(cloudId) else col.document()
            docPath = ref.path
            val exists = cloudId.isNotBlank() && ref.get().await().exists()
            val safeImage = imageUrl.trim().take(650_000)
            if (!exists) {
                ref.set(
                    mapOf(
                        "ownerUid" to uid,
                        "title" to title.trim().take(160).ifBlank { "Rajasthan Fact" },
                        "factText" to factText.trim().take(1000),
                        "category" to category.trim().take(40).ifBlank { "Geography" },
                        "statBadge" to statBadge.trim().take(60),
                        "imageSlot" to imageSlot.coerceIn(0, 3).toLong(),
                        "imageUrl" to safeImage,
                        "orderIndex" to orderIndex.coerceIn(0, 500).toLong(),
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to title.trim().take(160).ifBlank { "Rajasthan Fact" },
                        "factText" to factText.trim().take(1000),
                        "category" to category.trim().take(40).ifBlank { "Geography" },
                        "statBadge" to statBadge.trim().take(60),
                        "imageSlot" to imageSlot.coerceIn(0, 3).toLong(),
                        "imageUrl" to safeImage,
                        "orderIndex" to orderIndex.coerceIn(0, 500).toLong(),
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCmsRajSlide(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "cms_raj_slides/$cloudId"
        return try {
            requireUserId()
            db.collection("cms_raj_slides").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- RAS Mains Red-Pen Scorecards (Student writes own; Admin views ALL in colorful slides!) ---

    fun observeScorecardsForAdmin(): Flow<List<CloudMainsScorecard>> =
        db.collection("mains_scorecards")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudMainsScorecard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError != null) {
                    handleFirestoreError(firestoreError, OperationType.LIST, "mains_scorecards")
                }
                emit(emptyList())
            }

    fun observeMyScorecards(userId: String): Flow<List<CloudMainsScorecard>> =
        db.collection("mains_scorecards")
            .whereEqualTo("ownerUid", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudMainsScorecard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(emptyList())
            }

    suspend fun saveMainsScorecard(
        studentName: String,
        studentEmail: String?,
        studentPhotoUrl: String?,
        questionPrompt: String,
        marksAwarded: Float,
        maxMarks: Float,
        gradeLabel: String,
        overallRemark: String,
        strengths: String,
        improvements: String,
        modelAnswer: String,
        markedImageDataUri: String,
    ): Result<String> {
        var docPath = "mains_scorecards"
        return try {
            val uid = requireUserId()
            val ref = db.collection("mains_scorecards").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "ownerUid" to uid,
                    "studentName" to studentName.trim().take(100).ifBlank { "Student" },
                    "studentEmail" to studentEmail.orEmpty().trim().take(200),
                    "studentPhotoUrl" to studentPhotoUrl.orEmpty().trim().take(600),
                    "questionPrompt" to questionPrompt.trim().take(2000).ifBlank { "RAS Mains Question" },
                    "marksAwarded" to marksAwarded.toDouble().coerceIn(0.0, 200.0),
                    "maxMarks" to maxMarks.toDouble().coerceIn(1.0, 200.0),
                    "gradeLabel" to gradeLabel.trim().take(40).ifBlank { "Evaluated" },
                    "overallRemark" to overallRemark.trim().take(1500),
                    "strengths" to strengths.trim().take(1500),
                    "improvements" to improvements.trim().take(1500),
                    "modelAnswer" to modelAnswer.trim().take(4000),
                    "markedImageDataUri" to markedImageDataUri.trim().take(680_000),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMainsScorecard(cloudId: String): Result<Unit> {
        if (cloudId.isBlank()) return Result.success(Unit)
        val docPath = "mains_scorecards/$cloudId"
        return try {
            requireUserId()
            db.collection("mains_scorecards").document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
