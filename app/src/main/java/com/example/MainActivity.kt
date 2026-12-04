package com.example

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.configureAppCheck
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOut
import com.example.data.firebase.TasleemRepository
import com.example.data.security.BiometricHelper
import com.example.data.security.SecurityPreferences
import com.example.data.security.SecuritySettings
import com.example.data.update.AppUpdateCheckState
import com.example.data.update.AppUpdateChecker
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.LaunchIntroOverlay
import com.example.ui.screens.LockScreen
import com.example.ui.screens.OnlineTestSeriesScreen
import com.example.ui.screens.ProgressTrackerScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.CyberGold
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TasleemTheme
import com.example.ui.viewmodel.AiTutorViewModel
import com.example.ui.viewmodel.TasleemViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TasleemRoot()
        }
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val navTabs = listOf(
    NavTab("Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavTab("Study", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_study"),
    NavTab("Calc", Icons.Filled.Calculate, Icons.Outlined.Calculate, "nav_calc"),
    NavTab("Tools", Icons.Filled.Build, Icons.Outlined.Build, "nav_tools"),
    NavTab("Arena", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_arena")
)

@Composable
fun TasleemRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val securityPrefs = remember(context) { SecurityPreferences(context.applicationContext) }
    val securitySettings by securityPrefs.settingsFlow.collectAsStateWithLifecycle(
        initialValue = SecuritySettings()
    )

    val hostActivity = remember(context) { BiometricHelper.findFragmentActivity(context) }

    LaunchedEffect(securitySettings.darkModeEnabled) {
        val activity = hostActivity ?: return@LaunchedEffect
        val isDark = securitySettings.darkModeEnabled
        activity.enableEdgeToEdge(
            statusBarStyle = if (isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
            navigationBarStyle = if (isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            }
        )
    }

    var showLaunchIntro by rememberSaveable { mutableStateOf(true) }
    var isAppLocked by rememberSaveable { mutableStateOf(true) }
    var arenaUnlockedInSession by rememberSaveable { mutableStateOf(false) }
    var offlineStudyMode by rememberSaveable { mutableStateOf(false) }

    val auth: FirebaseAuth? = remember(context) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            if (FirebaseApp.getApps(context).isNotEmpty()) Firebase.auth else null
        }.getOrNull()
    }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val authFlow = remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    val lifecycleOwner = LocalLifecycleOwner.current

    var backgroundedAtMs by rememberSaveable { mutableStateOf(0L) }

    DisposableEffect(lifecycleOwner, securitySettings.biometricLockEnabled, currentUser) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (securitySettings.biometricLockEnabled &&
                        currentUser != null &&
                        !isAppLocked &&
                        hostActivity?.isChangingConfigurations != true
                    ) {
                        backgroundedAtMs = SystemClock.elapsedRealtime()
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (backgroundedAtMs > 0L) {
                        val elapsed = SystemClock.elapsedRealtime() - backgroundedAtMs
                        backgroundedAtMs = 0L
                        if (elapsed > 30_000L &&
                            securitySettings.biometricLockEnabled &&
                            currentUser != null &&
                            hostActivity?.isChangingConfigurations != true
                        ) {
                            arenaUnlockedInSession = false
                            isAppLocked = true
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isAppLocked, auth) {
        if (!isAppLocked && auth != null && auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    TasleemTheme(darkTheme = securitySettings.darkModeEnabled) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isAppLocked) {
                LockScreen(
                    biometricEnabled = securitySettings.biometricLockEnabled,
                    autoTriggerBiometric = !showLaunchIntro,
                    onUnlocked = { isAppLocked = false }
                )
            } else if (currentUser == null && !offlineStudyMode) {
                AuthScreen(
                    onAuthSuccess = { offlineStudyMode = false },
                    onLockApp = { isAppLocked = true },
                    onContinueOffline = { offlineStudyMode = true }
                )
            } else {
                val activeUser = currentUser
                val isOffline = activeUser == null
                val uid = activeUser?.uid ?: "offline_local"
                key(uid) {
                    TasleemWorkspace(
                        currentUserId = uid,
                        isOfflineMode = isOffline,
                        userEmail = activeUser?.email,
                        userName = activeUser?.displayName ?: if (isOffline) "Offline Scholar" else null,
                        securitySettings = securitySettings,
                        arenaUnlockedInSession = arenaUnlockedInSession,
                        onUnlockArenaSession = { arenaUnlockedInSession = true },
                        onToggleBiometric = { enabled ->
                            scope.launch { securityPrefs.setBiometricLockEnabled(enabled) }
                        },
                        onToggleRestrictedGames = { enabled ->
                            scope.launch {
                                securityPrefs.setRestrictedGamesLockEnabled(enabled)
                                if (enabled) arenaUnlockedInSession = false
                            }
                        },
                        onToggleDarkMode = { enabled ->
                            scope.launch { securityPrefs.setDarkModeEnabled(enabled) }
                        },
                        onSelectStudyMedium = { medium ->
                            scope.launch { securityPrefs.setStudyMedium(medium) }
                        },
                        onUpdateDailyGoal = { mins ->
                            scope.launch { securityPrefs.setDailyGoalMinutes(mins) }
                        },
                        onToggleDailyReminder = { enabled ->
                            scope.launch { securityPrefs.setDailyReminder(enabled) }
                        },
                        onAddFocusMinutes = { mins ->
                            scope.launch { securityPrefs.addFocusMinutes(mins) }
                        },
                        onLockAppNow = {
                            arenaUnlockedInSession = false
                            isAppLocked = true
                        },
                        onSignOut = {
                            if (isOffline) {
                                offlineStudyMode = false
                            } else {
                                offlineStudyMode = false
                                signOut(credentialManager, scope)
                            }
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = showLaunchIntro,
                enter = EnterTransition.None,
                exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.12f, animationSpec = tween(420))
            ) {
                LaunchIntroOverlay(
                    onFinished = { showLaunchIntro = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasleemWorkspace(
    currentUserId: String,
    isOfflineMode: Boolean,
    userEmail: String?,
    userName: String?,
    securitySettings: SecuritySettings,
    arenaUnlockedInSession: Boolean,
    onUnlockArenaSession: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleRestrictedGames: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectStudyMedium: (String) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onToggleDailyReminder: (Boolean) -> Unit,
    onAddFocusMinutes: (Int) -> Unit,
    onLockAppNow: () -> Unit,
    onSignOut: () -> Unit
) {
    val viewModel: TasleemViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val repo = if (isOfflineMode) {
                    null
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    TasleemRepository(db)
                }
                TasleemViewModel(repo, currentUserId)
            }
        }
    )

    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()
    val scoresState by viewModel.gameScoresState.collectAsStateWithLifecycle()
    val classesState by viewModel.classesState.collectAsStateWithLifecycle()
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val testResultsState by viewModel.testResultsState.collectAsStateWithLifecycle()
    val adminItemsState by viewModel.adminItemsState.collectAsStateWithLifecycle()
    val adminItems = (adminItemsState as? UiState.Success)?.data.orEmpty()

    val aiViewModel: AiTutorViewModel = viewModel()
    val aiExplainState by aiViewModel.explainState.collectAsStateWithLifecycle()
    val aiChatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val aiQuizState by aiViewModel.quizState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showVault by rememberSaveable { mutableStateOf(false) }
    var showAiTutor by rememberSaveable { mutableStateOf(false) }
    var showOnlineTests by rememberSaveable { mutableStateOf(false) }
    var showProgressTracker by rememberSaveable { mutableStateOf(false) }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }

    var aiTutorSubTab by rememberSaveable { mutableIntStateOf(0) }
    var studySubTab by rememberSaveable { mutableIntStateOf(0) }
    var class9SubMode by rememberSaveable { mutableIntStateOf(3) }
    var class9SubjectId by rememberSaveable { mutableStateOf("c9_math") }
    var calcSubTab by rememberSaveable { mutableIntStateOf(0) }
    var toolsSubTab by rememberSaveable { mutableIntStateOf(0) }
    var requestedGameKey by rememberSaveable { mutableStateOf<String?>(null) }
    var aiPrefillSubject by rememberSaveable { mutableStateOf<String?>(null) }
    var aiPrefillPrompt by rememberSaveable { mutableStateOf<String?>(null) }

    val workspaceContext = LocalContext.current
    val workspaceScope = rememberCoroutineScope()
    var updateState by remember { mutableStateOf<AppUpdateCheckState>(AppUpdateCheckState.Idle) }
    var updateBannerDismissed by rememberSaveable { mutableStateOf(false) }

    fun refreshAppUpdate(manual: Boolean = false) {
        workspaceScope.launch {
            updateState = AppUpdateCheckState.Checking
            AppUpdateChecker.checkForUpdate()
                .onSuccess { info ->
                    updateState = if (info.hasUpdate) {
                        if (manual) updateBannerDismissed = false
                        AppUpdateCheckState.UpdateAvailable(info)
                    } else {
                        AppUpdateCheckState.UpToDate(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
                    }
                }
                .onFailure { err ->
                    updateState = AppUpdateCheckState.Error(err.localizedMessage ?: "Network unavailable")
                }
        }
    }

    LaunchedEffect(Unit) {
        refreshAppUpdate(manual = false)
    }

    fun clearOverlays() {
        showVault = false
        showAiTutor = false
        showOnlineTests = false
        showProgressTracker = false
        showAdminPanel = false
    }

    val anyOverlayOpen = showAiTutor || showVault || showOnlineTests || showProgressTracker || showAdminPanel

    BackHandler(enabled = anyOverlayOpen) {
        clearOverlays()
    }
    BackHandler(enabled = !anyOverlayOpen && selectedTab != 0) {
        selectedTab = 0
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val sectionLabel = when {
            showAiTutor -> "Gemini AI"
            showOnlineTests -> "Online Tests"
            showProgressTracker -> "Progress"
            showAdminPanel -> "Admin CMS"
            showVault -> "Vault"
            else -> navTabs[selectedTab].label
        }

        val primaryColor = MaterialTheme.colorScheme.primary
        val surfaceColor = MaterialTheme.colorScheme.surface
        val cardColor = MaterialTheme.colorScheme.surfaceVariant

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = surfaceColor,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        if (anyOverlayOpen) {
                            IconButton(
                                onClick = { clearOverlays() },
                                modifier = Modifier.testTag("topbar_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = primaryColor
                                )
                            }
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.studyxtasleem_logo),
                                contentDescription = "StudyXTasleem app logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "StudyXTasleem",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor,
                                    modifier = Modifier.testTag("topbar_title")
                                )
                                Text(
                                    text = "Learn Smart • ${sectionLabel.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                val next = !showAiTutor
                                clearOverlays()
                                showAiTutor = next
                            },
                            modifier = Modifier.testTag("topbar_ai_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Gemini AI Tutor",
                                tint = if (showAiTutor) CyberGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                val next = !showVault
                                clearOverlays()
                                showVault = next
                            },
                            modifier = Modifier.testTag("topbar_vault_button")
                        ) {
                            Icon(
                                imageVector = if (showVault) Icons.Filled.Shield else Icons.Outlined.Shield,
                                contentDescription = "Security Vault",
                                tint = if (showVault) NeonEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onLockAppNow,
                            modifier = Modifier.testTag("topbar_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock Tasleem",
                                tint = primaryColor
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = surfaceColor,
                        tonalElevation = 4.dp
                    ) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = !anyOverlayOpen && selectedTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    clearOverlays()
                                    selectedTab = idx
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = primaryColor,
                                    selectedTextColor = primaryColor,
                                    indicatorColor = primaryColor.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = surfaceColor) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = !anyOverlayOpen && selectedTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    clearOverlays()
                                    selectedTab = idx
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = primaryColor,
                                    selectedTextColor = primaryColor,
                                    indicatorColor = cardColor
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                        NavigationRailItem(
                            selected = showAiTutor,
                            onClick = {
                                clearOverlays()
                                showAiTutor = true
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Tutor"
                                )
                            },
                            label = { Text("AI") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CyberGold,
                                selectedTextColor = CyberGold,
                                indicatorColor = cardColor
                            ),
                            modifier = Modifier.testTag("nav_ai")
                        )
                        NavigationRailItem(
                            selected = showVault,
                            onClick = {
                                clearOverlays()
                                showVault = true
                            },
                            icon = {
                                Icon(
                                    imageVector = if (showVault) Icons.Filled.Shield else Icons.Outlined.Shield,
                                    contentDescription = "Vault"
                                )
                            },
                            label = { Text("Vault") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = NeonEmerald,
                                selectedTextColor = NeonEmerald,
                                indicatorColor = cardColor
                            ),
                            modifier = Modifier.testTag("nav_vault")
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 960.dp).fillMaxSize()) {
                        when {
                            showAiTutor -> AiTutorScreen(
                                selectedTab = aiTutorSubTab,
                                onSelectTab = { aiTutorSubTab = it },
                                explainState = aiExplainState,
                                chatMessages = aiChatMessages,
                                quizState = aiQuizState,
                                onAskTutor = aiViewModel::askTutor,
                                onClearChat = aiViewModel::clearChat,
                                onGenerateQuiz = aiViewModel::generatePracticeQuiz,
                                onSaveToNotes = viewModel::addNote,
                                studyMedium = securitySettings.studyMedium,
                                initialSubject = aiPrefillSubject,
                                initialPrompt = aiPrefillPrompt,
                                onPrefillConsumed = {
                                    aiPrefillSubject = null
                                    aiPrefillPrompt = null
                                }
                            )
                            showOnlineTests -> OnlineTestSeriesScreen(
                                studyMedium = securitySettings.studyMedium,
                                adminItems = adminItems,
                                testResultsState = testResultsState,
                                onSaveTestResult = viewModel::saveOnlineTestResult
                            )
                            showProgressTracker -> ProgressTrackerScreen(
                                progress = progress,
                                adminItems = adminItems,
                                testResultsState = testResultsState,
                                totalFocusMinutes = securitySettings.totalFocusMinutes,
                                onToggleChapterCompleted = viewModel::toggleChapterCompleted
                            )
                            showAdminPanel -> AdminPanelScreen(
                                adminItemsState = adminItemsState,
                                onSaveAdminItem = viewModel::saveAdminItem,
                                onDeleteAdminItem = viewModel::deleteAdminItem
                            )
                            showVault -> VaultScreen(
                                userEmail = userEmail,
                                userName = userName,
                                securitySettings = securitySettings,
                                progress = progress,
                                notesState = notesState,
                                tasksState = tasksState,
                                flashcardsState = flashcardsState,
                                scoresState = scoresState,
                                classesState = classesState,
                                onToggleBiometric = onToggleBiometric,
                                onToggleRestrictedGames = onToggleRestrictedGames,
                                onToggleDarkMode = onToggleDarkMode,
                                onSelectStudyMedium = { medium ->
                                    onSelectStudyMedium(medium)
                                    viewModel.syncStudyPreferences(
                                        medium = medium,
                                        dailyGoalMinutes = securitySettings.dailyGoalMinutes,
                                        examEpochDay = securitySettings.examTargetEpochDay
                                    )
                                },
                                onUpdateDailyGoal = { goal ->
                                    onUpdateDailyGoal(goal)
                                    viewModel.syncStudyPreferences(
                                        medium = securitySettings.studyMedium,
                                        dailyGoalMinutes = goal,
                                        examEpochDay = securitySettings.examTargetEpochDay
                                    )
                                },
                                onToggleDailyReminder = onToggleDailyReminder,
                                onOpenAdminPanel = {
                                    clearOverlays()
                                    showAdminPanel = true
                                },
                                onLockAppNow = onLockAppNow,
                                onSignOut = onSignOut,
                                isOfflineMode = isOfflineMode,
                                updateState = updateState,
                                onCheckForUpdate = { refreshAppUpdate(manual = true) },
                                onDownloadUpdate = { url -> AppUpdateChecker.openUpdateDownload(workspaceContext, url) }
                            )
                            else -> when (selectedTab) {
                                0 -> DashboardScreen(
                                    userName = userName,
                                    totalFocusMinutes = securitySettings.totalFocusMinutes,
                                    restrictedArenaLocked = securitySettings.restrictedGamesLockEnabled && !arenaUnlockedInSession,
                                    notesState = notesState,
                                    tasksState = tasksState,
                                    flashcardsState = flashcardsState,
                                    scoresState = scoresState,
                                    classesState = classesState,
                                    studyMedium = securitySettings.studyMedium,
                                    progress = progress,
                                    dailyGoalMinutes = securitySettings.dailyGoalMinutes,
                                    adminItems = adminItems,
                                    testResultsState = testResultsState,
                                    onToggleMedium = { medium ->
                                        onSelectStudyMedium(medium)
                                        viewModel.syncStudyPreferences(
                                            medium = medium,
                                            dailyGoalMinutes = securitySettings.dailyGoalMinutes,
                                            examEpochDay = securitySettings.examTargetEpochDay
                                        )
                                    },
                                    onOpenOnlineTests = {
                                        clearOverlays()
                                        showOnlineTests = true
                                    },
                                    onOpenProgressTracker = {
                                        clearOverlays()
                                        showProgressTracker = true
                                    },
                                    onOpenAdminPanel = {
                                        clearOverlays()
                                        showAdminPanel = true
                                    },
                                    onOpenChapterFromRecent = { subjectId ->
                                        clearOverlays()
                                        class9SubjectId = subjectId
                                        class9SubMode = 3
                                        studySubTab = 3
                                        selectedTab = 1
                                    },
                                    onOpenStudyClasses = {
                                        studySubTab = 0
                                        selectedTab = 1
                                    },
                                    onOpenStudyNotes = {
                                        studySubTab = 1
                                        selectedTab = 1
                                    },
                                    onOpenClassManager = {
                                        studySubTab = 2
                                        selectedTab = 1
                                    },
                                    onOpenClass9Ncert = { mode ->
                                        class9SubMode = mode
                                        studySubTab = 3
                                        selectedTab = 1
                                    },
                                    onOpenKhareSubject = { subjectId, mode ->
                                        class9SubjectId = subjectId
                                        class9SubMode = mode
                                        studySubTab = 3
                                        selectedTab = 1
                                    },
                                    onOpenCalculator = { sub ->
                                        calcSubTab = sub
                                        selectedTab = 2
                                    },
                                    onOpenTool = { sub ->
                                        toolsSubTab = sub
                                        selectedTab = 3
                                    },
                                    onOpenGame = { gameKey ->
                                        requestedGameKey = gameKey
                                        selectedTab = 4
                                    },
                                    onOpenVault = {
                                        clearOverlays()
                                        showVault = true
                                    },
                                    onOpenAiTutor = { sub ->
                                        clearOverlays()
                                        aiTutorSubTab = sub
                                        showAiTutor = true
                                    },
                                    availableUpdate = if (updateBannerDismissed) null else (updateState as? AppUpdateCheckState.UpdateAvailable)?.info,
                                    onDownloadUpdate = { url -> AppUpdateChecker.openUpdateDownload(workspaceContext, url) },
                                    onDismissUpdate = { updateBannerDismissed = true }
                                )
                                1 -> StudyHubScreen(
                                    selectedTab = studySubTab,
                                    onSelectTab = { studySubTab = it },
                                    class9SubMode = class9SubMode,
                                    onSelectClass9SubMode = { class9SubMode = it },
                                    selectedKhareSubjectId = class9SubjectId,
                                    onSelectKhareSubjectId = { class9SubjectId = it },
                                    studyMedium = securitySettings.studyMedium,
                                    progress = progress,
                                    adminItems = adminItems,
                                    notesState = notesState,
                                    classesState = classesState,
                                    onAddNote = viewModel::addNote,
                                    onTogglePin = viewModel::toggleNotePinned,
                                    onDeleteNote = viewModel::deleteNote,
                                    onAddCourseClass = viewModel::addCourseClass,
                                    onUpdateCourseClass = viewModel::updateCourseClass,
                                    onDeleteCourseClass = viewModel::deleteCourseClass,
                                    onToggleChapterCompleted = viewModel::toggleChapterCompleted,
                                    onRecordRecentChapter = viewModel::recordRecentChapter,
                                    onToggleQuestionBookmark = viewModel::toggleQuestionBookmark,
                                    onMarkChapterOffline = viewModel::markChapterOffline,
                                    onQuizScore = viewModel::recordScore,
                                    onQuickNavigate = { target -> selectedTab = target },
                                    onAskAiFromClass9 = { subject, prompt ->
                                        aiPrefillSubject = subject
                                        aiPrefillPrompt = prompt
                                        aiTutorSubTab = 0
                                        clearOverlays()
                                        showAiTutor = true
                                    }
                                )
                                2 -> CalculatorsScreen(
                                    selectedTab = calcSubTab,
                                    onSelectTab = { calcSubTab = it }
                                )
                                3 -> ToolsScreen(
                                    selectedTab = toolsSubTab,
                                    onSelectTab = { toolsSubTab = it },
                                    tasksState = tasksState,
                                    flashcardsState = flashcardsState,
                                    totalFocusMinutes = securitySettings.totalFocusMinutes,
                                    onAddFocusMinutes = { mins ->
                                        onAddFocusMinutes(mins)
                                        viewModel.syncStudyPreferences(
                                            medium = securitySettings.studyMedium,
                                            dailyGoalMinutes = securitySettings.dailyGoalMinutes,
                                            examEpochDay = securitySettings.examTargetEpochDay,
                                            addedFocusMinutes = mins
                                        )
                                    },
                                    onAddTask = viewModel::addTask,
                                    onToggleTask = viewModel::toggleTask,
                                    onDeleteTask = viewModel::deleteTask,
                                    onAddFlashcard = viewModel::addFlashcard,
                                    onToggleFlashcardMastered = viewModel::toggleFlashcardMastered,
                                    onDeleteFlashcard = viewModel::deleteFlashcard
                                )
                                4 -> GamesScreen(
                                    restrictedLockEnabled = securitySettings.restrictedGamesLockEnabled,
                                    arenaUnlockedInSession = arenaUnlockedInSession,
                                    onUnlockArenaSession = onUnlockArenaSession,
                                    scoresState = scoresState,
                                    onRecordScore = viewModel::recordScore,
                                    initialGameKey = requestedGameKey,
                                    onInitialGameConsumed = { requestedGameKey = null }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
