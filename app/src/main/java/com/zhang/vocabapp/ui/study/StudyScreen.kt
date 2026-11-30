package com.zhang.vocabapp.ui.study

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhang.vocabapp.data.local.WordEntity
import com.zhang.vocabapp.di.AppViewModelProvider

@Composable
fun StudyScreen(
    onBackToHome: () -> Unit,
    viewModel: StudyViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    AnswerSoundEffect(uiState)
    StudyContent(
        uiState = uiState,
        onSelectAnswer = viewModel::selectAnswer,
        onNext = viewModel::nextQuestion,
        onRestart = viewModel::startSession,
        onBackToHome = onBackToHome
    )
}

/** Plays a short beep after each answer, only if sound is turned on in Settings. */
@Composable
private fun AnswerSoundEffect(uiState: StudyUiState) {
    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 60) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { toneGenerator?.release() }
    }
    LaunchedEffect(uiState.selectedAnswer) {
        val question = uiState.currentQuestion
        val answer = uiState.selectedAnswer
        if (uiState.soundEnabled && question != null && answer != null) {
            val tone = if (answer == question.word.word) {
                ToneGenerator.TONE_PROP_ACK
            } else {
                ToneGenerator.TONE_PROP_NACK
            }
            toneGenerator?.startTone(tone, 150)
        }
    }
}

@Composable
fun StudyContent(
    uiState: StudyUiState,
    onSelectAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = uiState.currentQuestion
    when {
        uiState.isLoading -> CenteredColumn(modifier) {
            CircularProgressIndicator()
            Text("Loading words…")
        }

        uiState.errorMessage != null -> CenteredColumn(modifier) {
            Text(uiState.errorMessage, textAlign = TextAlign.Center)
            Button(onClick = onRestart) { Text("Try again") }
        }

        uiState.isFinished -> CenteredColumn(modifier) {
            Text("Session complete! 🎉", style = MaterialTheme.typography.headlineMedium)
            Text(
                "You got ${uiState.score} out of ${uiState.questions.size} right.",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Every word you review helps — mistakes are part of learning.",
                textAlign = TextAlign.Center
            )
            Button(onClick = onRestart, modifier = Modifier.fillMaxWidth()) { Text("Study again") }
            OutlinedButton(onClick = onBackToHome, modifier = Modifier.fillMaxWidth()) {
                Text("Back to home")
            }
        }

        question != null -> QuestionView(uiState, question, onSelectAnswer, onNext, modifier)
    }
}

@Composable
private fun CenteredColumn(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
private fun QuestionView(
    uiState: StudyUiState,
    question: QuizQuestion,
    onSelectAnswer: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier
) {
    val correctWord = question.word.word
    val isLastQuestion = uiState.currentIndex == uiState.questions.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Question ${uiState.currentIndex + 1} of ${uiState.questions.size}",
            style = MaterialTheme.typography.labelLarge
        )
        LinearProgressIndicator(
            progress = { (uiState.currentIndex + 1f) / uiState.questions.size },
            modifier = Modifier.fillMaxWidth()
        )

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Which word matches this meaning?", style = MaterialTheme.typography.labelLarge)
                question.word.partOfSpeech?.let {
                    Text(it, fontStyle = FontStyle.Italic)
                }
                Text(question.word.definition.orEmpty(), style = MaterialTheme.typography.titleLarge)
            }
        }

        question.options.forEach { option ->
            AnswerButton(
                text = option,
                isAnswered = uiState.isAnswered,
                isCorrect = option == correctWord,
                isSelected = option == uiState.selectedAnswer,
                onClick = { onSelectAnswer(option) }
            )
        }

        if (uiState.isAnswered) {
            FeedbackCard(question.word, wasCorrect = uiState.selectedAnswer == correctWord)
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text(if (isLastQuestion) "See results" else "Next word")
            }
        }
    }
}

@Composable
private fun AnswerButton(
    text: String,
    isAnswered: Boolean,
    isCorrect: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = when {
        isAnswered && isCorrect -> ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        isAnswered && isSelected -> ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
        else -> ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
    // Show ✓ / ✗ as well as colours, so feedback does not rely on colour alone (accessibility).
    val label = when {
        isAnswered && isCorrect -> "✓  $text"
        isAnswered && isSelected -> "✗  $text"
        else -> text
    }
    OutlinedButton(
        onClick = { if (!isAnswered) onClick() },
        colors = colors,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun FeedbackCard(word: WordEntity, wasCorrect: Boolean) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (wasCorrect) "Correct! Well done." else "Not quite — keep going!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                listOfNotNull(word.word, word.phonetic).joinToString("   "),
                style = MaterialTheme.typography.titleLarge
            )
            word.example?.let {
                Text("Example: \"$it\"", fontStyle = FontStyle.Italic)
            }
        }
    }
}