# PCB Bikora Car Smart Key Controller — BIKORA CAR PRO V4.3 X3 Flagship (`ESP32-C3`, 8-Relay + 2-AUX + VBAT, `94,0 × 68,5 mm`)

Desain PCB flagship khusus **Mobil** **`BIKORA CAR PRO V4.3 X3`** (`CAR-PRO-V4.3-X3`) berbasis **`ESP32-C3 SuperMini`** berukuran presisi **`94,0 × 68,5 mm`** dengan **4 coakan bulat sudut (`R = 7,5 mm`)** agar masuk penuh ke dalam **Box Hitam X3 (`100 × 75 × 35 mm`)** dengan mode pemasangan **SMD-Up / Relay-Down** — saat tutup Box X3 dibuka, hanya tampak sisi SMD yang super bersih, LED indikator `PWR`, dan tombol `SW1 RESET` SMD.

---

## Fitur Utama "Di Atas OEM"
- **8× Relay 15A Mandiri (`HKE CMA51H-S-DC12V-C`):** `K1 (ON/IG1)`, `K2 (ACC)`, `K8 (IG2/AC)`, `K3 (START)`, `K4 (UNLOCK)`, `K5 (LOCK)`, `K6 (SIRINE/KLAKSON)`, `K7 (SEIN/HAZARD)` via `74HC595D` + `ULN2803A` (dengan RC Power-On Reset `/MR` — **0 glitch relay saat boot**).
- **2× Output `AUX (-)` Open-Drain `500 mA+` (`AO3400A` + Flyback Diode `M7`, Programmable AUX):**
  - `AUX1` (Pin 5 / `GPIO20`): Default **Buka Bagasi Elektrik (`TRUNK`)** — dapat diprogram dari aplikasi (Pulsa 0,8 dtk / 1,5 dtk / Timer 15 dtk / 30 dtk / Saklar ON-OFF, pemicu otomatis, & pengaman kunci saat kontak ON).
  - `AUX2` (Pin 6 / `GPIO21`): Default **Lampu Sambut (`WELCOME LIGHT`)** — dapat diprogram dari aplikasi (Auto-Up Kaca, Lipat Spion, Follow Me Home, Lampu Kabin, atau Aksesori). *(Catatan: karena `GPIO21` berbagi dengan `U0TXD` ROM bootloader ESP32-C3, pasang beban yang sensitif pulsa boot singkat 50 ms pada `AUX1`.)*
- **Sensor Voltase Aki (`VBAT`, `100k / 22k` — hanya `0,1 mA`):** Auto-Stop Cranking begitu alternator hidup (`>13,4 V`), monitor Voltase Aki real-time di aplikasi, dan peringatan aki lemah (`<11,6 V`).
- **Semua Input Sensor Mandiri (0 Shared ADC):** `REM` (`U4 PC817C`, `GPIO3`), `PINTU` (`U5 PC817C`, `GPIO4`), `HBK / Netral` (`U7 PC817C`, `GPIO5`, resistor `4k7` dari `+5V` hanya `0,8 mA` dengan margin saturasi tinggi), dan `SW-420` Getar (`GPIO6`).

---

## 4 Soket Plug-and-Play Sisi Bawah (`22 Pin` — Standar Warna Kabel OEM)

### 1. `J_PWR` — Soket Power, Ignition & Sein (`VH 3.96 mm 7-Pin Siku`)
| Pin | Warna Kabel OEM | Fungsi | Relay / Sumber | Lebar Jalur |
| :-: | :--- | :--- | :--- | :-: |
| **1** | **MERAH** | Input `+12V` Aki *(via sekring luar 30A)* | Bus `B_PLUS` | `2,00 mm` |
| **2** | **HITAM** | **Ground / Massa Body** | `GND` *(Copper Pour Top & Bot)* | Solid Plane |
| **3** | **BIRU** | Output **ACC** *(Audio / Spion)* | `K2` (`74HC595` QB) | `2,00 mm` |
| **4** | **PUTIH** | Output **ON / IG1** *(ECU Mesin)* | `K1` (`74HC595` QA) | `2,00 mm` |
| **5** | **HIJAU** | Output **IG2 / AC** *(mati saat cranking persis OEM)* | `K8` (`74HC595` QH) | `2,00 mm` |
| **6** | **KUNING** | Output **START** *(Auto-Stop via VBAT)* | `K3` (`74HC595` QC) | `2,00 mm` |
| **7** | **COKLAT** | Output **SEIN / HAZARD (+12V)** | `K7` (`74HC595` QG) | `1,00 mm` |

