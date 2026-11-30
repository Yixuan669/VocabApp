package com.zhang.vocabapp.ui.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.data.repository.WordRepository
import com.zhang.vocabapp.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One quiz question: show the definition, pick the right word. */
data class QuizQuestion(
    val word: WordEntity,
    val options: List<String>
)

data class StudyUiState(
    val isLoading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: String? = null,
    val score: Int = 0,
    val isFinished: Boolean = false,
    val soundEnabled: Boolean = true,
    val errorMessage: String? = null
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val isAnswered: Boolean get() = selectedAnswer != null
}

class StudyViewModel(
    private val wordRepository: WordRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyUiState())
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    init {
        startSession()
    }

    /** Loads a new set of words based on the learner's settings. */
    fun startSession() {
        viewModelScope.launch {
            _uiState.value = StudyUiState(isLoading = true)
            wordRepository.seedIfEmpty()
            val settings = settingsRepository.settings.first()

            val studyWords = wordRepository.getStudyWords(settings.difficulty, settings.dailyGoal)
            val wordsWithDetails = studyWords.filter { it.definition != null }

            val error = when {
                studyWords.isEmpty() ->
                    "You have mastered every word at this level. Try a harder level in Settings!"
                wordsWithDetails.isEmpty() ->
                    "Couldn't load word definitions. Please check your internet connection and try again."
                else -> null
            }
            if (error != null) {
                _uiState.value = StudyUiState(
                    isLoading = false,
                    soundEnabled = settings.soundEnabled,
                    errorMessage = error
                )
                return@launch
            }

            val questions = wordsWithDetails.map { word ->
                QuizQuestion(
                    word = word,
                    options = buildOptions(word.word, wordRepository.getWrongOptions(word.word, 3))
                )
            }
            _uiState.value = StudyUiState(
                isLoading = false,
                questions = questions,
                soundEnabled = settings.soundEnabled
            )
        }
    }

    fun selectAnswer(answer: String) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswered) return

        val isCorrect = answer == question.word.word
        _uiState.update {
            it.copy(selectedAnswer = answer, score = if (isCorrect) it.score + 1 else it.score)
        }
        viewModelScope.launch { wordRepository.recordAnswer(question.word, isCorrect) }
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (state.currentIndex + 1 >= state.questions.size) {
            _uiState.update { it.copy(isFinished = true) }
            viewModelScope.launch {
                wordRepository.saveQuizResult(state.score, state.questions.size)
            }
        } else {
            _uiState.update { it.copy(currentIndex = it.currentIndex + 1, selectedAnswer = null) }
        }
    }
}

/** Mixes the correct word with up to 3 wrong words in random order. */
fun buildOptions(correct: String, wrong: List<String>): List<String> =
    (wrong.filter { it != correct }.distinct().take(3) + correct).shuffled()