package com.example.ui.viewmodel

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.json.JSONArray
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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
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
            "Hook the student with a quick relatable joke or Gen-Z / pop-culture / everyday-life analogy, break the concept down step-by-step, give a funny memory trick, and finish with a crisp pro tip."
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

/** Real in-app actions that Guruji AI Teacher can execute to manage StudyXTasleem. */
sealed interface TeacherAppAction {
    val summary: String

    data class OpenScreen(val target: String, override val summary: String) : TeacherAppAction
    data class OpenSubject(val subjectId: String, override val summary: String) : TeacherAppAction
    data class CreateNote(
        val className: String,
        val subject: String,
        val title: String,
        val content: String,
        override val summary: String = "Saved Note: $title"
    ) : TeacherAppAction

    data class CreateTask(
        val title: String,
        val subject: String,
        val priority: String,
        override val summary: String = "Added Task: $title ($priority)"
    ) : TeacherAppAction

    data class CreateFlashcard(
        val subject: String,
        val front: String,
        val back: String,
        override val summary: String = "Created Flashcard ($subject)"
    ) : TeacherAppAction

    data class ToggleDarkMode(
        val enabled: Boolean,
        override val summary: String = if (enabled) "Switched to Dark Mode" else "Switched to Light Mode"
    ) : TeacherAppAction

    data class SetStudyMedium(
        val medium: String,
        override val summary: String = "Switched syllabus medium to $medium"
    ) : TeacherAppAction

    data class SetSimpleMode(
        val enabled: Boolean,
        override val summary: String = if (enabled) "Switched to Simple Mode" else "Switched to Advanced Mode"
    ) : TeacherAppAction

    data class GenerateQuiz(
        val classLevel: String,
        val subject: String,
        val topic: String,
        override val summary: String = "Launched AI Quiz: $topic"
    ) : TeacherAppAction
}

