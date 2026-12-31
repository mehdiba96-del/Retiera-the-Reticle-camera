package com.retiera.camera.core

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashLogger {
    private const val FILE_NAME = "last_crash.txt"

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val report = "Time: $timestamp\nThread: ${thread.name}\n\n$sw"
                File(appContext.filesDir, FILE_NAME).writeText(report)
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun read(context: Context): String {
        return runCatching {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) file.readText().trim() else ""
        }.getOrDefault("")
    }

    fun clear(context: Context) {
        runCatching {
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) file.delete()
        }
    }
}
