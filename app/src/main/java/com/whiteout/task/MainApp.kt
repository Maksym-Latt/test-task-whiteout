package com.whiteout.task.com.whiteout.task

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MainApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppInitializer(this).initialize()
    }
}
