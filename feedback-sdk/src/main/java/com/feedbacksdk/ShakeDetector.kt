package com.feedbacksdk

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Detects shake gesture using device accelerometer
 */
class ShakeDetector(context: Context) : SensorEventListener {

    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var shakeListener: (() -> Unit)? = null
    private var lastShakeTime: Long = 0
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f

    companion object {
        private const val SHAKE_THRESHOLD = 12.0f // Sensitivity threshold
        private const val SHAKE_TIME_LAPSE = 1000 // Time between shakes (ms)
    }

    /**
     * Start listening for shake events
     */
    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    /**
     * Stop listening for shake events
     */
    fun stop() {
        sensorManager.unregisterListener(this)
    }

    /**
     * Set listener to be notified when shake is detected
     */
    fun setOnShakeListener(listener: () -> Unit) {
        this.shakeListener = listener
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            val currentTime = System.currentTimeMillis()

            // Only process if enough time has passed since last shake
            if (currentTime - lastShakeTime < SHAKE_TIME_LAPSE) {
                return
            }

            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Calculate movement delta
            val deltaX = x - lastX
            val deltaY = y - lastY
            val deltaZ = z - lastZ

            // Calculate acceleration magnitude
            val acceleration = sqrt(
                (deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ).toDouble()
            ).toFloat()

            // Check if acceleration exceeds threshold
            if (acceleration > SHAKE_THRESHOLD) {
                lastShakeTime = currentTime
                shakeListener?.invoke()
            }

            lastX = x
            lastY = y
            lastZ = z
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this implementation
    }
}
