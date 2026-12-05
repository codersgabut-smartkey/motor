# Bikora — Sarama SmartKey IoT Motorcycle Ecosystem

Ekosistem kontrol dan diagnostik **Smart Key IoT sepeda motor** (100% lokal / offline) berbasis **BLE 5.0 Direct (tanpa Hotspot), Hotspot HP / Wi-Fi, WebSocket 2-arah (Port 81), HTTP REST (Port 80), dan Remote RF 433MHz**, terdiri dari aplikasi Android **Bikora** (`com.sarama.motor`), firmware **ESP32-C3 SuperMini V4.0** (`Sarama_SmartKey_ESP32C3`), firmware **ESP8266 WeMos D1 Mini V3.1** (`Sarama_SmartKey`), serta desain **PCB KiCad produksi JLCPCB**.

---

## Struktur Proyek

```text
.
├── app/                              # Aplikasi Android (Kotlin + Jetpack Compose + Room + DataStore + BLE 5.0)
│   └── src/
│       ├── main/java/com/example/
│       │   ├── data/                 # Room DB, DataStore terenkripsi, PBKDF2 LocalCryptoHelper
│       │   ├── network/              # BLE 5.0 GATT (MotorBleClient), WebSocket HMAC, HTTP/OTA MD5, mDNS/UDP/ARP, Face Liveness
│       │   ├── service/              # FloatingControlService (Wi-Fi & BLE), MotorDiscoveryService, MotorQuickTileService
│       │   ├── ui/                   # Kokpit, Mode Sarung Tangan, Profil Motor, Jaringan, Setelan
│       │   ├── viewmodel/            # State management & action handlers
│       │   ├── voice/                # Mesin perintah suara offline bahasa Indonesia
│       │   └── widget/               # Widget layar utama
│       └── test/java/com/example/
├── firmware/
│   ├── Sarama_SmartKey_ESP32C3/      # Firmware V4.0 ESP32-C3 SuperMini (BLE 5.0 + Wi-Fi + Sensor Aki 12V + Smart Crank)
│   └── Sarama_SmartKey/              # Firmware V3.1 ESP8266 Wemos D1 Mini (PCB V3.0 / V3.1)
├── hardware/
│   ├── PCB_V4.0_ESP32C3_X1/          # KiCad PCB V4.0 Hybrid (4-Relay + 2-P-MOSFET SMD 0805, Box Hitam X1, JLCPCB PCBA)
│   ├── PCB_V3.1_X1/                  # KiCad PCB V3.1 Wemos D1 Mini (Box Hitam X1)
│   └── PCB_V3.1/                     # KiCad PCB V3.1 Wemos D1 Mini (Standar)
└── .github/workflows/                # CI & Release otomatis: Android APK, ESP32-C3 BIN, ESP8266 BIN
```

---

## Fitur Utama

### Aplikasi Android (`Bikora`)
- **Kokpit & Kontrol Cepat**: Kontak ON/OFF, Starter, Langsung Hidup, Buka Jok, Mode Aman/Normal, Cari Motor, Mode Sarung Tangan, Pemanasan Mesin, dan Catatan Lokasi Parkir.
- **Auto Discovery Zero-Touch**: UDP Broadcast (`4210`), mDNS (`_sarama._tcp`), dan pemindaian subnet/ARP lokal dengan validasi ketat IP privat RFC1918.
- **Akses Cepat & Kontrol Alternatif**: Floating Control Overlay, Quick Settings Tile, Widget Layar Utama, Kontrol Goyang (Shake), dan Perintah Suara Offline Bahasa Indonesia.
- **Keamanan Berlapis**:
  - PIN 4-digit & Pola 3×3 disimpan dalam bentuk **salted PBKDF2-HMAC-SHA256** (`LocalCryptoHelper`).
  - `deviceSerial` dan template wajah dienkripsi saat disimpan menggunakan **Android Keystore AES-256-GCM**.
  - Face Unlock lokal dengan **deteksi liveness aktif** (kedipan mata atau gerak kepala) untuk mencegah spoofing foto/layar, ditambah dukungan **BiometricPrompt** (Sidik Jari).
  - Autentikasi **WebSocket Challenge-Response HMAC-SHA256** (nonce sekali pakai, tanpa mengirim Serial plaintext berulang pada setiap frame perintah).
  - **Verifikasi MD5 otomatis** pada unggahan firmware WiFi OTA.

### Firmware ESP8266 (`Sarama_SmartKey`)
- **Keamanan & Keandalan (`FW v5.5.2-sarama-ota`)**:
  - Proteksi rate-limit brute-force Serial Number (lockout 20 detik setelah 6 gagal) tanpa celah reset dari endpoint publik, serta proteksi perintah sensitif USB Serial & blokir OTA saat `Mode Aman` aktif.
  - Checksum **CRC16-CCITT** pada struct EEPROM V5 (`vibrationSensorOn`, kalibrasi starter/pompa) dengan migrasi otomatis dari V1/V2/V3/V4.
  - **Setup AP** (`SmartKey_Setup_XXXX` di `192.168.4.1`) dengan timeout idle otomatis 10 menit dan saklar tunggal produksi massal `COMMERCIAL_LOCKED_SETUP_AP` (`false` untuk pemasangan mandiri tanpa stiker; `true` untuk mode retail berstiker Serial unik).
  - Sensor getar **HW-072 (`D0`)** tetap aktif saat Mode Hemat Daya; 3x-klik starter stang di Mode Aman wajib kedekatan sinyal HP (`RSSI >= -78 dBm`); Auto-Start hanya membuka `Mode Aman` saat HP benar-benar dekat.
  - Failsafe putus Hotspot 10 detik (peringatan buzzer detik 6–10 lalu otomatis mematikan mesin & masuk Mode Aman), backoff progresif `WIFI_MODEM_SLEEP`, serta mode hemat aki otomatis setelah 24 jam idle.
