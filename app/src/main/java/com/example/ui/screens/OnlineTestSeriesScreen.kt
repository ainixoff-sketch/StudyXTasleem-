package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminContentItem
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.Class9TestBankCatalog
import com.example.data.model.DifficultyLevel
import com.example.data.model.TestQuestionFormat
import com.example.data.model.TestQuestionItem
import com.example.data.model.TestResult
import com.example.data.pdf.OfflineCacheHelper
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.delay

private enum class TestPhase { SETUP, RUNNING, RESULT }

@Composable
fun OnlineTestSeriesScreen(
    studyMedium: String,
    adminItems: List<AdminContentItem>,
    testResultsState: UiState<List<TestResult>>,
    onSaveTestResult: (
        testTitle: String,
        subjectName: String,
        difficulty: String,
        totalQuestions: Int,
        correctCount: Int,
        timeSpentSeconds: Int,
        weakTopics: List<String>
    ) -> Unit
) {
    val context = LocalContext.current
    var phase by rememberSaveable { mutableStateOf(TestPhase.SETUP) }
    var selectedSubjectId by rememberSaveable { mutableStateOf("ALL") }
    var selectedCount by rememberSaveable { mutableIntStateOf(20) }
    var selectedDifficulty by rememberSaveable { mutableStateOf(DifficultyLevel.Mixed) }

    var activeQuestions by remember { mutableStateOf<List<TestQuestionItem>>(emptyList()) }
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var totalSecondsAllowed by rememberSaveable { mutableIntStateOf(1200) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(1200) }
    var resultSavedForAttempt by rememberSaveable { mutableStateOf(false) }

    val selectedOptionMap = remember { mutableStateMapOf<String, Int>() }
    val textAnswerMap = remember { mutableStateMapOf<String, String>() }
    val matchSelectionMap = remember { mutableStateMapOf<String, Map<Int, String>>() }

    val subjectsList = listOf("ALL" to "Full Syllabus") +
        Class9ExtendedSubjectsCatalog.allSevenSubjects.map { it.id to it.name }

    fun evaluateQuestion(q: TestQuestionItem): Pair<Boolean, String> {
        return when (q.format) {
            TestQuestionFormat.MCQ, TestQuestionFormat.TRUE_FALSE -> {
                val chosen = selectedOptionMap[q.id]
                val chosenText = chosen?.let { q.options.getOrNull(it) } ?: "Not attempted"
                (chosen == q.correctOptionIndex) to chosenText
            }
            TestQuestionFormat.FILL_BLANK, TestQuestionFormat.ONE_WORD -> {
                val raw = textAnswerMap[q.id]?.trim().orEmpty()
                val expected = q.expectedAnswer.trim()
                val ok = raw.isNotEmpty() && (
                    raw.equals(expected, ignoreCase = true) ||
                        raw.replace(" ", "").equals(expected.replace(" ", ""), ignoreCase = true)
                    )
                ok to raw.ifBlank { "Not attempted" }
            }
            TestQuestionFormat.MATCH_FOLLOWING -> {
                val chosenMap = matchSelectionMap[q.id].orEmpty()
                val allCorrect = q.matchPairs.isNotEmpty() && q.matchPairs.indices.all { idx ->
                    chosenMap[idx] == q.matchPairs[idx].second
                }
                val summary = q.matchPairs.indices.joinToString("; ") { idx ->
                    "${q.matchPairs[idx].first} -> ${chosenMap[idx] ?: "?"}"
                }
                allCorrect to summary
            }
            TestQuestionFormat.SHORT_ANSWER -> {
                val raw = textAnswerMap[q.id]?.trim().orEmpty()
                val keywords = q.expectedAnswer.lowercase()
                    .split(Regex("[^a-zA-Z0-9]+"))
                    .filter { it.length >= 4 }
                    .distinct()
                val matches = keywords.count { raw.lowercase().contains(it) }
                val ok = raw.length >= 12 && (keywords.isEmpty() || matches >= 2 || matches >= (keywords.size / 2).coerceAtLeast(1))
                ok to raw.ifBlank { "Not attempted" }
            }
        }
    }

    fun submitTest() {
        phase = TestPhase.RESULT
        if (!resultSavedForAttempt && activeQuestions.isNotEmpty()) {
            resultSavedForAttempt = true
            val evaluations = activeQuestions.map { it to evaluateQuestion(it).first }
            val correctCount = evaluations.count { it.second }
            val weakTopics = evaluations.filter { !it.second }.map { it.first.chapterName }.distinct()
            val subjectLabel = subjectsList.firstOrNull { it.first == selectedSubjectId }?.second ?: "Full Syllabus"
            val elapsed = (totalSecondsAllowed - secondsLeft).coerceAtLeast(5)
            onSaveTestResult(
                "Class 9 $subjectLabel (${activeQuestions.size}Q)",
                subjectLabel,
                selectedDifficulty.name,
                activeQuestions.size,
                correctCount,
                elapsed,
                weakTopics
            )
        }
    }

    LaunchedEffect(phase, secondsLeft) {
        if (phase == TestPhase.RUNNING) {
            if (secondsLeft <= 0) {
                submitTest()
            } else {
                delay(1000L)
                secondsLeft -= 1
            }
        }
    }

    BackHandler(enabled = phase != TestPhase.SETUP) {
        phase = TestPhase.SETUP
    }

    when (phase) {
        TestPhase.SETUP -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("online_test_setup_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    TasleemGlassCard(accentColor = ElectricCyan) {
                        StatusPill("CLASS 9 ONLINE TEST SERIES (2026–27)", ElectricCyan)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Interactive CBSE Exam Simulator",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Supports MCQ, True/False, Fill in the Blanks, Match the Following, One-Word & Short-Answer tests with timer & instant analysis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    TasleemGlassCard(accentColor = NeonEmerald) {
                        Text("1. Select Subject or Full Syllabus", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(subjectsList) { (id, label) ->
                                FilterChip(
                                    selected = selectedSubjectId == id,
                                    onClick = { selectedSubjectId = id },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan.copy(alpha = 0.18f),
                                        selectedLabelColor = ElectricCyan
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text("2. Select Test Length", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 40, 50).forEach { count ->
                                FilterChip(
                                    selected = selectedCount == count,
                                    onClick = { selectedCount = count },
                                    label = { Text("$count Qs") },
                                    modifier = Modifier.weight(1f).testTag("test_len_$count"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonEmerald.copy(alpha = 0.2f),
                                        selectedLabelColor = NeonEmerald
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text("3. Select Difficulty Level", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(DifficultyLevel.Mixed, DifficultyLevel.Easy, DifficultyLevel.Medium, DifficultyLevel.Hard)) { level ->
                                FilterChip(
                                    selected = selectedDifficulty == level,
                                    onClick = { selectedDifficulty = level },
                                    label = { Text(level.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberGold.copy(alpha = 0.2f),
                                        selectedLabelColor = CyberGold
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val built = Class9TestBankCatalog.buildSessionQuestions(
                                    subjectId = selectedSubjectId,
                                    difficultyFilter = selectedDifficulty,
                                    targetCount = selectedCount,
                                    adminItems = adminItems
                                )
                                activeQuestions = built
                                selectedOptionMap.clear()
                                textAnswerMap.clear()
                                matchSelectionMap.clear()
                                currentIndex = 0
                                val duration = built.size * 60 // 1 min per question
                                totalSecondsAllowed = duration
                                secondsLeft = duration
                                resultSavedForAttempt = false
                                phase = TestPhase.RUNNING
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_online_test_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Start $selectedCount-Question Timed Test", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    val history = (testResultsState as? UiState.Success)?.data.orEmpty()
                    TasleemGlassCard(accentColor = NeonViolet) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Recent Test Attempts", style = MaterialTheme.typography.titleMedium, color = NeonViolet)
                            StatusPill("${history.size} SAVED", NeonViolet)
                        }
                        Spacer(Modifier.height(8.dp))
                        if (history.isEmpty()) {
                            Text(
                                "Complete your first test to track score percentage, time, and weak chapters.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            history.take(5).forEach { res ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(res.testTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("${res.subjectName} • ${res.difficulty} • ${res.correctCount}/${res.totalQuestions}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusPill(
                                        text = "${res.scorePercent}%",
                                        color = if (res.scorePercent >= 70) NeonEmerald else CyberGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        TestPhase.RUNNING -> {
            val q = activeQuestions.getOrNull(currentIndex)
            if (q == null) {
                phase = TestPhase.SETUP
                return
            }
            val mins = secondsLeft / 60
            val secs = secondsLeft % 60
            val questionText = if (studyMedium == "Hindi" && q.promptHi.isNotBlank()) q.promptHi else q.prompt

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("online_test_runner"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TasleemGlassCard(accentColor = ElectricCyan) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Q ${currentIndex + 1} / ${activeQuestions.size}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPill(
                                text = String.format("%02d:%02d LEFT", mins, secs),
                                color = if (secondsLeft <= 60) CrimsonAlert else NeonEmerald
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1f) / activeQuestions.size.coerceAtLeast(1) },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(q.subjectName, ElectricCyan)
                            StatusPill(q.format.label, NeonViolet)
                            StatusPill(q.difficulty.label, CyberGold)
                        }
                    }
                }

                item {
                    TasleemGlassCard(accentColor = NeonEmerald) {
                        Text(
                            q.chapterName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            questionText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(14.dp))

                        when (q.format) {
                            TestQuestionFormat.MCQ, TestQuestionFormat.TRUE_FALSE -> {
                                q.options.forEachIndexed { optIdx, optText ->
                                    val isSelected = selectedOptionMap[q.id] == optIdx
                                    Surface(
                                        onClick = { selectedOptionMap[q.id] = optIdx },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .testTag("test_opt_$optIdx")
                                    ) {
                                        Row(
                                            Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "${('A' + optIdx)}.",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(optText, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }

                            TestQuestionFormat.FILL_BLANK, TestQuestionFormat.ONE_WORD, TestQuestionFormat.SHORT_ANSWER -> {
                                OutlinedTextField(
                                    value = textAnswerMap[q.id].orEmpty(),
                                    onValueChange = { textAnswerMap[q.id] = it },
                                    label = {
                                        Text(
                                            when (q.format) {
                                                TestQuestionFormat.ONE_WORD -> "Type exact one-word / numeric answer"
                                                TestQuestionFormat.FILL_BLANK -> "Fill the missing word or expression"
                                                else -> "Write your concise 2–3 line answer"
                                            }
                                        )
                                    },
                                    minLines = if (q.format == TestQuestionFormat.SHORT_ANSWER) 3 else 1,
                                    modifier = Modifier.fillMaxWidth().testTag("test_text_input")
                                )
                            }

                            TestQuestionFormat.MATCH_FOLLOWING -> {
                                val rightChoices = remember(q.id) { q.matchPairs.map { it.second }.shuffled() }
                                val currentMatch = matchSelectionMap[q.id].orEmpty()
                                Text(
                                    "Tap each row to cycle the matching answer:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                q.matchPairs.forEachIndexed { pairIdx, (left, _) ->
                                    val chosen = currentMatch[pairIdx] ?: "Tap to select match"
                                    Surface(
                                        onClick = {
                                            val curIdx = rightChoices.indexOf(currentMatch[pairIdx])
                                            val nextChoice = rightChoices[(curIdx + 1) % rightChoices.size]
                                            matchSelectionMap[q.id] = currentMatch + (pairIdx to nextChoice)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(left, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Spacer(Modifier.width(8.dp))
                                            StatusPill(chosen, MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { if (currentIndex > 0) currentIndex -= 1 },
                            enabled = currentIndex > 0,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Previous")
                        }
                        if (currentIndex < activeQuestions.lastIndex) {
                            Button(
                                onClick = { currentIndex += 1 },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Next")
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                        } else {
                            Button(
                                onClick = { submitTest() },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color(0xFF002116)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("submit_test_btn")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Submit Test", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { submitTest() },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Finish & Submit Now")
                    }
                }
            }
        }

        TestPhase.RESULT -> {
            val evaluated = activeQuestions.map { q ->
                val (isCorrect, studentAns) = evaluateQuestion(q)
                Triple(q, isCorrect, studentAns)
            }
            val total = evaluated.size.coerceAtLeast(1)
            val correctCount = evaluated.count { it.second }
            val percent = (correctCount * 100) / total
            val timeSpent = (totalSecondsAllowed - secondsLeft).coerceAtLeast(1)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("online_test_result"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TasleemGlassCard(accentColor = if (percent >= 70) NeonEmerald else CyberGold) {
                        StatusPill(
                            text = if (percent >= 80) "EXCELLENT PERFORMANCE" else if (percent >= 50) "GOOD EFFORT" else "NEEDS REVISION",
                            color = if (percent >= 70) NeonEmerald else CyberGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Final Score: $correctCount / $total ($percent%)",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Incorrect / Unattempted: ${total - correctCount}  |  Time Taken: ${timeSpent / 60}m ${timeSpent % 60}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val shareSummary = buildString {
                                        appendLine("StudyXTasleem Class 9 Online Test Result")
                                        appendLine("Score: $correctCount / $total ($percent%)")
                                        appendLine("Difficulty: ${selectedDifficulty.label}")
                                        appendLine("Time Taken: ${timeSpent / 60}m ${timeSpent % 60}s")
                                    }
                                    if (!OfflineCacheHelper.sharePlainText(context, "My Class 9 Test Score", shareSummary)) {
                                        Toast.makeText(context, "Unable to open share sheet", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Score")
                            }
                            OutlinedButton(
                                onClick = { phase = TestPhase.SETUP },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("New Test")
                            }
                        }
                    }
                }

                items(evaluated, key = { it.first.id }) { (q, ok, studentAns) ->
                    TasleemGlassCard(accentColor = if (ok) NeonEmerald else CrimsonAlert) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatusPill(
                                text = if (ok) "CORRECT" else "REVIEW",
                                color = if (ok) NeonEmerald else CrimsonAlert
                            )
                            Text(q.chapterName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(q.prompt, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Your Answer: $studentAns", style = MaterialTheme.typography.bodySmall, color = if (ok) NeonEmerald else CrimsonAlert)
                        val rightAns = when (q.format) {
                            TestQuestionFormat.MCQ, TestQuestionFormat.TRUE_FALSE -> q.options.getOrNull(q.correctOptionIndex).orEmpty()
                            TestQuestionFormat.MATCH_FOLLOWING -> q.matchPairs.joinToString("; ") { "${it.first} -> ${it.second}" }
                            else -> q.expectedAnswer
                        }
                        Text("Correct Answer: $rightAns", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
