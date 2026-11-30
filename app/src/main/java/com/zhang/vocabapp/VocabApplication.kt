package com.zhang.vocabapp

import android.app.Application
import com.zhang.vocabapp.di.AppContainer
import com.zhang.vocabapp.di.DefaultAppContainer

/** Creates the dependency container once when the app starts. */
class VocabApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}