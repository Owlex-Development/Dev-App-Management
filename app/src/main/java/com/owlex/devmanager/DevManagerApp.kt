package com.owlex.devmanager

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DevManagerApp : Application() {
    // Notifications and other app-level text follow the language chosen in Settings.
    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(LocaleHelper.wrap(base))
    }
}
