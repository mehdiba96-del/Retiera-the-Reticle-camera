package com.retiera.camera.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.retiera.camera.ui.TiltReading
import kotlin.math.atan2
import kotlin.math.sqrt

class TiltSensorMonitor(
    context: Context,
    private val onReading: (TiltReading) -> Unit
) : SensorEventListener {

    private val sensorManager = runCatching {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }.getOrNull()

    private val rotationSensor: Sensor? = runCatching {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }.getOrNull()

    private val accelSensor: Sensor? = runCatching {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }.getOrNull()

    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private var smoothedPitch = 0f
    private var smoothedRoll = 0f

    fun start() {
        runCatching {
            val active = rotationSensor ?: accelSensor ?: return
            sensorManager?.registerListener(this, active, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        runCatching {
            sensorManager?.unregisterListener(this)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        runCatching {
            val rawPitch: Float
            val rawRoll: Float
            if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                rawPitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat()
                rawRoll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat()
            } else {
                val ax = event.values.getOrNull(0) ?: 0f
                val ay = event.values.getOrNull(1) ?: 0f
                val az = event.values.getOrNull(2) ?: 1f
                rawPitch = Math.toDegrees(
                    atan2(-ay.toDouble(), sqrt((ax * ax + az * az).toDouble()))
                ).toFloat()
                rawRoll = Math.toDegrees(atan2(ax.toDouble(), az.toDouble())).toFloat()
            }

            smoothedPitch += (rawPitch - smoothedPitch) * 0.25f
            smoothedRoll += (rawRoll - smoothedRoll) * 0.25f
            onReading(TiltReading(pitchDeg = smoothedPitch, rollDeg = smoothedRoll))
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
