package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AdminContentItem
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.Flashcard
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleBright
import com.example.ui.theme.HeaderNavyEnd
import com.example.ui.theme.HeaderNavyStart
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.QuickBlueIcon
import com.example.ui.theme.QuickGoldIcon
import com.example.ui.theme.QuickGreenIcon
import com.example.util.AppLanguage
import com.example.util.AppStrings

private data class UniversalSearchItem(
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
fun UniversalSearchDialog(
    appLanguage: String,
    adminItems: List<AdminContentItem>,
    notes: List<StudyNote>,
    tasks: List<StudyTask>,
    flashcards: List<Flashcard>,
    onDismiss: () -> Unit,
    onOpenSubject: (String) -> Unit,
    onOpenNotes: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenCalculator: () -> Unit,
    onAskAi: (String) -> Unit
) {
    val strings = remember(appLanguage) { AppStrings.forLanguage(appLanguage) }
    var query by remember { mutableStateOf("") }

    val allItems = remember(adminItems, notes, tasks, flashcards) {
        buildList {
            // Subjects & Chapters
            Class9ExtendedSubjectsCatalog.mergedSubjects(adminItems).forEach { subject ->
                add(
                    UniversalSearchItem(
                        title = subject.name,
                        subtitle = "${subject.textbookTitle} • ${subject.chapters.size} chapters",
                        category = "Subject",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        tint = BrandPurple,
                        onClick = {
                            onDismiss()
                            onOpenSubject(subject.id)
                        }
                    )
                )
                subject.chapters.forEach { ch ->
                    add(
                        UniversalSearchItem(
                            title = ch.title,
                            subtitle = "${subject.name} • Ch ${ch.number}",
                            category = "Chapter",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            tint = QuickBlueIcon,
                            onClick = {
                                onDismiss()
                                onOpenSubject(subject.id)
                            }
                        )
                    )
                }
            }
            // User Notes
            notes.forEach { note ->
                add(
                    UniversalSearchItem(
                        title = note.title,
                        subtitle = "${note.subject} • ${note.className}",
                        category = "Note",
                        icon = Icons.Default.Description,
                        tint = QuickGreenIcon,
                        onClick = {
                            onDismiss()
                            onOpenNotes()
                        }
                    )
                )
            }
            // Tasks
            tasks.forEach { task ->
                add(
                    UniversalSearchItem(
                        title = task.title,
                        subtitle = "${task.subject} • ${if (task.completed) "Done" else task.priority}",
                        category = "Task",
                        icon = Icons.Default.TaskAlt,
                        tint = QuickGoldIcon,
                        onClick = {
                            onDismiss()
                            onOpenPlanner()
                        }
                    )
                )
            }
            // Flashcards
            flashcards.forEach { card ->
                add(
                    UniversalSearchItem(
                        title = card.front,
                        subtitle = card.subject,
                        category = "Flashcard",
                        icon = Icons.Default.Style,
                        tint = BrandPurpleBright,
                        onClick = {
                            onDismiss()
                            onOpenFlashcards()
                        }
                    )
                )
            }
            // Official Videos
            OfficialVideoCatalog.items.forEach { vid ->
                add(
                    UniversalSearchItem(
                        title = vid.title,
                        subtitle = "${vid.subject} • ${vid.source}",
                        category = "Video",
                        icon = Icons.Default.PlayCircleFilled,
                        tint = QuickBlueIcon,
                        onClick = {
                            onDismiss()
                            onOpenVideos()
                        }
                    )
                )
            }
            // Core Tools
            add(
                UniversalSearchItem(
                    title = "Online MCQ Quiz & Test Series",
                    subtitle = "Timed chapter & subject tests with explanations",
                    category = "Quiz",
                    icon = Icons.Default.Quiz,
                    tint = NeonEmerald,
                    onClick = {
                        onDismiss()
                        onOpenQuiz()
                    }
                )
            )
            add(
                UniversalSearchItem(
                    title = "Scientific Calculator & Solvers",
                    subtitle = "Equations, GPA, unit converter & formula tools",
                    category = "Tool",
                    icon = Icons.Default.Calculate,
                    tint = BrandPurple,
                    onClick = {
                        onDismiss()
                        onOpenCalculator()
                    }
                )
            )
        }
    }

    val results = remember(query, allItems) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allItems.take(8)
        else allItems.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }.take(25)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 560.dp)
                .testTag("universal_search_dialog")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = BrandPurple)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Universal Search",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close search")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("universal_search_input")
                )

                if (query.trim().length >= 3) {
                    Surface(
                        onClick = {
                            val prompt = query.trim()
                            onDismiss()
                            onAskAi(prompt)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = BrandPurple.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandPurple)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Ask Guruji AI: \"${query.trim()}\"",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPurple,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Get step-by-step explanation immediately",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (results.isEmpty()) {
                        item {
                            Text(
                                text = "No local results found. Tap 'Ask Guruji AI' above for instant help!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        items(results) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = item.onClick)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(item.tint.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(item.icon, contentDescription = null, tint = item.tint, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = item.tint,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingLanguageModeDialog(
    initialLanguage: String,
    initialSimpleMode: Boolean,
    onComplete: (language: String, simpleMode: Boolean) -> Unit
) {
    var selectedLang by remember { mutableStateOf(AppLanguage.normalize(initialLanguage)) }
    var simpleMode by remember { mutableStateOf(initialSimpleMode) }
    val strings = remember(selectedLang) { AppStrings.forLanguage(selectedLang) }

    val primary = MaterialTheme.colorScheme.primary

    Dialog(
        onDismissRequest = { onComplete(selectedLang, simpleMode) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("onboarding_language_dialog")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Translate, contentDescription = null, tint = primary, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.onboardingTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = strings.onboardingSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.chooseLanguage,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple(AppLanguage.ENGLISH, "English", "Clean English menus & study content"),
                            Triple(AppLanguage.HINDI, "हिंदी (Hindi)", "संपूर्ण हिंदी नेविगेशन और NCERT सामग्री"),
                            Triple(AppLanguage.BILINGUAL, "Hindi + English", "Easy Hinglish menus & explanations")
                        ).forEach { (key, title, desc) ->
                            val isSelected = selectedLang == key
                            Surface(
                                onClick = { selectedLang = key },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) primary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_lang_$key")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                        Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = primary)
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = strings.chooseMode,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ModeOptionCard(
                            title = "${strings.simpleMode} ★",
                            desc = "Easy, clean layout (Recommended)",
                            selected = simpleMode,
                            onClick = { simpleMode = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_mode_simple")
                        )
                        ModeOptionCard(
                            title = strings.advancedMode,
                            desc = "All tools, calculators & games",
                            selected = !simpleMode,
                            onClick = { simpleMode = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_mode_advanced")
                        )
                    }

                    Button(
                        onClick = { onComplete(selectedLang, simpleMode) },
                        colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("onboarding_start_button")
                    ) {
                        Text(strings.startLearning, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    desc: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) primary else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = if (selected) primary else MaterialTheme.colorScheme.onSurface)
            Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
