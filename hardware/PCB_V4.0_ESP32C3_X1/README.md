# PCB Bikora Smart Key Controller — V4.0-ESP32C3-X1 (Box Hitam X1 `70 × 45 mm`, BLE 5.0 + Wi-Fi + Sensor Aki, SMD `0805`)

Desain PCB produksi generasi baru **`V4.0-ESP32C3-X1`** berbasis **`ESP32-C3 SuperMini`** berukuran **`70,0 × 45,0 mm`** (4 coakan sudut `6,5 × 6,5 mm`) agar **langsung pas masuk ke Box Plastik Hitam X1 (`75 × 50 × 25 mm`)**, menggunakan **SMD `0805`** optimal **JLCPCB PCBA Basic Parts**, serta **100% sinkron dengan firmware `firmware/Sarama_SmartKey_ESP32C3/` (`v4.0.0-esp32c3-ble`)**.

---

## Keunggulan Utama V4.0-ESP32C3-X1 dibanding V3.1-X1 (WeMos)
1. **BLE 5.0 + Wi-Fi:** Kontrol keyless harian lewat Bluetooth 5.0 (HP tidak perlu menyalakan Hotspot!), sangat irit aki (~1–6 mA di 12V), sementara Wi-Fi tetap tersedia untuk update OTA & fallback.
2. **Lebih Ringkas & Lebih Sedikit Komponen (~10 SMD lebih sedikit!):**
   - Seluruh 5 jalur output (`GPIO5, 6, 7` untuk 4 relay + `GPIO20, 21` untuk 2 P-MOSFET SMD) berada pada GPIO non-strapping → **bebas klik/glitch saat boot**, sehingga **tidak lagi membutuhkan** rangkaian *boot-safe* `Q1`/`R9`/`C7`/`D6` maupun optocoupler inverter `OK-BEEP` (`U5`)!
   - `ESP32-C3 SuperMini` (`22,5 × 18,0 mm`) hanya setengah luas WeMos D1 Mini → area tata letak di Box X1 jauh lebih lega.
3. **Pembacaan Voltase Aki 12V Real-Time (`GPIO1` / ADC 12-bit):**
   - Pembagi tegangan presisi `100 kΩ` (`R17`) / `15 kΩ` (`R18`) + filter `100 nF` (`C12`) langsung di `+12V` setelah `D2` (`SS34`), arus bocor hanya `~0,10 mA`.
4. **Tetap Hemat Aki & Proteksi Otomotif Penuh:**
   - Buck *Synchronous* `TPS54302DDCR` (`5,18 V` → `D7 SS34` → `~4,88 V`), sekring SMD `2410` `2 A` (`F1`), anti aki terbalik `SS34` (`D2`), TVS `SMBJ15A` (`D1`), dan sensor getar nanopower *on-board* `SW-420` + `TLV7031DBVR` (`~66 µA`).

---

## Pemetaan Pin Permanen `ESP32-C3 SuperMini` ↔ `firmware/Sarama_SmartKey_ESP32C3/config.h`

