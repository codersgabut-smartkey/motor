package com.sarama.motor.voice

import com.sarama.motor.data.MotorAction
import com.sarama.motor.network.DynamicFeatureItem

/**
 * Composes an engaging, natural, and accurate Indonesian spoken report
 * based strictly on the real live condition of the motorcycle and WiFi module.
 */
internal fun SmartOfflineVoiceEngine.buildSmartLiveStatusReportImpl(
    context: OfflineMotorVoiceContext,
    queryRaw: String = "cek status"
): String {
    val query = normalizeSpeechText(queryRaw)
    val motorLabel = context.motorName.ifBlank { "Bikora SmartKey" }

    if (!context.alarmVibrationAlert.isNullOrBlank()) {
        return "Peringatan keamanan pada $motorLabel! Sensor getar atau kunci kontak fisik terpicu saat Mode Aman aktif. Segera periksa kendaraan Anda."
    }

    if (!context.isModuleConnected) {
        if (!context.authErrorMessage.isNullOrBlank()) {
            return "Laporan $motorLabel: perangkat merespons, tetapi ${context.authErrorMessage.lowercase().trimEnd('.')}."
        }
        if (!context.isSerialConfigured) {
            return "Laporan $motorLabel: perangkat belum bisa dihubungkan karena Kode Perangkat belum diatur di aplikasi. Silakan lengkapi Kode Perangkat terlebih dahulu."
        }
        if (!context.isHotspotReady) {
            return "Laporan $motorLabel: perangkat sedang tidak terhubung karena Hotspot atau WiFi HP masih mati. Aktifkan Hotspot HP agar ponsel dapat memantau kondisi motor secara langsung."
        }
        val lastStateNote = buildString {
            append("Catatan terakhir di aplikasi, ")
            append(if (context.lockModeAman) "Mode Aman terkunci" else "Mode Normal aktif")
            append(if (context.autoStartEnabled) " dan Auto Start bersiaga." else " serta Auto Start nonaktif.")
        }
        return "Laporan $motorLabel: Hotspot HP sudah aktif, namun perangkat motor belum merespons. Kemungkinan jarak motor di luar jangkauan, dalam Mode Hemat Daya, atau perlu dicari ulang. $lastStateNote"
    }

    val signalSentence = describeLiveConnectionPhrase(context)
    val engineCondition = describeVehicleCondition(context, motorLabel)

    // Targeted status questions still include real live module context
    if (containsAny(query, "senyap", "buzzer", "suara") &&
        !containsAny(query, "cek status", "status motor", "status kendaraan", "kondisi motor", "kondisi kendaraan")
    ) {
        val buzzerState = if (context.silenceMode) "mode senyap tanpa suara" else "mode bersuara aktif"
        return "Bunyi penanda $motorLabel saat ini dalam $buzzerState. $signalSentence, dan $engineCondition"
    }

    if (containsAny(query, "auto start", "auto") &&
        !containsAny(query, "cek status", "status motor", "status kendaraan", "kondisi motor", "kondisi kendaraan")
    ) {
        val autoState = if (context.autoStartEnabled) {
            val rangeNote = cleanRssiThresholdSpoken(context.rssiThresholdLabel)
            if (rangeNote != null) "aktif dengan batas jarak $rangeNote" else "aktif dan siap mendeteksi jarak HP"
        } else {
            "sedang nonaktif"
        }
        return "Fitur Auto Start pada $motorLabel saat ini $autoState. $signalSentence."
    }

    if (containsAny(query, "remote", "remot") &&
        !containsAny(query, "cek status", "status motor", "status kendaraan", "kondisi motor", "kondisi kendaraan")
    ) {
        val remoteState = if (context.remoteFisikOn) "aktif dan siap dipakai" else "sedang dinonaktifkan"
        return if (context.hasExtendedRemote) {
            "Remote fisik $motorLabel saat ini $remoteState, dan perangkat motor terhubung."
        } else {
            "Status remote fisik pada profil $motorLabel tercatat $remoteState, dan perangkat motor terhubung."
        }
    }

    if (containsAny(query, "sinyal", "koneksi", "wifi", "jaringan") &&
        !containsAny(query, "cek status", "status motor", "status kendaraan", "kondisi motor", "kondisi kendaraan")
    ) {
        return "$motorLabel terhubung dengan $signalSentence. $engineCondition"
    }

    if (containsAny(query, "aki", "tegangan", "voltase", "baterai", "suhu", "sensor") &&
        !containsAny(query, "cek status", "status motor", "status kendaraan", "kondisi motor", "kondisi kendaraan")
    ) {
        val matchedGauge = context.dynamicGauges.firstOrNull { g ->
            val lbl = g.label.lowercase()
            lbl.contains("aki") || lbl.contains("volt") || lbl.contains("baterai") ||
                lbl.contains("batt") || lbl.contains("suhu") || lbl.contains("temp")
        } ?: context.dynamicGauges.firstOrNull()
        return if (matchedGauge != null) {
            val spokenVal = formatGaugeValueForSpeech(matchedGauge)
            val warnNote = if (matchedGauge.isWarningActive) " dan perlu perhatian" else " dalam batas normal"
            "Pembacaan ${matchedGauge.label} pada $motorLabel terpantau $spokenVal$warnNote. $engineCondition"
        } else {
            "Perangkat $motorLabel terhubung, namun belum mengirimkan data tegangan aki atau suhu. Kondisi kelistrikan kontak saat ini ${if (context.ignitionOn) "menyala" else "mati"}."
        }
    }

    // Full engaging smart vehicle + module status report
    val opening = "$motorLabel terhubung dengan $signalSentence."
    val modeSummary = buildFeatureSummarySentence(context)
    val gaugeSummary = buildGaugeSummarySentence(context.dynamicGauges)
    val smartAdvice = buildSmartAdviceSentence(context)

    return listOfNotNull(
        opening,
        engineCondition,
        gaugeSummary,
        modeSummary,
        smartAdvice
    ).joinToString(" ")
}

