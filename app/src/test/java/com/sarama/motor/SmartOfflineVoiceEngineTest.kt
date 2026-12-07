package com.sarama.motor

import com.sarama.motor.voice.OfflineMotorVoiceContext
import com.sarama.motor.voice.SmartOfflineVoiceEngine
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartOfflineVoiceEngineTest {

    private fun motorContext(
        ignitionOn: Boolean = false,
        lockModeAman: Boolean = false,
        silenceMode: Boolean = false,
        autoStartEnabled: Boolean = false,
        remoteFisikOn: Boolean = true,
        vibrationSensorEnabled: Boolean = false,
        floatingRunning: Boolean = false,
        keepScreenOn: Boolean = false,
        darkTheme: Boolean = false,
        isWarmUpRunning: Boolean = false
    ) = OfflineMotorVoiceContext(
        motorName = "Vario 160",
        isModuleConnected = true,
        ignitionOn = ignitionOn,
        lockModeAman = lockModeAman,
        autoStartEnabled = autoStartEnabled,
        silenceMode = silenceMode,
        remoteFisikOn = remoteFisikOn,
        customStartPhrase = "hidupkan motor",
        customStopPhrase = "matikan motor",
        customStartReply = "Motor dihidupkan",
        customStopReply = "Motor dimatikan",
        isWarmUpRunning = isWarmUpRunning,
        isCarMode = false,
        vibrationSensorEnabled = vibrationSensorEnabled,
        hasSeatActuator = true,
        floatingServiceRunning = floatingRunning,
        keepScreenOn = keepScreenOn,
        darkTheme = darkTheme
    )

    private fun carContext(
        ignitionOn: Boolean = false,
        lockModeAman: Boolean = false,
        floatingRunning: Boolean = false,
        keepScreenOn: Boolean = false,
        darkTheme: Boolean = false
    ) = OfflineMotorVoiceContext(
        motorName = "Avanza",
        isModuleConnected = true,
        ignitionOn = ignitionOn,
        lockModeAman = lockModeAman,
        autoStartEnabled = false,
        silenceMode = false,
        remoteFisikOn = true,
        customStartPhrase = "hidupkan mobil",
        customStopPhrase = "matikan mobil",
        customStartReply = "Mobil dihidupkan",
        customStopReply = "Mobil dimatikan",
        isCarMode = true,
        hasSeatActuator = false,
        floatingServiceRunning = floatingRunning,
        keepScreenOn = keepScreenOn,
        darkTheme = darkTheme
    )

    @Test
    fun allMotorGuideCommandsAreRecognized() {
        val phrasesWithContexts = listOf(
            "Hidupkan motor" to motorContext(ignitionOn = false),
            "Matikan motor" to motorContext(ignitionOn = true),
            "Hidupkan kontak" to motorContext(ignitionOn = false),
            "Matikan kontak" to motorContext(ignitionOn = true),
            "Panaskan mesin 5 menit" to motorContext(ignitionOn = false),
            "Matikan pemanasan" to motorContext(ignitionOn = true, isWarmUpRunning = true),
            "Buka jok" to motorContext(),
            "Cek status" to motorContext(),
            "Hidupkan mode aman" to motorContext(lockModeAman = false),
            "Matikan mode aman" to motorContext(lockModeAman = true),
            "Hidupkan mode senyap" to motorContext(silenceMode = false),
            "Matikan mode senyap" to motorContext(silenceMode = true),
            "Hidupkan auto start" to motorContext(autoStartEnabled = false),
            "Matikan auto start" to motorContext(autoStartEnabled = true),
            "Hidupkan remote" to motorContext(remoteFisikOn = false),
            "Matikan remote" to motorContext(remoteFisikOn = true),
            "Hidupkan sensor getar" to motorContext(vibrationSensorEnabled = false),
            "Matikan sensor getar" to motorContext(vibrationSensorEnabled = true),
            "Cari motor" to motorContext(),
            "Bunyikan motor" to motorContext(),
            "Tambah jarak" to motorContext(),
            "Kurangi jarak" to motorContext(),
            "Mode hemat" to motorContext(),
            "Hidupkan tombol melayang" to motorContext(floatingRunning = false),
            "Matikan melayang" to motorContext(floatingRunning = true),
            "Hidupkan layar tetap nyala" to motorContext(keepScreenOn = false),
            "Matikan layar tetap" to motorContext(keepScreenOn = true),
            "Mode gelap" to motorContext(darkTheme = false),
            "Mode terang" to motorContext(darkTheme = true),
            "Sambungkan ulang" to motorContext(),
            "Cari perangkat" to motorContext(),
            "Simpan lokasi parkir" to motorContext()
        )

        phrasesWithContexts.forEach { (phrase, ctx) ->
            val decision = SmartOfflineVoiceEngine.interpret(phrase, ctx)
            assertTrue(
                "Perintah suara motor tidak dikenali: '$phrase' -> $decision",
                decision.understood
            )
        }
    }

    @Test
    fun allCarGuideCommandsAreRecognized() {
        val phrasesWithContexts = listOf(
            "Hidupkan mobil" to carContext(ignitionOn = false),
            "Matikan mobil" to carContext(ignitionOn = true),
            "Hidupkan kontak" to carContext(ignitionOn = false),
            "Matikan kontak" to carContext(ignitionOn = true),
            "Kunci pintu" to carContext(),
            "Buka pintu" to carContext(),
            "Hidupkan AC" to carContext(),
            "Matikan AC" to carContext(),
            "Cek status" to carContext(),
            "Hidupkan mode aman" to carContext(lockModeAman = false),
            "Matikan mode aman" to carContext(lockModeAman = true),
            "Nyalakan hazard" to carContext(),
            "Matikan hazard" to carContext(),
            "Nyalakan sirine" to carContext(),
            "Matikan sirine" to carContext(),
            "Hidupkan mode senyap" to carContext(),
            "Matikan mode senyap" to carContext(),
            "Hidupkan proximity" to carContext(),
            "Matikan proximity" to carContext(),
            "Hidupkan tombol melayang" to carContext(floatingRunning = false),
            "Matikan melayang" to carContext(floatingRunning = true),
            "Hidupkan layar tetap nyala" to carContext(keepScreenOn = false),
            "Matikan layar tetap" to carContext(keepScreenOn = true),
            "Mode gelap" to carContext(darkTheme = false),
            "Mode terang" to carContext(darkTheme = true),
            "Sambungkan ulang" to carContext(),
            "Cari perangkat" to carContext(),
            "Simpan lokasi parkir" to carContext()
        )

        phrasesWithContexts.forEach { (phrase, ctx) ->
            val decision = SmartOfflineVoiceEngine.interpret(phrase, ctx)
            assertTrue(
                "Perintah suara mobil tidak dikenali: '$phrase' -> $decision",
                decision.understood
            )
        }
    }
}
