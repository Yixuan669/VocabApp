package com.zhang.vocabapp.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zhang.vocabapp.VocabApplication
import com.zhang.vocabapp.ui.home.HomeViewModel
import com.zhang.vocabapp.ui.settings.SettingsViewModel
import com.zhang.vocabapp.ui.stats.StatsViewModel
import com.zhang.vocabapp.ui.study.StudyViewModel

/** Creates every ViewModel with its dependencies from the AppContainer. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            HomeViewModel(container().wordRepository, container().settingsRepository)
        }
        initializer {
            StudyViewModel(container().wordRepository, container().settingsRepository)
        }
        initializer {
            SettingsViewModel(container().settingsRepository, container().wordRepository)
        }
        initializer {
            StatsViewModel(container().wordRepository)
        }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as VocabApplication).container