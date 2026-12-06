# PCB Bikora Car Smart Key Controller — BIKORA CAR PRO V1.0 (`ESP32-C3`, Full 7-Relay, `95 × 55 mm`)

Desain PCB produksi khusus **Mobil** **`BIKORA CAR PRO V1.0`** (`CAR-PRO-V1.0-ESP32C3`) berbasis **`ESP32-C3 SuperMini`** berukuran **`95,0 × 55,0 mm`** (4 lubang baut `M3` `3,2 mm` di sudut), menggunakan **Full 7× Relay HKE `CMA51H-S-DC12V-C` (0 MOSFET)** — tipe relay yang sama persis dengan PCB Motor — serta tata letak & pengkabelan **100% sinkron dengan `SKEMA-WIFI-REMOTE-MOBIL-ULTIMATE`** dan firmware [`firmware/Sarama_CarSmartKey_ESP32C3/`](../../firmware/Sarama_CarSmartKey_ESP32C3/).

---

## Pemetaan 7 Relay (`HKE CMA51H-S-DC12V-C`) & 12 Kabel Utama Sisi Kanan
| No. | Warna Kabel | Fungsi | Relay / Sumber | Lebar Jalur (`1 oz`) |
| :---: | :--- | :--- | :--- | :---: |
| **1** | **MERAH (+)** | Input `+12V` Aki / Kontak (via sekring luar 30A) | Bus `B_PLUS` (`COM K1/K2/K3/K6/K7`) | **`2,00 mm`** *(clr `0,25 mm`)* |
| **2** | **COKLAT (+)** | Output **ACC / Audio / AC** | `K2` (`GPIO6` → `ULN2003` OUT2) | **`2,00 mm`** *(clr `0,25 mm`)* |
| **3** | **BIRU (+)** | Output **ON / Ignition ECU** | `K1` (`GPIO5` → `ULN2003` OUT1) | **`2,00 mm`** *(clr `0,25 mm`)* |
| **4** | **HIJAU (+)** | Output **START Dinamo** | `K3` (`GPIO7` → `ULN2003` OUT3) | **`2,00 mm`** *(clr `0,25 mm`)* |
| **5** | **PINK (+)** | Output **SEIN / HAZARD (+)** *(ke Sein Kiri & Kanan via dioda)* | `K7` (`GPIO8` → `ULN2003` OUT7) | **`1,00 mm`** *(clr `0,25 mm`)* |
| **6** | **HITAM (-)** | **Ground / Massa Body** | `GND` *(Copper Pour Top & Bot)* | Solid Plane |
| **7** | **KUNING** | Central Lock Relay 1 (**UNLOCK — NC**) | `K4` Pin 5 (`GPIO20` → `ULN2003` OUT4) | **`1,00 mm`** *(clr `0,25 mm`)* |
| **8** | **PUTIH** | Central Lock Relay 1 (**UNLOCK — COM**) | `K4` Pin 3 | **`1,00 mm`** *(clr `0,25 mm`)* |
| **9** | **ORANGE** | Central Lock Relay 1 (**UNLOCK — NO**) | `K4` Pin 4 | **`1,00 mm`** *(clr `0,25 mm`)* |
| **10** | **KUNING** | Central Lock Relay 2 (**LOCK — NC**) | `K5` Pin 5 (`GPIO21` → `ULN2003` OUT5) | **`1,00 mm`** *(clr `0,25 mm`)* |
| **11** | **PUTIH** | Central Lock Relay 2 (**LOCK — COM**) | `K5` Pin 3 | **`1,00 mm`** *(clr `0,25 mm`)* |
| **12** | **ORANGE** | Central Lock Relay 2 (**LOCK — NO**) | `K5` Pin 4 | **`1,00 mm`** *(clr `0,25 mm`)* |

> **Catatan Mobil Arus Besar (`>15A`):** Untuk mobil dengan beban AC/Starter sangat besar, disarankan memicu relay otomotif 40A eksternal (Bosch/Hella) atau mencetak PCB dengan tembaga **`2 oz`**.

---

## Konektor Sisi Atas & Kiri (Persis Skema Gambar)
1. **`J_SENS` (`REM PNT +BZ -`, Header `1×4` atas):**
   - Pin 1 (**BIRU**): Switch Rem (`+12V` → Optocoupler `U4 PC817` → `GPIO3`).
   - Pin 2 (**HIJAU**): Switch Pintu (`GND` saat pintu buka → Optocoupler `U5 PC817` → `GPIO4 HIGH`).
   - Pin 3 (**PINK**): Output `+12V` Buzzer / Sirine (`K6`, `GPIO2` → `ULN2003` OUT6).
   - Pin 4 (**HITAM**): Ground (`-` Buzzer).
2. **`J_BTN` (`START BTN`, Header `1×3` atas):**
   - Pin 1 (**KUNING**): Tombol Push Start/Stop (`D5 M7` + `R4 10k` → `GPIO1`).
   - Pin 2: `+5V` (LED tombol), Pin 3: `GND`.
3. **`SW1` (`RESET`, Tactile 6×6 mm atas):**
   - Terhubung ke `GPIO9` + `GND` — tahan **5 detik** untuk reset Wi-Fi & masuk Mode Setup AP.
4. **`JP1` (`RX500` Direct-Plug, sisi kiri):**
   - Tancap langsung modul RF 433 MHz `RX500` tanpa kabel (`1=GND, 2=DO, 3=DO, 4=+5V` → `GPIO10`).

---

## Cara Pesan PCBA di JLCPCB (1-Side Bottom SMT, `39` SMD `0805`)
1. Upload [`output/Sarama_CarSmartKey_ESP32C3_Gerber_JLCPCB.zip`](output/Sarama_CarSmartKey_ESP32C3_Gerber_JLCPCB.zip) (**2-Layer**, **1,6 mm**, **95 × 55 mm**, disarankan `1 oz` atau `2 oz`).
2. Aktifkan **PCB Assembly → Bottom Side Only**, upload [`output/Sarama_CarSmartKey_ESP32C3_BOM_PCBA_SMT.csv`](output/Sarama_CarSmartKey_ESP32C3_BOM_PCBA_SMT.csv) & [`output/Sarama_CarSmartKey_ESP32C3_CPL_PCBA_SMT.csv`](output/Sarama_CarSmartKey_ESP32C3_CPL_PCBA_SMT.csv) (**39 komponen SMD `0805`** termasuk 2× Optocoupler `PC817SC`, Buck `TPS54302`, `ULN2003ADR`, dan pull-up boot-safe `1,8k` pada `GPIO2/8`).
3. Solder manual sisi Top: **7× Relay HKE `CMA51H-S-DC12V-C`**, `ESP32-C3 SuperMini` (`2×8` Female Header), `C1` (`330 µF/35 V`), `SW1` (`RESET` 6×6 mm), header `J_SENS`/`J_BTN`, dan tancap langsung `RX500` ke `JP1`.
