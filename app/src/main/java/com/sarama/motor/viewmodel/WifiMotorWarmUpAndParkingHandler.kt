package com.sarama.motor.viewmodel

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import com.sarama.motor.data.MotorAction
import com.sarama.motor.network.MotorCommandResult
import com.sarama.motor.network.ParkingCaptureResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Starts an automatic engine warm-up timer:
 * 1. Sends DIRECT_START (langsung%20hidup) to turn on and crank the engine.
 * 2. Counts down [durationMinutes] using monotonic elapsedRealtime (anti-drift) and automatically sends IGNITION_OFF (s1off) when finished.
 */
internal fun WifiMotorViewModel.performStartWarmUpTimer(durationMinutes: Int) {
    val current = transientState.value
    if (current.warmUpTimer.isRunning || directStartInFlight) return
    if (!current.isModuleConnected && !current.isWebSocketConnected) {
        notifyModuleNotConnected()
        return
    }

    val safeMinutes = durationMinutes.coerceIn(1, 15)
    val totalSeconds = safeMinutes * 60
    val motorName = uiState.value.selectedMotor?.name ?: "Bikora SmartKey"
    val alreadyRunning = current.isModuleConnected &&
        !current.lockModeAman &&
        current.ignitionOn &&
        engineStartedInCycle

    warmUpJob?.cancel()
    val isCarMode = uiState.value.isCarMode
    val startAction = if (isCarMode) MotorAction.CAR_ENGINE_START else MotorAction.DIRECT_START
    if (!alreadyRunning) {
        directStartInFlight = true
    }
    warmUpJob = viewModelScope.launch {
        if (!alreadyRunning) {
            try {
                transientState.update {
                    it.copy(connectionState = ConnectionBannerState.Sending("Menghidupkan mesin untuk pemanasan $safeMinutes menit..."))
                }
                val startResult = repository.executeAction(action = startAction)
                when (startResult) {
                    is MotorCommandResult.Failure -> {
                        transientState.update {
                            it.copy(
                                isModuleConnected = false,
                                isWebSocketConnected = false,
                                connectionState = ConnectionBannerState.Offline(startResult.message)
                            )
                        }
                        return@launch
                    }
                    is MotorCommandResult.Success -> {
                        engineStartedInCycle = true
                        applyParsedStatus(startResult.parsedStatus, startResult.latencyMs, "Pemanasan $safeMinutes menit dimulai")
                        transientState.update { current ->
                            if (startResult.parsedStatus == null) {
                                current.copy(
                                    ignitionOn = true,
                                    lockModeAman = false,
                                    isModuleConnected = true,
                                    engineStartedInCycle = true
                                )
                            } else {
                                current.copy(engineStartedInCycle = true)
                            }
                        }
                        warmUpEndElapsedMs = SystemClock.elapsedRealtime() + totalSeconds * 1000L
                        transientState.update {
                            it.copy(
                                warmUpTimer = WarmUpTimerState(
                                    isRunning = true,
                                    totalSeconds = totalSeconds,
                                    remainingSeconds = totalSeconds,
                                    motorName = motorName
                                ),
                                pendingTtsAnnouncement = "Pemanasan mesin dimulai selama $safeMinutes menit."
                            )
                        }
                        com.sarama.motor.service.WarmUpTimerService.start(
                            context = repository.appContext,
                            durationSeconds = totalSeconds,
                            motorName = motorName,
                            isCarMode = isCarMode
                        )
                    }
                }
            } finally {
                directStartInFlight = false
                warmUpJob = null
            }
        } else {
            warmUpEndElapsedMs = SystemClock.elapsedRealtime() + totalSeconds * 1000L
            transientState.update {
                it.copy(
                    warmUpTimer = WarmUpTimerState(
                        isRunning = true,
                        totalSeconds = totalSeconds,
                        remainingSeconds = totalSeconds,
                        motorName = motorName
                    ),
                    pendingTtsAnnouncement = "Mesin sudah menyala, timer pemanasan $safeMinutes menit diaktifkan."
                )
            }
            com.sarama.motor.service.WarmUpTimerService.start(
                context = repository.appContext,
                durationSeconds = totalSeconds,
                motorName = motorName,
                isCarMode = isCarMode
            )
            warmUpJob = null
        }
    }
}

