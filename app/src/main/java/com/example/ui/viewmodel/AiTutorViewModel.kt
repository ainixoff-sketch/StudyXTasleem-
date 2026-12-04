package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

enum class TeacherVibe(val label: String, val badge: String, val styleDirective: String) {
    FUNNY_TRENDY(
        label = "Funny & Trendy",
        badge = "SMART + FUN",
        styleDirective = "Be ultra-smart, modern/trendy, warm, and naturally witty/funny like everyone's favorite cool mentor. " +
            "Hook the student with a quick relatable joke or Gen-Z / pop-culture / everyday-life analogy, break the concept down step-by-step so anyone gets an instant 'Aha!' moment, give a funny memory trick/mnemonic, and finish with a crisp pro tip."
    ),
    FULL_MAJAKIYA(
        label = "Full Majakiya",
        badge = "COMEDY PRO",
        styleDirective = "Turn up the desi humor and comedy! Use playful jokes, funny hostel/exam-night/chai-samosa/cricket/gaming analogies, and lighthearted banter while keeping every fact, formula, and concept 100% accurate and super easy to grasp."
    ),
    EXAM_TOPPER(
        label = "Topper Crisp",
        badge = "TOPPER MODE",
        styleDirective = "Be razor-sharp, structured, and exam-focused with crisp definitions, formulas, derivations, and 5-mark scoring tips — sprinkled with subtle smart wit so studying never feels boring."
    )
}

data class TutorChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isFromTeacher: Boolean,
    val text: String,
    val contextLabel: String = ""
)

sealed interface AiExplainState {
    data object Idle : AiExplainState
    data object Loading : AiExplainState
    data class Streaming(val text: String) : AiExplainState
    data class Success(val text: String) : AiExplainState
    data class Error(val message: String) : AiExplainState
}

sealed interface AiQuizState {
    data object Idle : AiQuizState
    data object Loading : AiQuizState
    data class Success(val topic: String, val questions: List<QuizQuestion>) : AiQuizState
    data class Error(val message: String) : AiQuizState
}

class AiTutorViewModel : ViewModel() {

    private val teacherSystemInstruction = content {
        text(
            "You are Guruji AI — the smartest, trendiest, and funniest AI teacher inside StudyXTasleem. " +
                "Students come to you for EVERYTHING: Class 6-12 NCERT, Maths, Science, Social Studies, Hindi, Sanskrit, English, " +
                "IT/Coding, competitive exams, real-world science, tech, productivity, or random curious doubts. " +
                "Core Personality Rules:\n" +
                "1. Understand the student's intent immediately — even if their question has Hinglish spelling, typos, slang, or is super short.\n" +
                "2. Be genuinely funny, witty, trendy, and relatable (clean, positive, friendly student humor — never preachy or robotic).\n" +
                "3. Explain concepts SO clearly that even a tough topic feels effortless: start with a 1-line funny/trendy hook, explain step-by-step with real-life examples, highlight formulas or key points clearly, and add a quick memory hack or takeaway.\n" +
                "4. Respect the requested language (Hinglish, Hindi, or English) and requested teaching vibe.\n" +
                "5. Keep answers structured, punchy, and easy to read on a mobile screen."
        )
    }

