package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.QuestionEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SuperEduAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class SuperEduAiRepository {

    private val doubtSystemPrompt = content("system") {
        text(
            "You are SuperEdu PRO MAX AI Mentor specializing in RPSC RAS (Rajasthan GK, 41 Districts, " +
                "Polity, History, Geography), Class 8-12 NCERT, Sainik School, SSC CGL, and Railways. " +
                "Always give clear, step-by-step, encouraging exam-oriented explanations. " +
                "Use crisp bullet points and bilingual clarity (Hindi + English terms) where helpful."
        )
    }

    private fun createDoubtModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = doubtSystemPrompt
        )

    private val primaryDoubtModel by lazy {
        createDoubtModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackDoubtModel by lazy {
        createDoubtModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionText" to Schema.string(description = "Clear MCQ question prompt"),
                        "optionA" to Schema.string(description = "Option A text"),
                        "optionB" to Schema.string(description = "Option B text"),
                        "optionC" to Schema.string(description = "Option C text"),
                        "optionD" to Schema.string(description = "Option D text"),
                        "correctIndex" to Schema.integer(description = "0 for A, 1 for B, 2 for C, 3 for D"),
                        "explanation" to Schema.string(description = "Concise exam explanation")
                    )
                ),
                description = "List of generated multiple choice questions"
            )
        )
    )

    private fun quizConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = quizConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = quizConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun solveDoubtStream(
        question: String,
        image: Bitmap? = null,
        examTag: String = "RPSC RAS",
        onPartial: (String) -> Unit
    ): String {
        val promptContent = content {
            if (image != null) {
                image(image)
            }
            text(
                "Target Exam: $examTag.\n" +
                    "Student Doubt: ${question.ifBlank { "Please solve and explain the question shown in this image step by step." }}\n" +
                    "Provide a structured, concise step-by-step explanation ending with a quick exam tip."
            )
        }

        return runWithFallback(primaryDoubtModel, fallbackDoubtModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onPartial(sb.toString())
                }
            }
            sb.toString()
        }
    }

    suspend fun generateTestQuestions(
        topic: String,
        examTag: String,
        count: Int,
        difficulty: String
    ): List<QuestionEntity> {
        val safeCount = count.coerceIn(3, 8)
        val hardGuidance = if (difficulty.contains("Hard", ignoreCase = true) || difficulty.contains("Tough", ignoreCase = true) || difficulty.contains("RAS Mains", ignoreCase = true)) {
            "- Make these genuinely TOUGH, analytical, multi-statement or conceptual RPSC RAS Prelims/Mains-level questions with close tricky distractors.\n" +
                "- Test deep facts (districts, constitutional articles, exact dates, geographical correlations, or multi-step reasoning)."
        } else {
            "- Make options realistic and exam-accurate with clear distractors."
        }
        val prompt = """
            Generate exactly $safeCount high-quality multiple choice questions (MCQs) for Indian competitive exams.
            Exam: $examTag
            Topic: $topic
            Difficulty: $difficulty
            Requirements:
            $hardGuidance
            - Include a crisp bilingual (Hindi + English key terms) explanation for each question.
            - correctIndex must be 0, 1, 2, or 3.
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty quiz payload.")
        }

        val root = JSONObject(jsonString)
        val array = root.getJSONArray("questions")
        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            QuestionEntity(
                subjectTag = topic.take(20),
                examTag = examTag,
                category = "AI",
                questionText = obj.getString("questionText"),
                optionA = obj.getString("optionA"),
                optionB = obj.getString("optionB"),
                optionC = obj.getString("optionC"),
                optionD = obj.getString("optionD"),
                correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                explanation = obj.optString("explanation", "")
            )
        }
    }
}
