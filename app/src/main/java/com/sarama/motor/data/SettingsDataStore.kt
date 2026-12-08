package com.sarama.motor.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.wifiMotorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "wifi_motor_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

enum class AccentTheme(
    val label: String,
    val previewColorHex: Long
) {
    DYNAMIC("Dinamis", 0xFF6750A4),
    AMBER("Oranye Sport", 0xFFFF6D00),
    RED("Merah Racing", 0xFFFF3B30),
    BLUE("Biru Elektrik", 0xFF2979FF),
    GREEN("Hijau Sport", 0xFF00E676),
    CYAN("Cyan Neon", 0xFF00E5FF);

    companion object {
        fun fromStored(value: String?): AccentTheme =
            entries.firstOrNull { it.name == value } ?: DYNAMIC
    }
}

enum class ShakeSensitivity(
    val label: String,
    val description: String,
    val thresholdMps2: Float
) {
    LOW("Rendah", "Perlu goyangan kuat & tegas • sangat aman di saku/jalan berlubang", 26.0f),
    MEDIUM("Sedang", "Standar harian • goyangan bolak-balik mantap", 19.0f),
    HIGH("Tinggi", "Responsif • goyangan ringan langsung aktif", 13.5f);

    companion object {
        fun fromStored(value: String?): ShakeSensitivity =
            entries.firstOrNull { it.name == value } ?: MEDIUM
    }
}

@Immutable
data class ParkingSpot(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val savedAtMs: Long,
    val motorName: String,
    val note: String = ""
)

enum class AppLockMethod(
    val label: String,
    val shortLabel: String
) {
    PIN("PIN 4 Digit", "PIN"),
    PATTERN("Pola (3×3)", "Pola");

    companion object {
        fun fromStored(value: String?): AppLockMethod =
            entries.firstOrNull { it.name == value } ?: PIN
    }
}

enum class AutoLockDelay(
    val shortLabel: String,
    val description: String,
    val delayMs: Long
) {
    IMMEDIATE("Langsung", "Langsung mengunci saat keluar aplikasi", 0L),
    SECONDS_15("15 dtk", "Mengunci 15 detik setelah keluar aplikasi", 15_000L),
    SECONDS_30("30 dtk", "Mengunci 30 detik setelah keluar aplikasi", 30_000L),
    MINUTE_1("1 mnt", "Mengunci 1 menit setelah keluar aplikasi", 60_000L);

    companion object {
        fun fromStored(value: String?): AutoLockDelay =
            entries.firstOrNull { it.name == value } ?: SECONDS_30
    }
}

