package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminContentItem
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.StudentProgress
import com.example.data.model.TestResult
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.viewmodel.UiState
import com.example.util.DateCompat

@Composable
fun ProgressTrackerScreen(
    progress: StudentProgress,
    adminItems: List<AdminContentItem>,
    testResultsState: UiState<List<TestResult>>,
    totalFocusMinutes: Int,
    onToggleChapterCompleted: (String) -> Unit
) {
    val subjects = Class9ExtendedSubjectsCatalog.mergedSubjects(adminItems)
    val allChapters = subjects.flatMap { sub -> sub.chapters.map { sub to it } }
    val completedSet = progress.completedChapterIds.toSet()
    val completedCount = allChapters.count { it.second.id in completedSet }
    val totalChapters = allChapters.size.coerceAtLeast(1)
    val overallPct = (completedCount * 100) / totalChapters

    val results = (testResultsState as? UiState.Success)?.data.orEmpty()
    val avgTestScore = if (results.isEmpty()) 0 else results.sumOf { it.scorePercent } / results.size

    val todayEpoch = DateCompat.todayEpochDay()
    val daysLeft = (progress.examDateEpochDay - todayEpoch).coerceAtLeast(0L)
    val todayIdx = DateCompat.todayDayOfWeekIndex()
    val todayMins = progress.weeklyStudyMinutes.getOrElse(todayIdx) { 0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("progress_tracker_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TasleemGlassCard(accentColor = ElectricCyan) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusPill("CLASS 9 PROGRESS TRACKER", ElectricCyan)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = CyberGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${progress.streakDays}d Streak", style = MaterialTheme.typography.labelLarge, color = CyberGold, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Overall Syllabus Mastery: $overallPct%",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { completedCount.toFloat() / totalChapters },
                    modifier = Modifier.fillMaxWidth(),
                    color = NeonEmerald
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMiniBox("Completed", "$completedCount/$totalChapters Ch", NeonEmerald, Modifier.weight(1f))
                    StatMiniBox("Tests Avg", if (results.isEmpty()) "—" else "$avgTestScore%", ElectricCyan, Modifier.weight(1f))
                    StatMiniBox("Exam In", "${daysLeft}d", CyberGold, Modifier.weight(1f))
                }
            }
        }

        // Weekly Study Chart
        item {
            val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val mins = if (progress.weeklyStudyMinutes.size == 7) progress.weeklyStudyMinutes else List(7) { 0 }
            val maxBar = maxOf(progress.dailyGoalMinutes, mins.maxOrNull() ?: 45, 30)

            TasleemGlassCard(accentColor = NeonEmerald) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Weekly Study Activity (Minutes)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeonEmerald)
                    StatusPill("Today: ${todayMins}/${progress.dailyGoalMinutes}m", ElectricCyan)
                }
                Spacer(Modifier.height(12.dp))
                val barTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                val goalColor = CyberGold
                val barColor = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(116.dp)) {
                        val slotW = size.width / 7f
                        val barW = slotW * 0.52f
                        val goalY = size.height * (1f - (progress.dailyGoalMinutes.toFloat() / maxBar).coerceIn(0f, 1f))
                        drawLine(
                            color = goalColor,
                            start = Offset(0f, goalY),
                            end = Offset(size.width, goalY),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                        )
                        mins.forEachIndexed { i, value ->
                            val frac = (value.toFloat() / maxBar).coerceIn(0.04f, 1f)
                            val x = i * slotW + (slotW - barW) / 2f
                            drawRoundRect(
                                color = barTrackColor,
                                topLeft = Offset(x, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                            val barH = size.height * frac
                            drawRoundRect(
                                color = if (value >= progress.dailyGoalMinutes) NeonEmerald else barColor,
                                topLeft = Offset(x, size.height - barH),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    dayLabels.forEachIndexed { idx, d ->
                        Text("$d\n${mins[idx]}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Total Deep Focus Logged: $totalFocusMinutes mins  |  Daily Goal Line (Gold dashed): ${progress.dailyGoalMinutes} mins",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Subject-Wise Performance & Areas Needing Improvement
        item {
            val weakTopics = results.flatMap { it.weakTopics }.groupingBy { it }.eachCount()
                .entries.sortedByDescending { it.value }.take(5).map { it.key }

            TasleemGlassCard(accentColor = NeonViolet) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = NeonViolet)
                    Spacer(Modifier.width(8.dp))
                    Text("Subject-Wise Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeonViolet)
                }
                Spacer(Modifier.height(10.dp))
                subjects.forEach { sub ->
                    val subDone = sub.chapters.count { it.id in completedSet }
                    val subTotal = sub.chapters.size.coerceAtLeast(1)
                    val subTests = results.filter { it.subjectName.equals(sub.name, ignoreCase = true) }
                    val subTestAvg = if (subTests.isNotEmpty()) subTests.sumOf { it.scorePercent } / subTests.size else null
                    Column(Modifier.padding(vertical = 5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sub.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "$subDone/$subTotal Ch" + (subTestAvg?.let { " • Test Avg $it%" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(sub.accentHex)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { subDone.toFloat() / subTotal },
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(sub.accentHex)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (weakTopics.isEmpty()) {
                        "Areas Needing Improvement: No weak chapters flagged yet — attempt an Online Test to detect weak spots."
                    } else {
                        "Focus Revision Chapters: ${weakTopics.joinToString(", ")}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (weakTopics.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else CrimsonAlert
                )
            }
        }

        // Chapter Completion Checklist
        item {
            Text(
                "Mark Completed vs Pending Chapters",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(allChapters.take(30), key = { it.second.id }) { (sub, chapter) ->
            val done = chapter.id in completedSet
            TasleemGlassCard(accentColor = if (done) NeonEmerald else Color(sub.accentHex)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${sub.name} • Ch ${chapter.number}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(sub.accentHex)
                        )
                        Text(chapter.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = { onToggleChapterCompleted(chapter.id) }) {
                        Icon(
                            imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = if (done) "Completed" else "Pending",
                            tint = if (done) NeonEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
    }
}
