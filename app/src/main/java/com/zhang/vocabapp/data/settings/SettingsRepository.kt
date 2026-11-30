package com.zhang.vocabapp.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Preferences the learner can change on the Settings screen. */
data class UserSettings(
    val dailyGoal: Int = 10,          // words per study session
    val difficulty: Int = 1,          // 1 = easy, 2 = medium, 3 = hard
    val soundEnabled: Boolean = true,
    val darkMode: Boolean = false
)

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun setDailyGoal(goal: Int)
    suspend fun setDifficulty(level: Int)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setDarkMode(enabled: Boolean)
}

/** Stores settings on the device with Jetpack DataStore (no account, no cloud). */
class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object Keys {
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val DIFFICULTY = intPreferencesKey("difficulty")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    private val defaults = UserSettings()

    override val settings: Flow<UserSettings> = dataStore.data.map { prefs ->
        UserSettings(
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: defaults.dailyGoal,
            difficulty = prefs[Keys.DIFFICULTY] ?: defaults.difficulty,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: defaults.soundEnabled,
            darkMode = prefs[Keys.DARK_MODE] ?: defaults.darkMode
        )
    }

    override suspend fun setDailyGoal(goal: Int) {
        dataStore.edit { it[Keys.DAILY_GOAL] = goal }
    }

    override suspend fun setDifficulty(level: Int) {
        dataStore.edit { it[Keys.DIFFICULTY] = level }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    override suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }
}