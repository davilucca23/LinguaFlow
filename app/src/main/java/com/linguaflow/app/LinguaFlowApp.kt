package com.linguaflow.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Main Application class for LinguaFlow.
 * Initializes Hilt dependency injection and app-wide configurations.
 */
@HiltAndroidApp
class LinguaFlowApp : Application() {

    override fun onCreate() {
        super.onCreate()
        initTimber()
    }

    private fun initTimber() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
