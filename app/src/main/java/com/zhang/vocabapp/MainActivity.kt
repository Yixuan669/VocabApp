package com.zhang.vocabapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.zhang.vocabapp.data.settings.UserSettings
import com.zhang.vocabapp.ui.navigation.VocabApp
import com.zhang.vocabapp.ui.theme.VocabAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settingsRepository = (application as VocabApplication).container.settingsRepository

        setContent {
            val settings by settingsRepository.settings.collectAsState(initial = UserSettings())
            VocabAppTheme(darkTheme = settings.darkMode) {
                VocabApp()
            }
        }
    }
}