enum class AppThemeMode(
    val label: String,
    val description: String
) {
    SYSTEM("Sistem", "Ikuti tema perangkat secara otomatis"),
    LIGHT("Terang", "Tampilan terang bersih untuk siang hari"),
    DARK("Gelap", "Tampilan gelap nyaman dan hemat daya");

    fun resolveIsDark(systemInDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemInDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun fromStored(value: String?): AppThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class NavMenuPosition(
    val label: String,
    val description: String
) {
    BOTTOM("Bawah", "Menu navigasi di bawah layar, nyaman untuk satu tangan"),
    TOP("Atas", "Menu ringkas di atas layar agar area kontrol bawah lebih lega"),
    SIDE_RAIL("Samping", "Rel navigasi di sisi kiri layar untuk akses cepat");

    companion object {
        fun fromStored(value: String?): NavMenuPosition =
            entries.firstOrNull { it.name == value } ?: BOTTOM
    }
}

enum class MenuLayoutStyle(
    val label: String,
    val badge: String,
    val description: String
) {
    CLASSIC(
        label = "Kokpit Utama",
        badge = "Standar",
        description = "Kokpit utama dengan tampilan kendaraan, tombol hidup/mati cincin LED, dan panel kendali lengkap"
    ),
    MODERN_COMPACT(
        label = "Kaca Melayang",
        badge = "Ringkas",
        description = "Tampilan minimalis melayang dengan bilah Kunci | Hidupkan | Buka dan kartu status cepat"
    ),
    SPORT_HUD(
        label = "Panel Telemetri",
        badge = "Sport",
        description = "Panel informasi 3 kolom (Aki, Sinyal, Status), tampilan siku tegas, dan geser untuk menghidupkan mesin"
    ),
    MINIMAL_ZEN(
        label = "Satu Tangan",
        badge = "1 Jempol",
        description = "Tata letak ergonomis satu jempol: tampilan kendaraan bersih di atas, semua tombol utama di bawah"
    );

    val usesCompactFourTabs: Boolean
        get() = this != CLASSIC

    companion object {
        fun fromStored(value: String?): MenuLayoutStyle =
            entries.firstOrNull { it.name == value } ?: CLASSIC
    }
}

enum class VehicleMode(
    val label: String,
    val shortLabel: String,
    val description: String
) {
    AUTO("Otomatis (Kode Unit)", "Oto", "Deteksi otomatis berdasarkan kode unit modul: mobil atau sepeda motor"),
    MOTOR("Mode Motor", "Motor", "Tampilkan kokpit dan perintah khusus sepeda motor"),
    CAR("Mode Mobil", "Mobil", "Tampilkan kokpit dan perintah khusus mobil (Kelistrikan, Kontak, Starter, Kunci Sentral, Sein)");

    companion object {
        fun fromStored(value: String?): VehicleMode =
            entries.firstOrNull { it.name == value } ?: AUTO

        fun isCarSerial(serial: String?): Boolean =
            serial?.trim()?.uppercase()?.startsWith("CAR") == true

        fun isCarCategory(category: String?): Boolean {
            val c = category?.trim()?.lowercase().orEmpty()
            return c.contains("mobil") || c.contains("car") || c.contains("suv") ||
                c.contains("mpv") || c.contains("sedan") || c.contains("pickup")
        }

        fun resolveEffective(
            preferred: VehicleMode,
            motor: MotorEntity?,
            liveVehicleType: String = "",
            deviceSerialFallback: String = ""
        ): VehicleMode = when (preferred) {
            MOTOR -> MOTOR
            CAR -> CAR
            AUTO -> {
                val serial = motor?.serialNumber?.ifBlank { deviceSerialFallback } ?: deviceSerialFallback
                when {
                    liveVehicleType.equals("car", ignoreCase = true) -> CAR
                    isCarSerial(serial) -> CAR
                    isCarCategory(motor?.category) -> CAR
                    else -> MOTOR
                }
            }
        }
    }
}

@Immutable
data class AppSettings(
    val activeIp: String = "192.168.43.100",
    val activePort: Int = 80,
    val lastConnectedIp: String = "",
    val lastConnectedPort: Int = 80,
    val autoIpMode: Boolean = true,
    val deviceSerial: String = "",
    val vehicleMode: VehicleMode = VehicleMode.AUTO,
    val appPin: String = "",
    val appPattern: String = "",
    val preferredLockMethod: AppLockMethod = AppLockMethod.PIN,
    val requireAppPin: Boolean = false,
    val biometricUnlockEnabled: Boolean = false,
    val fingerprintUnlockEnabled: Boolean = false,
    val fingerprintMotorControlEnabled: Boolean = false,
    val autoLockDelay: AutoLockDelay = AutoLockDelay.SECONDS_30,
    val safeHoldButtonsEnabled: Boolean = true,
    val alarmNotificationEnabled: Boolean = true,
    val walkAwayAlertEnabled: Boolean = true,
    val firstRunSetupCompleted: Boolean = false,
    val voiceStartCommand: String = "hidupkan motor",
    val voiceStopCommand: String = "matikan motor",
    val voiceStartReply: String = "ok, motor akan dihidupkan",
    val voiceStopReply: String = "motor dimatikan",
    val smartOfflineVoiceEnabled: Boolean = true,
    val voiceShutdownConfirmEnabled: Boolean = true,
    val autoStartEnabled: Boolean = false,
    val silenceMode: Boolean = false,
    val vibrationSensorEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val navMenuPosition: NavMenuPosition = NavMenuPosition.BOTTOM,
    val menuLayoutStyle: MenuLayoutStyle = MenuLayoutStyle.CLASSIC,
    val accentTheme: AccentTheme = AccentTheme.DYNAMIC,
    val motorTheme: com.sarama.motor.ui.theme.MotorCockpitTheme = com.sarama.motor.ui.theme.MotorCockpitTheme.MOTOSPORT_CYAN,
    val carTheme: com.sarama.motor.ui.theme.CarCockpitTheme = com.sarama.motor.ui.theme.CarCockpitTheme.EXECUTIVE_CHAMPAGNE,
    val carAuxWindowMode: Boolean = false,
    val carAutoWindowOnLock: Boolean = true,
    val aux1Config: AuxChannelConfig = AuxChannelConfig.defaultAux1(),
    val aux2Config: AuxChannelConfig = AuxChannelConfig.defaultAux2(),
    val valetModeEnabled: Boolean = false,
    val serviceOilDateMs: Long = 0L,
    val serviceIntervalDays: Int = 60,
    val serviceNote: String = "",
    val batteryHistoryCsv: String = "",
    val keepScreenOn: Boolean = false,
    val autoReconnectEnabled: Boolean = true,
    val backgroundDiscoveryEnabled: Boolean = true,
    val shakeToControlEnabled: Boolean = false,
    val shakeSensitivity: ShakeSensitivity = ShakeSensitivity.MEDIUM,
    val floatingServiceRunning: Boolean = false,
    val customBackgroundPath: String = "",
    val backgroundDimLevel: Float = 0.45f,
    val lastParkingSpot: ParkingSpot? = null,
    val starterCrankMs: Int = DEFAULT_STARTER_CRANK_MS,
    val fuelPumpDelayMs: Int = DEFAULT_FUEL_PUMP_DELAY_MS,
    val lockFailedAttempts: Int = 0,
    val lockoutUntilWallMs: Long = 0L,
    val keystoreRecoveryNeeded: Boolean = false
) {
    val hasValidSerial: Boolean
        get() = deviceSerial.length >= 6

    fun resolvedDarkTheme(systemInDark: Boolean): Boolean = themeMode.resolveIsDark(systemInDark)

    val isSerialConfigured: Boolean
        get() = hasValidSerial

    val hasAppPin: Boolean
        get() = LocalCryptoHelper.isValidStoredPin(appPin)

    val hasAppPattern: Boolean
        get() = LocalCryptoHelper.isValidStoredPattern(appPattern)

    val hasAnyAppLockCredential: Boolean
        get() = hasAppPin || hasAppPattern || fingerprintUnlockEnabled

    val effectivePrimaryLockMethod: AppLockMethod
        get() = when {
            preferredLockMethod == AppLockMethod.PATTERN && hasAppPattern -> AppLockMethod.PATTERN
            preferredLockMethod == AppLockMethod.PIN && hasAppPin -> AppLockMethod.PIN
            hasAppPattern -> AppLockMethod.PATTERN
            else -> AppLockMethod.PIN
        }

    val anyBiometricEnabled: Boolean
        get() = fingerprintUnlockEnabled

    companion object {
        const val DEFAULT_STARTER_CRANK_MS = 1000
        const val MIN_STARTER_CRANK_MS = 400
        const val MAX_STARTER_CRANK_MS = 2500
        const val DEFAULT_FUEL_PUMP_DELAY_MS = 2500
        const val MIN_FUEL_PUMP_DELAY_MS = 0
        const val MAX_FUEL_PUMP_DELAY_MS = 4000
    }
}

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val ACTIVE_IP = stringPreferencesKey("active_ip")
        val ACTIVE_PORT = intPreferencesKey("active_port")
        val LAST_CONNECTED_IP = stringPreferencesKey("last_connected_ip")
        val LAST_CONNECTED_PORT = intPreferencesKey("last_connected_port")
        val AUTO_IP_MODE = booleanPreferencesKey("auto_ip_mode")
        val DEVICE_SERIAL = stringPreferencesKey("device_serial")
        val APP_PIN = stringPreferencesKey("app_pin")
        val APP_PATTERN = stringPreferencesKey("app_pattern")
        val PREFERRED_LOCK_METHOD = stringPreferencesKey("preferred_lock_method")
        val REQUIRE_APP_PIN = booleanPreferencesKey("require_app_pin")
        val BIOMETRIC_UNLOCK = booleanPreferencesKey("biometric_unlock")
        val FINGERPRINT_UNLOCK = booleanPreferencesKey("fingerprint_unlock")
        val AUTO_LOCK_DELAY = stringPreferencesKey("auto_lock_delay")
        val SAFE_HOLD_BUTTONS = booleanPreferencesKey("safe_hold_buttons")
        val FINGERPRINT_MOTOR_CONTROL_ENABLED = booleanPreferencesKey("fingerprint_motor_control_enabled")
        val ALARM_NOTIFICATION = booleanPreferencesKey("alarm_notification")
        val WALK_AWAY_ALERT = booleanPreferencesKey("walk_away_alert")
        val FIRST_RUN_SETUP_COMPLETED = booleanPreferencesKey("first_run_setup_completed")
        val VOICE_START_CMD = stringPreferencesKey("voice_start_cmd")
        val VOICE_STOP_CMD = stringPreferencesKey("voice_stop_cmd")
        val VOICE_START_REPLY = stringPreferencesKey("voice_start_reply")
        val VOICE_STOP_REPLY = stringPreferencesKey("voice_stop_reply")
        val SMART_OFFLINE_VOICE_ENABLED = booleanPreferencesKey("smart_offline_voice_enabled")
        val VOICE_SHUTDOWN_CONFIRM = booleanPreferencesKey("voice_shutdown_confirm")
        val AUTO_START_ENABLED = booleanPreferencesKey("auto_start_enabled")
        val SILENCE_MODE = booleanPreferencesKey("silence_mode")
        val VIBRATION_SENSOR_ENABLED = booleanPreferencesKey("vibration_sensor_enabled")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NAV_MENU_POSITION = stringPreferencesKey("nav_menu_position")
        val MENU_LAYOUT_STYLE = stringPreferencesKey("menu_layout_style")
        val VEHICLE_MODE = stringPreferencesKey("vehicle_mode")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val MOTOR_THEME = stringPreferencesKey("motor_cockpit_theme")
        val CAR_THEME = stringPreferencesKey("car_cockpit_theme")
        val CAR_AUX_WINDOW_MODE = booleanPreferencesKey("car_aux_window_mode")
        val CAR_AUTO_WINDOW_ON_LOCK = booleanPreferencesKey("car_auto_window_on_lock")
        val AUX1_CONFIG_CSV = stringPreferencesKey("aux1_config_csv")
        val AUX2_CONFIG_CSV = stringPreferencesKey("aux2_config_csv")
        val VALET_MODE_ENABLED = booleanPreferencesKey("valet_mode_enabled")
        val SERVICE_OIL_DATE_MS = longPreferencesKey("service_oil_date_ms")
        val SERVICE_INTERVAL_DAYS = intPreferencesKey("service_interval_days")
        val SERVICE_NOTE = stringPreferencesKey("service_note")
        val BATTERY_HISTORY_CSV = stringPreferencesKey("battery_history_csv")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val AUTO_RECONNECT_ENABLED = booleanPreferencesKey("auto_reconnect_enabled")
        val BACKGROUND_DISCOVERY_ENABLED = booleanPreferencesKey("background_discovery_enabled")
        val SHAKE_TO_CONTROL_ENABLED = booleanPreferencesKey("shake_to_control_enabled")
        val SHAKE_SENSITIVITY = stringPreferencesKey("shake_sensitivity")
        val FLOATING_RUNNING = booleanPreferencesKey("floating_running")
        val CUSTOM_BACKGROUND_PATH = stringPreferencesKey("custom_background_path")
        val BACKGROUND_DIM_LEVEL = floatPreferencesKey("background_dim_level")
        val PARKING_LAT = doublePreferencesKey("parking_lat")
        val PARKING_LNG = doublePreferencesKey("parking_lng")
        val PARKING_ACCURACY = floatPreferencesKey("parking_accuracy")
        val PARKING_SAVED_AT = longPreferencesKey("parking_saved_at")
        val PARKING_MOTOR_NAME = stringPreferencesKey("parking_motor_name")
        val PARKING_NOTE = stringPreferencesKey("parking_note")
        val STARTER_CRANK_MS = intPreferencesKey("starter_crank_ms")
        val FUEL_PUMP_DELAY_MS = intPreferencesKey("fuel_pump_delay_ms")
        val LOCK_FAILED_ATTEMPTS = intPreferencesKey("lock_failed_attempts")
        val LOCKOUT_UNTIL_WALL_MS = longPreferencesKey("lockout_until_wall_ms")
    }

    val settingsFlow: Flow<AppSettings> = context.wifiMotorDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
        val pLat = prefs[Keys.PARKING_LAT]
        val pLng = prefs[Keys.PARKING_LNG]
        val pTime = prefs[Keys.PARKING_SAVED_AT] ?: 0L
        val parkingSpot = if (pLat != null && pLng != null && pTime > 0L) {
            ParkingSpot(
                latitude = pLat,
                longitude = pLng,
                accuracyMeters = prefs[Keys.PARKING_ACCURACY] ?: 0f,
                savedAtMs = pTime,
                motorName = prefs[Keys.PARKING_MOTOR_NAME] ?: "Bikora SmartKey",
                note = prefs[Keys.PARKING_NOTE] ?: ""
            )
        } else null

        val serialDecrypt = LocalCryptoHelper.decryptAtRestDetailed(prefs[Keys.DEVICE_SERIAL] ?: "")
        val storedSerial = serialDecrypt.value
        val storedPin = prefs[Keys.APP_PIN] ?: ""
        val storedPattern = prefs[Keys.APP_PATTERN] ?: ""
        val keystoreRecoveryNeeded = serialDecrypt.failed
        val fingerprintEnabled = prefs[Keys.FINGERPRINT_UNLOCK] ?: false
        val hasPinCredential = LocalCryptoHelper.isValidStoredPin(storedPin)
        val hasPatternCredential = LocalCryptoHelper.isValidStoredPattern(storedPattern)
        AppSettings(
            activeIp = prefs[Keys.ACTIVE_IP] ?: "192.168.43.100",
            activePort = prefs[Keys.ACTIVE_PORT] ?: 80,
            lastConnectedIp = prefs[Keys.LAST_CONNECTED_IP] ?: "",
            lastConnectedPort = prefs[Keys.LAST_CONNECTED_PORT] ?: 80,
            autoIpMode = prefs[Keys.AUTO_IP_MODE] ?: true,
            deviceSerial = storedSerial,
            appPin = storedPin,
            appPattern = storedPattern,
            preferredLockMethod = AppLockMethod.fromStored(prefs[Keys.PREFERRED_LOCK_METHOD]),
            requireAppPin = prefs[Keys.REQUIRE_APP_PIN] ?: false,
            biometricUnlockEnabled = fingerprintEnabled,
            fingerprintUnlockEnabled = fingerprintEnabled,
            fingerprintMotorControlEnabled = prefs[Keys.FINGERPRINT_MOTOR_CONTROL_ENABLED] ?: false,
            autoLockDelay = AutoLockDelay.fromStored(prefs[Keys.AUTO_LOCK_DELAY]),
            safeHoldButtonsEnabled = prefs[Keys.SAFE_HOLD_BUTTONS] ?: true,
            alarmNotificationEnabled = prefs[Keys.ALARM_NOTIFICATION] ?: true,
            walkAwayAlertEnabled = prefs[Keys.WALK_AWAY_ALERT] ?: true,
            firstRunSetupCompleted = prefs[Keys.FIRST_RUN_SETUP_COMPLETED]
                ?: (storedSerial.length >= 6 || hasPinCredential || hasPatternCredential || fingerprintEnabled),
            voiceStartCommand = prefs[Keys.VOICE_START_CMD] ?: "hidupkan motor",
            voiceStopCommand = prefs[Keys.VOICE_STOP_CMD] ?: "matikan motor",
            voiceStartReply = prefs[Keys.VOICE_START_REPLY] ?: "ok, motor akan dihidupkan",
            voiceStopReply = prefs[Keys.VOICE_STOP_REPLY] ?: "motor dimatikan",
            smartOfflineVoiceEnabled = prefs[Keys.SMART_OFFLINE_VOICE_ENABLED] ?: true,
            voiceShutdownConfirmEnabled = prefs[Keys.VOICE_SHUTDOWN_CONFIRM] ?: true,
            autoStartEnabled = prefs[Keys.AUTO_START_ENABLED] ?: false,
            silenceMode = prefs[Keys.SILENCE_MODE] ?: false,
            vibrationSensorEnabled = prefs[Keys.VIBRATION_SENSOR_ENABLED] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            themeMode = prefs[Keys.THEME_MODE]?.let { AppThemeMode.fromStored(it) }
                ?: when (prefs[Keys.DARK_THEME]) {
                    true -> AppThemeMode.DARK
                    false -> AppThemeMode.LIGHT
                    null -> AppThemeMode.SYSTEM
                },
            navMenuPosition = NavMenuPosition.fromStored(prefs[Keys.NAV_MENU_POSITION]),
            menuLayoutStyle = MenuLayoutStyle.fromStored(prefs[Keys.MENU_LAYOUT_STYLE]),
            vehicleMode = VehicleMode.fromStored(prefs[Keys.VEHICLE_MODE]),
            accentTheme = AccentTheme.fromStored(prefs[Keys.ACCENT_THEME]),
            motorTheme = prefs[Keys.MOTOR_THEME]?.let { com.sarama.motor.ui.theme.MotorCockpitTheme.fromStored(it) }
                ?: com.sarama.motor.ui.theme.MotorCockpitTheme.MOTOSPORT_CYAN,
            carTheme = prefs[Keys.CAR_THEME]?.let { com.sarama.motor.ui.theme.CarCockpitTheme.fromStored(it) }
                ?: com.sarama.motor.ui.theme.CarCockpitTheme.EXECUTIVE_CHAMPAGNE,
            carAuxWindowMode = prefs[Keys.CAR_AUX_WINDOW_MODE] ?: false,
            carAutoWindowOnLock = prefs[Keys.CAR_AUTO_WINDOW_ON_LOCK] ?: true,
            aux1Config = AuxChannelConfig.fromStored(prefs[Keys.AUX1_CONFIG_CSV], AuxChannelConfig.defaultAux1()),
            aux2Config = AuxChannelConfig.fromStored(prefs[Keys.AUX2_CONFIG_CSV], AuxChannelConfig.defaultAux2()),
            valetModeEnabled = prefs[Keys.VALET_MODE_ENABLED] ?: false,
            serviceOilDateMs = (prefs[Keys.SERVICE_OIL_DATE_MS] ?: 0L).coerceAtLeast(0L),
            serviceIntervalDays = (prefs[Keys.SERVICE_INTERVAL_DAYS] ?: 60).coerceIn(7, 365),
            serviceNote = prefs[Keys.SERVICE_NOTE] ?: "",
            batteryHistoryCsv = prefs[Keys.BATTERY_HISTORY_CSV] ?: "",
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            autoReconnectEnabled = prefs[Keys.AUTO_RECONNECT_ENABLED] ?: true,
            backgroundDiscoveryEnabled = prefs[Keys.BACKGROUND_DISCOVERY_ENABLED] ?: true,
            shakeToControlEnabled = prefs[Keys.SHAKE_TO_CONTROL_ENABLED] ?: false,
            shakeSensitivity = ShakeSensitivity.fromStored(prefs[Keys.SHAKE_SENSITIVITY]),
            floatingServiceRunning = prefs[Keys.FLOATING_RUNNING] ?: false,
            customBackgroundPath = prefs[Keys.CUSTOM_BACKGROUND_PATH] ?: "",
            backgroundDimLevel = (prefs[Keys.BACKGROUND_DIM_LEVEL] ?: 0.45f).coerceIn(0.15f, 0.85f),
            lastParkingSpot = parkingSpot,
            starterCrankMs = (prefs[Keys.STARTER_CRANK_MS] ?: AppSettings.DEFAULT_STARTER_CRANK_MS)
                .coerceIn(AppSettings.MIN_STARTER_CRANK_MS, AppSettings.MAX_STARTER_CRANK_MS),
            fuelPumpDelayMs = (prefs[Keys.FUEL_PUMP_DELAY_MS] ?: AppSettings.DEFAULT_FUEL_PUMP_DELAY_MS)
                .coerceIn(AppSettings.MIN_FUEL_PUMP_DELAY_MS, AppSettings.MAX_FUEL_PUMP_DELAY_MS),
            lockFailedAttempts = (prefs[Keys.LOCK_FAILED_ATTEMPTS] ?: 0).coerceAtLeast(0),
            lockoutUntilWallMs = (prefs[Keys.LOCKOUT_UNTIL_WALL_MS] ?: 0L).coerceAtLeast(0L),
            keystoreRecoveryNeeded = keystoreRecoveryNeeded
        )
    }

    suspend fun getSettingsOnce(): AppSettings = settingsFlow.first()

    suspend fun updateIpAndPort(ip: String, port: Int) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_IP] = ip.trim()
            prefs[Keys.ACTIVE_PORT] = port.coerceIn(1, 65535)
        }
    }

    suspend fun updateLastConnectedIp(ip: String, port: Int) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.LAST_CONNECTED_IP] = ip.trim()
            prefs[Keys.LAST_CONNECTED_PORT] = port.coerceIn(1, 65535)
        }
    }

    suspend fun updateAutoIpMode(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.AUTO_IP_MODE] = enabled
        }
    }

    suspend fun updateDeviceSerial(serial: String) {
        val clean = serial.trim()
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.DEVICE_SERIAL] = LocalCryptoHelper.encryptAtRest(clean)
        }
    }

    suspend fun updateMotorConnectionSettings(
        ip: String,
        port: Int,
        serial: String,
        autoIpMode: Boolean? = null
    ) {
        val cleanSerial = serial.trim()
        context.wifiMotorDataStore.edit { prefs ->
            if (autoIpMode != null) {
                prefs[Keys.AUTO_IP_MODE] = autoIpMode
            }
            prefs[Keys.ACTIVE_IP] = ip.trim()
            prefs[Keys.ACTIVE_PORT] = port.coerceIn(1, 65535)
            prefs[Keys.DEVICE_SERIAL] = LocalCryptoHelper.encryptAtRest(cleanSerial)
        }
    }

    suspend fun updateAppPin(pin: String, requireOnLaunch: Boolean) {
        val storedPin = LocalCryptoHelper.hashPinIfNeeded(pin)
        val hasPin = LocalCryptoHelper.isValidStoredPin(storedPin)
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.APP_PIN] = storedPin
            val hasPattern = LocalCryptoHelper.isValidStoredPattern(prefs[Keys.APP_PATTERN] ?: "")
            if (hasPin) {
                prefs[Keys.REQUIRE_APP_PIN] = requireOnLaunch
                if (!hasPattern) {
                    prefs[Keys.PREFERRED_LOCK_METHOD] = AppLockMethod.PIN.name
                }
            } else {
                prefs[Keys.REQUIRE_APP_PIN] = if (hasPattern) (prefs[Keys.REQUIRE_APP_PIN] ?: false) else false
                if (hasPattern) {
                    prefs[Keys.PREFERRED_LOCK_METHOD] = AppLockMethod.PATTERN.name
                }
            }
        }
    }

    suspend fun updateAppPattern(pattern: String, requireOnLaunch: Boolean) {
        val storedPattern = LocalCryptoHelper.hashPatternIfNeeded(pattern)
        val validPattern = LocalCryptoHelper.isValidStoredPattern(storedPattern)
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.APP_PATTERN] = storedPattern
            val hasPin = LocalCryptoHelper.isValidStoredPin(prefs[Keys.APP_PIN] ?: "")
            if (validPattern) {
                prefs[Keys.REQUIRE_APP_PIN] = requireOnLaunch
                prefs[Keys.PREFERRED_LOCK_METHOD] = AppLockMethod.PATTERN.name
            } else {
                prefs[Keys.REQUIRE_APP_PIN] = if (hasPin) (prefs[Keys.REQUIRE_APP_PIN] ?: false) else false
                if (hasPin) {
                    prefs[Keys.PREFERRED_LOCK_METHOD] = AppLockMethod.PIN.name
                }
            }
        }
    }

    suspend fun updatePreferredLockMethod(method: AppLockMethod) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LOCK_METHOD] = method.name
        }
    }

    suspend fun updateRequireAppPin(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.REQUIRE_APP_PIN] = enabled
        }
    }

    suspend fun updateBiometricUnlock(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_UNLOCK] = enabled
            prefs[Keys.FINGERPRINT_UNLOCK] = enabled
        }
    }

    suspend fun updateFingerprintUnlock(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.FINGERPRINT_UNLOCK] = enabled
            prefs[Keys.BIOMETRIC_UNLOCK] = enabled
        }
    }

    suspend fun updateAutoLockDelay(delay: AutoLockDelay) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.AUTO_LOCK_DELAY] = delay.name
        }
    }

    suspend fun updateSafeHoldButtons(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.SAFE_HOLD_BUTTONS] = enabled
        }
    }

    suspend fun updateAlarmNotificationEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.ALARM_NOTIFICATION] = enabled
        }
    }

    suspend fun updateFingerprintMotorControlEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.FINGERPRINT_MOTOR_CONTROL_ENABLED] = enabled
        }
    }

    suspend fun updateFirstRunSetupCompleted(completed: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.FIRST_RUN_SETUP_COMPLETED] = completed
        }
    }

    suspend fun updateVoiceSettings(
        startCmd: String,
        stopCmd: String,
        startReply: String,
        stopReply: String
    ) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.VOICE_START_CMD] = startCmd.trim().lowercase().ifEmpty { "hidupkan motor" }
            prefs[Keys.VOICE_STOP_CMD] = stopCmd.trim().lowercase().ifEmpty { "matikan motor" }
            prefs[Keys.VOICE_START_REPLY] = startReply.trim().ifEmpty { "ok, motor akan dihidupkan" }
            prefs[Keys.VOICE_STOP_REPLY] = stopReply.trim().ifEmpty { "motor dimatikan" }
        }
    }

    suspend fun updateSmartOfflineVoiceEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.SMART_OFFLINE_VOICE_ENABLED] = enabled
        }
    }

    suspend fun updateVoiceShutdownConfirmEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.VOICE_SHUTDOWN_CONFIRM] = enabled
        }
    }

    suspend fun updateAutoStart(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.AUTO_START_ENABLED] = enabled
        }
    }

    suspend fun updateSilenceMode(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.SILENCE_MODE] = enabled
        }
    }

    suspend fun updateVibrationSensorEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.VIBRATION_SENSOR_ENABLED] = enabled
        }
    }

    suspend fun updateHaptic(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.HAPTIC_ENABLED] = enabled
        }
    }

    suspend fun updateDarkTheme(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
            prefs[Keys.THEME_MODE] = if (enabled) AppThemeMode.DARK.name else AppThemeMode.LIGHT.name
        }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
            when (mode) {
                AppThemeMode.DARK -> prefs[Keys.DARK_THEME] = true
                AppThemeMode.LIGHT -> prefs[Keys.DARK_THEME] = false
                AppThemeMode.SYSTEM -> Unit
            }
        }
    }

    suspend fun updateNavMenuPosition(position: NavMenuPosition) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.NAV_MENU_POSITION] = position.name
        }
    }

    suspend fun updateMenuLayoutStyle(style: MenuLayoutStyle) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.MENU_LAYOUT_STYLE] = style.name
        }
    }

    suspend fun updateVehicleMode(mode: VehicleMode) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.VEHICLE_MODE] = mode.name
        }
    }

    suspend fun updateAccentTheme(accent: AccentTheme) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.ACCENT_THEME] = accent.name
        }
    }

    suspend fun updateMotorTheme(theme: com.sarama.motor.ui.theme.MotorCockpitTheme) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.MOTOR_THEME] = theme.name
        }
    }

    suspend fun updateCarTheme(theme: com.sarama.motor.ui.theme.CarCockpitTheme) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.CAR_THEME] = theme.name
        }
    }

    suspend fun updateCarAuxWindowMode(windowPairMode: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.CAR_AUX_WINDOW_MODE] = windowPairMode
        }
    }

    suspend fun updateCarAutoWindowOnLock(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.CAR_AUTO_WINDOW_ON_LOCK] = enabled
        }
    }

    suspend fun updateValetModeEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.VALET_MODE_ENABLED] = enabled
        }
    }

    suspend fun updateServiceReminder(oilDateMs: Long, intervalDays: Int, note: String) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.SERVICE_OIL_DATE_MS] = oilDateMs
            prefs[Keys.SERVICE_INTERVAL_DAYS] = intervalDays.coerceIn(7, 365)
            prefs[Keys.SERVICE_NOTE] = note
        }
    }

    suspend fun appendBatteryHistorySample(volts: Float): String {
        val formatted = String.format(java.util.Locale.US, "%.1f", volts)
        var result = formatted
        context.wifiMotorDataStore.edit { prefs ->
            val existing = prefs[Keys.BATTERY_HISTORY_CSV].orEmpty()
                .split(',')
                .filter { it.isNotBlank() }
                .toMutableList()
            if (existing.lastOrNull() != formatted) {
                existing.add(formatted)
                while (existing.size > 12) existing.removeAt(0)
            }
            result = existing.joinToString(",")
            prefs[Keys.BATTERY_HISTORY_CSV] = result
        }
        return result
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun updateAutoReconnect(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.AUTO_RECONNECT_ENABLED] = enabled
        }
    }

    suspend fun updateBackgroundDiscoveryEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.BACKGROUND_DISCOVERY_ENABLED] = enabled
        }
    }

    suspend fun updateShakeToControlEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.SHAKE_TO_CONTROL_ENABLED] = enabled
        }
    }

    suspend fun updateShakeSensitivity(sensitivity: ShakeSensitivity) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.SHAKE_SENSITIVITY] = sensitivity.name
        }
    }

    suspend fun updateFloatingServiceRunning(running: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.FLOATING_RUNNING] = running
        }
    }

    suspend fun updateCustomBackgroundPath(path: String) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_BACKGROUND_PATH] = path.trim()
        }
    }

    suspend fun updateBackgroundDimLevel(level: Float) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.BACKGROUND_DIM_LEVEL] = level.coerceIn(0.15f, 0.85f)
        }
    }

    suspend fun updateWalkAwayAlertEnabled(enabled: Boolean) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.WALK_AWAY_ALERT] = enabled
        }
    }

    suspend fun saveParkingSpot(spot: ParkingSpot) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.PARKING_LAT] = spot.latitude
            prefs[Keys.PARKING_LNG] = spot.longitude
            prefs[Keys.PARKING_ACCURACY] = spot.accuracyMeters
            prefs[Keys.PARKING_SAVED_AT] = spot.savedAtMs
            prefs[Keys.PARKING_MOTOR_NAME] = spot.motorName
            prefs[Keys.PARKING_NOTE] = spot.note.trim()
        }
    }

    suspend fun updateParkingNote(note: String) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.PARKING_NOTE] = note.trim()
        }
    }

    suspend fun clearParkingSpot() {
        context.wifiMotorDataStore.edit { prefs ->
            prefs.remove(Keys.PARKING_LAT)
            prefs.remove(Keys.PARKING_LNG)
            prefs.remove(Keys.PARKING_ACCURACY)
            prefs.remove(Keys.PARKING_SAVED_AT)
            prefs.remove(Keys.PARKING_MOTOR_NAME)
            prefs.remove(Keys.PARKING_NOTE)
        }
    }

    suspend fun updateStarterCalibration(crankMs: Int, pumpDelayMs: Int) {
        val safeCrank = crankMs.coerceIn(AppSettings.MIN_STARTER_CRANK_MS, AppSettings.MAX_STARTER_CRANK_MS)
        val safePump = pumpDelayMs.coerceIn(AppSettings.MIN_FUEL_PUMP_DELAY_MS, AppSettings.MAX_FUEL_PUMP_DELAY_MS)
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.STARTER_CRANK_MS] = safeCrank
            prefs[Keys.FUEL_PUMP_DELAY_MS] = safePump
        }
    }

    suspend fun updateAppLockoutState(failedAttempts: Int, lockoutUntilWallMs: Long) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.LOCK_FAILED_ATTEMPTS] = failedAttempts.coerceAtLeast(0)
            prefs[Keys.LOCKOUT_UNTIL_WALL_MS] = lockoutUntilWallMs.coerceAtLeast(0L)
        }
    }

    suspend fun updateCarAuxConfig(aux1: AuxChannelConfig, aux2: AuxChannelConfig) {
        context.wifiMotorDataStore.edit { prefs ->
            prefs[Keys.AUX1_CONFIG_CSV] = aux1.toStored()
            prefs[Keys.AUX2_CONFIG_CSV] = aux2.toStored()
        }
    }
}

