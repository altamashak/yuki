package com.example.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Real device shake detector per YUKI Specification §12.6
 * - Senses gravity-removed magnitude peaks > 15 m/s² with direction reversals
 * - Three distinct shakes within 2 seconds trigger the callback
 * - 3-second cooldown to prevent multi-triggers
 */
class ShakeDetector(
    context: Context,
    private val onShakeTriggered: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var shakeCount = 0
    private var lastShakeTimestamp: Long = 0
    private var lastDirection = 0 // -1 or 1
    private var cooldownUntil: Long = 0

    // Low-pass filter gravity components
    private var gravity = FloatArray(3)

    fun startListening() {
        if (accelerometer != null) {
            sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
        shakeCount = 0
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        val now = System.currentTimeMillis()
        if (now < cooldownUntil) return

        // Alpha for gravity filter
        val alpha = 0.8f
        gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0]
        gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1]
        gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2]

        // Linear acceleration (gravity removed)
        val linearX = event.values[0] - gravity[0]
        val linearY = event.values[1] - gravity[1]
        val linearZ = event.values[2] - gravity[2]

        val magnitude = sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ)

        // Threshold of ~14 m/s²
        if (magnitude > 14.0f) {
            val direction = if (linearX > 0) 1 else -1

            if (now - lastShakeTimestamp > 2000L) {
                // Window expired, reset
                shakeCount = 1
                lastShakeTimestamp = now
                lastDirection = direction
            } else if (now - lastShakeTimestamp > 180L && direction != lastDirection) {
                // Valid alternating shake step
                shakeCount++
                lastShakeTimestamp = now
                lastDirection = direction

                if (shakeCount >= 3) {
                    // Trigger shake action
                    shakeCount = 0
                    cooldownUntil = now + 3000L
                    onShakeTriggered()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
