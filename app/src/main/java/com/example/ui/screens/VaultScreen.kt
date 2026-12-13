package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.SystemUpdate
import com.example.BuildConfig
import com.example.data.model.CourseClass
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudentProgress
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.security.SecuritySettings
import com.example.data.update.AppUpdateCheckState
import com.example.data.update.AppUpdateChecker
import com.example.notifications.StudyReminderScheduler
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.viewmodel.UiState

@Composable
fun VaultScreen(
    userEmail: String?,
    userName: String?,
    securitySettings: SecuritySettings,
    progress: StudentProgress = StudentProgress(),
    notesState: UiState<List<StudyNote>>,
    tasksState: UiState<List<StudyTask>>,
    flashcardsState: UiState<List<Flashcard>>,
    scoresState: UiState<List<GameScore>>,
    classesState: UiState<List<CourseClass>> = UiState.Success(emptyList()),
    onToggleBiometric: (Boolean) -> Unit,
    onToggleRestrictedGames: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit = {},
    onSelectStudyMedium: (String) -> Unit = {},
    onSelectAppLanguage: (String) -> Unit = {},
    onToggleSimpleMode: (Boolean) -> Unit = {},
    onUpdateDailyGoal: (Int) -> Unit = {},
    onToggleDailyReminder: (Boolean) -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onOpenProgressTracker: () -> Unit = {},
    onLockAppNow: () -> Unit,
    onSignOut: () -> Unit,
    isOfflineMode: Boolean = false,
    updateState: AppUpdateCheckState = AppUpdateCheckState.Idle,
    onCheckForUpdate: () -> Unit = {},
    onDownloadUpdate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val notesCount = (notesState as? UiState.Success)?.data?.size ?: 0
    val tasksCount = (tasksState as? UiState.Success)?.data?.size ?: 0
    val cardsCount = (flashcardsState as? UiState.Success)?.data?.size ?: 0
    val classesCount = (classesState as? UiState.Success)?.data?.size ?: 0
    val totalBestScore = (scoresState as? UiState.Success)?.data?.sumOf { it.highScore } ?: 0L

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            StudyReminderScheduler.scheduleDailyReminder(
                context,
                securitySettings.reminderHour,
                securitySettings.reminderMinute
            )
            onToggleDailyReminder(true)
            Toast.makeText(context, "Daily 6:00 PM study reminder scheduled", Toast.LENGTH_SHORT).show()
        } else {
            onToggleDailyReminder(false)
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TasleemGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(userName?.ifBlank { "Student" } ?: "Student", style = MaterialTheme.typography.titleLarge)
                        Text(
                            userEmail ?: if (isOfflineMode) "Offline Mode" else "Signed in",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("Class 9 • ${securitySettings.studyMedium} Medium", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    StatusPill("${progress.streakDays}d Streak", NeonEmerald)
                }
            }
        }

        item {
            TasleemGlassCard {
                Text("My Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatBadge("Chapters", "${progress.completedChapterIds.size}", NeonEmerald)
                    StatBadge("Saved Qs", "${progress.bookmarkedQuestionIds.size}", MaterialTheme.colorScheme.primary)
                    StatBadge("Notes", "$notesCount", MaterialTheme.colorScheme.primary)
                    StatBadge("Classes", "$classesCount", MaterialTheme.colorScheme.primary)
                    StatBadge("Tasks", "$tasksCount", NeonEmerald)
                }
            }
        }

        item {
            TasleemGlassCard(accentColor = NeonViolet) {
                val localizedStrings = com.example.util.AppStrings.forLanguage(securitySettings.appLanguage)
                Text(localizedStrings.settingsTitle, style = MaterialTheme.typography.titleMedium, color = NeonViolet, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))

                // Simple vs Advanced Mode selector
                Text(localizedStrings.interfaceModeLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    if (securitySettings.simpleModeEnabled) {
                        "Simple Mode: Clean, large buttons with essential study features"
                    } else {
                        "Advanced Mode: Full AI tools, analytics, calculators & brain arena"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = securitySettings.simpleModeEnabled,
                        onClick = { onToggleSimpleMode(true) },
                        label = { Text(localizedStrings.simpleMode) },
                        modifier = Modifier.weight(1f).testTag("settings_mode_simple"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonEmerald.copy(alpha = 0.2f),
                            selectedLabelColor = NeonEmerald
                        )
                    )
                    FilterChip(
                        selected = !securitySettings.simpleModeEnabled,
                        onClick = { onToggleSimpleMode(false) },
                        label = { Text(localizedStrings.advancedMode) },
                        modifier = Modifier.weight(1f).testTag("settings_mode_advanced"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonViolet.copy(alpha = 0.2f),
                            selectedLabelColor = NeonViolet
                        )
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = NeonViolet)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(localizedStrings.darkModeLabel, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (securitySettings.darkModeEnabled) "Simple Dark Slate theme active" else "Clean White & Light Blue theme active",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = securitySettings.darkModeEnabled,
                        onCheckedChange = onToggleDarkMode,
                        modifier = Modifier.testTag("settings_dark_mode_switch")
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = ElectricCyan)
                    Spacer(Modifier.width(8.dp))
                    Text(localizedStrings.appLanguageLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(com.example.util.AppLanguage.all) { lang ->
                        FilterChip(
                            selected = securitySettings.appLanguage == lang,
                            onClick = {
                                onSelectAppLanguage(lang)
                                onSelectStudyMedium(com.example.util.AppLanguage.toStudyMedium(lang))
                            },
                            label = { Text(lang) },
                            modifier = Modifier.testTag("settings_medium_$lang"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(localizedStrings.dailyGoalLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(30, 45, 60, 90, 120)) { goal ->
                        FilterChip(
                            selected = securitySettings.dailyGoalMinutes == goal,
                            onClick = { onUpdateDailyGoal(goal) },
                            label = { Text("${goal}m/day") }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = CyberGold)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Daily Study Reminder (6:00 PM)", style = MaterialTheme.typography.bodyLarge)
                        Text("Notification alert for daily streak & goal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = securitySettings.dailyReminderEnabled,
                        onCheckedChange = { enable ->
                            if (!enable) {
                                StudyReminderScheduler.cancelDailyReminder(context)
                                onToggleDailyReminder(false)
                            } else {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        StudyReminderScheduler.scheduleDailyReminder(context, securitySettings.reminderHour, securitySettings.reminderMinute)
                                        onToggleDailyReminder(true)
                                        Toast.makeText(context, "Daily 6:00 PM study reminder enabled", Toast.LENGTH_SHORT).show()
                                    } else {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    StudyReminderScheduler.scheduleDailyReminder(context, securitySettings.reminderHour, securitySettings.reminderMinute)
                                    onToggleDailyReminder(true)
                                    Toast.makeText(context, "Daily 6:00 PM study reminder enabled", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.testTag("settings_reminder_switch")
                    )
                }
            }
        }

        item {
            TasleemGlassCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Teacher / Admin Panel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Add or edit subjects, notes, papers and quizzes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onOpenAdminPanel,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_admin_panel_btn")
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open Teacher Panel")
                }
            }
        }

        item {
            TasleemGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "App Updates",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Version: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val statusLabel = when (updateState) {
                    AppUpdateCheckState.Idle -> "Check if a newer app update is available."
                    AppUpdateCheckState.Checking -> "Checking for updates..."
                    is AppUpdateCheckState.UpToDate -> "You are using the latest version (v${updateState.currentVersionName})."
                    is AppUpdateCheckState.UpdateAvailable -> "New update ready: v${updateState.info.versionName}"
                    is AppUpdateCheckState.Error -> "Could not check right now."
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (updateState is AppUpdateCheckState.UpdateAvailable) NeonEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCheckForUpdate,
                        enabled = updateState !is AppUpdateCheckState.Checking,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("vault_check_update_btn")
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (updateState is AppUpdateCheckState.Checking) "Checking..." else "Check Update")
                    }
                    val targetUrl = (updateState as? AppUpdateCheckState.UpdateAvailable)?.info?.apkUrl
                        ?: AppUpdateChecker.DEFAULT_APK_URL
                    Button(
                        onClick = { onDownloadUpdate(targetUrl) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("vault_download_update_btn")
                    ) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download APK", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            TasleemGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("App Lock & Privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Lock App on Open", style = MaterialTheme.typography.bodyLarge)
                        Text("Ask fingerprint or access key when opening app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = securitySettings.biometricLockEnabled,
                        onCheckedChange = onToggleBiometric
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Lock Games Section", style = MaterialTheme.typography.bodyLarge)
                        Text("Require key before opening games ($cardsCount cards, $totalBestScore pts)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = securitySettings.restrictedGamesLockEnabled,
                        onCheckedChange = onToggleRestrictedGames,
                        modifier = Modifier.testTag("restricted_games_switch")
                    )
                }

                Spacer(Modifier.height(10.dp))
                StatusPill("Default Key: Ayangamer95", MaterialTheme.colorScheme.primary)
            }
        }

        item {
            Button(
                onClick = onLockAppNow,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("vault_lock_now_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Lock App Now")
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("vault_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isOfflineMode) "Exit Offline Mode" else "Sign Out",
                    color = CrimsonAlert
                )
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