internal fun WifiMotorViewModel.performExtendWarmUpTimer(extraMinutes: Int) {
    if (!transientState.value.warmUpTimer.isRunning) return
    val extraSec = extraMinutes * 60
    if (warmUpEndElapsedMs > 0L) {
        warmUpEndElapsedMs += extraSec * 1000L
    }
    com.sarama.motor.service.WarmUpTimerService.extend(repository.appContext, extraSec)
    transientState.update { current ->
        val timer = current.warmUpTimer
        current.copy(
            warmUpTimer = timer.copy(
                totalSeconds = timer.totalSeconds + extraSec,
                remainingSeconds = timer.remainingSeconds + extraSec
            )
        )
    }
}

internal fun WifiMotorViewModel.performStopWarmUpAndKillEngine() {
    warmUpAutoShutdownInFlight = false
    warmUpEndElapsedMs = 0L
    warmUpJob?.cancel()
    warmUpJob = null
    com.sarama.motor.service.WarmUpTimerService.cancelKeepRunning(repository.appContext)
    transientState.update { it.copy(warmUpTimer = WarmUpTimerState()) }
    val stopAction = if (uiState.value.isCarMode) MotorAction.CAR_ENGINE_STOP else MotorAction.IGNITION_OFF
    executeAction(stopAction)
}

internal fun WifiMotorViewModel.performCancelWarmUpKeepRunning() {
    warmUpAutoShutdownInFlight = false
    warmUpEndElapsedMs = 0L
    warmUpJob?.cancel()
    warmUpJob = null
    com.sarama.motor.service.WarmUpTimerService.cancelKeepRunning(repository.appContext)
    transientState.update { it.copy(warmUpTimer = WarmUpTimerState()) }
}

internal fun WifiMotorViewModel.performCaptureParkingSpotNow(
    note: String,
    silent: Boolean
) {
    if (transientState.value.isCapturingParking) return
    parkingCaptureJob?.cancel()
    parkingCaptureJob = viewModelScope.launch {
        transientState.update {
            it.copy(
                isCapturingParking = true,
                parkingCaptureStatus = "Mengunci GPS (target <10m)..."
            )
        }
        try {
            val result = repository.captureAndSaveParkingSpot(
                note = note,
                onAccuracyUpdate = { accuracyMeters ->
                    val rounded = accuracyMeters.toInt().coerceAtLeast(1)
                    transientState.update {
                        it.copy(
                            parkingCaptureStatus = "Akurasi ±${rounded}m — menunggu <10m..."
                        )
                    }
                }
            )
            val statusMsg: String? = when (result) {
                is ParkingCaptureResult.Locked -> {
                    if (result.isApproximate && !silent) {
                        "Tersimpan (estimasi ±${result.location.accuracyMeters.toInt().coerceAtLeast(1)}m — area tertutup)."
                    } else null
                }
                is ParkingCaptureResult.LowAccuracyTimeout -> {
                    if (silent) null
                    else if (result.bestAccuracyMeters != null) {
                        "Akurasi terbaik ±${result.bestAccuracyMeters.toInt()}m (perlu ≤40m). Belum disimpan."
                    } else {
                        "Sinyal GPS belum akurat. Coba di area lebih terbuka."
                    }
                }
                ParkingCaptureResult.GpsDisabled ->
                    if (silent) null else "GPS HP tidak aktif — nyalakan Lokasi terlebih dahulu."
                ParkingCaptureResult.PermissionMissing ->
                    if (silent) null else "Izin lokasi diperlukan untuk mengunci titik parkir."
            }
            transientState.update {
                it.copy(
                    isCapturingParking = false,
                    parkingCaptureStatus = statusMsg
                )
            }
        } catch (ce: kotlinx.coroutines.CancellationException) {
            throw ce
        } catch (_: Exception) {
            transientState.update {
                it.copy(
                    isCapturingParking = false,
                    parkingCaptureStatus = if (silent) null else "Gagal membaca GPS HP."
                )
            }
        }
    }
}

internal fun WifiMotorViewModel.performUpdateParkingSpotNote(note: String) {
    viewModelScope.launch {
        repository.updateParkingNote(note)
    }
}

internal fun WifiMotorViewModel.performClearParkingSpot() {
    parkingCaptureJob?.cancel()
    viewModelScope.launch {
        repository.clearParkingSpot()
        transientState.update { it.copy(isCapturingParking = false, parkingCaptureStatus = null) }
    }
}
