package com.sarama.motor.voice

import com.sarama.motor.data.MotorAction
import com.sarama.motor.network.DynamicFeatureItem

enum class VoiceAppAction(val label: String) {
    GLOVE_MODE_ON("Mode Stang Aktif"),
    GLOVE_MODE_OFF("Mode Stang Mati"),
    FLOATING_ON("Tombol Melayang Aktif"),
    FLOATING_OFF("Tombol Melayang Mati"),
    CAPTURE_PARKING("Simpan Lokasi Parkir"),
    QUICK_RECONNECT("Sambung Ulang Motor"),
    SCAN_MODULE_IP("Cari Motor"),
    KEEP_SCREEN_ON("Layar Tetap Nyala"),
    KEEP_SCREEN_OFF("Layar Normal"),
    HAPTIC_ON("Getar Sentuh Aktif"),
    HAPTIC_OFF("Getar Sentuh Mati"),
    DARK_THEME_ON("Mode Gelap Aktif"),
    DARK_THEME_OFF("Mode Terang Aktif"),
    AUTO_RECONNECT_ON("Sambung Otomatis Aktif"),
    AUTO_RECONNECT_OFF("Sambung Otomatis Mati"),
    WALK_AWAY_ON("Peringatan Menjauh Aktif"),
    WALK_AWAY_OFF("Peringatan Menjauh Mati"),
    ALARM_NOTIF_ON("Notif Mode Aman Aktif"),
    ALARM_NOTIF_OFF("Notif Mode Aman Mati"),
    KEEP_WARM_UP_RUNNING("Lanjutkan Mesin Tanpa Timer")
}

data class DynamicSwitchVoiceCommand(
    val feature: DynamicFeatureItem,
    val targetState: Boolean
)

data class OfflineMotorVoiceContext(
    val motorName: String,
    val isModuleConnected: Boolean,
    val ignitionOn: Boolean,
    val lockModeAman: Boolean,
    val autoStartEnabled: Boolean,
    val silenceMode: Boolean,
    val remoteFisikOn: Boolean,
    val customStartPhrase: String,
    val customStopPhrase: String,
    val customStartReply: String,
    val customStopReply: String,
    val isWarmUpRunning: Boolean = false,
    val gloveModeActive: Boolean = false,
    val floatingServiceRunning: Boolean = false,
    val keepScreenOn: Boolean = false,
    val hapticEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val autoReconnectEnabled: Boolean = true,
    val walkAwayAlertEnabled: Boolean = true,
    val alarmNotificationEnabled: Boolean = false,
    val vibrationSensorEnabled: Boolean = true,
    val customDynamicSwitches: List<DynamicFeatureItem> = emptyList(),
    val engineStartedInCycle: Boolean = false,
    val moduleRssi: Int? = null,
    val latencyMs: Long? = null,
    val isHotspotReady: Boolean = false,
    val isWebSocketConnected: Boolean = false,
    val isSerialConfigured: Boolean = true,
    val warmUpRemainingText: String? = null,
    val rssiThresholdLabel: String? = null,
    val hasExtendedRemote: Boolean = false,
    val brandModel: String = "",
    val dynamicGauges: List<DynamicFeatureItem> = emptyList(),
    val alarmVibrationAlert: String? = null,
    val authErrorMessage: String? = null,
    val isCarMode: Boolean = false,
    val hasSeatActuator: Boolean = true
)

data class OfflineVoiceDecision(
    val actions: List<MotorAction>,
    val reply: String,
    val understood: Boolean,
    val warmUpMinutes: Int? = null,
    val cancelWarmUp: Boolean = false,
    val appActions: List<VoiceAppAction> = emptyList(),
    val dynamicSwitchCommands: List<DynamicSwitchVoiceCommand> = emptyList()
)

internal data class ClauseMatch(
    val actions: List<MotorAction> = emptyList(),
    val appActions: List<VoiceAppAction> = emptyList(),
    val dynamicCommands: List<DynamicSwitchVoiceCommand> = emptyList(),
    val statusNote: String? = null
)
