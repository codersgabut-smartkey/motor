package com.sarama.motor.network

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
    private val linearAccelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val activeSensor: Sensor? = linearAccelSensor ?: accelerometer
    private val usesFusedLinearSensor: Boolean = linearAccelSensor != null

    private var gravityX = 0f
    private var gravityY = 0f
    private var gravityZ = 0f
    private var hasGravitySample = false
    private val gestureTracker = DoubleShakeGestureTracker()
    private var isListening = false
    @Volatile
    private var linearThresholdMps2: Float = SHAKE_LINEAR_THRESHOLD_MPS2

    fun setThresholdMps2(thresholdMps2: Float) {
        linearThresholdMps2 = thresholdMps2.coerceIn(10.0f, 35.0f)
    }

    fun start() {
        val sensor = activeSensor ?: return
        if (isListening) return
        hasGravitySample = false
        gestureTracker.reset()
        isListening = runCatching {
            sensorManager?.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            ) == true
        }.getOrDefault(false)
    }

    fun stop() {
        if (!isListening) return
        isListening = false
        hasGravitySample = false
        gestureTracker.reset()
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

        val linearX: Float
        val linearY: Float
        val linearZ: Float
        if (usesFusedLinearSensor) {
            // Sensor gabungan hardware (gyro + accel) sudah bebas kebocoran gravitasi saat HP diputar
            linearX = x
            linearY = y
            linearZ = z
        } else {
            if (!hasGravitySample) {
                gravityX = x
                gravityY = y
                gravityZ = z
                hasGravitySample = true
                return
            }
            // High-pass filter fallback untuk perangkat tanpa gyroscope
            val alpha = 0.80f
            gravityX = alpha * gravityX + (1f - alpha) * x
            gravityY = alpha * gravityY + (1f - alpha) * y
            gravityZ = alpha * gravityZ + (1f - alpha) * z
            linearX = x - gravityX
            linearY = y - gravityY
            linearZ = z - gravityZ
        }

        val nowMs = System.currentTimeMillis()
        if (gestureTracker.observeVector(
                linearX = linearX,
                linearY = linearY,
                linearZ = linearZ,
                nowMs = nowMs,
                thresholdMps2 = linearThresholdMps2
            )
        ) {
            onShakeDetected()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    /**
     * Anti-pothole rhythmic double-shake detector: requires 2 distinct acceleration peaks
     * spaced 130..550 ms apart (with opposite direction reversal when vector data is provided)
     * so single road bumps, flipping the phone, or putting it in a pocket never trigger.
     */
    class DoubleShakeGestureTracker(
        private val minPeakGapMs: Long = DOUBLE_SHAKE_MIN_GAP_MS,
        private val maxPeakWindowMs: Long = DOUBLE_SHAKE_MAX_WINDOW_MS,
        private val cooldownMs: Long = SHAKE_DEBOUNCE_COOLDOWN_MS
    ) {
        private var firstPeakAtMs = 0L
        private var lastTriggerAtMs = 0L
        private var firstPeakUx = 0f
        private var firstPeakUy = 0f
        private var firstPeakUz = 0f
        private var sawCalmValley = false

        fun reset() {
            firstPeakAtMs = 0L
            firstPeakUx = 0f
            firstPeakUy = 0f
            firstPeakUz = 0f
            sawCalmValley = false
        }

        fun observeVector(
            linearX: Float,
            linearY: Float,
            linearZ: Float,
            nowMs: Long,
            thresholdMps2: Float = SHAKE_LINEAR_THRESHOLD_MPS2
        ): Boolean {
            val mag = sqrt(linearX * linearX + linearY * linearY + linearZ * linearZ)
            if (lastTriggerAtMs > 0L && (nowMs - lastTriggerAtMs) < cooldownMs) {
                return false
            }
            if (firstPeakAtMs > 0L && (nowMs - firstPeakAtMs) > maxPeakWindowMs) {
                firstPeakAtMs = 0L
                sawCalmValley = false
            }
            if (mag < thresholdMps2 * 0.50f) {
                if (firstPeakAtMs > 0L) {
                    sawCalmValley = true
                }
                return false
            }
            if (mag < thresholdMps2) return false

            val invMag = 1f / mag
            val ux = linearX * invMag
            val uy = linearY * invMag
            val uz = linearZ * invMag

            if (firstPeakAtMs == 0L) {
                firstPeakAtMs = nowMs
                firstPeakUx = ux
                firstPeakUy = uy
                firstPeakUz = uz
                sawCalmValley = false
                return false
            }

            val gap = nowMs - firstPeakAtMs
            if (gap < minPeakGapMs) {
                return false
            }

            // Wajib ada pembalikan arah (dot < -0.15) atau jeda lembah tenang di antara 2 goyangan
            val dot = firstPeakUx * ux + firstPeakUy * uy + firstPeakUz * uz
            if (dot > -0.15f && !sawCalmValley) {
                return false
            }

            firstPeakAtMs = 0L
            sawCalmValley = false
            lastTriggerAtMs = nowMs
            return true
        }

        fun observe(
            linearAccelerationMps2: Float,
            nowMs: Long,
            thresholdMps2: Float = SHAKE_LINEAR_THRESHOLD_MPS2
        ): Boolean {
            if (linearAccelerationMps2 < thresholdMps2) return false
            if (lastTriggerAtMs > 0L && (nowMs - lastTriggerAtMs) < cooldownMs) return false

            if (firstPeakAtMs == 0L || (nowMs - firstPeakAtMs) > maxPeakWindowMs) {
                firstPeakAtMs = nowMs
                return false
            }

            val gap = nowMs - firstPeakAtMs
            if (gap < minPeakGapMs) {
                // Still part of the same single impact/bump — ignore
                return false
            }

            firstPeakAtMs = 0L
            lastTriggerAtMs = nowMs
            return true
        }
    }

    companion object {
        // Ambang batas goyangan tegas (~1.9G percepatan linier bersih di atas gravitasi)
        const val SHAKE_LINEAR_THRESHOLD_MPS2 = 19.0f
        // Jeda antar 2 puncak goyangan bolak-balik (anti-lubang / anti-benturan tunggal)
        const val DOUBLE_SHAKE_MIN_GAP_MS = 130L
        const val DOUBLE_SHAKE_MAX_WINDOW_MS = 550L
        // Cooldown 2.5 detik agar pantulan balik tidak memicu perintah ke-2
        const val SHAKE_DEBOUNCE_COOLDOWN_MS = 2500L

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
