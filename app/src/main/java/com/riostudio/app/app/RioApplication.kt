package com.riostudio.app.app

import android.app.Application
import android.content.Context
import com.riostudio.app.telemetry.TelemetryManager

/** RIO Studio application. Initializes shared singletons (telemetry, storage) on process start. */
class RioApplication : Application() {
    companion object {
        lateinit var instance: RioApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Genuine telemetry begins sampling; pauses automatically when the app is not visible.
        TelemetryManager.get(this)
    }

    fun applicationContext(): Context = this.applicationContext
}
