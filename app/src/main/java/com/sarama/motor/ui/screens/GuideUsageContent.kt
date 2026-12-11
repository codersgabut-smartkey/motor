package com.sarama.motor.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.ui.graphics.vector.ImageVector

internal data class GuideStep(
    val id: String,
    val number: String,
    val title: String,
    val summary: String,
    val points: List<String>,
    val icon: ImageVector
)


internal val usageGuideSteps = listOf(
    GuideStep(
        id = "hotspot",
        number = "01",
        title = "Pasangkan Unit Baru & Hotspot HP",
        summary = "Hubungkan perangkat motor ke Hotspot HP dengan cepat tanpa kabel",
        icon = Icons.Filled.WifiTethering,
        points = listOf(
            "Untuk unit baru atau ganti HP: sambungkan WiFi HP ke \"SmartKey_Setup_XXXX\" menggunakan sandi yang tertera pada stiker perangkat. Mode Pengaturan Awal otomatis menutup demi keamanan jika tidak digunakan selama 10 menit.",
            "Buka menu Jaringan → Pasangkan Perangkat / Ganti HP, lalu ketuk Cek Perangkat — Kode Perangkat akan otomatis terisi di layar (bisa Anda ubah sesuai keinginan).",
            "Masukkan Nama & Sandi Hotspot HP lalu simpan. Untuk pemakaian harian berikutnya, cukup nyalakan Hotspot HP dan tunggu 3–5 detik hingga motor terhubung otomatis."
        )
    ),
    GuideStep(
        id = "autoscan",
        number = "02",
        title = "Pencarian Otomatis",
        summary = "Temukan perangkat motor secara instan tanpa pengaturan manual",
        icon = Icons.Filled.Radar,
        points = listOf(
            "Ketuk Cari Motor di halaman utama atau menu Jaringan untuk menghubungkan perangkat di Hotspot HP Anda secara instan.",
            "Pencarian otomatis latar belakang juga akan langsung menyambungkan aplikasi begitu Hotspot HP aktif di dekat motor."
        )
    ),
    GuideStep(
        id = "serial",
        number = "03",
        title = "Kode Perangkat & Keamanan",
        summary = "Terdeteksi otomatis saat pemasangan awal dan terkunci rapat untuk pemilik",
        icon = Icons.Filled.Key,
        points = listOf(
            "Setiap unit memiliki Kode Perangkat unik yang langsung terbaca otomatis saat pemasangan awal, atau dapat Anda ganti sendiri saat menyimpan Hotspot.",
            "Begitu motor terhubung ke Hotspot HP, Kode Perangkat disembunyikan dan melindungi seluruh kendali — jika salah dimasukkan berulang kali, akses otomatis terkunci sementara selama 20 detik."
        )
    ),
    GuideStep(
        id = "control",
        number = "04",
        title = "Kendali Harian & Fitur Utama",
        summary = "Kontak terpisah, Starter Momentary, Peta Parkir & pintasan cepat kokpit",
        icon = Icons.Filled.PowerSettingsNew,
        points = listOf(
            "Alur Starter Standar OEM (Momentary): nyalakan saklar KONTAK ON terlebih dahulu, lalu tekan dan tahan tombol bulat STARTER hingga mesin menyala dan lepaskan jari untuk berhenti crank seketika. Untuk mematikan mesin, cukup ketuk KONTAK OFF.",
            "Pintasan Ikon Header Atas: akses cepat Mode Stang, Tombol Melayang, ganti Mode Motor/Mobil, dan 6 Tema Kokpit langsung dari pojok kanan atas.",
            "Peta Lokasi Parkir: lokasi parkir Motor tersimpan terpisah dari Mobil, tampil langsung di kokpit lengkap dengan koordinat Lat/Lon dan pintasan Navigasi Google Maps.",
            "Otomatis Dekat (Auto-Start): saat Mode Normal & HP terhubung, cukup mendekat agar kontak menyala lalu mesin distarter otomatis; saat menjauh mesin mati otomatis.",
            "Starter Fisik 3x Klik (Mode Aman): tekan tombol starter stang 3x cepat saat HP pemilik dekat untuk menyalakan kontak, lalu 1x lagi untuk starter. Tekan 3x cepat lagi saat mesin hidup untuk mematikan mesin & mengunci Mode Aman.",
            "Remote Fisik 4 Tombol: Tombol 1 = Mode Aman / Hemat Daya (tahan 2–3 dtk), Tombol 2 = Mode Normal / Bangunkan Koneksi HP (tahan 2–3 dtk), Tombol 3 = Cari Motor, Tombol 4 = Hidup/Mati Mesin (tahan 2–3 dtk) atau Ganti HP (3x cepat + tahan tombol ke-4).",
            "Pendaftaran 4 tombol remote fisik tersedia tanpa kabel di Setelan → Perangkat → Daftarkan 4 Tombol Remote."
        )
    ),
    GuideStep(
        id = "safety",
        number = "05",
        title = "Ganti HP, Mode Aman & Hemat Daya",
        summary = "Atur ulang koneksi lewat Remote Fisik, penguncian parkir & hemat daya otomatis",
        icon = Icons.Filled.BatterySaver,
        points = listOf(
            "Ganti HP / Ganti Hotspot: lewat Tombol 4 Remote Fisik (Mode Normal & kontak mati), tekan 3x cepat lalu tahan tombol ke-4 (±2,5 detik) hingga bunyi 4x pendek agar jaringan SmartKey_Setup_XXXX aktif kembali.",
            "Mode Aman mengunci starter dan melindungi kunci kontak fisik dengan alarm saat motor ditinggal parkir.",
            "Mode Hemat Daya: aktif lewat tombol Hemat Daya di kokpit, tahan Tombol 1 Remote Fisik 2–3 detik saat kontak mati, atau otomatis setelah 12 jam parkir. Remote fisik dan kunci kontak tetap bekerja normal.",
            "Bangun dari Mode Hemat Daya: tahan Tombol 2 Remote Fisik 2–3 detik hingga terdengar 1x bunyi panjang agar koneksi HP aktif kembali."
        )
    )
)