- **Pemetaan Pin PCB Sarama Controller (V3.0 — Wemos D1 Mini)**:
  | Pin | GPIO | Fungsi |
  | --- | --- | --- |
  | `D6` | GPIO12 | Relay Kontak (Active-HIGH) |
  | `D5` | GPIO14 | Relay Starter + Rem paralel (Active-HIGH) |
  | `D7` | GPIO13 | Relay Bypass Standar Samping (Active-HIGH) |
  | `D3` | GPIO0 | Relay Selenoid Jok (Active-HIGH) |
  | `D4` | GPIO2 | Relay Buzzer / Beep (Active-LOW) |
  | `D1` | GPIO5 | Data Receiver RF 433MHz |
  | `D2` | GPIO4 | Input Kunci Kontak Fisik (`OK-IN`) |
  | `D0` | GPIO16 | Input Sensor Getar HW-072 (`INPUT_PULLDOWN_16`) |
  | `A0` | ADC | Input Tombol Starter Fisik |

---

## Dokumentasi Produk & Produksi

- **[Buku Panduan Pengguna (Pembeli)](docs/PANDUAN_PENGGUNA.md)** — panduan lengkap pemasangan awal, 3 mode motor, Remote RF 4 tombol, fitur pintar, kamus bunyi buzzer, dan FAQ.
- **[Kartu Panduan Cepat (Siap Cetak Boks)](docs/KARTU_PANDUAN_CEPAT.html)** — kartu ringkas 1 halaman (HTML siap cetak/simpan PDF A4/A5) untuk diselipkan di dalam boks produk.
- **[Panduan Instalasi & Wiring Teknisi](docs/PANDUAN_INSTALASI_TEKNISI.md)** — skema pin PCB V3.0, penyetelan trimpot HW-072, dan kalibrasi motor injeksi vs karburator.
- **[SOP Flashing & Checklist QC Produksi](docs/CHECKLIST_QC_PRODUKSI.md)** — panduan flash MMU `4816`, saklar `COMMERCIAL_LOCKED_SETUP_AP`, dan 10 langkah cek kualitas sebelum masuk boks.

---

## Cara Build & Pengujian

### 1. Aplikasi Android
Membutuhkan **JDK 21** dan **Android SDK 36.1**.

```bash
# Jalankan seluruh unit test
./gradlew testDebugUnitTest

# Build APK debug
./gradlew assembleDebug
```

### 2. Firmware ESP8266
Library wajib di Arduino IDE / `arduino-cli`:
1. `WebSockets` (Markus Sattler / Links2004)
2. `rc-switch` (sui77)

Kompilasi melalui `arduino-cli`:
```bash
arduino-cli core update-index --additional-urls https://arduino.esp8266.com/stable/package_esp8266com_index.json
arduino-cli core install esp8266:esp8266 --additional-urls https://arduino.esp8266.com/stable/package_esp8266com_index.json
arduino-cli lib install "WebSockets" "rc-switch"
arduino-cli compile --fqbn esp8266:esp8266:d1_mini firmware/Sarama_SmartKey
```

Untuk update via **WiFi OTA** dari aplikasi Android, ekspor binary (`.bin`) melalui *Sketch → Export Compiled Binary* di Arduino IDE atau `--export-binaries` di `arduino-cli`.

### 3. Firmware ESP32-C3 V4.0 (`PCB_V4.0_ESP32C3_X1` Hybrid)
Library wajib di Arduino IDE / `arduino-cli`:
1. `WebSockets` (Markus Sattler / Links2004)
2. `rc-switch` (sui77)
3. `NimBLE-Arduino` (`2.2.3`)

Kompilasi melalui `arduino-cli`:
```bash
arduino-cli core install esp32:esp32@3.1.1 --additional-urls https://espressif.github.io/arduino-esp32/package_esp32_index.json
arduino-cli lib install "WebSockets" "rc-switch" "NimBLE-Arduino@2.2.3"
arduino-cli compile --fqbn esp32:esp32:esp32c3:CDCOnBoot=cdc,PartitionScheme=min_spiffs firmware/Sarama_SmartKey_ESP32C3
```

Detail skematik, pinout Hybrid (4-Relay + 2-P-MOSFET SMD `0805`), dan file Gerber/PCBA JLCPCB tersedia di [hardware/PCB_V4.0_ESP32C3_X1/README.md](hardware/PCB_V4.0_ESP32C3_X1/README.md).
