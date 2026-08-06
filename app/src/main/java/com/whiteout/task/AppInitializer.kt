package com.whiteout.task.com.whiteout.task

import android.app.Application
import com.appsflyer.AppsFlyerLib
import com.whiteout.task.BuildConfig

class AppInitializer(private val app: Application) {

    fun initialize() {
        initAppsFlyer()
    }

    private fun initAppsFlyer() {
        val devKey = BuildConfig.AF_DEV_KEY

        if (devKey.isBlank()) return

        AppsFlyerLib.getInstance().init(devKey, null, app)
        AppsFlyerLib.getInstance().start(app)
    }
}
