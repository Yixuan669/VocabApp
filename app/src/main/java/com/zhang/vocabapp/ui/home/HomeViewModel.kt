package com.zhang.vocabapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhang.vocabapp.data.repository.WordRepository
import com.zhang.vocabapp.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/** What the Home screen shows. */
data class HomeUiState(
    val isLoading: Boolean = true,
    val totalWords: Int = 0,
    val masteredCount: Int = 0,
    val reviewedToday: Int = 0,
    val dailyGoal: Int = 10
) {
    /** Progress towards today's goal, from 0.0 to 1.0. */
    val goalProgress: Float
        get() = if (dailyGoal <= 0) 0f else (reviewedToday.toFloat() / dailyGoal).coerceAtMost(1f)
}

class HomeViewModel(
    private val wordRepository: WordRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    init {
        // Insert the starter word list the first time the app is opened.
        viewModelScope.launch { wordRepository.seedIfEmpty() }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        wordRepository.observeAllWords(),
        settingsRepository.settings
    ) { words, settings ->
        val todayStart = startOfToday()
        HomeUiState(
            isLoading = false,
            totalWords = words.size,
            masteredCount = words.count { it.isMastered },
            reviewedToday = words.count { (it.lastReviewed ?: 0L) >= todayStart },
            dailyGoal = settings.dailyGoal
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

/** Milliseconds at 00:00 today in the phone's time zone. */
fun startOfToday(): Long =
    LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()