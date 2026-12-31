package com.retiera.camera.core

import android.content.Context
import android.graphics.Bitmap
import com.retiera.camera.ui.ReferenceProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ReferenceStore(private val context: Context) {
    private val refDir: File
        get() = File(context.filesDir, "references").apply { mkdirs() }

    private val indexFile: File
        get() = File(refDir, "profiles.json")

    fun loadAll(): List<ReferenceProfile> {
        return try {
            if (!indexFile.exists()) return emptyList()
            val array = JSONArray(indexFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val path = obj.optString("imagePath", "")
                    if (path.isBlank() || !File(path).exists()) continue
                    add(
                        ReferenceProfile(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Custom"),
                            imagePath = path,
                            pitchDeg = obj.optDouble("pitchDeg", 0.0).toFloat(),
                            rollDeg = obj.optDouble("rollDeg", 0.0).toFloat(),
                            createdAtMs = obj.optLong("createdAtMs", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.createdAtMs }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun saveProfile(
        name: String,
        bitmap: Bitmap,
        pitchDeg: Float,
        rollDeg: Float
    ): ReferenceProfile? {
        return try {
            val id = UUID.randomUUID().toString()
            val imgFile = File(refDir, "ref_$id.jpg")
            FileOutputStream(imgFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            val profile = ReferenceProfile(
                id = id,
                name = name.trim().ifEmpty { "Custom" },
                imagePath = imgFile.absolutePath,
                pitchDeg = pitchDeg,
                rollDeg = rollDeg,
                createdAtMs = System.currentTimeMillis()
            )
            val updated = listOf(profile) + loadAll()
            writeIndex(updated)
            profile
        } catch (_: Throwable) {
            null
        }
    }

    fun deleteProfile(id: String): List<ReferenceProfile> {
        return try {
            val current = loadAll()
            val target = current.firstOrNull { it.id == id }
            if (target != null) {
                runCatching { File(target.imagePath).delete() }
            }
            val remaining = current.filterNot { it.id == id }
            writeIndex(remaining)
            remaining
        } catch (_: Throwable) {
            loadAll()
        }
    }

    private fun writeIndex(profiles: List<ReferenceProfile>) {
        val array = JSONArray()
        profiles.forEach { profile ->
            val obj = JSONObject()
                .put("id", profile.id)
                .put("name", profile.name)
                .put("imagePath", profile.imagePath)
                .put("pitchDeg", profile.pitchDeg.toDouble())
                .put("rollDeg", profile.rollDeg.toDouble())
                .put("createdAtMs", profile.createdAtMs)
            array.put(obj)
        }
        indexFile.writeText(array.toString())
    }
}
