package com.zhang.vocabapp.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.zhang.vocabapp.data.local.AppDatabase
import com.zhang.vocabapp.data.remote.DictionaryApi
import com.zhang.vocabapp.data.repository.OfflineFirstWordRepository
import com.zhang.vocabapp.data.repository.WordRepository
import com.zhang.vocabapp.data.settings.DataStoreSettingsRepository
import com.zhang.vocabapp.data.settings.SettingsRepository

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** Manual dependency injection: creates shared dependencies in one place. */
interface AppContainer {
    val wordRepository: WordRepository
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext
    private val database by lazy { AppDatabase.getDatabase(appContext) }

    override val wordRepository: WordRepository by lazy {
        OfflineFirstWordRepository(
            wordDao = database.wordDao(),
            quizResultDao = database.quizResultDao(),
            api = DictionaryApi.create()
        )
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(appContext.settingsDataStore)
    }
}