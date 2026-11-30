package com.zhang.vocabapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhang.vocabapp.di.AppViewModelProvider
import com.zhang.vocabapp.ui.stats.StatCard
import com.zhang.vocabapp.ui.theme.VocabAppTheme

@Composable
fun HomeScreen(
    onStartStudy: () -> Unit,
    onOpenStats: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeContent(uiState = uiState, onStartStudy = onStartStudy, onOpenStats = onOpenStats)
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onStartStudy: () -> Unit,
    onOpenStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("VocabApp", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Learn a few new English words every day.", style = MaterialTheme.typography.bodyLarge)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Today's goal", style = MaterialTheme.typography.titleMedium)
                LinearProgressIndicator(
                    progress = { uiState.goalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
                Text("${uiState.reviewedToday} / ${uiState.dailyGoal} words reviewed")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Words", uiState.totalWords.toString(), Modifier.weight(1f))
            StatCard("Mastered", uiState.masteredCount.toString(), Modifier.weight(1f))
        }

        Button(
            onClick = onStartStudy,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Start studying")
        }

        OutlinedButton(
            onClick = onOpenStats,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Text("View my progress")
        }

        Text(
            "Study at your own pace — there are no streaks to lose. " +
                    "Your progress is saved only on this device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    VocabAppTheme {
        HomeContent(
            uiState = HomeUiState(
                isLoading = false, totalWords = 45, masteredCount = 12,
                reviewedToday = 4, dailyGoal = 10
            ),
            onStartStudy = {},
            onOpenStats = {}
        )
    }
}