package com.retiera.camera.core

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MediaStoreSaver {
    fun createPendingImageUri(context: Context, profileLabel: String): Uri? {
        return try {
            val safeTag = profileLabel
                .trim()
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
                .trim('_')
                .ifEmpty { "Shot" }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val displayName = "Retiera_${safeTag}_${stamp}.jpg"

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/Retiera"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        } catch (_: SecurityException) {
            null
        } catch (_: Throwable) {
            null
        }
    }

    fun markSaved(context: Context, uri: Uri) {
        try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            context.contentResolver.update(uri, values, null, null)
        } catch (_: Throwable) {
            // Keep graceful on OEM MediaStore variations
        }
    }

    fun discardPending(context: Context, uri: Uri) {
        try {
            context.contentResolver.delete(uri, null, null)
        } catch (_: Throwable) {
            // Ignore cleanup failure
        }
    }
}
