package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.QuestionEntity
import com.example.util.RedPenAnnotation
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
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 38_000L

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

data class MainsPaperQuestion(
    val questionPrompt: String,
    val maxMarks: Int,
    val wordLimit: String,
    val rubricPoints: List<String>,
    val modelAnswer: String
)

data class MainsEvaluationResult(
    val marksAwarded: Float,
    val maxMarks: Float,
    val gradeLabel: String,
    val overallRemark: String,
    val strengths: String,
    val improvements: String,
    val modelAnswer: String,
    val annotations: List<RedPenAnnotation>
)

data class RajasthanFlowStep(
    val stepNumber: Int,
    val label: String,
    val detail: String,
    val colorHex: String
)

data class RajasthanPieSlice(
    val label: String,
    val percent: Float,
    val valueText: String,
    val colorHex: String
)

data class RajasthanVisualInsight(
    val topic: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val examTip: String,
    val flowchartSteps: List<RajasthanFlowStep>,
    val pieSlices: List<RajasthanPieSlice>,
    val highlights: List<String>
)

data class AiTrickCard(
    val title: String,
    val shortTrick: String,
    val breakdown: List<String>,
    val explanation: String,
    val examTip: String
)

data class AiTrickResult(
    val topic: String,
    val examTag: String,
    val style: String,
    val cards: List<AiTrickCard>
)

class SuperEduAiRepository {

    private val doubtSystemPrompt = content("system") {
        text(
            "You are SUPER RAS RAJASTHAN AI Mentor specializing in RPSC RAS (Rajasthan GK, 41 Districts, " +
                "Polity, History, Geography), Class 8-12 NCERT, Sainik School, RMS, RIMC, and JNV. " +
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

    private val primaryDoubtModel by lazy { createDoubtModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackDoubtModel by lazy { createDoubtModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun jsonModel(modelName: String, schema: Schema, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    // --- 1. Quiz Schema ---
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
                        "explanation" to Schema.string(description = "Concise bilingual exam explanation")
                    )
                ),
                description = "List of generated multiple choice questions"
            )
        )
    )

    private val primaryQuizModel by lazy { jsonModel("gemini-4-hydrogen", quizSchema, ThinkingLevel.LOW) }
    private val fallbackQuizModel by lazy { jsonModel("gemini-3.5-flash-lite", quizSchema, ThinkingLevel.MINIMAL) }

    // --- 2. RAS Mains Question Paper Schema ---
    private val mainsPaperSchema = Schema.obj(
        properties = mapOf(
            "questionPrompt" to Schema.string(description = "Authentic bilingual RPSC RAS Mains exam question"),
            "wordLimit" to Schema.string(description = "e.g., 15 words, 50 words, or 100 words"),
            "rubricPoints" to Schema.array(items = Schema.string(description = "Key scoring point expected by examiner")),
            "modelAnswer" to Schema.string(description = "Crisp topper-style model answer")
        )
    )

    private val primaryPaperModel by lazy { jsonModel("gemini-4-hydrogen", mainsPaperSchema, ThinkingLevel.LOW) }
    private val fallbackPaperModel by lazy { jsonModel("gemini-3.5-flash-lite", mainsPaperSchema, ThinkingLevel.MINIMAL) }

