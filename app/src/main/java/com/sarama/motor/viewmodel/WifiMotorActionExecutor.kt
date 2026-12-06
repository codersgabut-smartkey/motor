package com.sarama.motor.viewmodel

import androidx.lifecycle.viewModelScope
import com.sarama.motor.data.MotorAction
import com.sarama.motor.network.DynamicFeatureItem
import com.sarama.motor.network.ModuleStatusBits
import com.sarama.motor.network.MotorCommandResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun WifiMotorViewModel.performToggleDynamicSwitch(
    item: DynamicFeatureItem,
    targetState: Boolean
) {
    val currentState = transientState.value
    if (!currentState.isModuleConnected && !currentState.isWebSocketConnected) {
        notifyModuleNotConnected()
        return
    }
    repository.triggerLightHaptic()
    val currentBool = currentState.dynamicOverrides[item.id]?.boolState ?: item.boolState
    if (currentBool == targetState) {
        emitCommandFeedback(
            message = "${item.label} sudah ${if (targetState) "aktif" else "mati"} — perintah ke-2 ditolak",
            isError = false
        )
        return
    }
    val mySeq = ++dynamicSeq
    activeDynamicSeqs[item.id] = mySeq
    val prevOverride = currentState.dynamicOverrides[item.id]
    transientState.update { current ->
        val prev = current.dynamicOverrides[item.id] ?: DynamicFeatureOverride()
        current.copy(
            dynamicOverrides = current.dynamicOverrides + (item.id to prev.copy(boolState = targetState)),
            connectionState = ConnectionBannerState.Sending("Mengirim ${item.label}...")
        )
    }
    viewModelScope.launch {
        activeCommandCount += 1
        try {
            when (val res = repository.executeDynamicSwitch(item, targetState)) {
                is MotorCommandResult.Success -> {
                    applyTelemetryFromResponse(res.rawBody)
                    transientState.update {
                        it.copy(
                            isModuleConnected = true,
                            lastCommandLatencyMs = res.latencyMs,
                            connectionState = ConnectionBannerState.Online(
                                message = "${item.label} ${if (targetState) "ON" else "OFF"}",
                                latencyMs = res.latencyMs
                            )
                        )
                    }
                }
                is MotorCommandResult.Failure -> {
                    transientState.update { current ->
                        val nextOverrides = if (activeDynamicSeqs[item.id] == mySeq) {
                            if (prevOverride != null) {
                                current.dynamicOverrides + (item.id to prevOverride)
                            } else {
                                current.dynamicOverrides - item.id
                            }
                        } else {
                            current.dynamicOverrides
                        }
                        current.copy(
                            dynamicOverrides = nextOverrides,
                            connectionState = ConnectionBannerState.Offline(res.message)
                        )
                    }
                }
            }
        } finally {
            activeCommandCount = (activeCommandCount - 1).coerceAtLeast(0)
        }
    }
}

internal fun WifiMotorViewModel.performCommitDynamicSlider(
    item: DynamicFeatureItem,
    value: Float
) {
    val currentState = transientState.value
    if (!currentState.isModuleConnected && !currentState.isWebSocketConnected) {
        notifyModuleNotConnected()
        return
    }
    val mySeq = ++dynamicSeq
    activeDynamicSeqs[item.id] = mySeq
    val fallbackValue = committedDynamicValues[item.id] ?: item.currentValue
    previewDynamicSlider(item.id, value)
    transientState.update {
        it.copy(connectionState = ConnectionBannerState.Sending("Mengirim ${item.label}..."))
    }
    viewModelScope.launch {
        activeCommandCount += 1
        try {
            when (val res = repository.executeDynamicSlider(item, value)) {
                is MotorCommandResult.Success -> {
                    committedDynamicValues[item.id] = value
                    applyTelemetryFromResponse(res.rawBody)
                    transientState.update {
                        it.copy(
                            isModuleConnected = true,
                            lastCommandLatencyMs = res.latencyMs,
                            connectionState = ConnectionBannerState.Online(
                                message = "${item.label} diperbarui",
                                latencyMs = res.latencyMs
                            )
                        )
                    }
                }
                is MotorCommandResult.Failure -> {
                    transientState.update { current ->
                        val nextOverrides = if (activeDynamicSeqs[item.id] == mySeq) {
                            val prev = current.dynamicOverrides[item.id] ?: DynamicFeatureOverride()
                            current.dynamicOverrides + (item.id to prev.copy(currentValue = fallbackValue))
                        } else {
                            current.dynamicOverrides
                        }
                        current.copy(
                            dynamicOverrides = nextOverrides,
                            connectionState = ConnectionBannerState.Offline(res.message)
                        )
                    }
                }
            }
        } finally {
            activeCommandCount = (activeCommandCount - 1).coerceAtLeast(0)
        }
    }
}

