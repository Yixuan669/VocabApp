package com.zhang.vocabapp

import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.ui.study.StudyViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StudyViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val words = listOf(
        WordEntity(word = "apple", level = 1, definition = "A round fruit"),
        WordEntity(word = "river", level = 1, definition = "A natural stream of water"),
        WordEntity(word = "house", level = 1, definition = "A building where people live"),
        WordEntity(word = "ocean", level = 1, definition = "A very large area of sea")
    )

    private fun createViewModel(
        repository: FakeWordRepository = FakeWordRepository(words)
    ) = StudyViewModel(repository, FakeSettingsRepository())

    @Test
    fun startSession_loadsQuestionsWithFourOptionsEach() {
        val state = createViewModel().uiState.value
        assertFalse(state.isLoading)
        assertEquals(4, state.questions.size)
        state.questions.forEach { question ->
            assertEquals(4, question.options.size)
            assertTrue(question.word.word in question.options)
        }
    }

    @Test
    fun selectCorrectAnswer_increasesScore() {
        val viewModel = createViewModel()
        val correct = viewModel.uiState.value.currentQuestion!!.word.word

        viewModel.selectAnswer(correct)

        assertEquals(1, viewModel.uiState.value.score)
        assertTrue(viewModel.uiState.value.isAnswered)
    }

    @Test
    fun selectWrongAnswer_doesNotIncreaseScore() {
        val viewModel = createViewModel()
        val question = viewModel.uiState.value.currentQuestion!!
        val wrong = question.options.first { it != question.word.word }

        viewModel.selectAnswer(wrong)

        assertEquals(0, viewModel.uiState.value.score)
    }

    @Test
    fun answeringTwice_onlyCountsFirstAnswer() {
        val viewModel = createViewModel()
        val question = viewModel.uiState.value.currentQuestion!!
        val wrong = question.options.first { it != question.word.word }

        viewModel.selectAnswer(wrong)
        viewModel.selectAnswer(question.word.word)

        assertEquals(0, viewModel.uiState.value.score)
        assertEquals(wrong, viewModel.uiState.value.selectedAnswer)
    }

    @Test
    fun finishingAllQuestions_savesQuizResult() {
        val repository = FakeWordRepository(words)
        val viewModel = createViewModel(repository)

        repeat(viewModel.uiState.value.questions.size) {
            viewModel.selectAnswer(viewModel.uiState.value.currentQuestion!!.word.word)
            viewModel.nextQuestion()
        }

        assertTrue(viewModel.uiState.value.isFinished)
        val saved = repository.results.value.single()
        assertEquals(4, saved.correctCount)
        assertEquals(4, saved.totalCount)
    }

    @Test
    fun noDefinitionsAvailable_showsInternetError() {
        val offlineWords = words.map { it.copy(definition = null) }
        val state = createViewModel(FakeWordRepository(offlineWords)).uiState.value

        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("internet"))
    }

    @Test
    fun allWordsMastered_showsMasteredMessage() {
        val masteredWords = words.map { it.copy(isMastered = true) }
        val state = createViewModel(FakeWordRepository(masteredWords)).uiState.value

        assertTrue(state.errorMessage!!.contains("mastered"))
    }
}