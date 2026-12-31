package com.retiera.camera.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

object SobelEdgeDetector {
    private const val MAX_DIM_PX = 640

    suspend fun decodeSampledFromUri(context: Context, uri: Uri, maxDim: Int = 960): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
                }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            } catch (_: Throwable) {
                null
            }
        }

    suspend fun decodeSampledFromFile(path: String, maxDim: Int = 960): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                if (!file.exists()) return@withContext null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
                }
                BitmapFactory.decodeFile(path, opts)
            } catch (_: Throwable) {
                null
            }
        }

    suspend fun generateEdgeBitmap(source: Bitmap, threshold: Int = 72): Bitmap? =
        withContext(Dispatchers.Default) {
            try {
                val scaled = scaleDownIfNeeded(source, MAX_DIM_PX)
                val width = scaled.width
                val height = scaled.height
                if (width < 3 || height < 3) return@withContext null

                val pixels = IntArray(width * height)
                scaled.getPixels(pixels, 0, width, 0, 0, width, height)

                val gray = IntArray(width * height)
                for (i in pixels.indices) {
                    val p = pixels[i]
                    val r = (p shr 16) and 0xFF
                    val g = (p shr 8) and 0xFF
                    val b = p and 0xFF
                    gray[i] = (r * 30 + g * 59 + b * 11) / 100
                }

                val outPixels = IntArray(width * height)
                for (y in 1 until height - 1) {
                    val rowPrev = (y - 1) * width
                    val rowCurr = y * width
                    val rowNext = (y + 1) * width
                    for (x in 1 until width - 1) {
                        val tl = gray[rowPrev + x - 1]
                        val tc = gray[rowPrev + x]
                        val tr = gray[rowPrev + x + 1]
                        val ml = gray[rowCurr + x - 1]
                        val mr = gray[rowCurr + x + 1]
                        val bl = gray[rowNext + x - 1]
                        val bc = gray[rowNext + x]
                        val br = gray[rowNext + x + 1]

                        val gx = -tl + tr - 2 * ml + 2 * mr - bl + br
                        val gy = -tl - 2 * tc - tr + bl + 2 * bc + br
                        val mag = abs(gx) + abs(gy)
                        if (mag > threshold) {
                            val alpha = ((mag - threshold) * 2).coerceIn(110, 255)
                            outPixels[rowCurr + x] = Color.argb(alpha, 255, 255, 255)
                        } else {
                            outPixels[rowCurr + x] = Color.TRANSPARENT
                        }
                    }
                }

                val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                result.setPixels(outPixels, 0, width, 0, 0, width, height)
                if (scaled !== source) {
                    scaled.recycle()
                }
                result
            } catch (_: Throwable) {
                null
            }
        }

    private fun scaleDownIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        val largest = maxOf(w, h)
        if (largest <= maxDim || largest <= 0) return src
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(3)
        val newH = (h * ratio).toInt().coerceAtLeast(3)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }

    private fun calculateInSampleSize(rawW: Int, rawH: Int, reqMax: Int): Int {
        var sample = 1
        if (rawW <= 0 || rawH <= 0 || reqMax <= 0) return sample
        while ((rawW / sample) > reqMax || (rawH / sample) > reqMax) {
            sample *= 2
        }
        return sample
    }
}
