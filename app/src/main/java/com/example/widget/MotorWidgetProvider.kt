package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.sarama.motor.R
import com.example.WifiMotorApp
import com.example.data.LiveMotorButtonSnapshot
import com.example.data.MotorAction
import com.example.network.MotorCommandResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class MotorWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = (context.applicationContext as WifiMotorApp).repository
                val motor = repo.getSelectedMotorOnce()
                val settings = repo.getSettingsOnce()
                val title = motor?.name ?: context.getString(R.string.widget_title)
                val ipLabel = motor?.ipAddress?.takeIf { it.isNotBlank() } ?: settings.activeIp
                val activeSerial = motor?.serialNumber?.takeIf { it.isNotBlank() } ?: settings.deviceSerial
                val showSeat = motor?.hasSeatActuator ?: true
                val snap = repo.liveSnapshot.value

                updateWidgetIds(
                    context = context,
                    appWidgetManager = appWidgetManager,
                    appWidgetIds = appWidgetIds,
                    title = title,
                    ipLabel = ipLabel,
                    showSeatButton = showSeat,
                    snapshot = snap
                )

                // Ensure live WebSocket stream is connected so RF remote / physical key changes sync in real time.
                if (activeSerial.trim().length >= 6 &&
                    ipLabel.isNotBlank() &&
                    !repo.isWebSocketConnectedTo(ipLabel)
                ) {
                    repo.connectWebSocket(ip = ipLabel, serialNumber = activeSerial.trim())
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val incomingAction = intent.action ?: return
        val isToggleSecurity = incomingAction == ACTION_TOGGLE_SECURITY
        val isStarterCrank = incomingAction == ACTION_STARTER
        val fixedMotorAction = when (incomingAction) {
            ACTION_IGNITION_ON -> MotorAction.IGNITION_ON
            ACTION_IGNITION_OFF -> MotorAction.IGNITION_OFF
            ACTION_SEAT -> MotorAction.SEAT
            else -> null
        }
        if (!isToggleSecurity && !isStarterCrank && fixedMotorAction == null) return

        val nowMs = System.currentTimeMillis()
        if ((nowMs - lastWidgetActionAtMs) < 900L) return
        lastWidgetActionAtMs = nowMs

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = (context.applicationContext as WifiMotorApp).repository
                val motor = repo.getSelectedMotorOnce()
                val settings = repo.getSettingsOnce()
                val activeSerial = motor?.serialNumber?.takeIf { it.isNotBlank() } ?: settings.deviceSerial
                val ipLabel = motor?.ipAddress?.takeIf { it.isNotBlank() } ?: settings.activeIp
                val title = motor?.name ?: context.getString(R.string.widget_title)
                val showSeat = motor?.hasSeatActuator ?: true
                val snap = repo.liveSnapshot.value
                val isLiveSnapshotFresh = snap.updatedAtMs > 0L && (nowMs - snap.updatedAtMs) < 30_000L

                fun pushWidgetStatus(text: String, color: Int) {
                    updateAllWidgetsNow(
                        context = context,
                        title = title,
                        ipLabel = ipLabel,
                        showSeatButton = showSeat,
                        snapshot = repo.liveSnapshot.value,
                        overrideStatusText = text,
                        overrideStatusColor = color
                    )
                }

                if (activeSerial.trim().length < 6) {
                    pushWidgetStatus("Atur Kode Perangkat", ContextCompat.getColor(context, R.color.widget_warning))
                    return@launch
                }

                // Keep live WebSocket link warm for instant RF remote / physical key synchronization.
                if (ipLabel.isNotBlank() && !repo.isWebSocketConnectedTo(ipLabel)) {
                    repo.connectWebSocket(ip = ipLabel, serialNumber = activeSerial.trim())
                }

                if (isStarterCrank) {
                    if (!starterCrankInProgress.compareAndSet(false, true)) {
                        return@launch
                    }
                    try {
                        if (isLiveSnapshotFresh && !snap.ignitionOn) {
                            pushWidgetStatus("Kontak Belum ON", ContextCompat.getColor(context, R.color.widget_warning))
                            return@launch
                        }
                        when (val pressResult = repo.executeAction(MotorAction.STARTER_PRESS, allowMdnsFallback = true)) {
                            is MotorCommandResult.Success -> {
                                if (pressResult.parsedStatus != null && !pressResult.parsedStatus.ignitionOn) {
                                    pushWidgetStatus("Kontak Belum ON", ContextCompat.getColor(context, R.color.widget_warning))
                                } else {
                                    val calibratedCrankMs = settings.starterCrankMs.coerceIn(400, 2500).toLong()
                                    pushWidgetStatus("Menstarter…", ContextCompat.getColor(context, R.color.widget_warning))
                                    try {
                                        delay(WIDGET_PRE_STARTER_DELAY_MS + calibratedCrankMs)
                                    } finally {
                                        val releaseResult = repo.executeAction(
                                            MotorAction.STARTER_RELEASE,
                                            allowMdnsFallback = false
                                        )
                                        if (releaseResult is MotorCommandResult.Failure) {
                                            delay(120L)
                                            repo.executeAction(
                                                MotorAction.STARTER_RELEASE,
                                                allowMdnsFallback = false
                                            )
                                        }
                                    }
                                    pushWidgetStatus(
                                        "Starter Berhasil",
                                        ContextCompat.getColor(context, R.color.widget_safe_accent)
                                    )
                                }
                            }
                            is MotorCommandResult.Failure -> {
                                val errText = when (pressResult.statusCode) {
                                    401, 404 -> "Kode ditolak"
                                    429 -> "Terkunci 20 dtk"
                                    else -> "Terputus"
                                }
                                pushWidgetStatus(errText, ContextCompat.getColor(context, R.color.widget_danger))
                            }
                        }
                    } finally {
                        starterCrankInProgress.set(false)
                    }
                    return@launch
                }

                val motorAction = if (isToggleSecurity) {
                    // Fail-safe toggle: only unlock to Mode Normal when confirmed parked & locked; otherwise lock safely to Mode Aman.
                    if (isLiveSnapshotFresh && snap.lockModeAman && !snap.ignitionOn) {
                        MotorAction.MODE_NORMAL
                    } else {
                        MotorAction.MODE_AMAN
                    }
                } else {
                    fixedMotorAction!!
                }

                val blockedStatusText = when {
                    isLiveSnapshotFresh && motorAction == MotorAction.IGNITION_ON && snap.ignitionOn && !snap.lockModeAman ->
                        "Kontak Sudah ON"
                    isLiveSnapshotFresh && motorAction == MotorAction.IGNITION_OFF && !snap.ignitionOn ->
                        "Kontak Sudah Mati"
                    else -> null
                }

                val (statusText, statusColor) = if (blockedStatusText != null) {
                    blockedStatusText to ContextCompat.getColor(context, R.color.widget_safe_accent)
                } else {
                    when (val result = repo.executeAction(motorAction, allowMdnsFallback = true)) {
                        is MotorCommandResult.Success -> {
                            val shortLabel = when (motorAction) {
                                MotorAction.MODE_AMAN -> "Mode Aman"
                                MotorAction.MODE_NORMAL -> "Mode Normal"
                                else -> motorAction.label
                            }
                            val accent = if (motorAction == MotorAction.MODE_NORMAL) {
                                ContextCompat.getColor(context, R.color.widget_info)
                            } else {
                                ContextCompat.getColor(context, R.color.widget_safe_accent)
                            }
                            shortLabel to accent
                        }
                        is MotorCommandResult.Failure -> {
                            val errText = when (result.statusCode) {
                                401, 404 -> "Kode ditolak"
                                429 -> "Terkunci 20 dtk"
                                else -> "Terputus"
                            }
                            errText to ContextCompat.getColor(context, R.color.widget_danger)
                        }
                    }
                }

                pushWidgetStatus(statusText, statusColor)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val ACTION_IGNITION_ON = "com.example.wifimotor.WIDGET_IGNITION_ON"
        private const val ACTION_IGNITION_OFF = "com.example.wifimotor.WIDGET_IGNITION_OFF"
        private const val ACTION_STARTER = "com.example.wifimotor.WIDGET_STARTER"
        private const val ACTION_SEAT = "com.example.wifimotor.WIDGET_SEAT"
        private const val ACTION_TOGGLE_SECURITY = "com.example.wifimotor.WIDGET_TOGGLE_SECURITY"
        // 180ms firmware pre-delay (BYPASS_PRE_STARTER_MS) added to calibrated crank duration (400..2500ms)
        private const val WIDGET_PRE_STARTER_DELAY_MS = 180L
        @Volatile private var lastWidgetActionAtMs = 0L
        private val starterCrankInProgress = AtomicBoolean(false)

        fun hasActiveWidgets(context: Context): Boolean {
            val manager = runCatching { AppWidgetManager.getInstance(context) }.getOrNull() ?: return false
            val ids = runCatching {
                manager.getAppWidgetIds(ComponentName(context, MotorWidgetProvider::class.java))
            }.getOrNull() ?: return false
            return ids.isNotEmpty()
        }

        fun updateAllWidgetsNow(
            context: Context,
            title: String,
            ipLabel: String,
            showSeatButton: Boolean,
            snapshot: LiveMotorButtonSnapshot,
            overrideStatusText: String? = null,
            overrideStatusColor: Int? = null
        ) {
            val manager = runCatching { AppWidgetManager.getInstance(context) }.getOrNull() ?: return
            val ids = runCatching {
                manager.getAppWidgetIds(ComponentName(context, MotorWidgetProvider::class.java))
            }.getOrNull() ?: return
            if (ids.isEmpty()) return

            updateWidgetIds(
                context = context,
                appWidgetManager = manager,
                appWidgetIds = ids,
                title = title,
                ipLabel = ipLabel,
                showSeatButton = showSeatButton,
                snapshot = snapshot,
                overrideStatusText = overrideStatusText,
                overrideStatusColor = overrideStatusColor
            )
        }

        private fun updateWidgetIds(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            title: String,
            ipLabel: String,
            showSeatButton: Boolean,
            snapshot: LiveMotorButtonSnapshot,
            overrideStatusText: String? = null,
            overrideStatusColor: Int? = null
        ) {
            val hasLiveState = snapshot.updatedAtMs > 0L
            val isModeAman = hasLiveState && snapshot.lockModeAman && !snapshot.ignitionOn
            val (defaultText, defaultColor) = when {
                !hasLiveState -> "Siap Terhubung" to ContextCompat.getColor(context, R.color.widget_info)
                snapshot.ignitionOn && snapshot.engineStartedInCycle -> "Mesin Hidup" to ContextCompat.getColor(context, R.color.widget_safe_accent)
                snapshot.ignitionOn -> "Kontak Menyala" to ContextCompat.getColor(context, R.color.widget_warning)
                snapshot.lockModeAman -> "Mode Aman" to ContextCompat.getColor(context, R.color.widget_safe_accent)
                else -> "Mode Normal" to ContextCompat.getColor(context, R.color.widget_info)
            }
            val finalStatus = overrideStatusText ?: defaultText
            val finalColor = overrideStatusColor ?: defaultColor

            appWidgetIds.forEach { widgetId ->
                updateSingleWidgetView(
                    context = context,
                    appWidgetManager = appWidgetManager,
                    appWidgetId = widgetId,
                    title = title,
                    status = finalStatus,
                    statusColor = finalColor,
                    isModeAman = isModeAman,
                    showSeatButton = showSeatButton
                )
            }
        }

        private fun updateSingleWidgetView(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            title: String,
            status: String,
            statusColor: Int,
            isModeAman: Boolean,
            showSeatButton: Boolean
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_motor_control).apply {
                setTextViewText(R.id.widget_motor_name, title)
                setTextViewText(R.id.widget_status_text, status)
                setTextColor(R.id.widget_status_text, statusColor)
                setViewVisibility(R.id.widget_btn_seat, if (showSeatButton) View.VISIBLE else View.GONE)

                // Dynamic Mode Aman / Mode Normal button state
                setInt(
                    R.id.widget_btn_security,
                    "setBackgroundResource",
                    if (isModeAman) R.drawable.bg_widget_btn_safe else R.drawable.bg_widget_btn_dark
                )
                setImageViewResource(
                    R.id.widget_security_icon,
                    if (isModeAman) R.drawable.ic_widget_shield_safe else R.drawable.ic_widget_shield_normal
                )
                setTextViewText(
                    R.id.widget_security_label,
                    context.getString(if (isModeAman) R.string.widget_mode_aman else R.string.widget_mode_normal)
                )
                setTextColor(
                    R.id.widget_security_label,
                    ContextCompat.getColor(
                        context,
                        if (isModeAman) R.color.widget_on_safe else R.color.widget_on_surface_variant
                    )
                )

                val launchIntent = PendingIntent.getActivity(
                    context,
                    100,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                setOnClickPendingIntent(R.id.widget_header, launchIntent)
                setOnClickPendingIntent(R.id.widget_motor_name, launchIntent)

                setOnClickPendingIntent(
                    R.id.widget_btn_on,
                    actionPendingIntent(context, ACTION_IGNITION_ON, 101)
                )
                setOnClickPendingIntent(
                    R.id.widget_btn_off,
                    actionPendingIntent(context, ACTION_IGNITION_OFF, 102)
                )
                setOnClickPendingIntent(
                    R.id.widget_btn_starter,
                    actionPendingIntent(context, ACTION_STARTER, 103)
                )
                setOnClickPendingIntent(
                    R.id.widget_btn_seat,
                    actionPendingIntent(context, ACTION_SEAT, 104)
                )
                setOnClickPendingIntent(
                    R.id.widget_btn_security,
                    actionPendingIntent(context, ACTION_TOGGLE_SECURITY, 105)
                )
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun actionPendingIntent(
            context: Context,
            action: String,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(context, MotorWidgetProvider::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }
    }
}
