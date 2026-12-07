# PCB Bikora Car Smart Key Controller — BIKORA CAR PRO V4.2 OEM PnP (`ESP32-C3`, Full 7-Relay, `94 × 55 mm`)

Desain PCB produksi khusus **Mobil** **`BIKORA CAR PRO V4.2 OEM PnP`** (`CAR-PRO-V4.2-PNP`) berbasis **`ESP32-C3 SuperMini`** berukuran **`94,0 × 55,0 mm`** (4 lubang baut `M3` `3,2 mm` di sudut), menggunakan **Full 7× Relay HKE `CMA51H-S-DC12V-C` (15A)**, **4 Soket Locking Siku 90° di Sisi Bawah (Plug-and-Play kelas OEM)**, serta **Sensor Rem Tangan / Netral (`HBK`)** dengan optocoupler `U7 PC817C` — 100% sinkron dengan firmware [`firmware/Sarama_CarSmartKey_ESP32C3/`](../../firmware/Sarama_CarSmartKey_ESP32C3/).

---

## 4 Soket Plug-and-Play Sisi Bawah (Siku 90° — Standar Warna Kabel OEM)

Seluruh kabel eksternal keluar rapi dari **sisi bawah PCB (`Y = 55,0 mm`)** menggunakan 4 soket kunci (anti-terbalik & tahan getaran mobil):

### 1. `J_PWR` — Soket Power & Ignition (`VH 3.96mm 6-Pin Siku`, Arus Besar)
| Pin | Warna Kabel OEM | Fungsi | Relay / Sumber | Lebar Jalur |
| :-: | :--- | :--- | :--- | :-: |
| **1** | **MERAH** | Input `+12V` Aki / Kontak *(via sekring luar 30A)* | Bus `B_PLUS` (`COM K1/K2/K3/K6/K7`) | `2,00 mm` |
| **2** | **HITAM** | **Ground / Massa Body** | `GND` *(Copper Pour Top & Bot)* | Solid Plane |
| **3** | **BIRU** | Output **ACC** *(Audio / Spion / Power Outlet)* | `K2` (`GPIO6` → `ULN2003` OUT2) | `2,00 mm` |
| **4** | **PUTIH** | Output **ON / IG1** *(Ignition ECU)* | `K1` (`GPIO5` → `ULN2003` OUT1) | `2,00 mm` |
| **5** | **KUNING** | Output **START** *(Dinamo Starter)* | `K3` (`GPIO7` → `ULN2003` OUT3) | `2,00 mm` |
| **6** | **COKLAT** | Output **SEIN / HAZARD (+)** *(ke Sein Kiri & Kanan via dioda)* | `K7` (`GPIO8` → `ULN2003` OUT7) | `1,00 mm` |

> **Catatan Mobil Arus Besar (`>15A`):** Untuk mobil dengan beban AC/Starter sangat besar, tambahkan relay otomotif 40A eksternal (Bosch/Hella) di luar modul (dipicu oleh output `K1/K2/K3`), atau cetak PCB dengan tembaga **`2 oz`**.

### 2. `J_CL` — Soket Central Lock Universal 6-Wire (`JST-XH 2.54mm 6-Pin Siku`)
Mendukung semua tipe central lock mobil (Negative Trigger, Positive Trigger, maupun Direct Actuator 2-wire / 5-wire):
| Pin | Warna Kabel OEM | Fungsi | Relay (`K4` / `K5`) |
| :-: | :--- | :--- | :--- |
| **1** | **ORANYE** | **UNLOCK — NC** | `K4` Pin 5 (`GPIO20` → `ULN2003` OUT4) |
| **2** | **PUTIH** | **UNLOCK — COM** | `K4` Pin 3 |
| **3** | **KUNING** | **UNLOCK — NO** | `K4` Pin 4 |
| **4** | **ORANYE / HITAM** | **LOCK — NC** | `K5` Pin 5 (`GPIO21` → `ULN2003` OUT5) |
| **5** | **PUTIH / HITAM** | **LOCK — COM** | `K5` Pin 3 |
| **6** | **KUNING / HITAM** | **LOCK — NO** | `K5` Pin 4 |

