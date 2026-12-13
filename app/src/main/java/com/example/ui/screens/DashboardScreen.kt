package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminContentItem
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.CourseClass
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudentProgress
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.model.TestResult
import com.example.data.update.AppUpdateInfo
import com.example.ui.components.StatusPill
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TasleemTheme
import com.example.ui.viewmodel.UiState
import com.example.util.AppStrings

data class DashboardTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
fun DashboardScreen(
    userName: String?,
    totalFocusMinutes: Int,
    restrictedArenaLocked: Boolean,
    notesState: UiState<List<StudyNote>>,
    tasksState: UiState<List<StudyTask>>,
    flashcardsState: UiState<List<Flashcard>>,
    scoresState: UiState<List<GameScore>>,
    classesState: UiState<List<CourseClass>> = UiState.Success(emptyList()),
    studyMedium: String = "English",
    progress: StudentProgress = StudentProgress(),
    dailyGoalMinutes: Int = 45,
    adminItems: List<AdminContentItem> = emptyList(),
    testResultsState: UiState<List<TestResult>> = UiState.Success(emptyList()),
    onToggleMedium: (String) -> Unit = {},
    onOpenOnlineTests: () -> Unit = {},
    onOpenProgressTracker: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onOpenChapterFromRecent: (subjectId: String) -> Unit = {},
    onOpenStudyClasses: () -> Unit,
    onOpenStudyNotes: () -> Unit,
    onOpenClassManager: () -> Unit = {},
    onOpenClass9Ncert: (Int) -> Unit = {},
    onOpenKhareSubject: (subjectId: String, mode: Int) -> Unit = { _, _ -> },
    onOpenCalculator: (Int) -> Unit,
    onOpenTool: (Int) -> Unit,
    onOpenGame: (String?) -> Unit,
    onOpenVault: () -> Unit,
    onOpenAiTutor: (Int) -> Unit = {},
    onOpenVideoClasses: () -> Unit = onOpenClassManager,
    onOpenSearch: () -> Unit = {},
    simpleModeEnabled: Boolean = false,
    appLanguage: String = "English",
    onToggleSimpleMode: (Boolean) -> Unit = {},
    availableUpdate: AppUpdateInfo? = null,
    onDownloadUpdate: (String) -> Unit = {},
    onDismissUpdate: () -> Unit = {}
) {
    val notesCount = (notesState as? UiState.Success)?.data?.size ?: 0
    val pendingTasks = (tasksState as? UiState.Success)?.data?.count { !it.completed } ?: 0
    val cardsCount = (flashcardsState as? UiState.Success)?.data?.size ?: 0
    val classesCount = (classesState as? UiState.Success)?.data?.size ?: 0
    val scoreMap = (scoresState as? UiState.Success)?.data?.associateBy { it.gameKey }.orEmpty()
    val testCount = (testResultsState as? UiState.Success)?.data?.size ?: 0

    val allMergedSubjects = Class9ExtendedSubjectsCatalog.mergedSubjects(adminItems)
    val allChaptersCount = allMergedSubjects.sumOf { it.chapters.size }.coerceAtLeast(1)
    val completedCount = progress.completedChapterIds.size
    val masteryPercent = ((completedCount * 100) / allChaptersCount).coerceIn(0, 100)

    val primary = MaterialTheme.colorScheme.primary
    val strings = AppStrings.forLanguage(appLanguage)
    val todayMins = (progress.weeklyStudyMinutes.lastOrNull() ?: 0).coerceAtLeast(0)

    val builtInSubjectIds = setOf("c9_math", "c9_sci", "c9_sst", "c9_eng", "c9_hin", "c9_san", "c9_it")
    val customAdminSubjectTiles = allMergedSubjects
        .filter { it.id !in builtInSubjectIds }
        .map { sub ->
            DashboardTile(
                id = "dash_custom_${sub.id}",
                title = sub.name,
                subtitle = "${sub.chapters.size} chapters",
                badge = "NEW",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                accent = primary,
                onClick = { onOpenKhareSubject(sub.id, 3) }
            )
        }

    val subjectTiles = listOf(
        DashboardTile(
            id = "dash_khare_math",
            title = if (studyMedium == "Hindi") "गणित (Maths)" else "Mathematics",
            subtitle = "Chapters, NCERT & PDF",
            badge = "9TH",
            icon = Icons.Default.Calculate,
            accent = primary,
            onClick = { onOpenKhareSubject("c9_math", 3) }
        ),
        DashboardTile(
            id = "dash_khare_sci",
            title = if (studyMedium == "Hindi") "विज्ञान (Science)" else "Science",
            subtitle = "Physics, Chem & Bio",
            badge = "9TH",
            icon = Icons.Default.Science,
            accent = primary,
            onClick = { onOpenKhareSubject("c9_sci", 3) }
        ),
        DashboardTile(
            id = "dash_khare_sst",
            title = if (studyMedium == "Hindi") "सामाजिक विज्ञान" else "Social Science",
            subtitle = "History, Geo & Civics",
            badge = "9TH",
            icon = Icons.Default.Public,
            accent = primary,
            onClick = { onOpenKhareSubject("c9_sst", 3) }
        ),
        DashboardTile(
            id = "dash_khare_eng",
            title = "English",
            subtitle = "Beehive & Moments",
            badge = "9TH",
            icon = Icons.Default.AutoStories,
            accent = primary,
            onClick = { onOpenKhareSubject("c9_eng", 3) }
        ),
        DashboardTile(
            id = "dash_khare_hin",
            title = "हिंदी (Hindi)",
            subtitle = "क्षितिज व कृतिका",
            badge = "9TH",
            icon = Icons.Default.Translate,
            accent = primary,
            onClick = { onOpenKhareSubject("c9_hin", 3) }
        ),
        DashboardTile(
            id = "dash_khare_san",
            title = "संस्कृत (Sanskrit)",
            subtitle = "शेमुषी व व्याकरण",
            badge = "9TH",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = primary,
            onClick = { onOpenKhareSubject("c9_san", 3) }
        ),
        DashboardTile(
            id = "dash_khare_it",
            title = "Computer (IT 402)",
            subtitle = "Writer, Calc & Impress",
            badge = "9TH",
            icon = Icons.Default.Computer,
            accent = primary,
            onClick = { onOpenKhareSubject("c9_it", 3) }
        )
    ) + customAdminSubjectTiles

    val notesSectionTiles = listOf(
        DashboardTile(
            id = "dash_notes",
            title = "My Notes",
            subtitle = "$notesCount saved notes",
            badge = "NOTES",
            icon = Icons.Default.Bookmark,
            accent = primary,
            onClick = onOpenStudyNotes
        ),
        DashboardTile(
            id = "dash_notes_maps",
            title = "Diagrams & Maps",
            subtitle = "Science diagrams & timelines",
            badge = "CHARTS",
            icon = Icons.Default.Map,
            accent = primary,
            onClick = { onOpenClass9Ncert(5) }
        )
    )

    val practiceTestTiles = listOf(
        DashboardTile(
            id = "dash_online_tests",
            title = "Practice Tests",
            subtitle = if (testCount > 0) "$testCount tests done" else "Timed MCQs",
            badge = "QUIZ",
            icon = Icons.Default.Quiz,
            accent = primary,
            onClick = onOpenOnlineTests
        ),
        DashboardTile(
            id = "dash_ai_quiz",
            title = "AI Quiz",
            subtitle = "Instant topic quiz",
            badge = "AI",
            icon = Icons.Default.Bolt,
            accent = primary,
            onClick = { onOpenAiTutor(1) }
        )
    )

    val samplePaperTile = DashboardTile(
        id = "dash_class9_papers",
        title = "Sample Papers",
        subtitle = "CBSE 2026–27 & past exam papers",
        badge = "PAPERS",
        icon = Icons.AutoMirrored.Filled.Assignment,
        accent = primary,
        onClick = { onOpenClass9Ncert(1) }
    )

    val ncertBookTile = DashboardTile(
        id = "dash_class9_ncert",
        title = "NCERT Books & Q&A",
        subtitle = "All ${allMergedSubjects.size} Class 9 subjects",
        badge = "NCERT",
        icon = Icons.AutoMirrored.Filled.MenuBook,
        accent = primary,
        onClick = { onOpenClass9Ncert(0) }
    )

    val videoClassTile = DashboardTile(
        id = "dash_video_classes",
        title = "Video Classes",
        subtitle = "NCERT & DIKSHA lessons",
        badge = "VIDEO",
        icon = Icons.Default.PlayCircleOutline,
        accent = primary,
        onClick = onOpenVideoClasses
    )

    val aiTutorTile = DashboardTile(
        id = "dash_ai_tutor",
        title = "AI Teacher",
        subtitle = "Step-by-step easy help",
        badge = "AI",
        icon = Icons.Default.AutoAwesome,
        accent = primary,
        onClick = { onOpenAiTutor(0) }
    )

    val simpleQuickAccessTiles = listOf(
        notesSectionTiles.first(),
        practiceTestTiles.first(),
        samplePaperTile,
        videoClassTile
    )

    val coreStudyMaterialTiles = listOf(
        videoClassTile,
        aiTutorTile,
        DashboardTile(
            id = "dash_progress_tracker",
            title = "My Progress",
            subtitle = "$masteryPercent% done",
            badge = "STATS",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            accent = primary,
            onClick = onOpenProgressTracker
        ),
        DashboardTile(
            id = "dash_planner",
            title = "Study Planner",
            subtitle = "$pendingTasks tasks left",
            badge = "TASKS",
            icon = Icons.Default.CheckCircle,
            accent = primary,
            onClick = { onOpenTool(1) }
        )
    )

    val extraStudyMaterialTiles = listOf(
        DashboardTile(
            id = "dash_classes",
            title = "Class 6–12",
            subtitle = "All classes & tracks",
            badge = "CLASSES",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = primary,
            onClick = onOpenStudyClasses
        ),
        DashboardTile(
            id = "dash_class_manager",
            title = "Timetable",
            subtitle = "$classesCount classes added",
            badge = "SCHEDULE",
            icon = Icons.Default.CalendarMonth,
            accent = primary,
            onClick = onOpenClassManager
        ),
        DashboardTile(
            id = "dash_pomodoro",
            title = "Study Timer",
            subtitle = "${totalFocusMinutes}m studied",
            badge = "TIMER",
            icon = Icons.Default.Timer,
            accent = primary,
            onClick = { onOpenTool(0) }
        ),
        DashboardTile(
            id = "dash_flashcards",
            title = "Flashcards",
            subtitle = "${cardsCount + 5} revision cards",
            badge = "CARDS",
            icon = Icons.Default.Style,
            accent = primary,
            onClick = { onOpenTool(2) }
        ),
        DashboardTile(
            id = "dash_periodic",
            title = "Periodic Table",
            subtitle = "Elements & formulas",
            badge = "SCIENCE",
            icon = Icons.Default.Science,
            accent = primary,
            onClick = { onOpenTool(3) }
        ),
        DashboardTile(
            id = "dash_admin_panel",
            title = "Teacher Panel",
            subtitle = "${adminItems.size} custom items",
            badge = "ADMIN",
            icon = Icons.Default.AdminPanelSettings,
            accent = primary,
            onClick = onOpenAdminPanel
        ),
        DashboardTile(
            id = "dash_sci_calc",
            title = "Calculator",
            subtitle = "Scientific & basic math",
            badge = "CALC",
            icon = Icons.Default.Calculate,
            accent = primary,
            onClick = { onOpenCalculator(0) }
        ),
        DashboardTile(
            id = "dash_gpa_calc",
            title = "Marks & %",
            subtitle = "Percentage & CGPA",
            badge = "MARKS",
            icon = Icons.Default.School,
            accent = primary,
            onClick = { onOpenCalculator(1) }
        ),
        DashboardTile(
            id = "dash_unit_conv",
            title = "Unit Converter",
            subtitle = "Length, mass, temp",
            badge = "UNITS",
            icon = Icons.Default.SwapHoriz,
            accent = primary,
            onClick = { onOpenCalculator(2) }
        ),
        DashboardTile(
            id = "dash_eq_solver",
            title = "Equation Solver",
            subtitle = "Algebra & geometry",
            badge = "MATH",
            icon = Icons.Default.Functions,
            accent = primary,
            onClick = { onOpenCalculator(3) }
        ),
        DashboardTile(
            id = "dash_game_2048",
            title = "2048 Puzzle",
            subtitle = "Best: ${scoreMap["cyber_2048"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "GAME",
            icon = Icons.Default.Grid4x4,
            accent = primary,
            onClick = { onOpenGame("cyber_2048") }
        ),
        DashboardTile(
            id = "dash_game_blitz",
            title = "Math Quiz Game",
            subtitle = "Best: ${scoreMap["math_blitz"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "GAME",
            icon = Icons.Default.Bolt,
            accent = primary,
            onClick = { onOpenGame("math_blitz") }
        ),
        DashboardTile(
            id = "dash_game_memory",
            title = "Memory Game",
            subtitle = "Best: ${scoreMap["memory_matrix"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "GAME",
            icon = Icons.Default.Memory,
            accent = primary,
            onClick = { onOpenGame("memory_matrix") }
        ),
        DashboardTile(
            id = "dash_game_ttt",
            title = "Tic-Tac-Toe",
            subtitle = "Best: ${scoreMap["tactical_ttt"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "GAME",
            icon = Icons.Default.Tag,
            accent = primary,
            onClick = { onOpenGame("tactical_ttt") }
        )
    )

    val firstRecent = progress.recentChapterIds.firstOrNull()?.let { chId ->
        allMergedSubjects.firstOrNull { sub -> sub.chapters.any { it.id == chId } }?.let { sub ->
            sub to sub.chapters.first { it.id == chId }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_grid"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CleanHomeSearchBar(
                    placeholder = strings.searchPlaceholder,
                    onClick = onOpenSearch
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                CleanWelcomeProgressCard(
                    scholarName = userName?.ifBlank { "Student" } ?: "Student",
                    studyMedium = studyMedium,
                    streakDays = progress.streakDays.coerceAtLeast(1),
                    masteryPercent = masteryPercent,
                    todayMinutes = todayMins,
                    dailyGoalMinutes = dailyGoalMinutes,
                    onStartStudying = { onOpenClass9Ncert(0) },
                    onViewProgress = onOpenProgressTracker,
                    onToggleMedium = onToggleMedium
                )
            }

            if (availableUpdate != null && availableUpdate.hasUpdate) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = "App update available",
                                tint = NeonEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Update Ready (v${availableUpdate.versionName})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NeonEmerald
                                )
                                Text(
                                    text = "Tap Update for the latest version.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onDownloadUpdate(availableUpdate.apkUrl) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_download_update_btn")
                            ) {
                                Text("Update", fontWeight = FontWeight.SemiBold)
                            }
                            IconButton(
                                onClick = onDismissUpdate,
                                modifier = Modifier.testTag("dash_dismiss_update_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss update",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (firstRecent != null) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        onClick = { onOpenChapterFromRecent(firstRecent.first.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    strings.continueLearning,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${firstRecent.first.name} • ${firstRecent.second.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                CleanAiAssistantCard(onOpenAi = { onOpenAiTutor(0) })
            }

            if (simpleModeEnabled) {
                // Simple Mode: Clean 4 Quick Actions + My Subjects + Toggle for More Tools
                item(span = { GridItemSpan(maxLineSpan) }) {
                    DashboardSectionHeader(
                        title = "Quick Study",
                        pill = "4 tools",
                        accent = primary
                    )
                }
                items(simpleQuickAccessTiles, key = { it.id }) { tile ->
                    DashboardGridButton(tile = tile)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    DashboardSectionHeader(
                        title = "My Subjects",
                        pill = "${subjectTiles.size}",
                        accent = primary
                    )
                }
                items(subjectTiles, key = { it.id }) { tile ->
                    DashboardGridButton(tile = tile)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = { onToggleSimpleMode(false) },
                            label = {
                                Text(
                                    text = "Show All Tools & Calculators",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            modifier = Modifier.testTag("dash_mode_toggle_chip")
                        )
                    }
                }
            } else {
                // Full / Advanced view (Clean 6 sections)
                item(span = { GridItemSpan(maxLineSpan) }) {
                    DashboardSectionHeader(
                        title = "My Subjects",
                        pill = "${subjectTiles.size}",
                        accent = primary
                    )
                }
                items(subjectTiles, key = { it.id }) { tile ->
                    DashboardGridButton(tile = tile)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    DashboardSectionHeader(
                        title = "Notes",
                        pill = "$notesCount saved",
                        accent = primary
                    )
                }
                items(notesSectionTiles, key = { it.id }) { tile ->
                    DashboardGridButton(tile = tile)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    DashboardSectionHeader(
                        title = "Practice Tests",
                        pill = "$testCount done",
                        accent = primary
                    )
                }
                items(practiceTestTiles, key = { it.id }) { tile ->
                    DashboardGridButton(tile = tile)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    DashboardSectionHeader(
                        title = "Sample Papers",
                        pill = "CBSE",
                        accent = primary
                    )
                }
                item(key = samplePaperTile.id, span = { GridItemSpan(maxLineSpan) }) {
                    DashboardGridButton(tile = samplePaperTile)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    DashboardSectionHeader(
                        title = "NCERT Books",
                        pill = studyMedium,
                        accent = primary
                    )
                }
                item(key = ncertBookTile.id, span = { GridItemSpan(maxLineSpan) }) {
                    DashboardGridButton(tile = ncertBookTile)
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Study Materials",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onToggleSimpleMode(true) },
                            label = {
                                Text(
                                    "Switch to Simple View",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("dash_mode_toggle_chip")
                        )
                    }
                }
                items(coreStudyMaterialTiles, key = { it.id }) { tile ->
                    DashboardGridButton(tile = tile)
                }
                items(extraStudyMaterialTiles, key = { it.id }) { tile ->
                    DashboardGridButton(tile = tile)
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DashboardSectionHeader(
    title: String,
    pill: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        StatusPill(text = pill, color = accent)
    }
}

@Composable
private fun DashboardGridButton(tile: DashboardTile) {
    val cardColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outline
    val iconBg = MaterialTheme.colorScheme.primaryContainer
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        onClick = tile.onClick,
        shape = RoundedCornerShape(12.dp),
        color = cardColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 100.dp)
            .minimumInteractiveComponentSize()
            .testTag(tile.id)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = tile.title,
                    tint = primary,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun TasleemDashboardCompactPreview() {
    TasleemTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Text(
                            text = "StudyXTasleem",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                DashboardScreen(
                    userName = "Ayan",
                    totalFocusMinutes = 45,
                    restrictedArenaLocked = false,
                    notesState = UiState.Success(emptyList()),
                    tasksState = UiState.Success(emptyList()),
                    flashcardsState = UiState.Success(emptyList()),
                    scoresState = UiState.Success(emptyList()),
                    simpleModeEnabled = true,
                    onOpenStudyClasses = {},
                    onOpenStudyNotes = {},
                    onOpenCalculator = {},
                    onOpenTool = {},
                    onOpenGame = {},
                    onOpenVault = {}
                )
            }
        }
    }
}
