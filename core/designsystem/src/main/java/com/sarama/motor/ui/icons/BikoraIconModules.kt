package com.sarama.motor.ui.icons

import androidx.annotation.DrawableRes
import com.sarama.motor.core.designsystem.R

/**
 * Registri Ikon Modular Sarama SmartKey / Bikora.
 *
 * Seluruh aset menggunakan outline 24x24 dp (stroke 2dp rounded, warna netral #FFFFFF)
 * yang dikelompokkan berdasarkan 6 modul independen agar mudah ditambah atau diganti
 * tanpa memengaruhi modul lain.
 */

/** Modul 1: Dial Tengah (3 tahap aman: Kontak -> Starter -> Matikan Mesin). */
object BikoraDialIcons {
    @DrawableRes val Contact: Int = R.drawable.ic_dial_contact
    @DrawableRes val Starter: Int = R.drawable.ic_dial_starter
    @DrawableRes val EngineStop: Int = R.drawable.ic_dial_engine_stop
}

/** Modul 2: Mode & Sayap Melengkung (Kiri Amber / Kanan Cyan). */
object BikoraModeIcons {
    @DrawableRes val Safe: Int = R.drawable.ic_mode_safe
    @DrawableRes val Normal: Int = R.drawable.ic_mode_normal
}

/** Modul 3: Aksi Bevel 2x2 & Baris Bawah. */
object BikoraActionIcons {
    @DrawableRes val FindBike: Int = R.drawable.ic_act_find_bike
    @DrawableRes val Seat: Int = R.drawable.ic_act_seat
    @DrawableRes val Shock: Int = R.drawable.ic_act_shock
    @DrawableRes val Silent: Int = R.drawable.ic_act_silent
    @DrawableRes val AutoStart: Int = R.drawable.ic_act_autostart
    @DrawableRes val BatterySaver: Int = R.drawable.ic_act_batt_saver
}

/** Modul 4: Akses Cepat (tepat di bawah Baris Bawah). */
object BikoraQuickIcons {
    @DrawableRes val WarmUp: Int = R.drawable.ic_quick_warmup
    @DrawableRes val Handlebar: Int = R.drawable.ic_quick_handlebar
}

/**
 * Modul 5: Telemetri Khusus Profil Bikora Pro
 * (aktif pada badge atas panggung motor di profil Bikora Pro; bersih pada profil Bikora).
 */
object BikoraProTelemetryIcons {
    @DrawableRes val Battery: Int = R.drawable.ic_tel_battery
    @DrawableRes val Crank: Int = R.drawable.ic_tel_crank
    @DrawableRes val Temp: Int = R.drawable.ic_tel_temp
    @DrawableRes val Ble: Int = R.drawable.ic_tel_ble
    @DrawableRes val VoltAlert: Int = R.drawable.ic_tel_volt_alert
}

/** Modul 6: Utilitas, Perawatan & Jaringan. */
object BikoraUtilityIcons {
    @DrawableRes val Parking: Int = R.drawable.ic_util_parking
    @DrawableRes val Floating: Int = R.drawable.ic_util_floating
    @DrawableRes val Rf: Int = R.drawable.ic_util_rf
    @DrawableRes val Workshop: Int = R.drawable.ic_util_workshop
    @DrawableRes val Oil: Int = R.drawable.ic_util_oil
    @DrawableRes val Sound: Int = R.drawable.ic_util_sound
    @DrawableRes val WifiOta: Int = R.drawable.ic_net_wifi_ota
}
