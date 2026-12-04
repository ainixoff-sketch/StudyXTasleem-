package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SentimentVerySatisfied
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.viewmodel.AiExplainState
import com.example.ui.viewmodel.AiQuizState
import com.example.ui.viewmodel.TeacherVibe
import com.example.ui.viewmodel.TutorChatMessage

@Composable
fun AiTutorScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    explainState: AiExplainState,
    chatMessages: List<TutorChatMessage> = emptyList(),
    quizState: AiQuizState,
    onAskTutor: (String, String, String, String, TeacherVibe) -> Unit,
    onClearChat: () -> Unit = {},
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

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianBg,
            contentColor = ElectricCyan
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                text = { Text("Guruji AI Chat") },
                modifier = Modifier.testTag("ai_tab_tutor")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                text = { Text("AI Quiz Lab") },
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
                onAskTutor = onAskTutor,
                onClearChat = onClearChat,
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
    onAskTutor: (String, String, String, String, TeacherVibe) -> Unit,
    onClearChat: () -> Unit,
    onSaveToNotes: (String, String, String, String) -> Unit,
    studyMedium: String = "English",
    initialSubject: String? = null,
    initialPrompt: String? = null,
    onPrefillConsumed: () -> Unit = {}
) {
    var question by remember { mutableStateOf("") }
    var answerLanguage by remember(studyMedium) {
        mutableStateOf(if (studyMedium == "Hindi") "Hindi" else "Hinglish")
    }
    var selectedVibe by remember { mutableStateOf(TeacherVibe.FUNNY_TRENDY) }
    val savedMessageIds = remember { mutableStateMapOf<String, Boolean>() }
    val listState = rememberLazyListState()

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

    val quickPrompts = listOf(
        "Newton ke 3 Laws funny meme example se samjhao!",
        "Polynomials & Factorization bina ratta maare trick se sikhao",
        "AI & Internet kaise kaam karta hai? Simple & mazedaar tarike se batao",
        "1789 French Revolution ek filmy kahani jaise sunao",
        "Exam se pehle 10x fast revision & focus trick batao",
        "Black Hole kya hota hai? Chai-samosa example se samjhao"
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
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(listOf(CyberGold.copy(alpha = 0.7f), ElectricCyan.copy(alpha = 0.6f)))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ElectricCyan.copy(alpha = 0.14f),
                                        NeonViolet.copy(alpha = 0.10f)
                                    )
                                )
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CyberGold.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SentimentVerySatisfied,
                                    contentDescription = "Guruji AI Teacher",
                                    tint = CyberGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Guruji AI • Smart & Trendy",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberGold
                                )
                                Text(
                                    text = "Majakiya + crystal-clear explanations for ANYTHING!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(selectedVibe.badge, NeonEmerald)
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
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        selectedContainerColor = CyberGold.copy(alpha = 0.22f),
                                        selectedLabelColor = CyberGold
                                    ),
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
                                Text("Boli:", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                            }
                            items(listOf("Hinglish", "Hindi", "English")) { lang ->
                                FilterChip(
                                    selected = answerLanguage == lang,
                                    onClick = { answerLanguage = lang },
                                    label = { Text(lang) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = ElectricCyan
                                    )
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
                    TasleemGlassCard(accentColor = ElectricCyan) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = ElectricCyan)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Namaste Boss! Main hoon Guruji AI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "School ka tough formula ho, Science ka logic, History ki story, Coding, ya duniya ka koi bhi funny/tricky sawal — seedhe neeche likho! Main full comedy & crystal-clear examples ke saath samjha dunga.",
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
                            StatusPill("GURUJI AI", NeonEmerald)
                            Spacer(Modifier.weight(1f))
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
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp),
                            color = ElectricCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(0.88f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "YOU • ${msg.contextLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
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
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = CyberGold, strokeWidth = 2.5.dp)
                                Spacer(Modifier.width(12.dp))
                                Text("Guruji AI funny analogy + solid answer soch raha hai...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                is AiExplainState.Streaming -> {
                    item {
                        TasleemGlassCard(accentColor = ElectricCyan) {
                            StatusPill("GURUJI TYPING LIVE...", ElectricCyan)
                            Spacer(Modifier.height(8.dp))
                            Text(explainState.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is AiExplainState.Error -> {
                    item {
                        TasleemGlassCard(accentColor = CrimsonAlert) {
                            StatusPill("ERROR", CrimsonAlert)
                            Spacer(Modifier.height(8.dp))
                            Text(explainState.message, color = CrimsonAlert, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                else -> Unit
            }
        }

        // Bottom Sticky Chat Composer
        Surface(
            color = ObsidianBg,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = { Text("Kuch bhi puchho (Maths, Science, Coding, Life)...") },
                    minLines = 1,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_question_input")
                )
                Button(
                    onClick = {
                        val toSend = question
                        question = ""
                        onAskTutor(selectedClass, selectedSubject, toSend, answerLanguage, selectedVibe)
                    },
                    enabled = !isBusy && question.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = Color(0xFF002026)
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