internal val carUsageGuideSteps = listOf(
    GuideStep(
        id = "hotspot",
        number = "01",
        title = "Pasangkan Unit Mobil & Hotspot HP",
        summary = "Hubungkan unit SmartKey Mobil ke Hotspot HP atau Bluetooth dekat dengan cepat",
        icon = Icons.Filled.WifiTethering,
        points = listOf(
            "Untuk unit baru atau ganti HP: sambungkan WiFi HP ke \"CarSmartKey_Setup_XXXX\" menggunakan sandi pada stiker perangkat. Mode Pengaturan Awal otomatis menutup setelah 10 menit demi keamanan.",
            "Buka menu Jaringan → Pasangkan Perangkat / Ganti HP, lalu ketuk Cek Perangkat agar Kode Perangkat otomatis terisi.",
            "Simpan Nama & Sandi Hotspot HP. Untuk pemakaian harian, nyalakan Hotspot HP atau Bluetooth agar mobil langsung terhubung otomatis."
        )
    ),
    GuideStep(
        id = "autoscan",
        number = "02",
        title = "Pencarian Otomatis & Koneksi Ganda",
        summary = "Deteksi perangkat mobil otomatis melalui Hotspot HP maupun Bluetooth jarak dekat",
        icon = Icons.Filled.Radar,
        points = listOf(
            "Ketuk Cari & Sambungkan Mobil di menu Jaringan untuk mendeteksi unit mobil secara instan.",
            "Saat berada di dekat mobil, koneksi langsung Hotspot HP dan Bluetooth jarak dekat menjaga respons tombol tetap cepat dan stabil."
        )
    ),
    GuideStep(
        id = "serial",
        number = "03",
        title = "Kode Perangkat & Proteksi Pemilik",
        summary = "Setiap unit mobil dilindungi kode unik dan penguncian akses otomatis",
        icon = Icons.Filled.Key,
        points = listOf(
            "Setiap unit memiliki Kode Perangkat unik yang wajib cocok antara aplikasi dan perangkat kendaraan.",
            "Begitu tersambung, kode disembunyikan secara otomatis. Percobaan akses salah berulang akan mengunci akses sementara demi keamanan kendaraan."
        )
    ),
    GuideStep(
        id = "control",
        number = "04",
        title = "Kendali Harian Mobil",
        summary = "Kunci Sentral, ACC, Kontak ON, Starter Momentary, Power Window, Hazard & Menu Lainnya",
        icon = Icons.Filled.PowerSettingsNew,
        points = listOf(
            "Kunci Sentral & Tutup Kaca Otomatis: gunakan tombol Kunci Pintu dan Buka Pintu untuk mengunci/membuka mobil. Kaca otomatis menutup saat pintu dikunci, atau tekan TUTUP KACA di kokpit utama.",
            "ACC, Kontak ON & Starter Momentary: nyalakan kelistrikan kabin (ACC) atau KONTAK ON secara terpisah, lalu tekan & tahan tombol bulat STARTER hingga mesin menyala. Matikan mesin kapan saja lewat tombol KONTAK ON/OFF.",
            "Menu LAINNYA: fitur tambahan seperti Mode Senyap, Alarm Rem, Remote RF, Mode Bengkel, serta tombol BUKA KACA (ventilasi kabin saat mesin mati) tersusun rapi di popup LAINNYA agar kokpit tetap lega 1 layar.",
            "Peta Parkir Mobil & Navigasi: lokasi parkir mobil tercatat terpisah dari motor, lengkap dengan koordinat Lat/Lon dan pintasan langsung ke Google Maps."
        )
    ),
    GuideStep(
        id = "safety",
        number = "05",
        title = "Sensor Pintu/Rem, Mode Aman & Hemat Daya",
        summary = "Proteksi kabin aktif saat parkir & penghematan daya aki mobil",
        icon = Icons.Filled.BatterySaver,
        points = listOf(
            "Mode Aman mengaktifkan alarm terhadap pembukaan pintu paksa, injakan rem, maupun getaran bodi saat mobil ditinggal parkir.",
            "Proteksi Alternator Otomatis memutus starter seketika begitu mesin terdeteksi menyala, serta melindungi dinamo starter dengan jeda pendinginan otomatis.",
            "Mode Hemat Daya menjaga konsumsi arus aki 12V tetap minimal saat mobil diparkir dalam waktu lama."
        )
    )
)