private fun describeLiveConnectionPhrase(context: OfflineMotorVoiceContext): String {
    val wsSuffix = if (context.isWebSocketConnected) " dan terhubung langsung" else ""
    val rssi = context.moduleRssi
    return when {
        rssi != null && rssi >= -55 -> "sinyal WiFi sangat kuat dan dekat$wsSuffix"
        rssi != null && rssi >= -68 -> "sinyal WiFi stabil di jarak ideal$wsSuffix"
        rssi != null && rssi >= -78 -> "sinyal WiFi cukup terjangkau$wsSuffix"
        rssi != null -> "sinyal WiFi mulai melemah karena jarak cukup jauh$wsSuffix"
        context.isWebSocketConnected -> "jalur koneksi langsung yang aktif dan stabil"
        context.latencyMs != null && context.latencyMs <= 120L -> "respon jaringan cepat"
        else -> "koneksi jaringan aktif"
    }
}

private fun describeVehicleCondition(
    context: OfflineMotorVoiceContext,
    motorLabel: String
): String {
    return when {
        context.isWarmUpRunning -> {
            val remain = formatTimerForSpeech(context.warmUpRemainingText)
            if (remain != null) {
                "Pemanasan mesin $motorLabel sedang berjalan, tersisa $remain."
            } else {
                "Pemanasan mesin $motorLabel sedang berjalan."
            }
        }
        context.ignitionOn && context.engineStartedInCycle ->
            "Mesin dan kelistrikan saat ini sedang menyala, siap untuk berkendara."
        context.ignitionOn && !context.engineStartedInCycle ->
            "Kunci kontak sudah menyala, namun mesin belum distarter."
        !context.ignitionOn && context.lockModeAman ->
            "Mesin dan kontak dalam keadaan mati, serta Mode Aman anti begal aktif mengunci motor."
        else ->
            "Mesin dan kontak dalam keadaan mati, dengan Mode Normal siap pakai."
    }
}

private fun buildFeatureSummarySentence(context: OfflineMotorVoiceContext): String {
    val autoPart = if (context.autoStartEnabled) {
        val rangeNote = cleanRssiThresholdSpoken(context.rssiThresholdLabel)
        if (rangeNote != null) "Auto Start aktif pada jarak $rangeNote" else "Auto Start aktif"
    } else {
        "Auto Start nonaktif"
    }
    val buzzerPart = if (context.silenceMode) "mode senyap" else "mode bersuara"
    val remotePart = if (context.hasExtendedRemote) {
        if (context.remoteFisikOn) ", dan remote fisik aktif" else ", dan remote fisik mati"
    } else {
        ""
    }
    return "$autoPart, $buzzerPart$remotePart."
}

private fun buildGaugeSummarySentence(gauges: List<DynamicFeatureItem>): String? {
    if (gauges.isEmpty()) return null
    val highlights = gauges.take(2).map { g ->
        val valText = formatGaugeValueForSpeech(g)
        if (g.isWarningActive) "${g.label} $valText perlu perhatian" else "${g.label} $valText"
    }
    return "Terpantau ${highlights.joinToString(" dan ")}."
}