### 2. `J_CL` — Soket Central Lock Universal (`JST-XH 2.54 mm 6-Pin Siku`)
| Pin | Warna Kabel OEM | Fungsi | Relay |
| :-: | :--- | :--- | :--- |
| **1** | **ORANYE** | **UNLOCK — NC** | `K4` Pin 5 |
| **2** | **PUTIH** | **UNLOCK — COM** | `K4` Pin 3 |
| **3** | **KUNING** | **UNLOCK — NO** | `K4` Pin 4 |
| **4** | **ORANYE / HITAM** | **LOCK — NC** | `K5` Pin 5 |
| **5** | **PUTIH / HITAM** | **LOCK — COM** | `K5` Pin 3 |
| **6** | **KUNING / HITAM** | **LOCK — NO** | `K5` Pin 4 |

### 3. `J_SENS` — Soket Sensor, Sirine & 2× AUX (`JST-XH 2.54 mm 6-Pin Siku`)
| Pin | Warna Kabel OEM | Fungsi | Rangkaian & GPIO |
| :-: | :--- | :--- | :--- |
| **1** | **ORANYE** | Switch **REM KAKI** (`+12V`) | `D8 M7` seri `R16 2k2` → `U4 PC817C` → `GPIO3` (Active-LOW) |
| **2** | **BIRU** | Switch **PINTU** (`GND`) | `U5 PC817C` → `GPIO4` (Active-LOW) |
| **3** | **UNGU** | Switch **REM TANGAN / NETRAL (`HBK`)** (`GND`) | `U7 PC817C` (`R28 4k7` +5V) → `GPIO5` (Active-LOW) |
| **4** | **PINK** | Output **`+12V` Sirine / Klakson** | `K6` (`74HC595` QF, 15A) |
| **5** | **ABU-ABU** | **`AUX1` — Programmable AUX 1 (`-`)** | `Q1 AO3400A` (`GPIO20`, open-drain `-` 500mA+) |
| **6** | **HIJAU / PUTIH** | **`AUX2` — Programmable AUX 2 (`-`)** | `Q2 AO3400A` (`GPIO21`, open-drain `-` 500mA+) |

### 4. `J_BTN` — Soket Tombol Push Start-Stop (`JST-XH 2.54 mm 3-Pin Siku`)
| Pin | Warna Kabel OEM | Fungsi |
| :-: | :--- | :--- |
| **1** | **KUNING** | Signal Tombol Push Start-Stop (`D5 M7` + `10k` → `GPIO1`, Active-LOW ke GND) |
| **2** | **MERAH** | `+5V` LED Ring Tombol |
| **3** | **HITAM** | `GND` Tombol |

---

## Cara Pesan PCBA di JLCPCB (1-Side Bottom SMT, `58` Komponen SMD)
1. Upload [`output/Sarama_CarSmartKey_X3_V43_Gerber_JLCPCB.zip`](output/Sarama_CarSmartKey_X3_V43_Gerber_JLCPCB.zip) (**2-Layer**, **1,6 mm**, **94,0 × 68,5 mm**, disarankan `1 oz` atau `2 oz`).
2. Aktifkan **PCB Assembly → Bottom Side Only**, upload [`output/Sarama_CarSmartKey_X3_V43_BOM_PCBA_SMT.csv`](output/Sarama_CarSmartKey_X3_V43_BOM_PCBA_SMT.csv) & [`output/Sarama_CarSmartKey_X3_V43_CPL_PCBA_SMT.csv`](output/Sarama_CarSmartKey_X3_V43_CPL_PCBA_SMT.csv) (sudah termasuk `74HC595D`, `ULN2803A`, `2× AO3400A`, `3× PC817SC` `C20612450`, `XL1509-5.0E1`, dan tombol `SW1 RESET` SMD!).
3. Solder manual sisi Top (yang nanti menghadap ke dalam rongga Box X3): **8× Relay `CMA51H-S-DC12V-C`**, `ESP32-C3 SuperMini` (`2×8` Female Header), `C1` (`330 µF/35 V`), `JP1` (`RX500`), `J_VIB` (`SW-420`), dan **4 soket siku bawah** (`J_PWR` VH-7P, `J_CL` XH-6P, `J_SENS` XH-6P, `J_BTN` XH-3P).
4. **Firmware:** Pastikan `#define PCB_V43_X3 1` di [`firmware/Sarama_CarSmartKey_ESP32C3/config.h`](../../firmware/Sarama_CarSmartKey_ESP32C3/config.h) dan **WAJIB aktifkan `USB CDC On Boot: Enabled` (`CDCOnBoot=cdc`)** saat compile agar `GPIO20`/`GPIO21` (`AUX1`/`AUX2`) tidak dipakai oleh UART0.
