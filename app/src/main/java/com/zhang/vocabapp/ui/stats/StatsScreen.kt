package com.zhang.vocabapp.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhang.vocabapp.data.local.QuizResultEntity
import com.zhang.vocabapp.di.AppViewModelProvider
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    StatsContent(uiState = uiState)
}

@Composable
fun StatsContent(uiState: StatsUiState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Your progress",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Mastered", "${uiState.masteredCount}", Modifier.weight(1f))
            StatCard("Learning", "${uiState.learningCount}", Modifier.weight(1f))
            StatCard("Accuracy", "${uiState.accuracyPercent}%", Modifier.weight(1f))
        }

        Text("Quizzes completed: ${uiState.quizzesTaken}", style = MaterialTheme.typography.bodyLarge)

        if (uiState.quizzesTaken == 0) {
            Text(
                "No quizzes yet. Start a study session and your results will appear here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text("Recent sessions", style = MaterialTheme.typography.titleMedium)
            uiState.recentResults.forEach { ResultRow(it) }
        }

        if (uiState.hardestWords.isNotEmpty()) {
            Text("Words to practise", style = MaterialTheme.typography.titleMedium)
            uiState.hardestWords.forEach { word ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(word.word, style = MaterialTheme.typography.titleMedium)
                            word.definition?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text("missed ${word.timesWrong}×", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

/** Small card showing one number with a label. Also used on the Home screen. */
@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier.semantics(mergeDescendants = true) {}) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ResultRow(result: QuizResultEntity) {
    val fraction =
        if (result.totalCount == 0) 0f else result.correctCount.toFloat() / result.totalCount
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            Text(formatDate(result.timestamp), Modifier.weight(1f))
            Text("${result.correctCount} / ${result.totalCount}", fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}

private val dateFormatter = DateTimeFormatter.ofPattern("d MMM, HH:mm")

private fun formatDate(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(dateFormatter)