### 3. `J_SENS` — Soket Sensor & Sirine (`JST-XH 2.54mm 5-Pin Siku`)
| Pin | Warna Kabel OEM | Fungsi | Rangkaian & GPIO |
| :-: | :--- | :--- | :--- |
| **1** | **ORANYE** | Switch **REM KAKI** (`+12V` saat rem diinjak) | Optocoupler `U4 PC817C` + `R_REM 4,7k` → `GPIO3` (`ADC1_CH3`) |
| **2** | **BIRU** | Switch **PINTU** (`GND` saat pintu terbuka) | Optocoupler `U5 PC817C` → `GPIO4` (`HIGH` = terbuka) |
| **3** | **UNGU** | Switch **REM TANGAN / NETRAL (`HBK`)** (`GND` saat aman/netral) | Optocoupler `U7 PC817C` + `R_HBK 15k` → `GPIO3` (`ADC1_CH3`) |
| **4** | **PINK** | Output **`+12V` Sirine / Buzzer** | `K6` (`GPIO2` → `ULN2003` OUT6) |
| **5** | **HITAM** | Ground (**`-` Sirine / Buzzer**) | `GND` |

> **Pembacaan Dual-Input `REM` + `HBK` pada 1 Pin ADC (`GPIO3`):**
> Karena seluruh 13 GPIO `ESP32-C3 SuperMini` telah terpakai penuh, `U4 (REM)` dan `U7 (HBK)` menggunakan *2-level resistor ladder* (`R_PD = 10k`, `R_REM = 4,7k`, `R_HBK = 15k`) ke `GPIO3`:
> - `0 V` (`ADC < 600`): Rem lepas, Rem tangan lepas
> - `~1,32 V` (`ADC 600..1850`): **Rem Tangan / Netral AKTIF** (`handbrakeStable = true`)
> - `~2,24 V` (`ADC 1850..2850`): **Rem Kaki DITEKAN** (`brakeStable = true`)
> - `~2,49 V` (`ADC >= 2850`): **Keduanya AKTIF** (`REM + HBK`)
> - Kompatibel mundur dengan PCB V4.1 (jika `U7` tidak dipasang, `HBK` otomatis terbaca lepas dan `REM` tetap normal).

### 4. `J_BTN` — Soket Tombol Push Start-Stop (`JST-XH 2.54mm 3-Pin Siku`)
| Pin | Warna Kabel OEM | Fungsi |
| :-: | :--- | :--- |
| **1** | **KUNING** | Signal Tombol Push Start-Stop (`D5 M7` + `R4 10k` → `GPIO1`) |
| **2** | **MERAH** | `+5V` LED Ring Tombol |
| **3** | **HITAM** | `GND` Tombol |

---

## Modul & Fitur On-Board (Sisi Top)
- **`U1` (`ESP32-C3 SuperMini`)**: Ditempatkan di kanan atas dengan port **USB-C menghadap sisi atas** agar mudah flashing tanpa melepas modul dari casing.
- **`JP1` (`RX500` Direct-Plug)**: Soket 4-pin di sisi kiri atas — tancap langsung modul RF 433 MHz `RX500` tanpa kabel (`GPIO10`).
- **`J_VIB` (`SW-420`)**: Header 3-pin modul sensor getar di kiri tengah (`GPIO0`).
- **`SW1` (`RESET`)**: Tombol tactile 6×6 mm di kanan bawah (`GPIO9`, tahan 5 detik untuk reset Wi-Fi & masuk Mode Setup AP).
- **`C1`**: Elko `330 µF / 35 V` filter aki mobil di sisi kiri.

---

## Cara Pesan PCBA di JLCPCB (1-Side Bottom SMT)
1. Upload [`output/Sarama_CarSmartKey_PnP_V42_Gerber_JLCPCB.zip`](output/Sarama_CarSmartKey_PnP_V42_Gerber_JLCPCB.zip) (**2-Layer**, **1,6 mm**, **94 × 55 mm**, `1 oz` atau `2 oz`).
2. Aktifkan **PCB Assembly → Bottom Side Only**, upload [`output/Sarama_CarSmartKey_PnP_V42_BOM_PCBA_SMT.csv`](output/Sarama_CarSmartKey_PnP_V42_BOM_PCBA_SMT.csv) & [`output/Sarama_CarSmartKey_PnP_V42_CPL_PCBA_SMT.csv`](output/Sarama_CarSmartKey_PnP_V42_CPL_PCBA_SMT.csv) (termasuk 3× Optocoupler `PC817C` SMD, Buck `XL1509-5.0E1`, `ULN2003ADR`, dan resistor ladder `REM`/`HBK`).
3. Solder manual sisi Top: **7× Relay HKE `CMA51H-S-DC12V-C`**, `ESP32-C3 SuperMini` (`2×8` Female Header), `C1` (`330 µF/35 V`), `SW1`, `JP1`, `J_VIB`, dan **4 soket siku bawah** (`J_PWR` VH 3.96mm 6P, `J_CL` XH 6P, `J_SENS` XH 5P, `J_BTN` XH 3P).
