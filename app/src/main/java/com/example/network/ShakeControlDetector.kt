package com.example.network

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Shake to Control / Shake Gesture Automation Detector:
 * Mendeteksi goyangan ponsel 1x yang tegas menggunakan sensor Accelerometer
 * dengan filter gravitasi high-pass dan jeda anti-pantulan (cooldown),
 * sehingga cukup menggoyangkan HP 1x untuk menghidupkan motor (saat mati)
 * atau mematikan motor (saat sedang hidup).
 */
class ShakeControlDetector(
    context: Context,
    private val onShakeDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f
    private var hasGravitySample = false
    private var lastTriggerAtMs = 0L
    private var isListening = false
    @Volatile
    private var linearThresholdMps2: Float = SHAKE_LINEAR_THRESHOLD_MPS2

    fun setThresholdMps2(thresholdMps2: Float) {
        linearThresholdMps2 = thresholdMps2.coerceIn(8.0f, 25.0f)
    }

    fun start() {
        if (isListening || accelerometer == null) return
        hasGravitySample = false
        isListening = runCatching {
            sensorManager?.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_GAME
            ) == true
        }.getOrDefault(false)
    }

    fun stop() {
        if (!isListening) return
        isListening = false
        hasGravitySample = false
        runCatching {
            sensorManager?.unregisterListener(this)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val values = event?.values ?: return
        if (values.size < 3) return
        val x = values[0]
        val y = values[1]
        val z = values[2]

        if (!hasGravitySample) {
            gravityX = x
            gravityY = y
            gravityZ = z
            hasGravitySample = true
            return
        }

        // High-pass filter untuk memisahkan gravitasi bumi dari percepatan goyangan tangan
        val alpha = 0.80f
        gravityX = alpha * gravityX + (1f - alpha) * x
        gravityY = alpha * gravityY + (1f - alpha) * y
        gravityZ = alpha * gravityZ + (1f - alpha) * z

        val linearX = x - gravityX
        val linearY = y - gravityY
        val linearZ = z - gravityZ
        val linearAccel = sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ)

        val nowMs = System.currentTimeMillis()
        if (isSingleShakeImpulse(
                linearAccelerationMps2 = linearAccel,
                nowMs = nowMs,
                lastTriggerAtMs = lastTriggerAtMs,
                thresholdMps2 = linearThresholdMps2
            )
        ) {
            lastTriggerAtMs = nowMs
            onShakeDetected()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        // Ambang batas 1x goyangan tegas (~1.38G percepatan linier bersih di atas gravitasi)
        const val SHAKE_LINEAR_THRESHOLD_MPS2 = 13.5f
        // Cooldown 2.2 detik agar pantulan balik dari 1x goyang tidak memicu perintah ke-2
        const val SHAKE_DEBOUNCE_COOLDOWN_MS = 2200L

        fun isSingleShakeImpulse(
            linearAccelerationMps2: Float,
            nowMs: Long,
            lastTriggerAtMs: Long,
            thresholdMps2: Float = SHAKE_LINEAR_THRESHOLD_MPS2,
            cooldownMs: Long = SHAKE_DEBOUNCE_COOLDOWN_MS
        ): Boolean {
            if (linearAccelerationMps2 < thresholdMps2) return false
            if (lastTriggerAtMs > 0L && (nowMs - lastTriggerAtMs) < cooldownMs) return false
            return true
        }
    }
}