internal fun WifiMotorViewModel.performExecuteAction(
    action: MotorAction,
    onFinished: ((Boolean) -> Unit)? = null
) {
    // Hard Guardrail Isolasi Mode Motor vs Mobil:
    // Saat Mode Motor, fungsi khusus Mobil (CAR_*) tidak boleh bisa dieksekusi, dan sebaliknya.
    val isCarModeActive = uiState.value.isCarMode
    if (!isCarModeActive && action.isCarOnlyAction) {
        emitCommandFeedback("Fungsi khusus Mobil tidak tersedia saat Mode Motor.", isError = true)
        onFinished?.invoke(false)
        return
    }
    if (isCarModeActive && action.isMotorOnlyAction) {
        emitCommandFeedback("Fungsi khusus Motor tidak tersedia saat Mode Mobil.", isError = true)
        onFinished?.invoke(false)
        return
    }

    val isSafetyBypass = action == MotorAction.STATUS ||
        action == MotorAction.STARTER_RELEASE ||
        action == MotorAction.IGNITION_OFF ||
        action == MotorAction.CAR_ENGINE_STOP ||
        action == MotorAction.CAR_KONTAK_OFF ||
        action == MotorAction.MODE_AMAN ||
        action == MotorAction.CAR_MODE_AMAN ||
        action == MotorAction.CAR_SIRINE_OFF
    val nowMs = System.currentTimeMillis()
    if (!isSafetyBypass && (nowMs - lastActionDispatchAtMs) < 320L) {
        onFinished?.invoke(false)
        return
    }
    if (!isSafetyBypass) {
        lastActionDispatchAtMs = nowMs
    }

    val prevSnapshot = transientState.value
    val isConnectedLive = prevSnapshot.isModuleConnected || prevSnapshot.isWebSocketConnected
    if (action != MotorAction.STATUS && action != MotorAction.STARTER_RELEASE && !isConnectedLive) {
        notifyModuleNotConnected()
        onFinished?.invoke(false)
        return
    }
    val prevEngineStartedInCycle = engineStartedInCycle
    val currentSettings = uiState.value.settings
    val effectiveAutoStart = prevSnapshot.optimisticAutoStart ?: currentSettings.autoStartEnabled
    val effectiveSilence = prevSnapshot.optimisticSilenceMode ?: currentSettings.silenceMode
    val effectiveVibrationSensor = prevSnapshot.optimisticVibrationSensor ?: currentSettings.vibrationSensorEnabled
    val prevVibrationSensor = prevSnapshot.optimisticVibrationSensor
    val prevRssiThreshold = prevSnapshot.rssiThresholdDbm
    val wasConnected = prevSnapshot.isModuleConnected
    repository.triggerInstantActionFeedback(action)



    // Strict anti-2nd-command guard across all modes BEFORE network send
    if (action == MotorAction.DIRECT_START || action == MotorAction.ENGINE_START) {
        if (directStartInFlight) {
            emitCommandFeedback(message = "Proses menghidupkan motor sedang berjalan — perintah ke-2 ditolak", isError = false)
            onFinished?.invoke(true)
            return
        }
    }
    val hasKnownIgnitionState = isConnectedLive || ignitionSeq > 0L
    val hasKnownLockState = isConnectedLive || lockSeq > 0L
    val hasKnownRemoteState = isConnectedLive || remoteSeq > 0L
    val hasKnownAutoStartState = isConnectedLive || autoStartSeq > 0L || prevSnapshot.optimisticAutoStart != null
    val hasKnownSilenceState = isConnectedLive || silenceSeq > 0L || prevSnapshot.optimisticSilenceMode != null
    val hasKnownVibrationSensorState = isConnectedLive || vibrationSensorSeq > 0L || prevSnapshot.optimisticVibrationSensor != null
    val alreadyInStateMsg = when (action) {
        MotorAction.IGNITION_ON ->
            if (prevSnapshot.ignitionOn && !prevSnapshot.lockModeAman) "Kontak motor sudah ON — perintah ke-2 ditolak" else null
        MotorAction.IGNITION_OFF ->
            if (hasKnownIgnitionState && !prevSnapshot.ignitionOn && !prevSnapshot.warmUpTimer.isRunning) "Mesin dan kontak motor memang sudah mati" else null
        MotorAction.DIRECT_START ->
            if (!prevSnapshot.lockModeAman && prevSnapshot.ignitionOn && (engineStartedInCycle || prevSnapshot.engineStartedInCycle)) "Mesin motor sudah dalam keadaan hidup — perintah ke-2 ditolak" else null
        MotorAction.ENGINE_START ->
            if (prevSnapshot.ignitionOn && (engineStartedInCycle || prevSnapshot.engineStartedInCycle)) "Mesin motor sudah hidup — starter ke-2 ditolak" else null
        MotorAction.MODE_AMAN ->
            if (prevSnapshot.lockModeAman && !prevSnapshot.ignitionOn && prevSnapshot.alarmVibrationAlert == null) "Mode Aman sudah aktif — perintah ke-2 ditolak" else null
        MotorAction.MODE_NORMAL ->
            if (hasKnownLockState && !prevSnapshot.lockModeAman && prevSnapshot.alarmVibrationAlert == null) "Mode Normal sudah aktif — perintah ke-2 ditolak" else null
        MotorAction.AUTO_START_ON ->
            if (effectiveAutoStart) "Fitur Auto Start sudah ON — perintah ke-2 ditolak" else null
        MotorAction.AUTO_START_OFF ->
            if (hasKnownAutoStartState && !effectiveAutoStart) "Fitur Auto Start memang sudah OFF — perintah ke-2 ditolak" else null
        MotorAction.SILENCE ->
            if (effectiveSilence) "Mode Senyap sudah aktif — perintah ke-2 ditolak" else null
        MotorAction.SOUND ->
            if (hasKnownSilenceState && !effectiveSilence) "Mode Bersuara sudah aktif — perintah ke-2 ditolak" else null
        MotorAction.REMOTE_ON ->
            if (hasKnownRemoteState && prevSnapshot.remoteFisikOn) "Remote fisik sudah ON — perintah ke-2 ditolak" else null
        MotorAction.REMOTE_OFF ->
            if (hasKnownRemoteState && !prevSnapshot.remoteFisikOn) "Remote fisik memang sudah OFF — perintah ke-2 ditolak" else null
        MotorAction.VIBRATION_SENSOR_ON ->
            if (hasKnownVibrationSensorState && effectiveVibrationSensor) "Sensor Getar sudah ON — perintah ke-2 ditolak" else null
        MotorAction.VIBRATION_SENSOR_OFF ->
            if (hasKnownVibrationSensorState && !effectiveVibrationSensor) "Sensor Getar memang sudah OFF — perintah ke-2 ditolak" else null
        else -> null
    }
    if (alreadyInStateMsg != null) {
        emitCommandFeedback(message = alreadyInStateMsg, isError = false)
        onFinished?.invoke(true)
        return
    }

    val touchesJarak = action == MotorAction.JARAK_PLUS || action == MotorAction.JARAK_MIN
    if (touchesJarak) {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastJarakClickAtMs < WifiMotorViewModel.JARAK_COOLDOWN_MS) {
            onFinished?.invoke(false)
            return
        }
        if (action == MotorAction.JARAK_PLUS && prevRssiThreshold <= WifiMotorViewModel.MIN_RSSI_THRESHOLD_DBM) {
            val msg = "Sudah di batas jarak terjauh (${WifiMotorViewModel.describeRssiThreshold(WifiMotorViewModel.MIN_RSSI_THRESHOLD_DBM)})"
            transientState.update {
                it.copy(
                    connectionState = ConnectionBannerState.Online(
                        message = msg,
                        latencyMs = it.lastCommandLatencyMs ?: 1L
                    )
                )
            }
            emitCommandFeedback(message = msg, isError = false)
            onFinished?.invoke(true)
            return
        }
        if (action == MotorAction.JARAK_MIN && prevRssiThreshold >= WifiMotorViewModel.MAX_RSSI_THRESHOLD_DBM) {
            val msg = "Sudah di batas jarak terdekat (${WifiMotorViewModel.describeRssiThreshold(WifiMotorViewModel.MAX_RSSI_THRESHOLD_DBM)})"
            transientState.update {
                it.copy(
                    connectionState = ConnectionBannerState.Online(
                        message = msg,
                        latencyMs = it.lastCommandLatencyMs ?: 1L
                    )
                )
            }
            emitCommandFeedback(message = msg, isError = false)
            onFinished?.invoke(true)
            return
        }
        lastJarakClickAtMs = nowMs
    }

    if (action == MotorAction.FIND_MOTOR) {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastFindMotorClickAtMs < WifiMotorViewModel.FIND_MOTOR_COOLDOWN_MS) {
            emitCommandFeedback(message = "Cari Motor sedang berbunyi — tunggu sebentar", isError = false)
            onFinished?.invoke(true)
            return
        }
        lastFindMotorClickAtMs = nowMs
    }

    if (action == MotorAction.SEAT) {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastSeatClickAtMs < WifiMotorViewModel.SEAT_COOLDOWN_MS) {
            emitCommandFeedback(message = "Pembuka jok sedang bekerja — tunggu sebentar", isError = false)
            onFinished?.invoke(true)
            return
        }
        lastSeatClickAtMs = nowMs
    }

    if (action == MotorAction.IGNITION_OFF || action == MotorAction.MODE_AMAN || action == MotorAction.SLEEP) {
        engineStartedInCycle = false
        if (prevSnapshot.warmUpTimer.isRunning) {
            warmUpEndElapsedMs = 0L
            warmUpJob?.cancel()
            warmUpJob = null
            transientState.update { it.copy(warmUpTimer = WarmUpTimerState()) }
        }
    }

    val prevAutoStart = prevSnapshot.optimisticAutoStart
    val prevSilence = prevSnapshot.optimisticSilenceMode

    val touchesIgnition = action == MotorAction.IGNITION_ON ||
        action == MotorAction.IGNITION_OFF ||
        action == MotorAction.DIRECT_START ||
        action == MotorAction.ENGINE_START ||
        action == MotorAction.MODE_AMAN ||
        action == MotorAction.SLEEP
    val touchesLock = action == MotorAction.MODE_AMAN ||
        action == MotorAction.MODE_NORMAL ||
        action == MotorAction.IGNITION_ON ||
        action == MotorAction.DIRECT_START ||
        action == MotorAction.ENGINE_START
    val touchesRemote = action == MotorAction.REMOTE_ON || action == MotorAction.REMOTE_OFF
    val touchesAutoStart = action == MotorAction.AUTO_START_ON || action == MotorAction.AUTO_START_OFF
    val touchesSilence = action == MotorAction.SILENCE || action == MotorAction.SOUND
    val touchesVibrationSensor = action == MotorAction.VIBRATION_SENSOR_ON || action == MotorAction.VIBRATION_SENSOR_OFF

    val targetIgnitionOn = action == MotorAction.IGNITION_ON ||
        action == MotorAction.DIRECT_START ||
        action == MotorAction.ENGINE_START
    val targetLockModeAman = action == MotorAction.MODE_AMAN
    val targetRemoteOn = action == MotorAction.REMOTE_ON

    val myIgnitionSeq = if (touchesIgnition) (++ignitionSeq).also { inFlightIgnitionSeq = it } else 0L
    val myLockSeq = if (touchesLock) (++lockSeq).also { inFlightLockSeq = it } else 0L
    val myRemoteSeq = if (touchesRemote) (++remoteSeq).also { inFlightRemoteSeq = it } else 0L
    val myAutoStartSeq = if (touchesAutoStart) (++autoStartSeq).also { inFlightAutoStartSeq = it } else 0L
    val mySilenceSeq = if (touchesSilence) (++silenceSeq).also { inFlightSilenceSeq = it } else 0L
    val myVibrationSensorSeq = if (touchesVibrationSensor) (++vibrationSensorSeq).also { inFlightVibrationSensorSeq = it } else 0L
    val myRssiThresholdSeq = if (touchesJarak) ++rssiThresholdSeq else 0L

    val nextThresholdDbm = when (action) {
        MotorAction.JARAK_PLUS -> WifiMotorViewModel.stepRssiThreshold(prevRssiThreshold, isIncrease = true)
        MotorAction.JARAK_MIN -> WifiMotorViewModel.stepRssiThreshold(prevRssiThreshold, isIncrease = false)
        else -> prevRssiThreshold
    }

    val pulseId = WifiMotorViewModel.actionPulseIdFor(action)
    val nextPulseNonce = if (pulseId != null) ++actionPulseNonce else 0L

    transientState.update { current ->
        current.copy(
            connectionState = ConnectionBannerState.Sending("Mengirim ${action.label}..."),
            lastTriggeredActionId = pulseId,
            lastTriggeredActionNonce = nextPulseNonce,
            rssiThresholdDbm = if (touchesJarak) nextThresholdDbm else current.rssiThresholdDbm,
            ignitionOn = if (touchesIgnition) targetIgnitionOn else current.ignitionOn,
            engineStartedInCycle = if (touchesIgnition && !targetIgnitionOn) false else current.engineStartedInCycle,
            pendingVoiceShutdownConfirmation = if (touchesIgnition && !targetIgnitionOn) null else current.pendingVoiceShutdownConfirmation,
            lockModeAman = if (touchesLock) targetLockModeAman else current.lockModeAman,
            remoteFisikOn = if (touchesRemote) targetRemoteOn else current.remoteFisikOn,
            optimisticAutoStart = if (touchesAutoStart) {
                action == MotorAction.AUTO_START_ON
            } else current.optimisticAutoStart,
            optimisticSilenceMode = if (touchesSilence) {
                action == MotorAction.SILENCE
            } else current.optimisticSilenceMode,
            optimisticVibrationSensor = if (touchesVibrationSensor) {
                action == MotorAction.VIBRATION_SENSOR_ON
            } else current.optimisticVibrationSensor
        )
    }

    if (pulseId != null && nextPulseNonce > 0L) {
        viewModelScope.launch {
            delay(750L)
            transientState.update { current ->
                if (current.lastTriggeredActionNonce == nextPulseNonce) {
                    current.copy(
                        lastTriggeredActionId = null,
                        lastTriggeredActionNonce = 0L
                    )
                } else {
                    current
                }
            }
        }
    }

    val startIgnitionSeq = ignitionSeq
    val tracksStartFlight = action == MotorAction.DIRECT_START || action == MotorAction.ENGINE_START
    viewModelScope.launch {
        activeCommandCount += 1
        if (tracksStartFlight) directStartInFlight = true
        var commandSucceeded = false
        try {
            val result = repository.executeAction(action = action, triggerHaptic = false)
            when (result) {
                is MotorCommandResult.Success -> {
                    commandSucceeded = true
                    val statusAllowsEngine = result.parsedStatus == null ||
                        (!result.parsedStatus.triggerAlertVibration && result.parsedStatus.ignitionOn)
                    val isLatestIgnitionSeq = if (touchesIgnition) {
                        ignitionSeq == myIgnitionSeq
                    } else {
                        ignitionSeq == startIgnitionSeq
                    }
                    if (isLatestIgnitionSeq) {
                        if ((action == MotorAction.STARTER_PRESS ||
                                action == MotorAction.DIRECT_START ||
                                action == MotorAction.ENGINE_START) && statusAllowsEngine
                        ) {
                            engineStartedInCycle = true
                            transientState.update { it.copy(engineStartedInCycle = true) }
                        } else if (action == MotorAction.IGNITION_OFF ||
                            action == MotorAction.MODE_AMAN ||
                            action == MotorAction.SLEEP ||
                            !statusAllowsEngine
                        ) {
                            engineStartedInCycle = false
                            transientState.update { it.copy(engineStartedInCycle = false) }
                        }
                    }
                    hadActiveConnection = true
                    consecutivePollFailures = 0
                    stopAutoReconnectLoop()
                    ensureWebSocketConnected()

                    if (touchesIgnition && inFlightIgnitionSeq == myIgnitionSeq) inFlightIgnitionSeq = 0L
                    if (touchesLock && inFlightLockSeq == myLockSeq) inFlightLockSeq = 0L
                    if (touchesRemote && inFlightRemoteSeq == myRemoteSeq) inFlightRemoteSeq = 0L
                    if (touchesAutoStart && autoStartSeq == myAutoStartSeq) {
                        if (inFlightAutoStartSeq == myAutoStartSeq) inFlightAutoStartSeq = 0L
                        val committedAutoStart = action == MotorAction.AUTO_START_ON
                        repository.updateAutoStart(committedAutoStart)
                        transientState.update {
                            if (autoStartSeq == myAutoStartSeq) it.copy(optimisticAutoStart = committedAutoStart) else it
                        }
                    }
                    if (touchesSilence && silenceSeq == mySilenceSeq) {
                        if (inFlightSilenceSeq == mySilenceSeq) inFlightSilenceSeq = 0L
                        val committedSilence = action == MotorAction.SILENCE
                        repository.updateSilenceMode(committedSilence)
                        transientState.update {
                            if (silenceSeq == mySilenceSeq) it.copy(optimisticSilenceMode = committedSilence) else it
                        }
                    }
                    if (touchesVibrationSensor && vibrationSensorSeq == myVibrationSensorSeq) {
                        if (inFlightVibrationSensorSeq == myVibrationSensorSeq) inFlightVibrationSensorSeq = 0L
                        val committedVib = action == MotorAction.VIBRATION_SENSOR_ON
                        repository.updateVibrationSensorEnabled(committedVib)
                        transientState.update {
                            if (vibrationSensorSeq == myVibrationSensorSeq) it.copy(optimisticVibrationSensor = committedVib) else it
                        }
                    }

                    if (touchesJarak && rssiThresholdSeq == myRssiThresholdSeq) {
                        transientState.update { current ->
                            current.copy(rssiThresholdDbm = nextThresholdDbm)
                        }
                    }

                    if (result.parsedHandshake != null) {
                        transientState.update {
                            it.copy(
                                dynamicOverrides = emptyMap(),
                                handshakeStatusNote = "Perangkat dikenali (${result.parsedHandshake.features.size} fitur aktif)"
                            )
                        }
                    } else {
                        applyTelemetryFromResponse(result.rawBody)
                    }
                    val successBanner = when {
                        touchesJarak -> {
                            val activeDbm = transientState.value.rssiThresholdDbm
                            "Jarak Auto Start: ${WifiMotorViewModel.describeRssiThreshold(activeDbm)}"
                        }
                        action == MotorAction.AUTO_START_ON -> {
                            val activeDbm = transientState.value.rssiThresholdDbm
                            "Auto Start aktif (${WifiMotorViewModel.describeRssiThreshold(activeDbm)}) — mendekat otomatis hidup, menjauh otomatis mati"
                        }
                        action == MotorAction.FIND_MOTOR -> {
                            val motorLabel = uiState.value.selectedMotor?.name ?: "motor"
                            "Cari Motor aktif: bunyi penanda menyala di $motorLabel"
                        }
                        else -> "${action.label} berhasil"
                    }
                    applyParsedStatus(result.parsedStatus, result.latencyMs, successBanner)
                    if (action != MotorAction.STATUS && action != MotorAction.STARTER_RELEASE) {
                        emitCommandFeedback(message = successBanner, isError = false)
                    }
                    if (result.parsedStatus == null) {
                        transientState.update { current ->
                            current.copy(
                                isModuleConnected = true,
                                ignitionOn = if (touchesIgnition && ignitionSeq == myIgnitionSeq) {
                                    targetIgnitionOn
                                } else current.ignitionOn,
                                lockModeAman = if (touchesLock && lockSeq == myLockSeq) {
                                    targetLockModeAman
                                } else current.lockModeAman,
                                remoteFisikOn = if (touchesRemote && remoteSeq == myRemoteSeq) {
                                    targetRemoteOn
                                } else current.remoteFisikOn
                            )
                        }
                        if (action != MotorAction.STATUS &&
                            action != MotorAction.STARTER_PRESS &&
                            action != MotorAction.STARTER_RELEASE &&
                            !transientState.value.isWebSocketConnected
                        ) {
                            viewModelScope.launch {
                                delay(160L)
                                pollStatusSilently()
                            }
                        }
                    }
                    if (action == MotorAction.MODE_AMAN && repository.hasLocationPermission()) {
                        captureParkingSpotNow(silent = true)
                    }
                }
                is MotorCommandResult.Failure -> {
                    if (touchesIgnition && inFlightIgnitionSeq == myIgnitionSeq) inFlightIgnitionSeq = 0L
                    if (touchesLock && inFlightLockSeq == myLockSeq) inFlightLockSeq = 0L
                    if (touchesRemote && inFlightRemoteSeq == myRemoteSeq) inFlightRemoteSeq = 0L
                    if (touchesAutoStart && inFlightAutoStartSeq == myAutoStartSeq) inFlightAutoStartSeq = 0L
                    if (touchesSilence && inFlightSilenceSeq == mySilenceSeq) inFlightSilenceSeq = 0L
                    if (touchesVibrationSensor && inFlightVibrationSensorSeq == myVibrationSensorSeq) inFlightVibrationSensorSeq = 0L

                    fun TransientState.revertTouchedDomains(): TransientState = copy(
                        ignitionOn = if (touchesIgnition && ignitionSeq == myIgnitionSeq) prevSnapshot.ignitionOn else ignitionOn,
                        engineStartedInCycle = if ((touchesIgnition && ignitionSeq == myIgnitionSeq) || action == MotorAction.STARTER_PRESS) {
                            prevSnapshot.engineStartedInCycle
                        } else {
                            engineStartedInCycle
                        },
                        lockModeAman = if (touchesLock && lockSeq == myLockSeq) prevSnapshot.lockModeAman else lockModeAman,
                        remoteFisikOn = if (touchesRemote && remoteSeq == myRemoteSeq) prevSnapshot.remoteFisikOn else remoteFisikOn,
                        optimisticAutoStart = if (touchesAutoStart && autoStartSeq == myAutoStartSeq) prevAutoStart else optimisticAutoStart,
                        optimisticSilenceMode = if (touchesSilence && silenceSeq == mySilenceSeq) prevSilence else optimisticSilenceMode,
                        optimisticVibrationSensor = if (touchesVibrationSensor && vibrationSensorSeq == myVibrationSensorSeq) prevVibrationSensor else optimisticVibrationSensor,
                        rssiThresholdDbm = if (touchesJarak && rssiThresholdSeq == myRssiThresholdSeq) prevRssiThreshold else rssiThresholdDbm
                    )

                    fun restoreEngineStartedFlagIfNeeded() {
                        if ((touchesIgnition && ignitionSeq == myIgnitionSeq) || action == MotorAction.STARTER_PRESS) {
                            this@performExecuteAction.engineStartedInCycle = prevEngineStartedInCycle
                        }
                    }

                    val isAuthRejection = result.statusCode == 401 ||
                        result.statusCode == 404 ||
                        result.statusCode == 429
                    val isProtoRejection = result.statusCode == 400 || result.statusCode == 409

                    if (isAuthRejection) {
                        restoreEngineStartedFlagIfNeeded()
                        val authMsg = when (result.statusCode) {
                            429 -> "Terlalu banyak percobaan Kode salah — perangkat mengunci 20 detik."
                            else -> buildSerialMismatchMessage()
                        }
                        transientState.update { current ->
                            current.revertTouchedDomains().copy(
                                isModuleConnected = false,
                                isWebSocketConnected = false,
                                isStarterPressed = false,
                                connectionState = ConnectionBannerState.Offline(authMsg)
                            )
                        }
                        if (action != MotorAction.STARTER_RELEASE) {
                            emitCommandFeedback(message = authMsg, isError = true)
                        }
                    } else if (isProtoRejection) {
                        restoreEngineStartedFlagIfNeeded()
                        transientState.update { current ->
                            current.revertTouchedDomains().copy(
                                connectionState = ConnectionBannerState.Online(
                                    message = result.message,
                                    latencyMs = result.latencyMs
                                )
                            )
                        }
                        if (action != MotorAction.STARTER_RELEASE) {
                            emitCommandFeedback(message = result.message, isError = true)
                        }
                    } else if (!wasConnected) {
                        restoreEngineStartedFlagIfNeeded()
                        val liveSnapshot = refreshLocalNetworkNow()
                        val liveSettings = repository.getSettingsOnce()
                        val livePrefix = liveSnapshot.subnetPrefix
                        val subnetChanged = !livePrefix.isNullOrBlank() &&
                            !liveSettings.activeIp.startsWith("$livePrefix.")

                        transientState.update { current ->
                            current.revertTouchedDomains().copy(
                                isModuleConnected = false,
                                isWebSocketConnected = false,
                                isStarterPressed = false,
                                connectionState = ConnectionBannerState.Offline(result.message)
                            )
                        }
                        if (action != MotorAction.STARTER_RELEASE &&
                            liveSettings.autoIpMode &&
                            !transientState.value.scanState.isScanning &&
                            (liveSnapshot.isHotspotActive || liveSnapshot.isWifiConnected || liveSnapshot.allLocalSubnets.isNotEmpty())
                        ) {
                            emitCommandFeedback(
                                message = if (subnetChanged) {
                                    "Jaringan Hotspot berubah — otomatis mencari perangkat motor..."
                                } else {
                                    "Koneksi berubah — otomatis mencari perangkat motor..."
                                },
                                isError = false
                            )
                            autoScanAndSaveModuleIp(silent = false)
                        } else if (action != MotorAction.STARTER_RELEASE) {
                            emitCommandFeedback(
                                message = "${action.label} gagal — pastikan Hotspot HP aktif & perangkat motor menyala.",
                                isError = true,
                                showScanAction = true
                            )
                        }
                    } else {
                        val liveNet = refreshLocalNetworkNow()
                        val settings = repository.getSettingsOnce()
                        val stillReachable = isModuleStillReachable(settings)
                        val hasLan = liveNet.isHotspotActive || liveNet.isWifiConnected
                        val networkDropped = !hasLan && !stillReachable

                        if (stillReachable) {
                            val verifyRes = if (action != MotorAction.STATUS && action != MotorAction.STARTER_RELEASE) {
                                repository.executeAction(
                                    action = MotorAction.STATUS,
                                    triggerHaptic = false,
                                    overrideTimeoutMs = 1200,
                                    allowMdnsFallback = false
                                )
                            } else null

                            val verifiedBits = (verifyRes as? MotorCommandResult.Success)?.parsedStatus
                            val alreadyAppliedOnHardware = if (verifiedBits != null && !verifiedBits.triggerAlertVibration) {
                                when {
                                    touchesIgnition -> verifiedBits.ignitionOn == targetIgnitionOn
                                    touchesLock -> verifiedBits.lockModeAman == targetLockModeAman
                                    touchesAutoStart && verifiedBits.hasExtendedRemote ->
                                        verifiedBits.autoStartOn == (action == MotorAction.AUTO_START_ON)
                                    touchesRemote && verifiedBits.hasExtendedRemote ->
                                        verifiedBits.remoteOn == targetRemoteOn
                                    else -> false
                                }
                            } else {
                                false
                            }

                            if (verifyRes is MotorCommandResult.Success && alreadyAppliedOnHardware) {
                                commandSucceeded = true
                                if (touchesAutoStart && autoStartSeq == myAutoStartSeq) {
                                    val committedAutoStart = action == MotorAction.AUTO_START_ON
                                    repository.updateAutoStart(committedAutoStart)
                                    transientState.update { it.copy(optimisticAutoStart = committedAutoStart) }
                                }
                                if (touchesSilence && silenceSeq == mySilenceSeq) {
                                    val committedSilence = action == MotorAction.SILENCE
                                    repository.updateSilenceMode(committedSilence)
                                    transientState.update { it.copy(optimisticSilenceMode = committedSilence) }
                                }
                                applyParsedStatus(verifyRes.parsedStatus, verifyRes.latencyMs, "${action.label} berhasil")
                                emitCommandFeedback(message = "${action.label} berhasil", isError = false)
                            } else if (verifyRes is MotorCommandResult.Success) {
                                restoreEngineStartedFlagIfNeeded()
                                transientState.update { it.revertTouchedDomains() }
                                applyParsedStatus(verifyRes.parsedStatus, verifyRes.latencyMs, "Status motor tersinkron")
                                if (action != MotorAction.STATUS && action != MotorAction.STARTER_RELEASE) {
                                    emitCommandFeedback(
                                        message = "Sinyal sempat tertunda, status disinkronkan — coba tekan ${action.label} sekali lagi.",
                                        isError = true
                                    )
                                }
                            } else {
                                restoreEngineStartedFlagIfNeeded()
                                transientState.update { current ->
                                    current.revertTouchedDomains().copy(
                                        connectionState = ConnectionBannerState.Online(
                                            message = "Respon perangkat terlambat, status dikembalikan",
                                            latencyMs = result.latencyMs
                                        )
                                    )
                                }
                                if (action != MotorAction.STATUS && action != MotorAction.STARTER_RELEASE) {
                                    emitCommandFeedback(
                                        message = "Koneksi ke perangkat padat — coba tekan ${action.label} sekali lagi.",
                                        isError = true
                                    )
                                }
                            }
                        } else {
                            restoreEngineStartedFlagIfNeeded()
                            transientState.update { current ->
                                current.revertTouchedDomains().copy(
                                    isModuleConnected = false,
                                    isWebSocketConnected = false,
                                    isStarterPressed = false,
                                    connectionState = ConnectionBannerState.Offline(result.message)
                                )
                            }
                            if (action != MotorAction.STARTER_RELEASE) {
                                emitCommandFeedback(
                                    message = "Koneksi motor terputus — cek Hotspot HP lalu ketuk Sambung.",
                                    isError = true,
                                    showScanAction = true
                                )
                            }
                            triggerWalkAwayCheckIfNeeded(
                                wasConnected = true,
                                wasIgnitionOn = prevSnapshot.ignitionOn,
                                wasLockedAman = prevSnapshot.lockModeAman,
                                settings = settings
                            )
                            if (networkDropped) {
                                stopAutoReconnectLoop()
                                repository.suspendWebSocketForNetworkLoss("WiFi/Hotspot terputus")
                            } else if (settings.autoReconnectEnabled) {
                                startAutoReconnectLoop(immediate = false)
                            }
                        }
                    }
                }
            }
        } finally {
            if (tracksStartFlight) directStartInFlight = false
            if (touchesIgnition && inFlightIgnitionSeq == myIgnitionSeq) inFlightIgnitionSeq = 0L
            if (touchesLock && inFlightLockSeq == myLockSeq) inFlightLockSeq = 0L
            if (touchesRemote && inFlightRemoteSeq == myRemoteSeq) inFlightRemoteSeq = 0L
            if (touchesAutoStart && inFlightAutoStartSeq == myAutoStartSeq) inFlightAutoStartSeq = 0L
            if (touchesSilence && inFlightSilenceSeq == mySilenceSeq) inFlightSilenceSeq = 0L
            if (touchesVibrationSensor && inFlightVibrationSensorSeq == myVibrationSensorSeq) inFlightVibrationSensorSeq = 0L
            activeCommandCount = (activeCommandCount - 1).coerceAtLeast(0)
            onFinished?.invoke(commandSucceeded)
        }
    }
}

