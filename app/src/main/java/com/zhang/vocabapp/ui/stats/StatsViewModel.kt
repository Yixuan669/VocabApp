package com.zhang.vocabapp.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhang.vocabapp.data.local.QuizResultEntity
import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.data.repository.WordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val totalWords: Int = 0,
    val masteredCount: Int = 0,
    val learningCount: Int = 0,
    val accuracyPercent: Int = 0,
    val quizzesTaken: Int = 0,
    val recentResults: List<QuizResultEntity> = emptyList(),
    val hardestWords: List<WordEntity> = emptyList()
)

class StatsViewModel(wordRepository: WordRepository) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        wordRepository.observeAllWords(),
        wordRepository.observeQuizResults()
    ) { words, results ->
        calculateStats(words, results)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())
}

/** Pure function that turns raw data into numbers for the Stats screen. */
fun calculateStats(words: List<WordEntity>, results: List<QuizResultEntity>): StatsUiState {
    val correct = words.sumOf { it.timesCorrect }
    val answered = correct + words.sumOf { it.timesWrong }
    return StatsUiState(
        totalWords = words.size,
        masteredCount = words.count { it.isMastered },
        learningCount = words.count { !it.isMastered && it.lastReviewed != null },
        accuracyPercent = if (answered == 0) 0 else correct * 100 / answered,
        quizzesTaken = results.size,
        recentResults = results.take(7),
        hardestWords = words.filter { it.timesWrong > 0 }
            .sortedByDescending { it.timesWrong }
            .take(5)
    )
}