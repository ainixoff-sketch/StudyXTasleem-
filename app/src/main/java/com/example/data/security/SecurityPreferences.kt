package com.example.data.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.AppLanguage
import com.example.util.DateCompat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tasleemDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasleem_security_prefs")

data class SecuritySettings(
    val biometricLockEnabled: Boolean = true,
    val restrictedGamesLockEnabled: Boolean = false,
    val totalFocusMinutes: Int = 0,
    val darkModeEnabled: Boolean = false,
    val studyMedium: String = "English",
    val appLanguage: String = AppLanguage.ENGLISH,
    val simpleModeEnabled: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val dailyReminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val dailyGoalMinutes: Int = 45,
    val examTargetEpochDay: Long = DateCompat.epochDayPlusDays(75)
)

class SecurityPreferences(private val context: Context) {

    companion object {
        const val RESTRICTED_ACCESS_KEY = "Ayangamer95"
        private val KEY_BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock_enabled")
        private val KEY_RESTRICTED_GAMES = booleanPreferencesKey("restricted_games_lock")
        private val KEY_FOCUS_MINUTES = intPreferencesKey("total_focus_minutes")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
        private val KEY_STUDY_MEDIUM = stringPreferencesKey("study_medium")
        private val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")
        private val KEY_SIMPLE_MODE = booleanPreferencesKey("simple_mode_enabled")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        private val KEY_DAILY_REMINDER = booleanPreferencesKey("daily_reminder_enabled")
        private val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        private val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        private val KEY_DAILY_GOAL = intPreferencesKey("daily_goal_minutes")
        private val KEY_EXAM_EPOCH_DAY = longPreferencesKey("exam_target_epoch_day")

        fun verifyAccessKey(input: String): Boolean {
            return input.trim() == RESTRICTED_ACCESS_KEY
        }
    }

    val settingsFlow: Flow<SecuritySettings> = context.tasleemDataStore.data.map { prefs ->
        val defaultExamDay = DateCompat.epochDayPlusDays(75)
        val medium = prefs[KEY_STUDY_MEDIUM]?.takeIf { it == "English" || it == "Hindi" } ?: "English"
        val language = AppLanguage.normalize(prefs[KEY_APP_LANGUAGE] ?: medium)
        SecuritySettings(
            biometricLockEnabled = prefs[KEY_BIOMETRIC_LOCK] ?: true,
            restrictedGamesLockEnabled = prefs[KEY_RESTRICTED_GAMES] ?: false,
            totalFocusMinutes = prefs[KEY_FOCUS_MINUTES] ?: 0,
            darkModeEnabled = prefs[KEY_DARK_MODE] ?: false,
            studyMedium = medium,
            appLanguage = language,
            simpleModeEnabled = prefs[KEY_SIMPLE_MODE] ?: false,
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            dailyReminderEnabled = prefs[KEY_DAILY_REMINDER] ?: false,
            reminderHour = prefs[KEY_REMINDER_HOUR] ?: 18,
            reminderMinute = prefs[KEY_REMINDER_MINUTE] ?: 0,
            dailyGoalMinutes = (prefs[KEY_DAILY_GOAL] ?: 45).coerceIn(10, 300),
            examTargetEpochDay = prefs[KEY_EXAM_EPOCH_DAY] ?: defaultExamDay
        )
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_BIOMETRIC_LOCK] = enabled
        }
    }

    suspend fun setRestrictedGamesLockEnabled(enabled: Boolean) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_RESTRICTED_GAMES] = enabled
        }
    }

    suspend fun addFocusMinutes(minutes: Int) {
        if (minutes <= 0) return
        context.tasleemDataStore.edit { prefs ->
            val current = prefs[KEY_FOCUS_MINUTES] ?: 0
            prefs[KEY_FOCUS_MINUTES] = current + minutes
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = enabled
        }
    }

    suspend fun setStudyMedium(medium: String) {
        val safeMedium = if (medium == "Hindi") "Hindi" else "English"
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_STUDY_MEDIUM] = safeMedium
            val currentLang = prefs[KEY_APP_LANGUAGE]
            if (currentLang != AppLanguage.BILINGUAL) {
                prefs[KEY_APP_LANGUAGE] = safeMedium
            }
        }
    }

    suspend fun setAppLanguage(language: String) {
        val normalized = AppLanguage.normalize(language)
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = normalized
            prefs[KEY_STUDY_MEDIUM] = AppLanguage.toStudyMedium(normalized)
        }
    }

    suspend fun setSimpleModeEnabled(enabled: Boolean) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_SIMPLE_MODE] = enabled
        }
    }

    suspend fun completeOnboarding(language: String, simpleMode: Boolean) {
        val normalized = AppLanguage.normalize(language)
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = normalized
            prefs[KEY_STUDY_MEDIUM] = AppLanguage.toStudyMedium(normalized)
            prefs[KEY_SIMPLE_MODE] = simpleMode
            prefs[KEY_ONBOARDING_DONE] = true
        }
    }

    suspend fun setDailyReminder(enabled: Boolean, hour: Int = 18, minute: Int = 0) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_DAILY_REMINDER] = enabled
            prefs[KEY_REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[KEY_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_DAILY_GOAL] = minutes.coerceIn(10, 300)
        }
    }

    suspend fun setExamTargetEpochDay(epochDay: Long) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_EXAM_EPOCH_DAY] = epochDay
        }
    }
}
