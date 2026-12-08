package com.sarama.motor

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.ui.components.CockpitAdaptiveBackground
import com.sarama.motor.ui.components.PinLockOverlay
import com.sarama.motor.ui.theme.WifiMotorTheme
import com.sarama.motor.viewmodel.WifiMotorViewModel
import kotlinx.coroutines.flow.MutableSharedFlow

class MainActivity : ComponentActivity() {
    @Volatile
    private var volumeVoiceShortcutActive: Boolean = false
    private var lastVolumeKeyCode: Int = 0
    private var lastVolumeKeyDownMs: Long = 0L
    private val volumeVoiceTriggerEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 2)

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (volumeVoiceShortcutActive &&
            event.action == KeyEvent.ACTION_DOWN &&
            event.repeatCount == 0 &&
            (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            val nowMs = SystemClock.elapsedRealtime()
            val delta = nowMs - lastVolumeKeyDownMs
            if (event.keyCode == lastVolumeKeyCode && delta in 40L..380L) {
                lastVolumeKeyDownMs = 0L
                HapticHelper.vibrateTick(this, strong = false)
                volumeVoiceTriggerEvents.tryEmit(Unit)
                return true
            }
            lastVolumeKeyCode = event.keyCode
            lastVolumeKeyDownMs = nowMs
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onResume() {
        super.onResume()
        HapticHelper.attachActivity(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HapticHelper.attachActivity(this)
        enableEdgeToEdge()
        val repository = (application as WifiMotorApp).repository
        setContent {
            val viewModel: WifiMotorViewModel = viewModel(
                factory = WifiMotorViewModel.Factory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(
                uiState.hasLoadedSettings,
                uiState.isPinUnlocked,
                uiState.settings.volumeVoiceShortcutEnabled
            ) {
                volumeVoiceShortcutActive = uiState.hasLoadedSettings &&
                    uiState.isPinUnlocked &&
                    uiState.settings.volumeVoiceShortcutEnabled
            }

            val systemInDark = isSystemInDarkTheme()
            val effectiveDarkTheme = uiState.settings.resolvedDarkTheme(systemInDark)

            WifiMotorTheme(
                darkTheme = effectiveDarkTheme,
                isCarMode = uiState.isCarMode,
                motorTheme = uiState.settings.motorTheme,
                carTheme = uiState.settings.carTheme
            ) {
                if (!uiState.hasLoadedSettings) {
                    CockpitAdaptiveBackground(
                        darkTheme = effectiveDarkTheme,
                        customBackgroundPath = uiState.settings.customBackgroundPath,
                        backgroundDimLevel = uiState.settings.backgroundDimLevel
                    )
                } else if (!uiState.isPinUnlocked) {
                    PinLockOverlay(
                        darkTheme = effectiveDarkTheme,
                        customBackgroundPath = uiState.settings.customBackgroundPath,
                        backgroundDimLevel = uiState.settings.backgroundDimLevel,
                        activeMotorName = uiState.selectedMotor?.name,
                        isCarMode = uiState.isCarMode,
                        hasPin = uiState.settings.hasAppPin,
                        hasPattern = uiState.settings.hasAppPattern,
                        preferredLockMethod = uiState.settings.effectivePrimaryLockMethod,
                        fingerprintEnabled = uiState.settings.fingerprintUnlockEnabled,
                        faceEnabled = uiState.settings.faceUnlockEnabled,
                        faceTemplateData = uiState.settings.faceTemplateData,
                        hideFaceCameraPreview = uiState.settings.hideFaceCameraPreview,
                        faceRequireEyesOpen = uiState.settings.faceRequireEyesOpen,
                        failedAttempts = uiState.lockFailedAttempts,
                        lockoutUntilElapsedMs = uiState.lockoutUntilElapsedMs,
                        maxAttempts = WifiMotorViewModel.MAX_LOCK_ATTEMPTS,
                        onVerifyPin = viewModel::verifyAppPinAsync,
                        onVerifyPattern = viewModel::verifyAppPatternAsync,
                        onBiometricUnlocked = viewModel::unlockViaBiometric
                    )
                } else {
                    WifiMotorAppRoot(
                        viewModel = viewModel,
                        volumeVoiceTriggerEvents = volumeVoiceTriggerEvents
                    )
                }
            }
        }
    }
}
