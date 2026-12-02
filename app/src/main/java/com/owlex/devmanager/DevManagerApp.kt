package com.owlex.devmanager

import android.app.Application
import com.owlex.devmanager.data.log.AppLogger
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class DevManagerApp : Application() {
    @Inject lateinit var logger: AppLogger

    override fun onCreate() {
        super.onCreate()
        // Record uncaught crashes in the in-app log, then let the system handle them as usual.
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            logger.crash(thread.name, error)
            previous?.uncaughtException(thread, error)
        }
        logger.info("App", "Started")
    }

    // Notifications and other app-level text follow the language chosen in Settings.
    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(LocaleHelper.wrap(base))
    }
}