enum class AuxOutputMode(val code: Int, val label: String, val shortLabel: String) {
    OFF(0, "Nonaktif (OFF)", "Nonaktif"),
    PULSE_SHORT(1, "Pulsa 0,8 dtk", "Pulsa 0,8 dtk"),
    PULSE_MED(2, "Pulsa 1,5 dtk", "Pulsa 1,5 dtk"),
    TIMER_15S(3, "Timer 15 dtk", "Timer 15 dtk"),
    TIMER_30S(4, "Timer 30 dtk", "Timer 30 dtk"),
    TOGGLE(5, "Saklar ON/OFF", "Saklar ON/OFF");

    companion object {
        fun fromCode(code: Int): AuxOutputMode = entries.firstOrNull { it.code == code } ?: OFF
    }
}

enum class AuxAutoTrigger(val code: Int, val label: String, val shortLabel: String) {
    MANUAL(0, "Manual Saja", "Manual"),
    ON_LOCK(1, "Otomatis saat Kunci Pintu", "Auto Kunci"),
    ON_UNLOCK(2, "Otomatis saat Buka Pintu", "Auto Buka"),
    ON_ENGINE_OFF(3, "Otomatis saat Mesin Mati", "Auto Mati");

    companion object {
        fun fromCode(code: Int): AuxAutoTrigger = entries.firstOrNull { it.code == code } ?: MANUAL
    }
}

