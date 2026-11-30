package com.example.network

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.sarama.motor.R
import com.example.widget.MotorWidgetProvider

/**
 * Pengelola notifikasi peringatan dan pengingat Bikora SmartKey.
 * Menggunakan audio bawaan aplikasi langsung (res/raw), TIDAK mengambil nada dering sistem HP.
 */
object MotorAlertNotifier {
    private const val ALARM_CHANNEL_ID = "bikora_alarm_builtin_v2"
    private const val WARMUP_CHANNEL_ID = "bikora_warmup_builtin_v2"
    private const val WALKAWAY_CHANNEL_ID = "bikora_walkaway_builtin_v2"
    private const val AUTOSTART_CHANNEL_ID = "bikora_autostart_builtin_v2"
    private const val LOW_BATTERY_CHANNEL_ID = "bikora_low_battery_builtin_v2"

    private const val ALARM_NOTIFICATION_ID = 4202
    private const val WARMUP_NOTIFICATION_ID = 4203
    private const val WALKAWAY_NOTIFICATION_ID = 4204
    private const val AUTOSTART_NOTIFICATION_ID = 4205
    private const val LOW_BATTERY_NOTIFICATION_ID = 4206

    private var lastAlertTimeMs = 0L
    private var lastWalkAwayTimeMs = 0L
    private var lastAutoStartTimeMs = 0L
    private var lastLowBatteryAlertTimeMs = 0L

    private fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun buildOpenAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun removeLegacyChannels(manager: NotificationManager) {
        val legacy = listOf(
            "wifi_motor_alarm_alert_v1",
            "wifi_motor_warmup_v1",
            "wifi_motor_walkaway_v1",
            "wifi_motor_autostart_v1",
            "wifi_motor_low_battery_v1"
        )
        legacy.forEach { id ->
            runCatching { manager.deleteNotificationChannel(id) }
        }
    }

    fun ensureAlarmChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        removeLegacyChannels(manager)
        if (manager.getNotificationChannel(ALARM_CHANNEL_ID) != null) return

