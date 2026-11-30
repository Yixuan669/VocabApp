package com.zhang.vocabapp.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhang.vocabapp.data.repository.WordRepository
import com.zhang.vocabapp.data.settings.SettingsRepository
import com.zhang.vocabapp.data.settings.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val wordRepository: WordRepository
) : ViewModel() {

    val uiState: StateFlow<UserSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch { settingsRepository.setDailyGoal(goal) }
    }

    fun setDifficulty(level: Int) {
        viewModelScope.launch { settingsRepository.setDifficulty(level) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkMode(enabled) }
    }

    /** Deletes all learning progress and quiz history from the device. */
    fun resetProgress() {
        viewModelScope.launch { wordRepository.resetAllProgress() }
    }
}