    // --- 3. Red-Pen Mains Evaluation Schema ---
    private val mainsEvalSchema = Schema.obj(
        properties = mapOf(
            "marksAwarded" to Schema.double(description = "Realistic strict RPSC marks awarded between 0 and maxMarks"),
            "gradeLabel" to Schema.string(description = "One of: Excellent, Very Good, Good, Average, Needs Work"),
            "overallRemark" to Schema.string(description = "Concise examiner red-pen summary in bilingual Hindi+English"),
            "strengths" to Schema.string(description = "Key strengths bullet text"),
            "improvements" to Schema.string(description = "Specific missing points or structure improvements"),
            "modelAnswer" to Schema.string(description = "Crisp topper-style ideal answer"),
            "annotations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "x" to Schema.double(description = "Normalized horizontal position 0.12 to 0.85"),
                        "y" to Schema.double(description = "Normalized vertical position 0.18 to 0.82"),
                        "type" to Schema.string(description = "One of: tick, cross, circle, underline, comment"),
                        "comment" to Schema.string(description = "Short red-pen margin note max 26 chars")
                    )
                ),
                description = "4 to 6 red-pen examiner marks placed across the answer sheet"
            )
        )
    )

    private val primaryEvalModel by lazy { jsonModel("gemini-4-hydrogen", mainsEvalSchema, ThinkingLevel.LOW) }
    private val fallbackEvalModel by lazy { jsonModel("gemini-3.5-flash-lite", mainsEvalSchema, ThinkingLevel.MINIMAL) }

    // --- 4. Dynamic Rajasthan Flowchart & Pie Chart Schema ---
    private val visualInsightSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Catchy bilingual topic title"),
            "subtitle" to Schema.string(description = "One-line high-yield RAS takeaway"),
            "category" to Schema.string(description = "Short tag like Geography, Economy, Energy, Polity, Heritage"),
            "examTip" to Schema.string(description = "Quick RPSC Prelims/Mains memory trick or stat"),
            "flowchartSteps" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Short step heading max 24 chars"),
                        "detail" to Schema.string(description = "Crisp exam fact max 58 chars"),
                        "colorHex" to Schema.string(description = "Hex color like #F59E0B, #06B6D4, #10B981, #EC4899, #8B5CF6")
                    )
                ),
                description = "4 connected visual flowchart steps"
            ),
            "pieSlices" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Slice label max 18 chars"),
                        "percent" to Schema.double(description = "Numeric percentage contributing roughly 100 total"),
                        "valueText" to Schema.string(description = "Formatted stat like 61.1% or 2,245 MW"),
                        "colorHex" to Schema.string(description = "Vibrant hex color")
                    )
                ),
                description = "4 or 5 colorful pie chart data slices summing to ~100"
            ),
            "highlights" to Schema.array(
                items = Schema.string(description = "Short high-yield exam fact bullet")
            )
        )
    )

    private val primaryVisualModel by lazy { jsonModel("gemini-4-hydrogen", visualInsightSchema, ThinkingLevel.LOW) }
    private val fallbackVisualModel by lazy { jsonModel("gemini-3.5-flash-lite", visualInsightSchema, ThinkingLevel.MINIMAL) }

    // --- 5. AI Trick Maker (Mnemonics & Memory Shortcuts) Schema ---
    private val aiTrickSchema = Schema.obj(
        properties = mapOf(
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Short catchy title of the trick in Hindi+English"),
                        "shortTrick" to Schema.string(description = "Memorable Hindi/Hinglish mnemonic, acronym, rhyme or phrase"),
                        "breakdown" to Schema.array(
                            items = Schema.string(description = "Mapping like 'ज = जयपुर (Capital)'")
                        ),
                        "explanation" to Schema.string(description = "Clear crisp bilingual explanation of how to recall it"),
                        "examTip" to Schema.string(description = "One-line high-yield exam fact / PYQ alert")
                    )
                ),
                description = "Exactly 3 distinct memorable exam tricks"
            )
        )
    )

    private val primaryTrickModel by lazy { jsonModel("gemini-4-hydrogen", aiTrickSchema, ThinkingLevel.LOW) }
    private val fallbackTrickModel by lazy { jsonModel("gemini-3.5-flash-lite", aiTrickSchema, ThinkingLevel.MINIMAL) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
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
            Log.w(TAG, "Primary model timed out; failing over", e)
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
            if (image != null) image(image)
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
            model.generateContentStream(prompt).collect { chunk -> buffer.append(chunk.text.orEmpty()) }
            buffer.toString()
        }
        if (jsonString.isBlank()) throw IllegalStateException("AI returned an empty quiz payload.")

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

    suspend fun generateMainsQuestionPaper(
        topic: String,
        maxMarks: Int = 10,
        examTag: String = "RPSC RAS Mains"
    ): MainsPaperQuestion {
        val wordLimit = when {
            maxMarks <= 2 -> "15 words"
            maxMarks <= 5 -> "50 words"
            else -> "100 words"
        }
        val prompt = """
            Create ONE authentic RPSC RAS Mains exam question for practice.
            Exam: $examTag
            Topic: $topic
            Marks: $maxMarks ($wordLimit)
            Requirements:
            - Phrase the question clearly in bilingual Hindi + English style like real RPSC papers.
            - Provide 3 to 4 crisp examiner rubric points.
            - Provide a compact topper-style modelAnswer within the word limit.
        """.trimIndent()

        val json = runWithFallback(primaryPaperModel, fallbackPaperModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val root = JSONObject(json)
        val rubricArr = root.optJSONArray("rubricPoints")
        val rubrics = buildList {
            if (rubricArr != null) {
                for (i in 0 until rubricArr.length()) add(rubricArr.optString(i))
            }
        }
        return MainsPaperQuestion(
            questionPrompt = root.optString("questionPrompt", topic),
            maxMarks = maxMarks,
            wordLimit = root.optString("wordLimit", wordLimit),
            rubricPoints = rubrics,
            modelAnswer = root.optString("modelAnswer", "")
        )
    }

    suspend fun evaluateMainsAnswerWithRedPen(
        questionPrompt: String,
        maxMarks: Int,
        answerBitmap: Bitmap?,
        typedAnswer: String
    ): MainsEvaluationResult {
        val evalContent = content {
            if (answerBitmap != null) {
                image(answerBitmap)
            }
            text(
                """
                You are a strict, encouraging senior RPSC RAS Mains examiner holding a RED PEN.
                Evaluate the student's ${if (answerBitmap != null) "handwritten answer sheet image" else "written answer"} honestly like real RAS Mains checking.
                Question ($maxMarks Marks): $questionPrompt
                ${if (typedAnswer.isNotBlank()) "Typed Answer Text: $typedAnswer" else ""}
                
                Requirements:
                - Award realistic marks between 0.0 and $maxMarks (e.g., 6.5, 7.0, 8.5).
                - Provide gradeLabel, concise bilingual overallRemark, strengths, improvements, and topper modelAnswer.
                - Provide 4 to 6 red-pen annotations spread nicely across y = 0.22..0.78 and x = 0.14..0.78:
                  - type must be one of: tick, cross, circle, underline, comment
                  - comment must be short (max 26 chars) like "✓ Good fact", "Add Art. 243!", "Needs data/map", "+1 keyword"
                """.trimIndent()
            )
        }

        val json = runWithFallback(primaryEvalModel, fallbackEvalModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(evalContent).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val root = JSONObject(json)
        val marks = root.optDouble("marksAwarded", (maxMarks * 0.6)).toFloat().coerceIn(0f, maxMarks.toFloat())
        val annArr = root.optJSONArray("annotations")
        val annotations = buildList {
            if (annArr != null) {
                for (i in 0 until annArr.length()) {
                    val o = annArr.optJSONObject(i) ?: continue
                    add(
                        RedPenAnnotation(
                            x = o.optDouble("x", 0.22).toFloat().coerceIn(0.12f, 0.85f),
                            y = o.optDouble("y", 0.25 + i * 0.12).toFloat().coerceIn(0.18f, 0.82f),
                            type = o.optString("type", "tick"),
                            comment = o.optString("comment", "")
                        )
                    )
                }
            }
            if (isEmpty()) {
                add(RedPenAnnotation(0.20f, 0.30f, "tick", "Good attempt"))
                add(RedPenAnnotation(0.45f, 0.50f, "underline", "Highlight key data"))
                add(RedPenAnnotation(0.25f, 0.68f, "comment", "Add conclusion"))
            }
        }
        return MainsEvaluationResult(
            marksAwarded = marks,
            maxMarks = maxMarks.toFloat(),
            gradeLabel = root.optString("gradeLabel", "Good"),
            overallRemark = root.optString("overallRemark", "Clear attempt — add more structured facts."),
            strengths = root.optString("strengths", "Relevant topic coverage."),
            improvements = root.optString("improvements", "Add statistics, diagrams, and crisp subheadings."),
            modelAnswer = root.optString("modelAnswer", ""),
            annotations = annotations
        )
    }

    suspend fun generateRajasthanVisualInsight(topic: String): RajasthanVisualInsight {
        val prompt = """
            Create an eye-catching, exam-accurate RPSC RAS visual study capsule about Rajasthan on the topic: "$topic".
            Include:
            - A catchy bilingual title and one-line subtitle
            - 4 connected flowchartSteps explaining the concept/timeline/process with vibrant hex colors
            - 4 or 5 colorful pieSlices with REAL approximate percentages summing close to 100 (e.g., area share, mineral share, energy mix, heritage breakdown)
            - 3 short high-yield examTip/highlights bullets.
            Use authentic Rajasthan statistics (3,42,239 sq km, 41 districts, 61.11% Thar, etc.).
        """.trimIndent()

        val json = runWithFallback(primaryVisualModel, fallbackVisualModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val root = JSONObject(json)
        val flowArr = root.optJSONArray("flowchartSteps")
        val palette = listOf("#F59E0B", "#06B6D4", "#10B981", "#EC4899", "#8B5CF6")
        val steps = buildList {
            if (flowArr != null) {
                for (i in 0 until flowArr.length()) {
                    val o = flowArr.optJSONObject(i) ?: continue
                    add(
                        RajasthanFlowStep(
                            stepNumber = i + 1,
                            label = o.optString("label", "Step ${i + 1}"),
                            detail = o.optString("detail", ""),
                            colorHex = o.optString("colorHex", palette[i % palette.size])
                        )
                    )
                }
            }
        }
        val pieArr = root.optJSONArray("pieSlices")
        val slices = buildList {
            if (pieArr != null) {
                for (i in 0 until pieArr.length()) {
                    val o = pieArr.optJSONObject(i) ?: continue
                    val pct = o.optDouble("percent", 20.0).toFloat().coerceAtLeast(1f)
                    add(
                        RajasthanPieSlice(
                            label = o.optString("label", "Part ${i + 1}"),
                            percent = pct,
                            valueText = o.optString("valueText", "${pct.toInt()}%"),
                            colorHex = o.optString("colorHex", palette[i % palette.size])
                        )
                    )
                }
            }
        }
        val hiArr = root.optJSONArray("highlights")
        val highlights = buildList {
            if (hiArr != null) {
                for (i in 0 until hiArr.length()) add(hiArr.optString(i))
            }
        }
        return RajasthanVisualInsight(
            topic = topic,
            title = root.optString("title", topic),
            subtitle = root.optString("subtitle", "RAS Prelims & Mains Capsule"),
            category = root.optString("category", "Rajasthan"),
            examTip = root.optString("examTip", ""),
            flowchartSteps = steps,
            pieSlices = slices,
            highlights = highlights
        )
    }

    suspend fun generateMemoryTricks(
        topic: String,
        examTag: String,
        style: String
    ): AiTrickResult {
        val prompt = """
            You are a beloved Rajasthan GK & competitive exam memory-trick guru for $examTag.
            Create EXACTLY 3 super catchy, easy-to-remember, factually 100% accurate memory tricks for:
            Topic: "$topic"
            Preferred Style: "$style"
            Requirements:
            - Make each shortTrick super catchy, rhythmic, funny or visual in easy Hinglish / Hindi!
            - Include 3 to 6 crisp breakdown chips mapping each word/letter to the real exam fact (e.g., "गु = गुरु शिखर (1722m)").
            - Add a crisp bilingual explanation and one high-yield examTip (PYQ style).
            - Never invent fake facts, dates, or names.
        """.trimIndent()

        val json = runWithFallback(primaryTrickModel, fallbackTrickModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        if (json.isBlank()) throw IllegalStateException("AI returned an empty trick response.")
        val root = JSONObject(json)
        val arr = root.optJSONArray("cards")
        val cards = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val brArr = o.optJSONArray("breakdown")
                    val breakdown = buildList {
                        if (brArr != null) {
                            for (j in 0 until brArr.length()) {
                                val s = brArr.optString(j).trim()
                                if (s.isNotEmpty()) add(s)
                            }
                        }
                    }
                    add(
                        AiTrickCard(
                            title = o.optString("title", "Trick ${i + 1}"),
                            shortTrick = o.optString("shortTrick", ""),
                            breakdown = breakdown,
                            explanation = o.optString("explanation", ""),
                            examTip = o.optString("examTip", "")
                        )
                    )
                }
            }
        }
        return AiTrickResult(topic = topic, examTag = examTag, style = style, cards = cards)
    }
}