        val soundUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_alarm)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            ALARM_CHANNEL_ID,
            "Peringatan Kunci Kontak (Mode Aman)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Sirine peringatan bawaan aplikasi Bikora SmartKey saat mendeteksi kunci kontak diputar paksa di Mode Aman."
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 400L, 160L, 400L, 160L, 500L)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(soundUri, audioAttrs)
        }
        manager.createNotificationChannel(channel)
    }

    private fun ensureWarmUpChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        removeLegacyChannels(manager)
        if (manager.getNotificationChannel(WARMUP_CHANNEL_ID) != null) return

        val reminderUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_reminder)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            WARMUP_CHANNEL_ID,
            "Timer Pemanas Mesin",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Nada pengingat bawaan saat pemanasan mesin selesai dan mesin dimatikan otomatis."
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(reminderUri, audioAttrs)
        }
        manager.createNotificationChannel(channel)
    }

    fun notifyVibrationAlert(
        context: Context,
        motorName: String,
        ipAddress: String
    ) {
        val now = System.currentTimeMillis()
        if (now - lastAlertTimeMs < 5000L) return
        lastAlertTimeMs = now

        HapticHelper.vibrateAlertPattern(context)

        if (!hasNotificationPermission(context)) {
            // Putar langsung audio sirine bawaan aplikasi jika izin notifikasi belum aktif
            BikoraBuiltinSoundPlayer.playAlarm(context)
            return
        }

        ensureAlarmChannel(context)
        val soundUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_alarm)

        val notification = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_motor_notif)
            .setContentTitle("Peringatan Mode Aman: $motorName")
            .setContentText("Perangkat mendeteksi kunci kontak fisik dipaksa menyala saat Mode Aman! Ketuk untuk membuka kontrol.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Perangkat $motorName mendeteksi kunci kontak fisik diputar paksa saat Mode Aman aktif. Segera periksa motor Anda.")
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setContentIntent(buildOpenAppPendingIntent(context, ALARM_NOTIFICATION_ID))
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(ALARM_NOTIFICATION_ID, notification)
    }

    fun notifyWarmUpFinished(
        context: Context,
        motorName: String,
        shutdownSucceeded: Boolean
    ) {
        HapticHelper.vibrateTick(context, strong = true)

        if (!hasNotificationPermission(context)) {
            BikoraBuiltinSoundPlayer.playReminder(context)
            return
        }

        ensureWarmUpChannel(context)
        val reminderUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_reminder)

        val title = if (shutdownSucceeded) {
            "Pemanasan Selesai: $motorName"
        } else {
            "Timer Pemanas Selesai — Cek $motorName!"
        }
        val body = if (shutdownSucceeded) {
            "Mesin $motorName telah dimatikan otomatis dan siap digunakan."
        } else {
            "Waktu pemanasan habis, namun perintah matikan mesin gagal terkirim. Pastikan Hotspot terhubung dan matikan manual."
        }

        val notification = NotificationCompat.Builder(context, WARMUP_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_motor_notif)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(reminderUri)
            .setContentIntent(buildOpenAppPendingIntent(context, WARMUP_NOTIFICATION_ID))
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(WARMUP_NOTIFICATION_ID, notification)
    }

    private fun ensureWalkAwayChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        removeLegacyChannels(manager)
        if (manager.getNotificationChannel(WALKAWAY_CHANNEL_ID) != null) return

        val reminderUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_reminder)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            WALKAWAY_CHANNEL_ID,
            "Peringatan Anti-Lupa",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Nada pengingat bawaan saat koneksi motor terputus namun kontak masih menyala atau Mode Aman belum aktif."
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 300L, 140L, 300L)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(reminderUri, audioAttrs)
        }
        manager.createNotificationChannel(channel)
    }

    fun notifyWalkAwayAlert(
        context: Context,
        motorName: String,
        reason: String
    ) {
        val now = System.currentTimeMillis()
        if (now - lastWalkAwayTimeMs < 12000L) return
        lastWalkAwayTimeMs = now

        HapticHelper.vibrateAlertPattern(context)

        if (!hasNotificationPermission(context)) {
            BikoraBuiltinSoundPlayer.playReminder(context)
            return
        }

        ensureWalkAwayChannel(context)
        val reminderUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_reminder)

        val notification = NotificationCompat.Builder(context, WALKAWAY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_motor_notif)
            .setContentTitle("Peringatan Anti-Lupa: $motorName")
            .setContentText(reason)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$reason Segera periksa motor Anda."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(reminderUri)
            .setContentIntent(buildOpenAppPendingIntent(context, WALKAWAY_NOTIFICATION_ID))
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(WALKAWAY_NOTIFICATION_ID, notification)
    }

    private fun ensureAutoStartChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        removeLegacyChannels(manager)
        if (manager.getNotificationChannel(AUTOSTART_CHANNEL_ID) != null) return

        val chirpUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_chirp)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            AUTOSTART_CHANNEL_ID,
            "Status Auto Start Jarak",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Nada pengingat bawaan saat Auto Start mendeteksi jarak mendekat atau menjauh."
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 180L, 90L, 180L)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(chirpUri, audioAttrs)
        }
        manager.createNotificationChannel(channel)
    }

    fun notifyAutoStartEvent(
        context: Context,
        motorName: String,
        turnedOn: Boolean
    ) {
        val now = System.currentTimeMillis()
        if (now - lastAutoStartTimeMs < 2500L) return
        lastAutoStartTimeMs = now

        HapticHelper.vibrateTick(context, strong = turnedOn)

        if (!hasNotificationPermission(context)) {
            BikoraBuiltinSoundPlayer.playChirp(context)
            return
        }

        ensureAutoStartChannel(context)
        val chirpUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_chirp)

        val title = if (turnedOn) {
            "Auto Start Hidup: $motorName"
        } else {
            "Auto Start Mati: $motorName"
        }
        val body = if (turnedOn) {
            "Sinyal HP terdeteksi dekat — $motorName dihidupkan otomatis."
        } else {
            "Sinyal HP menjauh — kontak $motorName dimatikan otomatis."
        }

        val notification = NotificationCompat.Builder(context, AUTOSTART_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_motor_notif)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(chirpUri)
            .setContentIntent(buildOpenAppPendingIntent(context, AUTOSTART_NOTIFICATION_ID))
            .build()

        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.notify(AUTOSTART_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    private fun ensureLowBatteryChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        removeLegacyChannels(manager)
        if (manager.getNotificationChannel(LOW_BATTERY_CHANNEL_ID) != null) return

        val reminderUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_reminder)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            LOW_BATTERY_CHANNEL_ID,
            "Pengaman Baterai HP Kritis",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Nada pengingat bawaan sebelum baterai HP habis agar menyiapkan Remote Fisik atau Kunci Kontak Fisik."
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 350L, 120L, 350L, 120L, 450L)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(reminderUri, audioAttrs)
        }
        manager.createNotificationChannel(channel)
    }

    fun notifyLowBatterySafeguard(
        context: Context,
        motorName: String,
        batteryPct: Int,
        isIgnitionOn: Boolean,
        hasSeatActuator: Boolean
    ) {
        val now = System.currentTimeMillis()
        if (now - lastLowBatteryAlertTimeMs < 12000L) return
        lastLowBatteryAlertTimeMs = now

        HapticHelper.vibrateAlertPattern(context)

        if (!hasNotificationPermission(context)) {
            BikoraBuiltinSoundPlayer.playReminder(context)
            return
        }

        ensureLowBatteryChannel(context)
        val reminderUri = BikoraBuiltinSoundPlayer.getSoundUri(context, R.raw.bikora_reminder)

        val title = "Baterai HP Kritis ($batteryPct%): Siapkan Kunci / Remote Fisik!"
        val body = if (isIgnitionOn) {
            "Baterai HP Anda tersisa $batteryPct%! Segera putar KUNCI KONTAK FISIK ke posisi hidup agar mesin tidak mati saat HP padam. Setelah HP mati, kontrol penuh beralih ke Remote Fisik & Kunci Kontak."
        } else {
            "Baterai HP tersisa $batteryPct%! Segera siapkan REMOTE FISIK atau KUNCI KONTAK FISIK Anda sebelum HP padam. Motor tetap dapat dikendalikan penuh dengan Remote Fisik (Tombol 1-4) & Kunci Fisik."
        }

        val builder = NotificationCompat.Builder(context, LOW_BATTERY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_motor_notif)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSound(reminderUri)
            .setContentIntent(buildOpenAppPendingIntent(context, LOW_BATTERY_NOTIFICATION_ID))

        if (hasSeatActuator) {
            val seatIntent = Intent(context, MotorWidgetProvider::class.java).apply {
                action = "com.example.wifimotor.WIDGET_SEAT"
            }
            val seatPendingIntent = PendingIntent.getBroadcast(
                context,
                4207,
                seatIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(
                R.drawable.ic_motor_notif,
                "Buka Jok Sekarang",
                seatPendingIntent
            )
        }

        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.notify(LOW_BATTERY_NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }
}