@Immutable
data class AuxChannelConfig(
    val label: String,
    val mode: AuxOutputMode,
    val trigger: AuxAutoTrigger,
    val blockWhenIgnitionOn: Boolean
) {
    val isEnabled: Boolean get() = mode != AuxOutputMode.OFF

    fun summarySubtitle(channelTag: String): String {
        if (!isEnabled) return "$channelTag • Nonaktif"
        return "$channelTag • ${mode.shortLabel} • ${trigger.shortLabel}"
    }

    fun toStored(): String {
        val safeLabel = label.trim().replace("|", " ").take(24)
        return "$safeLabel|${mode.code}|${trigger.code}|${if (blockWhenIgnitionOn) 1 else 0}"
    }

    companion object {
        fun defaultAux1() = AuxChannelConfig(
            label = "Buka Bagasi",
            mode = AuxOutputMode.PULSE_SHORT,
            trigger = AuxAutoTrigger.MANUAL,
            blockWhenIgnitionOn = true
        )

        fun defaultAux2() = AuxChannelConfig(
            label = "Lampu Sambut",
            mode = AuxOutputMode.TIMER_15S,
            trigger = AuxAutoTrigger.ON_UNLOCK,
            blockWhenIgnitionOn = false
        )

        fun fromStored(raw: String?, fallback: AuxChannelConfig): AuxChannelConfig {
            if (raw.isNullOrBlank()) return fallback
            val parts = raw.split('|')
            if (parts.size < 4) return fallback
            val lbl = parts[0].trim().ifBlank { fallback.label }
            val m = AuxOutputMode.fromCode(parts[1].toIntOrNull() ?: fallback.mode.code)
            val t = AuxAutoTrigger.fromCode(parts[2].toIntOrNull() ?: fallback.trigger.code)
            val b = (parts[3].toIntOrNull() ?: 0) != 0
            return AuxChannelConfig(label = lbl, mode = m, trigger = t, blockWhenIgnitionOn = b)
        }
    }
}

