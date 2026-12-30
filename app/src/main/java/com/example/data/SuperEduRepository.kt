package com.example.data

import com.example.data.local.*
import com.example.util.YouTubeUtils
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class SuperEduRepository(private val dao: SuperEduDao) {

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

    suspend fun ensureSeeded() {
        if (dao.getAllBatchesOnce().isEmpty()) {
            seedDemoData()
        }
        if (dao.getStatsOnce() == null) {
            dao.upsertStats(StudyStatEntity())
        }
    }

    suspend fun seedDemoData() {
        dao.insertBatches(SeedData.initialBatches())
        dao.insertLectures(SeedData.initialLectures())
        dao.insertCurrentAffairs(SeedData.initialCurrentAffairs())
        dao.insertQuestions(SeedData.initialQuestions())
        dao.insertVocabList(SeedData.initialVocab())
        dao.insertChatMessages(SeedData.initialChat())
        dao.insertCustomTrackItems(SeedData.initialCustomTrack())
        dao.insertPdfResources(SeedData.initialPdfLibrary())
        dao.upsertStats(StudyStatEntity())
    }

    suspend fun resetAllDemoData() {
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
        seedDemoData()
    }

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
    }

    // Batches CRUD
    suspend fun saveBatch(batch: BatchEntity) {
        if (batch.id == 0L) dao.insertBatch(batch) else dao.updateBatch(batch)
    }

    suspend fun deleteBatch(batch: BatchEntity) = dao.deleteBatch(batch)

    // Lectures CRUD
    suspend fun saveLecture(lecture: LectureEntity): Boolean {
        val ytId = YouTubeUtils.extractVideoId(lecture.videoUrl) ?: YouTubeUtils.extractVideoId(lecture.youtubeId)
        val normalized = lecture.copy(youtubeId = ytId ?: lecture.youtubeId)
        if (normalized.id == 0L) dao.insertLecture(normalized) else dao.updateLecture(normalized)
        return ytId != null || lecture.videoUrl.isNotBlank()
    }

    suspend fun deleteLecture(lecture: LectureEntity) = dao.deleteLecture(lecture)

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

    // Current Affairs
    suspend fun toggleAffairBookmark(id: Long, bookmarked: Boolean) = dao.setAffairBookmarked(id, bookmarked)
    suspend fun addCurrentAffair(item: CurrentAffairEntity) = dao.insertCurrentAffair(item)
    suspend fun deleteCurrentAffair(item: CurrentAffairEntity) = dao.deleteCurrentAffair(item)

    // Questions
    suspend fun addQuestion(question: QuestionEntity) = dao.insertQuestion(question)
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

    // Chat
    suspend fun sendChatMessage(lectureId: Long, sender: String, message: String, timeLabel: String) {
        dao.insertChatMessage(
            ChatMessageEntity(
                lectureId = lectureId,
                senderName = sender,
                isTeacher = false,
                message = message,
                timestampLabel = timeLabel
            )
        )
    }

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
    suspend fun markPdfDownloaded(id: Long) {
        dao.setPdfDownloaded(id, true)
        addXpAndMinutes(10)
    }

    // Full JSON Backup Export
    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "SuperEdu PRO MAX")
        root.put("exportedAt", System.currentTimeMillis())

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
                        examTag = o.optString("examTag", "RAS"),
                        category = o.optString("category", "DPP"),
                        questionText = o.getString("questionText"),
                        optionA = o.getString("optionA"),
                        optionB = o.getString("optionB"),
                        optionC = o.getString("optionC"),
                        optionD = o.getString("optionD"),
                        correctIndex = o.optInt("correctIndex", 0),
                        explanation = o.optString("explanation", ""),
                        isBookmarked = o.optBoolean("isBookmarked", false),
                        isMistake = o.optBoolean("isMistake", false)
                    )
                }
                dao.insertQuestions(list)
                importedCount += list.size
            }

            "Successfully restored $importedCount records from backup!"
        }
    }
}
