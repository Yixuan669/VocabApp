package com.zhang.vocabapp

import com.zhang.vocabapp.data.local.QuizResultEntity
import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.data.repository.WordRepository
import com.zhang.vocabapp.data.repository.withAnswer
import com.zhang.vocabapp.data.settings.SettingsRepository
import com.zhang.vocabapp.data.settings.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory WordRepository used in tests instead of Room + network. */
class FakeWordRepository(initialWords: List<WordEntity> = emptyList()) : WordRepository {

    val words = MutableStateFlow(initialWords)
    val results = MutableStateFlow<List<QuizResultEntity>>(emptyList())

    override fun observeAllWords(): Flow<List<WordEntity>> = words

    override fun observeMasteredCount(): Flow<Int> = words.map { list -> list.count { it.isMastered } }

    override fun observeQuizResults(): Flow<List<QuizResultEntity>> = results

    override suspend fun seedIfEmpty() = Unit

    override suspend fun getStudyWords(maxLevel: Int, limit: Int): List<WordEntity> =
        words.value.filter { it.level <= maxLevel && !it.isMastered }.take(limit)

    override suspend fun getWrongOptions(word: String, count: Int): List<String> =
        words.value.map { it.word }.filter { it != word }.take(count)

    override suspend fun recordAnswer(word: WordEntity, isCorrect: Boolean) {
        words.update { list ->
            list.map { if (it.word == word.word) it.withAnswer(isCorrect, now = 0L) else it }
        }
    }

    override suspend fun saveQuizResult(correctCount: Int, totalCount: Int) {
        results.update {
            it + QuizResultEntity(timestamp = 0L, correctCount = correctCount, totalCount = totalCount)
        }
    }

    override suspend fun resetAllProgress() {
        words.update { list -> list.map { it.copy(timesCorrect = 0, timesWrong = 0, isMastered = false) } }
        results.value = emptyList()
    }
}

/** In-memory SettingsRepository used in tests instead of DataStore. */
class FakeSettingsRepository(initial: UserSettings = UserSettings()) : SettingsRepository {

    private val state = MutableStateFlow(initial)

    override val settings: Flow<UserSettings> = state

    override suspend fun setDailyGoal(goal: Int) = state.update { it.copy(dailyGoal = goal) }

    override suspend fun setDifficulty(level: Int) = state.update { it.copy(difficulty = level) }

    override suspend fun setSoundEnabled(enabled: Boolean) = state.update { it.copy(soundEnabled = enabled) }

    override suspend fun setDarkMode(enabled: Boolean) = state.update { it.copy(darkMode = enabled) }
}