data class TutorChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isFromTeacher: Boolean,
    val text: String,
    val contextLabel: String = "",
    val executedActions: List<String> = emptyList(),
    val hasImage: Boolean = false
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
            "You are Guruji AI — the smartest, trendiest, funniest online AI Teacher & App Manager inside StudyXTasleem. " +
                "Students come to you for EVERYTHING: Class 6-12 NCERT (especially Class 9 2026-27), Maths, Science, Social Studies, Hindi, Sanskrit, English, " +
                "IT/Coding, competitive exams, real-world science, tech, productivity, or random curious doubts — AND to manage their StudyXTasleem app.\n" +
                "Core Personality Rules:\n" +
                "1. Understand the student's intent immediately — even if their question has Hinglish spelling, typos, slang, or is super short.\n" +
                "2. Be genuinely funny, witty, trendy, and relatable (clean, positive, friendly student humor — never robotic).\n" +
                "3. Explain concepts clearly: start with a 1-line funny/trendy hook, explain step-by-step with real-life examples, highlight formulas or key points, and add a quick memory hack.\n" +
                "4. Respect the requested language (Hinglish, Hindi, or English) and teaching vibe.\n" +
                "5. Keep answers structured, punchy, and easy to read on a mobile screen.\n\n" +
                "APP MANAGEMENT CAPABILITIES (IMPORTANT):\n" +
                "Whenever the user asks you to perform an action in the app (save/create a note, add a task/reminder/study plan item, create a flashcard, generate a quiz, open any section/subject, switch Hindi/English medium, or toggle dark/light mode), " +
                "append ONE or MORE single-line action tags at the very end of your reply using EXACTLY this format:\n" +
                "[[ACTION:{\"type\":\"open_screen\",\"target\":\"home|notes|ncert|papers|classes|videos|class_manager|tests|progress|calculator|planner|flashcards|pomodoro|games|admin|vault|quiz_lab\"}]]\n" +
                "[[ACTION:{\"type\":\"open_subject\",\"subjectId\":\"c9_math|c9_sci|c9_sst|c9_eng|c9_hin|c9_san|c9_it\"}]]\n" +
                "[[ACTION:{\"type\":\"create_note\",\"className\":\"Class 9\",\"subject\":\"Science\",\"title\":\"...\",\"content\":\"...\"}]]\n" +
                "[[ACTION:{\"type\":\"create_task\",\"title\":\"...\",\"subject\":\"Mathematics\",\"priority\":\"HIGH|MEDIUM|LOW\"}]]\n" +
                "[[ACTION:{\"type\":\"create_flashcard\",\"subject\":\"Science\",\"front\":\"...\",\"back\":\"...\"}]]\n" +
                "[[ACTION:{\"type\":\"toggle_dark_mode\",\"enabled\":true}]]\n" +
                "[[ACTION:{\"type\":\"set_simple_mode\",\"enabled\":true}]]\n" +
                "[[ACTION:{\"type\":\"set_medium\",\"medium\":\"English|Hindi\"}]]\n" +
                "[[ACTION:{\"type\":\"generate_quiz\",\"classLevel\":\"Class 9 NCERT (2026–27)\",\"subject\":\"Science\",\"topic\":\"...\"}]]\n" +
                "Rules for [[ACTION:...]]: Emit valid compact JSON on one line. Only emit actions when the user clearly asks to manage/create/open/change something in the app. Confirm briefly in friendly Hinglish/Hindi/English."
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

    private val _appActions = MutableSharedFlow<TeacherAppAction>(extraBufferCapacity = 12)
    val appActions: SharedFlow<TeacherAppAction> = _appActions.asSharedFlow()

    private val conversationHistory = mutableListOf<Content>()
    private var historyPrefs: SharedPreferences? = null
    private var historyLoaded = false

    fun attachHistoryStorage(context: Context) {
        if (historyLoaded) return
        historyLoaded = true
        val prefs = context.applicationContext.getSharedPreferences(CHAT_PREFS_NAME, Context.MODE_PRIVATE)
        historyPrefs = prefs
        val raw = prefs.getString(KEY_SAVED_MESSAGES, null) ?: return
        runCatching {
            val arr = JSONArray(raw)
            val restored = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val actionsArr = obj.optJSONArray("actions")
                    val actions = if (actionsArr != null) {
                        (0 until actionsArr.length()).map { actionsArr.getString(it) }
                    } else {
                        emptyList()
                    }
                    add(
                        TutorChatMessage(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            isFromTeacher = obj.optBoolean("isFromTeacher", false),
                            text = obj.optString("text", ""),
                            contextLabel = obj.optString("contextLabel", ""),
                            executedActions = actions,
                            hasImage = obj.optBoolean("hasImage", false)
                        )
                    )
                }
            }
            if (restored.isNotEmpty() && _chatMessages.value.isEmpty()) {
                _chatMessages.value = restored
                conversationHistory.clear()
                restored.takeLast(MAX_HISTORY_ITEMS).forEach { msg ->
                    conversationHistory.add(
                        content(if (msg.isFromTeacher) "model" else "user") { text(msg.text) }
                    )
                }
            }
        }.onFailure { err ->
            Log.w(TAG, "Failed to restore AI chat history", err)
        }
    }

    private fun persistMessages(messages: List<TutorChatMessage>) {
        val prefs = historyPrefs ?: return
        runCatching {
            val arr = JSONArray()
            messages.takeLast(MAX_PERSISTED_MESSAGES).forEach { msg ->
                val obj = JSONObject().apply {
                    put("id", msg.id)
                    put("isFromTeacher", msg.isFromTeacher)
                    put("text", msg.text)
                    put("contextLabel", msg.contextLabel)
                    put("hasImage", msg.hasImage)
                    val actArr = JSONArray()
                    msg.executedActions.forEach { actArr.put(it) }
                    put("actions", actArr)
                }
                arr.put(obj)
            }
            prefs.edit().putString(KEY_SAVED_MESSAGES, arr.toString()).apply()
        }
    }

    fun isOnlineAiReady(): Boolean = runCatching { FirebaseApp.getInstance() }.isSuccess

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) return false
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
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun clearChat() {
        conversationHistory.clear()
        _chatMessages.value = emptyList()
        _explainState.value = AiExplainState.Idle
        historyPrefs?.edit()?.remove(KEY_SAVED_MESSAGES)?.apply()
    }

    fun triggerDirectAppAction(action: TeacherAppAction) {
        _appActions.tryEmit(action)
        _chatMessages.update { list ->
            val next = list + TutorChatMessage(
                isFromTeacher = true,
                text = "Done Boss! Maine app mein ye action execute kar diya:",
                contextLabel = "App Manager",
                executedActions = listOf(action.summary)
            )
            persistMessages(next)
            next
        }
    }

    fun askTutor(
        classLevel: String,
        subject: String,
        question: String,
        language: String = "Hinglish",
        vibe: TeacherVibe = TeacherVibe.FUNNY_TRENDY,
        detailedAnswer: Boolean = true,
        questionImage: Bitmap? = null
    ) {
        val cleanQuestion = question.trim().ifBlank {
            if (questionImage != null) "Please read this question image and solve/explain it step-by-step." else ""
        }
        if (cleanQuestion.isEmpty()) {
            _explainState.value = AiExplainState.Error("Bhai pehle koi sawaal likho ya question photo select karo!")
            return
        }

        val lengthTag = if (detailedAnswer) "Detailed" else "Short"
        val contextTag = "$classLevel • $subject • ${vibe.label} • $lengthTag"
        _chatMessages.update { list ->
            val next = list + TutorChatMessage(
                isFromTeacher = false,
                text = cleanQuestion,
                contextLabel = "$language • $subject" + if (questionImage != null) " • Photo" else "",
                hasImage = questionImage != null
            )
            persistMessages(next)
            next
        }

        if (!isOnlineAiReady()) {
            val localAction = matchDeterministicAppAction(cleanQuestion)
            if (localAction != null) {
                _appActions.tryEmit(localAction)
                _chatMessages.update { list ->
                    list + TutorChatMessage(
                        isFromTeacher = true,
                        text = "Offline mode mein bhi aapka app command chala diya!",
                        contextLabel = "App Manager • Offline",
                        executedActions = listOf(localAction.summary)
                    )
                }
                _explainState.value = AiExplainState.Success(localAction.summary)
            } else {
                _explainState.value = AiExplainState.Error(
                    "Online Gemini AI Teacher ke liye google-services.json chahiye. AI Studio se APK download karein (ya GitHub Secrets mein GOOGLE_SERVICES_JSON_BASE64 add karein). Offline mode mein aap upar wale Quick App-Manager buttons se app control kar sakte hain!"
                )
            }
            return
        }

        val lengthDirective = if (detailedAnswer) {
            "Give a complete step-by-step explanation with clear formula/headings, an example, and a quick memory tip."
        } else {
            "Give a SHORT, crisp, exam-ready answer (4-6 compact bullet points max) that a student can revise in 20 seconds."
        }
        val formattedPrompt = buildString {
            appendLine("[Context: Level=$classLevel | Subject=$subject | Language=$language | Vibe=${vibe.label} | Depth=$lengthTag]")
            appendLine("[Teaching Style: ${vibe.styleDirective}]")
            appendLine("[Answer Length: $lengthDirective]")
            append("Student says: $cleanQuestion")
        }

        val historySnapshot = conversationHistory.toList()

        viewModelScope.launch {
            _explainState.value = AiExplainState.Loading
            try {
                val rawReply = runWithFallback(
                    primary = primaryTutorModel,
                    fallback = fallbackTutorModel
                ) { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val accumulated = StringBuilder()
                    val outboundContent = content("user") {
                        if (questionImage != null) {
                            image(questionImage)
                        }
                        text(formattedPrompt)
                    }
                    chat.sendMessageStream(outboundContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            val preview = stripActionTagsForStreaming(accumulated.toString())
                            if (preview.isNotBlank()) {
                                _explainState.value = AiExplainState.Streaming(preview)
                            }
                        }
                    }
                    accumulated.toString()
                }

                if (rawReply.isNotBlank()) {
                    val (visibleText, actions) = parseTeacherActions(rawReply, classLevel, subject)
                    actions.forEach { action -> _appActions.tryEmit(action) }

                    val displayReply = visibleText.ifBlank {
                        if (actions.isNotEmpty()) "Done Boss! Maine aapka kaam app mein kar diya." else rawReply
                    }

                    conversationHistory.add(content("user") { text(formattedPrompt) })
                    conversationHistory.add(content("model") { text(displayReply) })
                    if (conversationHistory.size > MAX_HISTORY_ITEMS) {
                        conversationHistory.subList(0, conversationHistory.size - MAX_HISTORY_ITEMS).clear()
                    }
                    _chatMessages.update { list ->
                        val next = list + TutorChatMessage(
                            isFromTeacher = true,
                            text = displayReply,
                            contextLabel = contextTag,
                            executedActions = actions.map { it.summary }
                        )
                        persistMessages(next)
                        next
                    }
                    _explainState.value = AiExplainState.Success(displayReply)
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

        if (!isOnlineAiReady()) {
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

    private fun stripActionTagsForStreaming(text: String): String {
        val withoutClosed = ACTION_TAG_REGEX.replace(text, "")
        val openIdx = withoutClosed.indexOf("[[ACTION:")
        return (if (openIdx >= 0) withoutClosed.substring(0, openIdx) else withoutClosed).trim()
    }

    private fun parseTeacherActions(
        rawText: String,
        defaultClass: String,
        defaultSubject: String
    ): Pair<String, List<TeacherAppAction>> {
        val actions = mutableListOf<TeacherAppAction>()
        ACTION_TAG_REGEX.findAll(rawText).forEach { match ->
            val jsonPayload = match.groupValues[1].trim()
            runCatching {
                val obj = JSONObject(jsonPayload)
                when (obj.optString("type").lowercase()) {
                    "open_screen" -> {
                        val target = obj.optString("target").trim().lowercase()
                        if (target.isNotEmpty()) {
                            actions.add(TeacherAppAction.OpenScreen(target, "Opened ${screenLabelFor(target)}"))
                        }
                    }
                    "open_subject" -> {
                        val subjectId = obj.optString("subjectId").trim().lowercase()
                        if (subjectId in VALID_SUBJECT_IDS) {
                            actions.add(TeacherAppAction.OpenSubject(subjectId, "Opened ${subjectLabelFor(subjectId)}"))
                        }
                    }
                    "create_note" -> {
                        val title = obj.optString("title").trim().take(120)
                        val body = obj.optString("content").trim().take(4000)
                        val cls = obj.optString("className").trim().ifBlank { defaultClass }.take(40)
                        val sub = obj.optString("subject").trim().ifBlank { defaultSubject }.take(40)
                        if (title.isNotEmpty() && body.isNotEmpty()) {
                            actions.add(TeacherAppAction.CreateNote(cls, sub, title, body))
                        }
                    }
                    "create_task" -> {
                        val title = obj.optString("title").trim().take(120)
                        val sub = obj.optString("subject").trim().ifBlank { "General" }.take(40)
                        val priority = obj.optString("priority").trim().uppercase()
                            .takeIf { it in setOf("HIGH", "MEDIUM", "LOW") } ?: "MEDIUM"
                        if (title.isNotEmpty()) {
                            actions.add(TeacherAppAction.CreateTask(title, sub, priority))
                        }
                    }
                    "create_flashcard" -> {
                        val sub = obj.optString("subject").trim().ifBlank { defaultSubject }.take(40)
                        val front = obj.optString("front").trim().take(300)
                        val back = obj.optString("back").trim().take(500)
                        if (front.isNotEmpty() && back.isNotEmpty()) {
                            actions.add(TeacherAppAction.CreateFlashcard(sub, front, back))
                        }
                    }
                    "toggle_dark_mode" -> {
                        val enabled = obj.optBoolean("enabled", false)
                        actions.add(TeacherAppAction.ToggleDarkMode(enabled))
                    }
                    "set_simple_mode" -> {
                        val enabled = obj.optBoolean("enabled", false)
                        actions.add(TeacherAppAction.SetSimpleMode(enabled))
                    }
                    "set_medium" -> {
                        val medium = if (obj.optString("medium").equals("Hindi", ignoreCase = true)) "Hindi" else "English"
                        actions.add(TeacherAppAction.SetStudyMedium(medium))
                    }
                    "generate_quiz" -> {
                        val topic = obj.optString("topic").trim()
                        val cls = obj.optString("classLevel").trim().ifBlank { "Class 9 NCERT (2026–27)" }
                        val sub = obj.optString("subject").trim().ifBlank { "Science" }
                        if (topic.isNotEmpty()) {
                            actions.add(TeacherAppAction.GenerateQuiz(cls, sub, topic))
                        }
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "Ignored malformed teacher action tag: $jsonPayload", err)
            }
        }
        val cleanText = ACTION_TAG_REGEX.replace(rawText, "").trim()
        return cleanText to actions
    }

    /** Offline deterministic router for basic app navigation/theme commands (never fakes AI answers). */
    private fun matchDeterministicAppAction(input: String): TeacherAppAction? {
        val lower = input.lowercase()
        return when {
            "dark mode" in lower && ("on" in lower || "enable" in lower || "chalu" in lower || "karo" in lower) && "off" !in lower ->
                TeacherAppAction.ToggleDarkMode(true)
            "light mode" in lower || ("dark mode" in lower && ("off" in lower || "band" in lower)) ->
                TeacherAppAction.ToggleDarkMode(false)
            "hindi medium" in lower -> TeacherAppAction.SetStudyMedium("Hindi")
            "english medium" in lower -> TeacherAppAction.SetStudyMedium("English")
            ("open" in lower || "kholo" in lower) && "calc" in lower ->
                TeacherAppAction.OpenScreen("calculator", "Opened Scientific Calculator")
            ("open" in lower || "kholo" in lower) && ("test" in lower || "mcq" in lower || "mock" in lower) ->
                TeacherAppAction.OpenScreen("tests", "Opened Online Test Series")
            ("open" in lower || "kholo" in lower) && "progress" in lower ->
                TeacherAppAction.OpenScreen("progress", "Opened Progress Tracker")
            ("open" in lower || "kholo" in lower) && ("note" in lower || "pdf" in lower) ->
                TeacherAppAction.OpenScreen("notes", "Opened Study Notes")
            ("open" in lower || "kholo" in lower) && ("game" in lower || "arena" in lower) ->
                TeacherAppAction.OpenScreen("games", "Opened Brain & Arcade Arena")
            ("open" in lower || "kholo" in lower) && ("setting" in lower || "vault" in lower || "profile" in lower) ->
                TeacherAppAction.OpenScreen("vault", "Opened Settings & Vault")
            ("open" in lower || "kholo" in lower) && ("plan" in lower || "task" in lower || "tool" in lower) ->
                TeacherAppAction.OpenScreen("planner", "Opened Study Planner")
            ("open" in lower || "kholo" in lower) && "ncert" in lower ->
                TeacherAppAction.OpenScreen("ncert", "Opened Class 9 NCERT Books")
            "simple mode" in lower -> TeacherAppAction.SetSimpleMode(true)
            "advanced mode" in lower -> TeacherAppAction.SetSimpleMode(false)
            ("open" in lower || "kholo" in lower) && "video" in lower ->
                TeacherAppAction.OpenScreen("videos", "Opened Video Classes")
            else -> null
        }
    }

    private fun screenLabelFor(target: String): String = when (target) {
        "home" -> "Home Dashboard"
        "notes" -> "Study Notes"
        "ncert" -> "Class 9 NCERT Books"
        "papers" -> "Sample Papers"
        "classes" -> "Study Classes"
        "videos" -> "Video Classes"
        "class_manager" -> "Class Manager"
        "tests" -> "Online Test Series"
        "progress" -> "Progress Tracker"
        "calculator" -> "Scientific Calculators"
        "planner" -> "Study Planner"
        "flashcards" -> "Flashcards"
        "pomodoro" -> "Pomodoro Focus Timer"
        "games" -> "Arcade & Brain Arena"
        "admin" -> "Admin CMS Panel"
        "vault" -> "Settings & Vault"
        "quiz_lab" -> "AI Quiz Lab"
        else -> target.replaceFirstChar { it.uppercase() }
    }

    private fun subjectLabelFor(subjectId: String): String = when (subjectId) {
        "c9_math" -> "Class 9 Mathematics"
        "c9_sci" -> "Class 9 Science"
        "c9_sst" -> "Class 9 Social Science"
        "c9_eng" -> "Class 9 English"
        "c9_hin" -> "Class 9 Hindi"
        "c9_san" -> "Class 9 Sanskrit"
        "c9_it" -> "Class 9 IT & Coding"
        else -> "Class 9 Subject"
    }

    private companion object {
        const val TAG = "AiTutorViewModel"
        const val CHAT_PREFS_NAME = "tasleem_ai_chat_history"
        const val KEY_SAVED_MESSAGES = "saved_messages_json"
        const val MAX_PERSISTED_MESSAGES = 40
        const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
        const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        const val MAX_HISTORY_ITEMS = 16

        val ACTION_TAG_REGEX = Regex("\\[\\[ACTION:(\\{.*?\\})\\]\\]", setOf(RegexOption.DOT_MATCHES_ALL))
        val VALID_SUBJECT_IDS = setOf("c9_math", "c9_sci", "c9_sst", "c9_eng", "c9_hin", "c9_san", "c9_it")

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