private fun buildSmartAdviceSentence(context: OfflineMotorVoiceContext): String? {
    return when {
        context.ignitionOn && !context.engineStartedInCycle && !context.isWarmUpRunning ->
            "Saran pintar: segera tekan starter bila ingin jalan, atau matikan kontak agar aki tidak cepat habis."
        context.moduleRssi != null && context.moduleRssi < -80 && context.autoStartEnabled ->
            "Perhatian, sinyal mendekati batas jauh sehingga Auto Start berpotensi memutus kontak saat Anda menjauh."
        !context.ignitionOn && context.lockModeAman ->
            "Kendaraan Anda terpantau aman."
        !context.ignitionOn && !context.lockModeAman && !context.autoStartEnabled ->
            "Jika motor diparkir lama, Anda bisa mengaktifkan Mode Aman."
        else -> null
    }
}

private fun cleanRssiThresholdSpoken(label: String?): String? {
    if (label.isNullOrBlank()) return null
    return label.substringBefore("•")
        .trim()
        .lowercase()
        .replace("~", "sekitar ")
        .replace(" m)", " meter)")
        .takeIf { it.isNotEmpty() }
}

private fun formatTimerForSpeech(rawTimer: String?): String? {
    if (rawTimer.isNullOrBlank()) return null
    val parts = rawTimer.trim().split(":")
    if (parts.size != 2) return null
    val mins = parts[0].toIntOrNull() ?: return null
    val secs = parts[1].toIntOrNull() ?: return null
    return when {
        mins > 0 && secs > 0 -> "$mins menit $secs detik"
        mins > 0 -> "$mins menit"
        secs > 0 -> "$secs detik"
        else -> null
    }
}

private fun formatGaugeValueForSpeech(item: DynamicFeatureItem): String {
    val base = item.formatValueDisplay()
        .replace(".", ",")
    return when {
        base.endsWith(" V", ignoreCase = true) -> base.dropLast(2) + " volt"
        base.endsWith("V", ignoreCase = true) && base.length > 1 && base[base.length - 2].isDigit() ->
            base.dropLast(1) + " volt"
        base.endsWith("°C", ignoreCase = true) || base.endsWith(" C", ignoreCase = true) ->
            base.dropLast(2).trim() + " derajat celsius"
        base.endsWith("%") -> base.dropLast(1).trim() + " persen"
        base.endsWith(" km/h", ignoreCase = true) -> base.dropLast(5).trim() + " kilometer per jam"
        else -> base
    }
}

