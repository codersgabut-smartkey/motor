package com.sarama.motor.viewmodel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive

/**
 * Handles Low Battery Safeguard (Handover to Physical Key & RF Remote):
 * - Periodically monitors phone battery level (every 15 seconds).
 * - Only acts if bike is active/connected (isModuleConnected == true or ignitionOn == true).
 * - Disregarded if phone is currently charging (!isCharging).
 * - Alerts at threshold <= 10% (warning) and <= 5% (urgent handover).
 * - Resets threshold if battery recovers above 15% or starts charging.
 */
internal suspend fun WifiMotorViewModel.startBatterySafeguardLoop() {
    var lastAlertedThreshold = 0

    while (viewModelScope.isActive) {
        delay(15_000L)
        val (batteryPct, isCharging) = repository.getBatteryStatus()
        if (batteryPct <= 0) continue

        if (isCharging || batteryPct > 15) {
            lastAlertedThreshold = 0
            transientState.update {
                if (it.lowBatteryAlertMessage != null) it.copy(lowBatteryAlertMessage = null) else it
            }
            continue
        }

        val current = transientState.value
        val shouldMonitor = current.isModuleConnected || current.ignitionOn
        if (!shouldMonitor) continue

        val targetThreshold = when {
            batteryPct <= 5 -> 5
            batteryPct <= 10 -> 10
            else -> 0
        }

        if (targetThreshold > 0 && (lastAlertedThreshold == 0 || targetThreshold < lastAlertedThreshold)) {
            lastAlertedThreshold = targetThreshold
            val motor = repository.getSelectedMotorOnce()
            val motorName = motor?.name ?: "Bikora SmartKey"
            val hasSeat = motor?.hasSeatActuator ?: true
            val isIgnition = current.ignitionOn

            val alertText = if (isIgnition) {
                "Baterai HP tersisa $batteryPct%! Segera putar KUNCI KONTAK FISIK ke posisi hidup agar motor tidak mati saat HP padam."
            } else {
                "Baterai HP tersisa $batteryPct%! Siapkan REMOTE FISIK atau KUNCI KONTAK FISIK sebelum HP padam."
            }

            val ttsText = if (isIgnition) {
                "Peringatan! Baterai ponsel tersisa $batteryPct persen. Segera putar kunci kontak fisik ke posisi hidup agar motor tidak mati."
            } else {
                "Peringatan! Baterai ponsel tersisa $batteryPct persen. Segera siapkan remote fisik atau kunci kontak fisik Anda."
            }

            transientState.update {
                it.copy(
                    lowBatteryAlertMessage = alertText,
                    pendingTtsAnnouncement = ttsText
                )
            }

            repository.notifyLowBatterySafeguard(
                motorName = motorName,
                batteryPct = batteryPct,
                isIgnitionOn = isIgnition,
                hasSeat = hasSeat
            )
        }
    }
}
