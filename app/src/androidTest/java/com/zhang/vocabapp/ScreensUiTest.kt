package com.zhang.vocabapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.data.settings.UserSettings
import com.zhang.vocabapp.ui.home.HomeContent
import com.zhang.vocabapp.ui.home.HomeUiState
import com.zhang.vocabapp.ui.settings.SettingsContent
import com.zhang.vocabapp.ui.study.QuizQuestion
import com.zhang.vocabapp.ui.study.StudyContent
import com.zhang.vocabapp.ui.study.StudyUiState
import com.zhang.vocabapp.ui.theme.VocabAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** GUI tests for the screen composables, using fixed UI states. */
class ScreensUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val question = QuizQuestion(
        word = WordEntity(word = "apple", level = 1, definition = "A round fruit", example = "I ate an apple."),
        options = listOf("river", "apple", "house", "ocean")
    )

    @Test
    fun homeContent_startButton_callsCallback() {
        var clicked = false
        composeTestRule.setContent {
            VocabAppTheme {
                HomeContent(
                    uiState = HomeUiState(isLoading = false, totalWords = 45),
                    onStartStudy = { clicked = true },
                    onOpenStats = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Start studying").performClick()

        assertTrue(clicked)
    }

    @Test
    fun studyContent_showsDefinitionAndOptions() {
        composeTestRule.setContent {
            VocabAppTheme {
                StudyContent(StudyUiState(isLoading = false, questions = listOf(question)), {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText("A round fruit").assertIsDisplayed()
        composeTestRule.onNodeWithText("river").assertIsDisplayed()
    }

    @Test
    fun studyContent_clickingOption_sendsSelectedAnswer() {
        var selected: String? = null
        composeTestRule.setContent {
            VocabAppTheme {
                StudyContent(
                    uiState = StudyUiState(isLoading = false, questions = listOf(question)),
                    onSelectAnswer = { selected = it },
                    onNext = {},
                    onRestart = {},
                    onBackToHome = {}
                )
            }
        }

        composeTestRule.onNodeWithText("apple").performClick()

        assertEquals("apple", selected)
    }

    @Test
    fun studyContent_afterCorrectAnswer_showsFeedback() {
        composeTestRule.setContent {
            VocabAppTheme {
                StudyContent(
                    StudyUiState(isLoading = false, questions = listOf(question), selectedAnswer = "apple", score = 1),
                    {}, {}, {}, {}
                )
            }
        }

        composeTestRule.onNodeWithText("Correct! Well done.").assertExists()
        composeTestRule.onNodeWithText("See results").assertExists()
    }

    @Test
    fun settingsContent_resetButton_opensConfirmDialog() {
        composeTestRule.setContent {
            VocabAppTheme {
                SettingsContent(UserSettings(), {}, {}, {}, {}, {})
            }
        }

        composeTestRule.onNodeWithText("Reset all progress").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Reset all progress?").assertIsDisplayed()
    }
}