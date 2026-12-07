package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.example.R
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.HeaderNavyEnd
import com.example.ui.theme.HeaderNavyStart
import com.example.ui.theme.NeonEmerald
import com.example.ui.viewmodel.AiExplainState
import com.example.ui.viewmodel.AiQuizState
import com.example.ui.viewmodel.TeacherAppAction
import com.example.ui.viewmodel.TeacherVibe
import com.example.ui.viewmodel.TutorChatMessage

@Composable
fun AiTutorScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    explainState: AiExplainState,
    chatMessages: List<TutorChatMessage> = emptyList(),
    quizState: AiQuizState,
    onAskTutor: (String, String, String, String, TeacherVibe, Boolean, Bitmap?) -> Unit,
    onClearChat: () -> Unit = {},
    onDirectAction: (TeacherAppAction) -> Unit = {},
    isOnlineAiReady: Boolean = true,
    isDarkTheme: Boolean = false,
    onGenerateQuiz: (String, String, String) -> Unit,
    onSaveToNotes: (String, String, String, String) -> Unit,
    studyMedium: String = "English",
    initialSubject: String? = null,
    initialPrompt: String? = null,
    onPrefillConsumed: () -> Unit = {}
) {
    val classes = listOf(
        "Anything / Kuch bhi",
        "Class 9 NCERT (2026–27)",
        "Class 6–8",
        "Class 10–12",
        "Coding, AI & Tech",
        "Competitive & GK"
    )
    val subjects = listOf(
        "All / Anything",
        "Mathematics",
        "Science",
        "Social Science",
        "English",
        "Hindi",
        "Sanskrit",
        "IT & Coding",
        "Physics",
        "Chemistry",
        "Biology"
    )

    var selectedClass by remember { mutableStateOf(classes[0]) }
    var selectedSubject by remember { mutableStateOf(subjects[0]) }
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = accent
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                text = { Text("Guruji AI Teacher", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("ai_tab_tutor")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                text = { Text("AI Quiz Lab", fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("ai_tab_quiz")
            )
        }

        if (selectedTab == 0) {
            GurujiAiTeacherChatPane(
                classes = classes,
                subjects = subjects,
                selectedClass = selectedClass,
                selectedSubject = selectedSubject,
                onSelectClass = { selectedClass = it },
                onSelectSubject = { selectedSubject = it },
                explainState = explainState,
                chatMessages = chatMessages,
                isOnlineAiReady = isOnlineAiReady,
                isDarkTheme = isDarkTheme,
                onAskTutor = onAskTutor,
                onClearChat = onClearChat,
                onDirectAction = onDirectAction,
                onSaveToNotes = onSaveToNotes,
                studyMedium = studyMedium,
                initialSubject = initialSubject,
                initialPrompt = initialPrompt,
                onPrefillConsumed = onPrefillConsumed
            )
        } else {
            AiQuizLabPane(
                classes = classes.drop(1),
                subjects = subjects.drop(1),
                selectedClass = if (selectedClass == classes[0]) classes[1] else selectedClass,
                selectedSubject = if (selectedSubject == subjects[0]) subjects[1] else selectedSubject,
                onSelectClass = { selectedClass = it },
                onSelectSubject = { selectedSubject = it },
                quizState = quizState,
                onGenerateQuiz = onGenerateQuiz
            )
        }
    }
}

@Composable
private fun GurujiAiTeacherChatPane(
    classes: List<String>,
    subjects: List<String>,
    selectedClass: String,
    selectedSubject: String,
    onSelectClass: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    explainState: AiExplainState,
    chatMessages: List<TutorChatMessage>,
    isOnlineAiReady: Boolean,
    isDarkTheme: Boolean,
    onAskTutor: (String, String, String, String, TeacherVibe, Boolean, Bitmap?) -> Unit,
    onClearChat: () -> Unit,
    onDirectAction: (TeacherAppAction) -> Unit,
    onSaveToNotes: (String, String, String, String) -> Unit,
    studyMedium: String = "English",
    initialSubject: String? = null,
    initialPrompt: String? = null,
    onPrefillConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    var question by remember { mutableStateOf("") }
    var answerLanguage by remember(studyMedium) {
        mutableStateOf(if (studyMedium == "Hindi") "Hindi" else "Hinglish")
    }
    var detailedAnswer by remember { mutableStateOf(true) }
    var selectedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedVibe by remember { mutableStateOf(TeacherVibe.FUNNY_TRENDY) }
    val savedMessageIds = remember { mutableStateMapOf<String, Boolean>() }
    val listState = rememberLazyListState()
    val accent = MaterialTheme.colorScheme.primary

    // Text-to-Speech (Read Aloud) engine
    var speakingMessageId by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    val ttsEngine = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        instance
    }
    DisposableEffect(ttsEngine) {
        onDispose {
            ttsEngine.stop()
            ttsEngine.shutdown()
        }
    }

    // Zero-permission Android Photo Picker for question image upload
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val decoded = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = BitmapFactory.decodeStream(stream) ?: return@use null
                    val maxDim = 1024
                    if (raw.width <= maxDim && raw.height <= maxDim) {
                        raw
                    } else {
                        val scale = maxDim.toFloat() / maxOf(raw.width, raw.height).toFloat()
                        Bitmap.createScaledBitmap(
                            raw,
                            (raw.width * scale).toInt().coerceAtLeast(1),
                            (raw.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                    }
                }
            }.getOrNull()
            if (decoded != null) {
                selectedImageBitmap = decoded
            } else {
                Toast.makeText(context, "Could not read selected image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(initialPrompt, initialSubject) {
        if (!initialPrompt.isNullOrBlank()) {
            question = initialPrompt
            if (!initialSubject.isNullOrBlank()) {
                val mappedSubject = subjects.firstOrNull { sub ->
                    sub.equals(initialSubject, ignoreCase = true) ||
                        (initialSubject.contains("math", ignoreCase = true) && sub == "Mathematics") ||
                        (initialSubject.contains("social", ignoreCase = true) && sub == "Social Science") ||
                        (initialSubject.contains("it", ignoreCase = true) && sub == "IT & Coding")
                }
                if (mappedSubject != null) {
                    onSelectSubject(mappedSubject)
                }
            }
            onPrefillConsumed()
        }
    }

    LaunchedEffect(chatMessages.size, explainState) {
        val lastIndex = listState.layoutInfo.totalItemsCount - 1
        if (lastIndex >= 0 && (chatMessages.isNotEmpty() || explainState !is AiExplainState.Idle)) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    val managerActions = listOf(
        "Open Notes" to TeacherAppAction.OpenScreen("notes", "Opened Study Notes"),
        "Videos" to TeacherAppAction.OpenScreen("videos", "Opened Video Classes"),
        "Open Tests" to TeacherAppAction.OpenScreen("tests", "Opened Online Test Series"),
        "Progress" to TeacherAppAction.OpenScreen("progress", "Opened Progress Tracker"),
        "Calculator" to TeacherAppAction.OpenScreen("calculator", "Opened Scientific Calculator"),
        "Study Plan" to TeacherAppAction.OpenScreen("planner", "Opened Study Planner"),
        "NCERT Books" to TeacherAppAction.OpenScreen("ncert", "Opened Class 9 NCERT Books"),
        (if (isDarkTheme) "Light UI" else "Dark UI") to TeacherAppAction.ToggleDarkMode(!isDarkTheme),
        (if (studyMedium == "Hindi") "English Med." else "Hindi Med.") to TeacherAppAction.SetStudyMedium(
            if (studyMedium == "Hindi") "English" else "Hindi"
        )
    )

    val quickPrompts = listOf(
        "Science ke Motion chapter ka short note save kar do!",
        "Kal Maths Polynomials revise karne ka HIGH task add karo",
        "Newton ke 3 Laws funny meme example se samjhao!",
        "Photosynthesis ka 1 flashcard bana ke save karo",
        "1789 French Revolution ek filmy kahani jaise sunao",
        "Exam se pehle 10x fast revision trick batao"
    )

    val isBusy = explainState is AiExplainState.Loading || explainState is AiExplainState.Streaming

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Premium Guruji AI Hero Header with App Logo & ONLINE status
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = HeaderNavyStart,
                    border = BorderStroke(1.dp, BrandPurpleBright.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(HeaderNavyStart, HeaderNavyEnd, BrandPurple.copy(alpha = 0.9f))
                                )
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                Image(
                                    painter = painterResource(id = R.drawable.studyxtasleem_logo),
                                    contentDescription = "Guruji AI Teacher logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(HeaderNavyStart)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(if (isOnlineAiReady) NeonEmerald else CyberGold)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Guruji AI • App Manager",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Smart, trendy teacher — poora app manage & samjhaye!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD8D0FA)
                                )
                            }
                            StatusPill(
                                text = if (isOnlineAiReady) "ONLINE" else "OFFLINE",
                                color = if (isOnlineAiReady) NeonEmerald else CyberGold
                            )
                            if (chatMessages.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        savedMessageIds.clear()
                                        onClearChat()
                                    },
                                    modifier = Modifier.testTag("ai_clear_chat_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = "Clear AI chat",
                                        tint = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }

                        // Vibe Selector
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TeacherVibe.entries) { vibe ->
                                FilterChip(
                                    selected = selectedVibe == vibe,
                                    onClick = { selectedVibe = vibe },
                                    label = { Text(vibe.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White.copy(alpha = 0.10f),
                                        labelColor = Color.White.copy(alpha = 0.88f),
                                        selectedContainerColor = Color(0xFFFDE047),
                                        selectedLabelColor = HeaderNavyStart
                                    ),
                                    border = null,
                                    modifier = Modifier.testTag("ai_vibe_${vibe.name.lowercase()}")
                                )
                            }
                        }

                        // Language Selector
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                Text(
                                    "Boli:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFDE047),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            items(listOf("Hinglish", "Hindi", "English")) { lang ->
                                FilterChip(
                                    selected = answerLanguage == lang,
                                    onClick = { answerLanguage = lang },
                                    label = { Text(lang) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White.copy(alpha = 0.10f),
                                        labelColor = Color.White,
                                        selectedContainerColor = Color.White,
                                        selectedLabelColor = BrandPurple
                                    ),
                                    border = null
                                )
                            }
                            item {
                                FilterChip(
                                    selected = !detailedAnswer,
                                    onClick = { detailedAnswer = false },
                                    label = { Text("Short") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White.copy(alpha = 0.10f),
                                        labelColor = Color.White,
                                        selectedContainerColor = Color(0xFFFDE047),
                                        selectedLabelColor = HeaderNavyStart
                                    ),
                                    border = null,
                                    modifier = Modifier.testTag("ai_mode_short")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = detailedAnswer,
                                    onClick = { detailedAnswer = true },
                                    label = { Text("Detailed") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White.copy(alpha = 0.10f),
                                        labelColor = Color.White,
                                        selectedContainerColor = Color(0xFFFDE047),
                                        selectedLabelColor = HeaderNavyStart
                                    ),
                                    border = null,
                                    modifier = Modifier.testTag("ai_mode_detailed")
                                )
                            }
                        }
                    }
                }
            }

            // 1-Tap App Manager Controls
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick App Controls (1-Tap Manage)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(managerActions) { (label, action) ->
                            Surface(
                                onClick = { onDirectAction(action) },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                ClassAndSubjectSelectors(
                    classes = classes,
                    subjects = subjects,
                    selectedClass = selectedClass,
                    selectedSubject = selectedSubject,
                    onSelectClass = onSelectClass,
                    onSelectSubject = onSelectSubject
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPrompts) { sample ->
                        FilterChip(
                            selected = false,
                            onClick = { question = sample },
                            label = { Text(sample, maxLines = 1) }
                        )
                    }
                }
            }

            if (chatMessages.isEmpty() && explainState is AiExplainState.Idle) {
                item {
                    TasleemGlassCard(accentColor = accent) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.studyxtasleem_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Namaste Boss! Main hoon Guruji AI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Koi bhi tough topic funny tarike se puchho, YA mujhe seedhe bolo: \"Note save karo\", \"Task add karo\", \"Flashcard banao\", \"Calculator kholo\", \"Hindi medium karo\", ya \"Dark mode on karo\" — main poora StudyXTasleem manage kar dunga!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(chatMessages, key = { it.id }) { msg ->
                if (msg.isFromTeacher) {
                    val isSaved = savedMessageIds[msg.id] == true
                    TasleemGlassCard(accentColor = NeonEmerald) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.studyxtasleem_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(Modifier.width(6.dp))
                            StatusPill("GURUJI AI", NeonEmerald)
                            Spacer(Modifier.weight(1f))
                            val isSpeaking = speakingMessageId == msg.id
                            IconButton(
                                onClick = {
                                    if (isSpeaking) {
                                        ttsEngine.stop()
                                        speakingMessageId = null
                                    } else if (ttsReady) {
                                        val locale = if (answerLanguage == "Hindi") Locale("hi", "IN") else Locale("en", "IN")
                                        ttsEngine.language = locale
                                        ttsEngine.speak(msg.text.take(3500), TextToSpeech.QUEUE_FLUSH, null, msg.id)
                                        speakingMessageId = msg.id
                                    } else {
                                        Toast.makeText(context, "Text-to-Speech initializing...", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("ai_tts_btn")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isSpeaking) "Stop reading aloud" else "Read answer aloud",
                                    tint = if (isSpeaking) CrimsonAlert else accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            TextButton(
                                onClick = {
                                    if (!isSaved) {
                                        val noteTitle = msg.text.lineSequence().firstOrNull().orEmpty().take(70)
                                            .ifBlank { "$selectedSubject • Guruji AI Note" }
                                        onSaveToNotes(selectedClass, selectedSubject, noteTitle, msg.text)
                                        savedMessageIds[msg.id] = true
                                    }
                                },
                                enabled = !isSaved,
                                modifier = Modifier.testTag("ai_save_note_btn")
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isSaved) "Saved" else "Save Note")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (msg.executedActions.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                msg.executedActions.forEach { summary ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = NeonEmerald.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = NeonEmerald,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = summary,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NeonEmerald
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp),
                            color = accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "YOU • ${msg.contextLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            when (explainState) {
                AiExplainState.Loading -> {
                    item {
                        TasleemGlassCard(accentColor = CyberGold) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = CyberGold,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "Guruji AI smart answer & app action taiyaar kar raha hai...",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                is AiExplainState.Streaming -> {
                    item {
                        TasleemGlassCard(accentColor = accent) {
                            StatusPill("GURUJI TYPING LIVE...", accent)
                            Spacer(Modifier.height(8.dp))
                            Text(explainState.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is AiExplainState.Error -> {
                    item {
                        TasleemGlassCard(accentColor = CrimsonAlert) {
                            StatusPill("NOTICE", CrimsonAlert)
                            Spacer(Modifier.height(8.dp))
                            Text(explainState.message, color = CrimsonAlert, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                else -> Unit
            }
        }

        // Bottom Sticky Chat Composer with Question Image Upload
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                selectedImageBitmap?.let { previewBmp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            bitmap = previewBmp.asImageBitmap(),
                            contentDescription = "Attached question photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Question photo attached • Tap Send to solve",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { selectedImageBitmap = null },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove image", modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.12f))
                            .testTag("ai_upload_image_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Upload question image",
                            tint = accent
                        )
                    }
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        placeholder = { Text("Ask question, attach photo, or command...") },
                        minLines = 1,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_question_input")
                    )
                    Button(
                        onClick = {
                            val toSend = question
                            val attached = selectedImageBitmap
                            question = ""
                            selectedImageBitmap = null
                            onAskTutor(
                                selectedClass,
                                selectedSubject,
                                toSend,
                                answerLanguage,
                                selectedVibe,
                                detailedAnswer,
                                attached
                            )
                        },
                        enabled = !isBusy && (question.isNotBlank() || selectedImageBitmap != null),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("ai_ask_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Ask Guruji AI",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
