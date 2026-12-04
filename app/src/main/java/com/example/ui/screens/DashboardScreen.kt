package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdminContentItem
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.CourseClass
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudentProgress
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.model.TestResult
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SystemUpdate
import com.example.data.update.AppUpdateInfo
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TasleemTheme
import com.example.ui.viewmodel.UiState
import com.example.util.DateCompat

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
    availableUpdate: AppUpdateInfo? = null,
    onDownloadUpdate: (String) -> Unit = {},
    onDismissUpdate: () -> Unit = {}
) {
    val notesCount = (notesState as? UiState.Success)?.data?.size ?: 0
    val pendingTasks = (tasksState as? UiState.Success)?.data?.count { !it.completed } ?: 0
    val cardsCount = (flashcardsState as? UiState.Success)?.data?.size ?: 0
    val classesCount = (classesState as? UiState.Success)?.data?.size ?: 0
    val scoreMap = (scoresState as? UiState.Success)?.data?.associateBy { it.gameKey }.orEmpty()
    val totalXp = scoreMap.values.sumOf { it.highScore }
    val testCount = (testResultsState as? UiState.Success)?.data?.size ?: 0

    val allMergedSubjects = Class9ExtendedSubjectsCatalog.mergedSubjects(adminItems)
    val allChaptersCount = allMergedSubjects.sumOf { it.chapters.size }.coerceAtLeast(1)
    val completedCount = progress.completedChapterIds.size
    val masteryPercent = ((completedCount * 100) / allChaptersCount).coerceIn(0, 100)

    val todayEpoch = DateCompat.todayEpochDay()
    val targetExamDay = if (progress.examDateEpochDay > 0L) {
        progress.examDateEpochDay
    } else {
        todayEpoch + 75L
    }
    val examDaysLeft = (targetExamDay - todayEpoch).coerceAtLeast(0L)
    val todayIdx = DateCompat.todayDayOfWeekIndex()
    val todayStudyMins = progress.weeklyStudyMinutes.getOrElse(todayIdx) { 0 }

    val recentChapters = progress.recentChapterIds.mapNotNull { chId ->
        allMergedSubjects.firstNotNullOfOrNull { subject ->
            subject.chapters.firstOrNull { it.id == chId }?.let { chapter -> subject to chapter }
        }
    }.take(5)

    val builtInSubjectIds = setOf("c9_math", "c9_sci", "c9_sst", "c9_eng", "c9_hin", "c9_san", "c9_it")
    val customAdminSubjectTiles = allMergedSubjects
        .filter { it.id !in builtInSubjectIds }
        .map { sub ->
            DashboardTile(
                id = "dash_custom_${sub.id}",
                title = Class9ExtendedSubjectsCatalog.khareTitleFor(sub),
                subtitle = "${sub.chapters.size} custom chapter(s) & notes",
                badge = "ADMIN",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                accent = MaterialTheme.colorScheme.primary,
                onClick = { onOpenKhareSubject(sub.id, 3) }
            )
        }

    val khareSubjectTiles = listOf(
        DashboardTile(
            id = "dash_khare_math",
            title = "Khare Maths",
            subtitle = if (studyMedium == "Hindi") "कक्षा 9 पाठ, NCERT व PDF" else "Class 9 Lessons, NCERT Q&A & PDF",
            badge = "MATHS 9TH",
            icon = Icons.Default.Calculate,
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onOpenKhareSubject("c9_math", 3) }
        ),
        DashboardTile(
            id = "dash_khare_sci",
            title = "Khare Science",
            subtitle = if (studyMedium == "Hindi") "भौतिकी, रसायन, जीवविज्ञान व चित्र" else "Physics, Chem, Bio & Diagrams",
            badge = "SCIENCE",
            icon = Icons.Default.Science,
            accent = NeonEmerald,
            onClick = { onOpenKhareSubject("c9_sci", 3) }
        ),
        DashboardTile(
            id = "dash_khare_sst",
            title = "Khare SST",
            subtitle = if (studyMedium == "Hindi") "इतिहास, भूगोल, नागरिक, अर्थशास्त्र" else "History, Geo, Civics, Eco + Dates",
            badge = "SST 9TH",
            icon = Icons.Default.Public,
            accent = CyberGold,
            onClick = { onOpenKhareSubject("c9_sst", 3) }
        ),
        DashboardTile(
            id = "dash_khare_eng",
            title = "Khare English",
            subtitle = "Beehive, Moments, Grammar & PDF",
            badge = "ENGLISH",
            icon = Icons.Default.AutoStories,
            accent = NeonViolet,
            onClick = { onOpenKhareSubject("c9_eng", 3) }
        ),
        DashboardTile(
            id = "dash_khare_hin",
            title = "Khare Hindi",
            subtitle = "क्षितिज, कृतिका, व्याकरण व PDF",
            badge = "HINDI",
            icon = Icons.Default.Translate,
            accent = CrimsonAlert,
            onClick = { onOpenKhareSubject("c9_hin", 3) }
        ),
        DashboardTile(
            id = "dash_khare_san",
            title = "Khare Sanskrit",
            subtitle = "शेमुषी भाग-१, सन्धि, प्रत्यय व PDF",
            badge = "SANSKRIT",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = Color(0xFFFB7185),
            onClick = { onOpenKhareSubject("c9_san", 3) }
        ),
        DashboardTile(
            id = "dash_khare_it",
            title = "Khare IT 402",
            subtitle = "Employability, Writer, Calc & Impress",
            badge = "IT 402",
            icon = Icons.Default.Computer,
            accent = Color(0xFF38BDF8),
            onClick = { onOpenKhareSubject("c9_it", 3) }
        )
    ) + customAdminSubjectTiles

    val class9Tiles = listOf(
        DashboardTile(
            id = "dash_class9_ncert",
            title = "Class 9 NCERT Q&A",
            subtitle = "All ${allMergedSubjects.size} Subjects Questions & Solutions",
            badge = "2026–27",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onOpenClass9Ncert(0) }
        ),
        DashboardTile(
            id = "dash_class9_papers",
            title = "9th Sample Papers",
            subtitle = "CBSE, Half-Yearly, Annual, PYQ & PDF",
            badge = "PAPERS",
            icon = Icons.AutoMirrored.Filled.Assignment,
            accent = NeonEmerald,
            onClick = { onOpenClass9Ncert(1) }
        ),
        DashboardTile(
            id = "dash_online_tests",
            title = "Online Test Series",
            subtitle = "10/20/40/50 Q Timed Mocks ($testCount taken)",
            badge = "MOCK TEST",
            icon = Icons.Default.Quiz,
            accent = NeonViolet,
            onClick = onOpenOnlineTests
        ),
        DashboardTile(
            id = "dash_progress_tracker",
            title = "Progress Tracker",
            subtitle = "$masteryPercent% syllabus • ${progress.streakDays}d streak",
            badge = "ANALYTICS",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            accent = CyberGold,
            onClick = onOpenProgressTracker
        ),
        DashboardTile(
            id = "dash_notes_maps",
            title = "Diagrams, Maps & Dates",
            subtitle = "Science Diagrams, SST Timeline & Grammar",
            badge = "NOTES",
            icon = Icons.Default.Map,
            accent = NeonEmerald,
            onClick = { onOpenClass9Ncert(5) }
        ),
        DashboardTile(
            id = "dash_admin_panel",
            title = "Admin CMS & PDFs",
            subtitle = "${adminItems.size} custom items & PDF library",
            badge = "CMS",
            icon = Icons.Default.AdminPanelSettings,
            accent = MaterialTheme.colorScheme.secondary,
            onClick = onOpenAdminPanel
        )
    )

    val aiTutorTiles = listOf(
        DashboardTile(
            id = "dash_ai_tutor",
            title = "Guruji AI Teacher",
            subtitle = "Smart, trendy & funny — samjhaye har topic easily!",
            badge = "SMART + FUN",
            icon = Icons.Default.AutoAwesome,
            accent = CyberGold,
            onClick = { onOpenAiTutor(0) }
        ),
        DashboardTile(
            id = "dash_ai_quiz",
            title = "AI Quiz Lab",
            subtitle = "Instant custom topic MCQs & revision",
            badge = "AI QUIZ",
            icon = Icons.Default.Bolt,
            accent = NeonViolet,
            onClick = { onOpenAiTutor(1) }
        )
    )

    val studyToolTiles = listOf(
        DashboardTile(
            id = "dash_classes",
            title = "Class Academy",
            subtitle = "Class 6–12 & Competitive",
            badge = "CURRICULUM",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = MaterialTheme.colorScheme.primary,
            onClick = onOpenStudyClasses
        ),
        DashboardTile(
            id = "dash_class_manager",
            title = "Class Manager",
            subtitle = "$classesCount scheduled courses",
            badge = "SCHEDULE",
            icon = Icons.Default.CalendarMonth,
            accent = NeonEmerald,
            onClick = onOpenClassManager
        ),
        DashboardTile(
            id = "dash_notes",
            title = "Cloud Notes",
            subtitle = "$notesCount synced notes",
            badge = "CLOUD",
            icon = Icons.Default.Bookmark,
            accent = CyberGold,
            onClick = onOpenStudyNotes
        ),
        DashboardTile(
            id = "dash_pomodoro",
            title = "Focus Timer",
            subtitle = "${totalFocusMinutes}m deep work logged",
            badge = "POMODORO",
            icon = Icons.Default.Timer,
            accent = NeonEmerald,
            onClick = { onOpenTool(0) }
        ),
        DashboardTile(
            id = "dash_planner",
            title = "Study Planner",
            subtitle = "$pendingTasks active tasks",
            badge = "TASKS",
            icon = Icons.Default.CheckCircle,
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onOpenTool(1) }
        ),
        DashboardTile(
            id = "dash_flashcards",
            title = "Flashcards",
            subtitle = "${cardsCount + 5} active recall cards",
            badge = "MEMORY",
            icon = Icons.Default.Style,
            accent = NeonViolet,
            onClick = { onOpenTool(2) }
        ),
        DashboardTile(
            id = "dash_periodic",
            title = "Periodic Table",
            subtitle = "Elements & Formula Vault",
            badge = "REFERENCE",
            icon = Icons.Default.Science,
            accent = CyberGold,
            onClick = { onOpenTool(3) }
        )
    )

    val calculatorTiles = listOf(
        DashboardTile(
            id = "dash_sci_calc",
            title = "Scientific Calc",
            subtitle = "Trig, Logs, Powers, DEG/RAD",
            badge = "PRO MATH",
            icon = Icons.Default.Calculate,
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onOpenCalculator(0) }
        ),
        DashboardTile(
            id = "dash_gpa_calc",
            title = "GPA & % Calc",
            subtitle = "Weighted CGPA & Marks",
            badge = "ACADEMIC",
            icon = Icons.Default.School,
            accent = NeonEmerald,
            onClick = { onOpenCalculator(1) }
        ),
        DashboardTile(
            id = "dash_unit_conv",
            title = "Unit Converter",
            subtitle = "Length, Mass, Temp, Data",
            badge = "CONVERT",
            icon = Icons.Default.SwapHoriz,
            accent = CyberGold,
            onClick = { onOpenCalculator(2) }
        ),
        DashboardTile(
            id = "dash_eq_solver",
            title = "Equation Solver",
            subtitle = "Quadratic & 3D Geometry",
            badge = "SOLVER",
            icon = Icons.Default.Functions,
            accent = NeonViolet,
            onClick = { onOpenCalculator(3) }
        )
    )

    val gameTiles = listOf(
        DashboardTile(
            id = "dash_game_2048",
            title = "2048 Cyber Grid",
            subtitle = "Best: ${scoreMap["cyber_2048"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "ARCADE",
            icon = Icons.Default.Grid4x4,
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onOpenGame("cyber_2048") }
        ),
        DashboardTile(
            id = "dash_game_blitz",
            title = "Quick Math Blitz",
            subtitle = "Best: ${scoreMap["math_blitz"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "SPEED",
            icon = Icons.Default.Bolt,
            accent = CyberGold,
            onClick = { onOpenGame("math_blitz") }
        ),
        DashboardTile(
            id = "dash_game_memory",
            title = "Memory Matrix",
            subtitle = "Best: ${scoreMap["memory_matrix"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "BRAIN",
            icon = Icons.Default.Memory,
            accent = NeonEmerald,
            onClick = { onOpenGame("memory_matrix") }
        ),
        DashboardTile(
            id = "dash_game_ttt",
            title = "Tic-Tac-Toe AI",
            subtitle = "Best: ${scoreMap["tactical_ttt"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "STRATEGY",
            icon = Icons.Default.Tag,
            accent = NeonViolet,
            onClick = { onOpenGame("tactical_ttt") }
        )
    )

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
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Command Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardHeroCard(
                    scholarName = userName?.ifBlank { "Class 9 Scholar" } ?: "Class 9 Scholar",
                    studyMedium = studyMedium,
                    streakDays = progress.streakDays.coerceAtLeast(1),
                    examDaysLeft = examDaysLeft,
                    masteryPercent = masteryPercent,
                    todayMinutes = todayStudyMins,
                    dailyGoalMinutes = dailyGoalMinutes,
                    focusMinutes = totalFocusMinutes,
                    arenaXp = totalXp,
                    recentChapters = recentChapters,
                    onToggleMedium = onToggleMedium,
                    onOpenProgressTracker = onOpenProgressTracker,
                    onOpenChapterFromRecent = onOpenChapterFromRecent,
                    onResumeStudy = { onOpenClass9Ncert(0) },
                    onOpenSecurityVault = onOpenVault
                )
            }

            if (availableUpdate != null && availableUpdate.hasUpdate) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NeonEmerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = "App update available",
                                tint = NeonEmerald,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "New APK Update Ready (v${availableUpdate.versionName})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonEmerald
                                )
                                Text(
                                    text = "Tap Download to get latest AI Studio / GitHub changes on your phone.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onDownloadUpdate(availableUpdate.apkUrl) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonEmerald,
                                    contentColor = Color(0xFF002114)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dash_download_update_btn")
                            ) {
                                Text("Update", fontWeight = FontWeight.Bold)
                            }
                            IconButton(
                                onClick = onDismissUpdate,
                                modifier = Modifier.testTag("dash_dismiss_update_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss update banner",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    onClick = { onOpenAiTutor(0) },
                    shape = RoundedCornerShape(16.dp),
                    color = CyberGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dash_guruji_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Open Guruji AI Teacher",
                            tint = CyberGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Guruji AI Teacher • Ask Anything!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberGold
                            )
                            Text(
                                text = "Smart, trendy & majakiya — tough se tough topic funny tarike se samjho.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill("ASK NOW", NeonEmerald)
                    }
                }
            }

            // Section: Khare Class 9 Separate Subject Sections
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Khare Class 9 Subject Sections",
                    pill = "${khareSubjectTiles.size} SUBJECTS",
                    accent = MaterialTheme.colorScheme.primary
                )
            }
            items(khareSubjectTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section: Class 9 NCERT 2026-27 Exam Prep, Tests, Notes & Admin
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Class 9 NCERT, Online Tests & Notes",
                    pill = "2026–27 CBSE",
                    accent = NeonEmerald
                )
            }
            items(class9Tiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section 0: Gemini AI Tutor
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Gemini AI Study Teacher",
                    pill = "LIVE AI",
                    accent = NeonViolet
                )
            }
            items(aiTutorTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section 1: Study Tools & Academy
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Study Academy & Helping Tools",
                    pill = "${studyToolTiles.size} MODULES",
                    accent = MaterialTheme.colorScheme.primary
                )
            }
            items(studyToolTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section 2: Pro Calculators
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Pro Calculators & Solvers",
                    pill = "${calculatorTiles.size} TOOLS",
                    accent = NeonEmerald
                )
            }
            items(calculatorTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section 3: Brain & Arcade Games
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Pro Brain & Arcade Arena",
                    pill = if (restrictedArenaLocked) "AYANGAMER95 LOCKED" else "4 GAMES",
                    accent = if (restrictedArenaLocked) CrimsonAlert else CyberGold
                )
            }
            items(gameTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DashboardHeroCard(
    scholarName: String,
    studyMedium: String,
    streakDays: Int,
    examDaysLeft: Long,
    masteryPercent: Int,
    todayMinutes: Int,
    dailyGoalMinutes: Int,
    focusMinutes: Int,
    arenaXp: Long,
    recentChapters: List<Pair<com.example.data.model.Class9Subject, com.example.data.model.Class9Chapter>>,
    onToggleMedium: (String) -> Unit,
    onOpenProgressTracker: () -> Unit,
    onOpenChapterFromRecent: (String) -> Unit,
    onResumeStudy: () -> Unit,
    onOpenSecurityVault: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val cardColor = MaterialTheme.colorScheme.surfaceVariant
    val border = MaterialTheme.colorScheme.outline

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardColor,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(primary.copy(alpha = 0.55f), border))
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.tasleem_hero_banner_1795965312448),
                contentDescription = "StudyXTasleem Class 9 workspace banner",
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.24f
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                bg.copy(alpha = 0.78f),
                                surface.copy(alpha = 0.94f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.studyxtasleem_logo),
                                contentDescription = "StudyXTasleem app logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                StatusPill(text = "STUDYXTASLEEM • CLASS 9 (2026–27)", color = primary)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Learn Smart. Practice More. Score Better.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            onClick = onOpenSecurityVault,
                            shape = RoundedCornerShape(50),
                            color = NeonEmerald.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dash_vault_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Open security vault",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Vault",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Welcome, $scholarName",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "CBSE & NCERT • $studyMedium Medium",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = studyMedium == "English",
                                onClick = { onToggleMedium("English") },
                                label = { Text("EN", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = primary.copy(alpha = 0.18f),
                                    selectedLabelColor = primary
                                ),
                                modifier = Modifier.testTag("dash_medium_en")
                            )
                            FilterChip(
                                selected = studyMedium == "Hindi",
                                onClick = { onToggleMedium("Hindi") },
                                label = { Text("हिन्दी", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberGold.copy(alpha = 0.18f),
                                    selectedLabelColor = CyberGold
                                ),
                                modifier = Modifier.testTag("dash_medium_hi")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TelemetryMiniPill("Streak", "${streakDays}d 🔥", CyberGold, Modifier.weight(1f))
                        TelemetryMiniPill("Exam", "${examDaysLeft}d left", NeonViolet, Modifier.weight(1f))
                        TelemetryMiniPill("Mastery", "$masteryPercent%", NeonEmerald, Modifier.weight(1f))
                        TelemetryMiniPill("Goal", "${todayMinutes}/${dailyGoalMinutes}m", primary, Modifier.weight(1f))
                    }

                    Surface(
                        onClick = onOpenProgressTracker,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, border.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Overall Syllabus Mastery ($masteryPercent%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Focus ${focusMinutes}m • XP $arenaXp",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (masteryPercent / 100f).coerceIn(0f, 1f) },
                                color = NeonEmerald,
                                trackColor = border,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }

                    if (recentChapters.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = "Recently studied chapters",
                                    tint = primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Recently Studied Chapters",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(recentChapters, key = { it.second.id }) { (subject, chapter) ->
                                    Surface(
                                        onClick = { onOpenChapterFromRecent(subject.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = primary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, primary.copy(alpha = 0.35f)),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            text = "${Class9ExtendedSubjectsCatalog.khareShortNameFor(subject)}: Ch ${chapter.number}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = primary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onResumeStudy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dash_resume_study_btn")
                    ) {
                        Text(
                            text = if (studyMedium == "Hindi") "कक्षा 9 NCERT व सैंपल पेपर खोलें" else "Open Khare Class 9 (2026–27)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
    val cardColor = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outline

    Surface(
        onClick = tile.onClick,
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        tonalElevation = 2.dp,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(tile.accent.copy(alpha = 0.45f), borderColor.copy(alpha = 0.65f))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 124.dp)
            .minimumInteractiveComponentSize()
            .testTag(tile.id)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tile.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = tile.title,
                        tint = tile.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                StatusPill(text = tile.badge, color = tile.accent)
            }

            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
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
@Preview(showBackground = true, backgroundColor = 0xFF07090F)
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
                        Column {
                            Text(
                                text = "StudyXTasleem",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan
                            )
                            Text(
                                text = "Learn Smart. Practice More. Score Better.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.SportsEsports, contentDescription = "Arena", tint = CyberGold)
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                DashboardScreen(
                    userName = "Ayan",
                    totalFocusMinutes = 75,
                    restrictedArenaLocked = false,
                    notesState = UiState.Success(emptyList()),
                    tasksState = UiState.Success(emptyList()),
                    flashcardsState = UiState.Success(emptyList()),
                    scoresState = UiState.Success(emptyList()),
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

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 840, heightDp = 900, backgroundColor = 0xFF07090F)
@Composable
private fun TasleemDashboardExpandedPreview() {
    TasleemDashboardCompactPreview()
}
