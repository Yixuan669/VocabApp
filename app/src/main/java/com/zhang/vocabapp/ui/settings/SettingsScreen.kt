package com.zhang.vocabapp.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhang.vocabapp.data.settings.UserSettings
import com.zhang.vocabapp.di.AppViewModelProvider

private val dailyGoalOptions = listOf(5, 10, 15, 20)
private val difficultyOptions = listOf(1 to "Easy", 2 to "Medium", 3 to "Hard")

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val settings by viewModel.uiState.collectAsState()
    SettingsContent(
        settings = settings,
        onDailyGoalChange = viewModel::setDailyGoal,
        onDifficultyChange = viewModel::setDifficulty,
        onSoundChange = viewModel::setSoundEnabled,
        onDarkModeChange = viewModel::setDarkMode,
        onResetProgress = viewModel::resetProgress
    )
}

@Composable
fun SettingsContent(
    settings: UserSettings,
    onDailyGoalChange: (Int) -> Unit,
    onDifficultyChange: (Int) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        SectionTitle("Words per session")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dailyGoalOptions.forEach { goal ->
                FilterChip(
                    selected = settings.dailyGoal == goal,
                    onClick = { onDailyGoalChange(goal) },
                    label = { Text("$goal") }
                )
            }
        }

        SectionTitle("Difficulty")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            difficultyOptions.forEach { (level, label) ->
                FilterChip(
                    selected = settings.difficulty == level,
                    onClick = { onDifficultyChange(level) },
                    label = { Text(label) }
                )
            }
        }

        HorizontalDivider()
        SwitchRow("Sound effects", settings.soundEnabled, onSoundChange)
        SwitchRow("Dark mode", settings.darkMode, onDarkModeChange)
        HorizontalDivider()

        SectionTitle("Privacy & data")
        Text(
            "Your progress is stored only on this device. There is no account, no ads and " +
                    "no tracking. To show definitions, the app sends only the word being studied " +
                    "to the free dictionaryapi.dev service.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedButton(
            onClick = { showResetDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset all progress")
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all progress?") },
            text = {
                Text("This deletes your quiz history and learning progress from this device. It cannot be undone.")
            },
            confirmButton = {
                TextButton(onClick = {
                    onResetProgress()
                    showResetDialog = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium)
}

/** The whole row is clickable, which makes it easier to use with TalkBack. */
@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Switch)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = null)
    }
}