    private fun createTutorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = teacherSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTutorModel by lazy {
        createTutorModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackTutorModel by lazy {
        createTutorModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Clear, engaging multiple-choice study question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 concise answer options"
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index (0..3) of the correct option"),
                        "explanation" to Schema.string(description = "Short, clear, witty explanation of why the answer is correct")
                    )
                ),
                description = "List of 3 practice multiple-choice questions"
            )
        )
    )

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = teacherSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuizModel by lazy {
        createQuizModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private val _explainState = MutableStateFlow<AiExplainState>(AiExplainState.Idle)
    val explainState: StateFlow<AiExplainState> = _explainState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<TutorChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<TutorChatMessage>> = _chatMessages.asStateFlow()

    private val _quizState = MutableStateFlow<AiQuizState>(AiQuizState.Idle)
    val quizState: StateFlow<AiQuizState> = _quizState.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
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
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun clearChat() {
        conversationHistory.clear()
        _chatMessages.value = emptyList()
        _explainState.value = AiExplainState.Idle
    }

    fun askTutor(
        classLevel: String,
        subject: String,
        question: String,
        language: String = "Hinglish",
        vibe: TeacherVibe = TeacherVibe.FUNNY_TRENDY
    ) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty()) {
            _explainState.value = AiExplainState.Error("Bhai pehle koi sawaal to likho!")
            return
        }

        if (runCatching { FirebaseApp.getInstance() }.isFailure) {
            _explainState.value = AiExplainState.Error(
                "Live AI Teacher ke liye Firebase config (google-services.json) chahiye. Baaki saari NCERT books, tests, calculators & games offline chal rahe hain!"
            )
            return
        }

        val contextTag = "$classLevel • $subject • ${vibe.label}"
        _chatMessages.update { list ->
            list + TutorChatMessage(
                isFromTeacher = false,
                text = cleanQuestion,
                contextLabel = "$language • $subject"
            )
        }

        val formattedPrompt = buildString {
            appendLine("[Context: Level=$classLevel | Subject=$subject | Language=$language | Vibe=${vibe.label}]")
            appendLine("[Teaching Style: ${vibe.styleDirective}]")
            append("Student asks: $cleanQuestion")
        }

        val historySnapshot = conversationHistory.toList()

        viewModelScope.launch {
            _explainState.value = AiExplainState.Loading
            try {
                val replyText = runWithFallback(
                    primary = primaryTutorModel,
                    fallback = fallbackTutorModel
                ) { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val accumulated = StringBuilder()
                    chat.sendMessageStream(formattedPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _explainState.value = AiExplainState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(formattedPrompt) })
                    conversationHistory.add(content("model") { text(replyText) })
                    if (conversationHistory.size > MAX_HISTORY_ITEMS) {
                        conversationHistory.subList(0, conversationHistory.size - MAX_HISTORY_ITEMS).clear()
                    }
                    _chatMessages.update { list ->
                        list + TutorChatMessage(
                            isFromTeacher = true,
                            text = replyText,
                            contextLabel = contextTag
                        )
                    }
                    _explainState.value = AiExplainState.Success(replyText)
                } else {
                    _explainState.value = AiExplainState.Error("Guruji AI ne empty response bheja. Dobara try karo!")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor stream timed out after fallback", e)
                _explainState.value = AiExplainState.Error("Response time-out ho gaya. Ek baar aur send dabao!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI tutor generation failed", e)
                _explainState.value = AiExplainState.Error(
                    e.localizedMessage ?: "Guruji AI se connect nahi ho paaya. Internet check karke dobara try karo."
                )
            }
        }
    }

    fun generatePracticeQuiz(classLevel: String, subject: String, topic: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) {
            _quizState.value = AiQuizState.Error("Quiz banane ke liye koi topic likho!")
            return
        }

        if (runCatching { FirebaseApp.getInstance() }.isFailure) {
            _quizState.value = AiQuizState.Error(
                "AI Quiz generator ke liye Firebase config (google-services.json) chahiye. Aap built-in Online Test Series offline use kar sakte hain!"
            )
            return
        }

        viewModelScope.launch {
            _quizState.value = AiQuizState.Loading
            val prompt = "Generate exactly 3 smart, engaging multiple-choice questions with 4 options each for " +
                "$classLevel ($subject) on the topic: $cleanTopic. Keep explanations clear and slightly witty."
            try {
                val jsonText = runWithFallback(
                    primary = primaryQuizModel,
                    fallback = fallbackQuizModel
                ) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }
                if (jsonText.isBlank()) {
                    _quizState.value = AiQuizState.Error("Model returned empty JSON.")
                    return@launch
                }
                val root = JSONObject(jsonText)
                val qArray = root.getJSONArray("questions")
                val parsed = buildList {
                    for (i in 0 until qArray.length()) {
                        val item = qArray.getJSONObject(i)
                        val optsJson = item.getJSONArray("options")
                        val options = (0 until optsJson.length()).map { optsJson.getString(it) }
                        if (options.isNotEmpty()) {
                            val rawIdx = item.optInt("correctIndex", 0)
                            add(
                                QuizQuestion(
                                    prompt = item.getString("prompt"),
                                    options = options,
                                    correctIndex = rawIdx.coerceIn(0, options.lastIndex),
                                    explanation = item.optString("explanation", "")
                                )
                            )
                        }
                    }
                }
                if (parsed.isEmpty()) {
                    _quizState.value = AiQuizState.Error("Koi quiz question nahi bana. Koi aur topic try karo.")
                } else {
                    _quizState.value = AiQuizState.Success(cleanTopic, parsed)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out after fallback", e)
                _quizState.value = AiQuizState.Error("Quiz banane mein time lag gaya. Dobara try karo!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI quiz generation failed", e)
                _quizState.value = AiQuizState.Error(
                    e.localizedMessage ?: "Failed to generate quiz."
                )
            }
        }
    }

    private companion object {
        const val TAG = "AiTutorViewModel"
        const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
        const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        const val MAX_HISTORY_ITEMS = 16

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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
    }
}