| Pin `ESP32-C3 SuperMini` | Fungsi | Driver / Rangkaian PCB | Logika |
| :---: | :--- | :--- | :---: |
| **`GPIO5`** | **`K1 KONTAK`** | `ULN2003ADR` IN2/OUT2 | Active-HIGH (Relay HKE 15A) |
| **`GPIO6`** | **`K2 STARTER` + `K3 REM`** | `ULN2003ADR` IN1+IN6/OUT1+OUT6 | Active-HIGH (2× Relay HKE 15A) |
| **`GPIO7`** | **`K4 STANDAR`** | `ULN2003ADR` IN5/OUT5 | Active-HIGH (Relay HKE 15A) |
| **`GPIO20`** | **`Q1 JOK` (P-MOSFET `AO4407A` 12A)** | `ULN2003ADR` IN4/OUT4 → `R21/R22` `10k/10k` | Active-HIGH + flyback `D6 SS34` *(hemat 1 relay)* |
| **`GPIO21`** | **`Q2 BEEP` (P-MOSFET `AO3401A` 4A)** | `ULN2003ADR` IN3/OUT3 → `R19/R20` `10k/10k` | Active-HIGH + flyback `D9 1N4148W` *(100% senyap)* |
| **`GPIO0`** *(ADC1_CH0)* | **Tombol Starter Stang** | `D5` `M7` + `R4` `10k` pull-up `+3V3` + `C6` `100nF` | 12-bit: Diam >3200, Ditekan <1400 |
| **`GPIO1`** *(ADC1_CH1)* | **Sensor Voltase Aki 12V** | `R17` `100k` / `R18` `15k` + `C12` `100nF` | 12-bit calibrated (`battV` + kiprok `>14.8V`) |
| **`GPIO3`** | **Kunci Kontak Fisik (`IGN`)** | `U4` `PC817SC` (`OK-IN`) + `R3` `10k` pull-down | OFF=`LOW`, ON=`HIGH` |
| **`GPIO4`** | **Sensor Getar On-Board (`VIB`)** | `SW2` `SW-420` + `U6` `TLV7031DBVR` + `RV1` `100k` | Diam=`LOW`, Getar=`HIGH` *(IRQ + Wake)* |
| **`GPIO10`** | **Receiver RF 433 MHz (`JP1` Direct-Plug)** | Slot tancap langsung **RX500** (`1=GND, 2=DO, 3=DO, 4=+5V`) + pembagi `R5 2k2 / R6 3k3` | Hardware Interrupt *(tanpa kabel!)* |
| `GPIO2, 8, 9` | *Strapping / LED / BOOT* | Dibiarkan bebas (NC) | 100% aman saat boot/flash |

---

## Cara Pesan PCBA di JLCPCB (1-Side Bottom SMT, SMD `0805`) & Perakitan
1. Upload [`output/Sarama_V4.0_ESP32C3_X1_Gerber_JLCPCB.zip`](output/Sarama_V4.0_ESP32C3_X1_Gerber_JLCPCB.zip) (**2-Layer**, **1,6 mm**, **70 × 45 mm**).
2. Aktifkan **PCB Assembly → Bottom Side Only**, lalu upload [`output/Sarama_V4.0_ESP32C3_X1_BOM_PCBA_SMT.csv`](output/Sarama_V4.0_ESP32C3_X1_BOM_PCBA_SMT.csv) dan [`output/Sarama_V4.0_ESP32C3_X1_CPL_PCBA_SMT.csv`](output/Sarama_V4.0_ESP32C3_X1_CPL_PCBA_SMT.csv) (**47 komponen SMD `0805` Basic Parts**, termasuk `Q1 AO4407A` & `Q2 AO3401A`!).
3. Solder manual di sisi Top (**4 relay berjejer rapi 1 baris lurus di atas!**): **4× Relay HKE `CMA51H-S-DC12V-C`** (`K4 STANDAR`, `K3 REM`, `K2 START`, `K1 KONTAK`), **2×8 Female Header 2.54 mm** (untuk `ESP32-C3 SuperMini` di tengah-bawah), **Elko `C1` (`330 µF/35 V`)**, **Kapsul `SW-420` (`SW2`)**, dan **tancap langsung modul RF 433 MHz `RX500`** ke slot `JP1` di sisi kiri (**tanpa kabel**, posisi berdiri sesuai kotak silkscreen `RX500`, pin atas→bawah: `- GND, DO, DO, +5V`, tinggi cuma `9 mm` < relay `15 mm`).
4. **Kabel motor 100% drop-in** dengan `PCB_V3.1_X1` (15 pad kabel sisi kanan identik: `B+`, `GND`, `KON`, `IGN`, `+SIR`, `-SIR`, `JOK`, `STD1/2`, `STR1/2`, `REM1/2`, `BTN1/2`).
5. Flash firmware `firmware/Sarama_SmartKey_ESP32C3/Sarama_SmartKey_ESP32C3.ino` (Board: `ESP32C3 Dev Module`, USB CDC On Boot: `Enabled`).
