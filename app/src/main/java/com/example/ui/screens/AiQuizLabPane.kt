package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.viewmodel.AiQuizState

@Composable
internal fun AiQuizLabPane(
    classes: List<String>,
    subjects: List<String>,
    selectedClass: String,
    selectedSubject: String,
    onSelectClass: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    quizState: AiQuizState,
    onGenerateQuiz: (String, String, String) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    val selectedOptions = remember(quizState) { mutableStateMapOf<Int, Int>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TasleemGlassCard(accentColor = NeonViolet) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Quiz, contentDescription = null, tint = NeonViolet)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Practice Quiz Lab", style = MaterialTheme.typography.titleLarge, color = NeonViolet)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Enter any chapter or topic to generate a custom 3-question interactive mastery quiz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Quiz Topic") },
                placeholder = { Text("e.g., Newton's Laws of Motion") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_quiz_topic_input")
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onGenerateQuiz(selectedClass, selectedSubject, topic) },
                enabled = quizState !is AiQuizState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonViolet,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ai_quiz_generate_btn")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate AI Quiz", fontWeight = FontWeight.Bold)
            }
        }

        when (quizState) {
            AiQuizState.Idle -> Unit
            AiQuizState.Loading -> {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeonViolet)
                    }
                }
            }
            is AiQuizState.Error -> {
                item {
                    TasleemGlassCard(accentColor = CrimsonAlert) {
                        Text(quizState.message, color = CrimsonAlert, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is AiQuizState.Success -> {
                item {
                    StatusPill("QUIZ: ${quizState.topic.uppercase()}", NeonEmerald)
                }
                items(quizState.questions.indices.toList()) { qIdx ->
                    val q = quizState.questions[qIdx]
                    val picked = selectedOptions[qIdx]
                    TasleemGlassCard(accentColor = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = "Q${qIdx + 1}. ${q.prompt}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))
                        q.options.forEachIndexed { optIdx, opt ->
                            val isSelected = picked == optIdx
                            val isCorrect = optIdx == q.correctIndex
                            val borderColor = when {
                                picked == null -> MaterialTheme.colorScheme.outline
                                isCorrect -> NeonEmerald
                                isSelected -> CrimsonAlert
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Surface(
                                onClick = { if (picked == null) selectedOptions[qIdx] = optIdx },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    if (picked != null && isCorrect) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Correct",
                                            tint = NeonEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (picked != null && q.explanation.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ClassAndSubjectSelectors(
    classes: List<String>,
    subjects: List<String>,
    selectedClass: String,
    selectedSubject: String,
    onSelectClass: (String) -> Unit,
    onSelectSubject: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(classes) { cls ->
                FilterChip(
                    selected = selectedClass == cls,
                    onClick = { onSelectClass(cls) },
                    label = { Text(cls) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(subjects) { sub ->
                FilterChip(
                    selected = selectedSubject == sub,
                    onClick = { onSelectSubject(sub) },
                    label = { Text(sub) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonEmerald.copy(alpha = 0.2f),
                        selectedLabelColor = NeonEmerald
                    )
                )
            }
        }
    }
}