internal fun buildNaturalVoiceReply(
    actions: List<MotorAction>,
    appActions: List<VoiceAppAction>,
    dynamicCommands: List<DynamicSwitchVoiceCommand>,
    context: OfflineMotorVoiceContext
): String {
    val totalSteps = actions.size + appActions.size + dynamicCommands.size
    if (totalSteps == 1) {
        actions.firstOrNull()?.let { single ->
            return when (single) {
                MotorAction.IGNITION_ON -> "Kontak motor dihidupkan."
                MotorAction.IGNITION_OFF -> context.customStopReply.ifBlank { "Mesin dan kontak motor dimatikan." }
                MotorAction.DIRECT_START -> context.customStartReply.ifBlank { "Siap, motor langsung dihidupkan." }
                MotorAction.ENGINE_START -> "Ok, mesin motor sedang distarter."
                MotorAction.MODE_AMAN -> "Mode Aman anti begal diaktifkan."
                MotorAction.MODE_NORMAL -> "Sistem kembali ke Mode Normal."
                MotorAction.SEAT -> "Kunci bagasi jok motor dibuka."
                MotorAction.AUTO_START_ON -> "Fitur Auto Start diaktifkan."
                MotorAction.AUTO_START_OFF -> "Fitur Auto Start dimatikan."
                MotorAction.SLEEP -> "Mode Hemat Daya diaktifkan."
                MotorAction.SILENCE -> "Mode senyap diaktifkan."
                MotorAction.SOUND -> "Mode bersuara diaktifkan."
                MotorAction.REMOTE_ON -> "Remote fisik diaktifkan."
                MotorAction.REMOTE_OFF -> "Remote fisik dinonaktifkan."
                MotorAction.VIBRATION_SENSOR_ON -> "Sensor getar motor diaktifkan."
                MotorAction.VIBRATION_SENSOR_OFF -> "Sensor getar motor dinonaktifkan."
                MotorAction.JARAK_PLUS -> "Sensitivitas jarak deteksi ditingkatkan."
                MotorAction.JARAK_MIN -> "Sensitivitas jarak deteksi dikurangi."
                MotorAction.FIND_MOTOR -> "Membunyikan penanda cari motor untuk menemukan posisi ${context.motorName}."
                MotorAction.STATUS -> "Mengecek status terbaru ${context.motorName}."
                MotorAction.CAR_LOCK -> "Pintu mobil dikunci."
                MotorAction.CAR_UNLOCK -> "Pintu mobil dibuka."
                MotorAction.CAR_ENGINE_START -> "Siap, mesin mobil dinyalakan."
                MotorAction.CAR_ENGINE_STOP -> "Mesin mobil dimatikan."
                MotorAction.CAR_KONTAK_ON -> "Kontak mobil dihidupkan."
                MotorAction.CAR_KONTAK_OFF -> "Kontak mobil dimatikan."
                MotorAction.CAR_AC_ON -> "AC dan audio mobil dihidupkan."
                MotorAction.CAR_AC_OFF -> "AC dan audio mobil dimatikan."
                MotorAction.CAR_HAZARD_TOGGLE -> "Lampu hazard mobil diubah."
                MotorAction.CAR_MODE_AMAN -> "Mode Aman mobil diaktifkan."
                MotorAction.CAR_MODE_NORMAL -> "Mode Normal mobil diaktifkan."
                MotorAction.CAR_SIRINE_ON -> "Sirine pencarian mobil dibunyikan."
                MotorAction.CAR_SIRINE_OFF -> "Sirine mobil dimatikan."
                MotorAction.CAR_PROXIMITY_ON -> "Proximity mobil diaktifkan."
                MotorAction.CAR_PROXIMITY_OFF -> "Proximity mobil dimatikan."
                MotorAction.CAR_SILENT_ON -> "Mode senyap mobil diaktifkan."
                MotorAction.CAR_SILENT_OFF -> "Mode bersuara mobil diaktifkan."
                else -> "Menjalankan perintah ${single.label}."
            }
        }
        appActions.firstOrNull()?.let { singleApp ->
            return when (singleApp) {
                VoiceAppAction.GLOVE_MODE_ON -> "Mode Stang diaktifkan."
                VoiceAppAction.GLOVE_MODE_OFF -> "Mode Stang dimatikan."
                VoiceAppAction.FLOATING_ON -> "Membuka tombol melayang."
                VoiceAppAction.FLOATING_OFF -> "Tombol melayang dimatikan."
                VoiceAppAction.CAPTURE_PARKING -> "Mengambil dan menyimpan lokasi parkir motor."
                VoiceAppAction.QUICK_RECONNECT -> "Menyambungkan ulang ke ${context.motorName}."
                VoiceAppAction.SCAN_MODULE_IP -> "Mencari perangkat motor di Hotspot HP."
                VoiceAppAction.KEEP_SCREEN_ON -> "Layar tetap menyala diaktifkan."
                VoiceAppAction.KEEP_SCREEN_OFF -> "Layar tetap menyala dimatikan."
                VoiceAppAction.HAPTIC_ON -> "Getar sentuh diaktifkan."
                VoiceAppAction.HAPTIC_OFF -> "Getar sentuh dimatikan."
                VoiceAppAction.DARK_THEME_ON -> "Mode gelap diaktifkan."
                VoiceAppAction.DARK_THEME_OFF -> "Mode terang diaktifkan."
                VoiceAppAction.AUTO_RECONNECT_ON -> "Sambung otomatis diaktifkan."
                VoiceAppAction.AUTO_RECONNECT_OFF -> "Sambung otomatis dimatikan."
                VoiceAppAction.WALK_AWAY_ON -> "Peringatan jalan menjauh diaktifkan."
                VoiceAppAction.WALK_AWAY_OFF -> "Peringatan jalan menjauh dimatikan."
                VoiceAppAction.ALARM_NOTIF_ON -> "Notifikasi peringatan Mode Aman diaktifkan."
                VoiceAppAction.ALARM_NOTIF_OFF -> "Notifikasi peringatan Mode Aman dimatikan."
                VoiceAppAction.KEEP_WARM_UP_RUNNING -> "Timer pemanas dibatalkan, mesin tetap menyala."
            }
        }
        dynamicCommands.firstOrNull()?.let { dyn ->
            val stateLabel = if (dyn.targetState) "dihidupkan" else "dimatikan"
            return "${dyn.feature.label} $stateLabel."
        }
    }

    val combinedLabels = buildList {
        actions.forEach { add(it.label.lowercase()) }
        dynamicCommands.forEach {
            add("${it.feature.label.lowercase()} ${if (it.targetState) "on" else "off"}")
        }
        appActions.forEach { add(it.label.lowercase()) }
    }
    return "Siap, menjalankan ${combinedLabels.joinToString(", lalu ")}."
}