internal fun WifiMotorViewModel.applyParsedStatus(
    parsed: ModuleStatusBits?,
    latencyMs: Long,
    label: String
) {
    if (parsed != null) {
        if (parsed.triggerAlertVibration || !parsed.ignitionOn) {
            engineStartedInCycle = false
            if (inFlightIgnitionSeq == 0L && !warmUpAutoShutdownInFlight && transientState.value.warmUpTimer.isRunning) {
                warmUpEndElapsedMs = 0L
                warmUpJob?.cancel()
                warmUpJob = null
            }
        }
        if (!parsed.triggerAlertVibration &&
            parsed.hasExtendedRemote &&
            inFlightAutoStartSeq == 0L &&
            parsed.autoStartOn != (transientState.value.optimisticAutoStart ?: uiState.value.settings.autoStartEnabled)
        ) {
            viewModelScope.launch {
                repository.updateAutoStart(parsed.autoStartOn)
            }
        }
    }
    transientState.update { current ->
        val isSilentSync = label == "Status tersinkron"
        val stableOnlineState = (current.connectionState as? ConnectionBannerState.Online)
            ?.takeIf { isSilentSync && current.isModuleConnected && current.alarmVibrationAlert == null }
        val nextLatency = if (isSilentSync && current.isModuleConnected) {
            current.lastCommandLatencyMs ?: latencyMs
        } else {
            latencyMs
        }
        val next = when {
            parsed != null && parsed.triggerAlertVibration -> {
                current.copy(
                    isModuleConnected = true,
                    walkAwayAlertMessage = null,
                    lastCommandLatencyMs = nextLatency,
                    ignitionOn = false,
                    lockModeAman = true,
                    engineStartedInCycle = false,
                    warmUpTimer = WarmUpTimerState(),
                    pendingVoiceShutdownConfirmation = null,
                    alarmVibrationAlert = "Peringatan Mode Aman: Terdeteksi getaran atau upaya paksa kunci kontak saat Mode Aman aktif!",
                    connectionState = ConnectionBannerState.Online(
                        message = "PERINGATAN MODE AMAN • Kode 2",
                        latencyMs = nextLatency
                    )
                )
            }
            parsed != null -> {
                val nextIgn = if (inFlightIgnitionSeq == 0L) parsed.ignitionOn else current.ignitionOn
                current.copy(
                    isModuleConnected = true,
                    walkAwayAlertMessage = null,
                    alarmVibrationAlert = null,
                    lastCommandLatencyMs = nextLatency,
                    ignitionOn = nextIgn,
                    engineStartedInCycle = if (!nextIgn) false else current.engineStartedInCycle,
                    warmUpTimer = if (!nextIgn) WarmUpTimerState() else current.warmUpTimer,
                    pendingVoiceShutdownConfirmation = if (!nextIgn) null else current.pendingVoiceShutdownConfirmation,
                    lockModeAman = if (inFlightLockSeq == 0L) parsed.lockModeAman else current.lockModeAman,
                    hasExtendedRemote = parsed.hasExtendedRemote,
                    remoteFisikOn = if (parsed.hasExtendedRemote && inFlightRemoteSeq == 0L) {
                        parsed.remoteOn
                    } else {
                        current.remoteFisikOn
                    },
                    optimisticAutoStart = if (parsed.hasExtendedRemote && inFlightAutoStartSeq == 0L) {
                        parsed.autoStartOn
                    } else {
                        current.optimisticAutoStart
                    },
                    connectionState = stableOnlineState ?: ConnectionBannerState.Online(
                        message = "$label • Kode ${parsed.rawTitle}",
                        latencyMs = nextLatency
                    )
                )
            }
            else -> {
                current.copy(
                    isModuleConnected = true,
                    walkAwayAlertMessage = null,
                    lastCommandLatencyMs = nextLatency,
                    connectionState = stableOnlineState ?: ConnectionBannerState.Online(
                        message = label,
                        latencyMs = nextLatency
                    )
                )
            }
        }
        if (next == current) current else next
    }
    val latest = transientState.value
    repository.publishLiveSnapshot(
        ignitionOn = latest.ignitionOn,
        lockModeAman = latest.lockModeAman,
        remoteFisikOn = latest.remoteFisikOn,
        engineStartedInCycle = if (latest.ignitionOn) engineStartedInCycle else false
    )
}