enum class AuxPreset(
    val title: String,
    val config: AuxChannelConfig
) {
    OFF("Nonaktif", AuxChannelConfig("Nonaktif", AuxOutputMode.OFF, AuxAutoTrigger.MANUAL, false)),
    TRUNK("Buka Bagasi", AuxChannelConfig("Buka Bagasi", AuxOutputMode.PULSE_SHORT, AuxAutoTrigger.MANUAL, true)),
    WINDOW_UP("Tutup Kaca Otomatis", AuxChannelConfig("Tutup Kaca", AuxOutputMode.PULSE_MED, AuxAutoTrigger.ON_LOCK, false)),
    RETRACT_MIRROR("Lipat Spion Otomatis", AuxChannelConfig("Lipat Spion", AuxOutputMode.PULSE_MED, AuxAutoTrigger.ON_LOCK, false)),
    WELCOME_LIGHT("Lampu Sambut", AuxChannelConfig("Lampu Sambut", AuxOutputMode.TIMER_15S, AuxAutoTrigger.ON_UNLOCK, false)),
    FOLLOW_ME_HOME("Follow Me Home", AuxChannelConfig("Follow Me Home", AuxOutputMode.TIMER_30S, AuxAutoTrigger.ON_ENGINE_OFF, false)),
    DOME_LIGHT("Lampu Kabin", AuxChannelConfig("Lampu Kabin", AuxOutputMode.TIMER_15S, AuxAutoTrigger.ON_UNLOCK, false)),
    ACCESSORY_SWITCH("Lampu / Aksesori", AuxChannelConfig("Aksesori", AuxOutputMode.TOGGLE, AuxAutoTrigger.MANUAL, false))
}
