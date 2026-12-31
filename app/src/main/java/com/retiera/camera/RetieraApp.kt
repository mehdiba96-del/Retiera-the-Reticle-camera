package com.retiera.camera

import android.app.Application
import com.retiera.camera.core.CrashLogger

class RetieraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLogger.install(this)
    }
}
