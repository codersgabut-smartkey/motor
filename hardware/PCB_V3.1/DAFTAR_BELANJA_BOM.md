# Daftar Belanja Komponen (BOM) — PCB Sarama Smart Key V3.1 (Box Hitam X3 — SMD)

Desain **V3.1-X3-SMD (`90 × 65 mm`)** menggunakan **komponen SMD (`0805` / `SOIC-16` / `SMDIP-4` / `SOT-23` / `SMA` / `SMB` / `SOD-123` / `Fuse 2410` / Elco SMD)** untuk seluruh rangkaian proteksi, logika, driver, dan tombol `RESET` samping sehingga **siap pasang otomatis di JLCPCB SMT Assembly (PCBA)** maupun disolder tangan (`0805` ramah solder manual). Komponen daya/mekanis tetap *Through-Hole* agar kokoh terhadap getaran mesin motor.

---

## Bagian A — Komponen SMD (Dipasang Otomatis di JLCPCB PCBA via `BOM_PCBA_SMT.csv` + `CPL_PCBA_SMT.csv`)

Mayoritas memilih **JLCPCB Basic Parts** untuk menekan biaya *loading fee* perakitan.

| No | Designator | Nilai / Tipe | Qty | Footprint SMD | Kode LCSC | Tipe JLCPCB | Keterangan |
| :-: | :--- | :--- | :-: | :--- | :---: | :---: | :--- |
| 1 | `U3` | **`ULN2003ADR`** | 1 | `SOIC-16_3.9x9.9mm` | `C7512` | Basic | Driver relay 7-kanal (TI, dioda flyback internal ke `+12V`) |
| 2 | `U4`, `U5` | **`PC817SC` / `EL817S(C)`** | 2 | `SMDIP-4_W9.53mm` | `C20612450` | Extended | Optocoupler SMD (`U4`=OK-IN kunci kontak, `U5`=OK-BEEP sirine) |
| 3 | `Q1` | **`MMBT3904`** | 1 | `SOT-23` | `C20526` | Basic | Transistor NPN buffer JOK *boot-safe* (**pin 1=B, 2=E, 3=C**) |
| 4 | `F1` | **Sekring SMD `2A 2410`** | 1 | `Fuse_2410_6125Metric` | `C5220732` | Extended | Sekring keramik 2410 (6125) 2A 250V (atau Littelfuse `0451002.MRL`) |
| 5 | `D1` | **`SMBJ15A`** | 1 | `D_SMB (DO-214AA)` | `C2688171` | Extended | **TVS 600W 15VWM (Vc=24,4V < 28V maks MP1584EN!)** — wajib pelindung kiprok |
| 6 | `D2`, `D7` | **`SS34`** | 2 | `D_SMA (DO-214AC)` | `C8678` | Basic | Schottky 3A/40V (`D2` anti aki terbalik; `D7` anti arus balik USB 5V) |
| 7 | `D5` | **`M7` (`1N4007` SMD)** | 1 | `D_SMA (DO-214AC)` | `C95872` | Basic | Rectifier 1A/1000V pengaman pin `A0` dari lonjakan koil starter |
| 8 | `D4`, `D6` | **`1N4148W`** | 2 | `D_SOD-123` | `C81598` | Basic | Dioda sinyal cepat (`D4` proteksi `OK-IN`, `D6` pengosong RC `JOK`) |
| 9 | `D3` | **LED Hijau `KT-0805G`** | 1 | `LED_0805` | `C2297` | Basic | Indikator daya `+5V` ON (Emerald Green 430 mcd) |
| 10 | `SW1` | **Omron `B3U-3000P`** | 1 | `SW_SPST_B3U-3000P` | `C963349` | Extended | **Tombol `RESET` SMD tekan samping** di tepi kiri PCB (`RST` ↔ `GND`) |
| 11 | `C1` | **Elco `470 µF / 35 V`** | 1 | `CP_Elec_10x10.5` | `C22387780` | Extended | Bulk `+12V` 105 °C (anti WeMos restart saat starter motor) |
| 12 | `C3` | **Elco `220 µF / 16 V`** | 1 | `CP_Elec_6.3x7.7` | `C22383734` | Extended | Buffer `+5V` 105 °C *extra low-ESR* |
| 13 | `C7` | **MLCC `4,7 µF / 25 V`** | 1 | `C_0805` | `C1779` | Basic | Kapasitor tunda *boot-safe* relay `JOK` (~220 ms, tidak bisa kering oleh panas) |
| 14 | `C2`, `C4`, `C5`, `C6` | **MLCC `100 nF / 50 V` X7R** | 4 | `C_0805` | `C49678` | Basic | Decoupling & filter noise EMI (`104`) |
| 15 | `R1`, `R2` | **Resistor `4,7 kΩ` ±1%** | 2 | `R_0805` | `C17673` | Basic | `R1` LED PWR **hemat aki** (~0,4 mA); `R2` LED `OK-IN` (~39 mW @14,8V) |
| 16 | `R3`, `R4`, `R8` | **Resistor `10 kΩ` ±1%** | 3 | `R_0805` | `C17414` | Basic | Pull-down `D2`, pull-up `A0`, pull-down `ULN IN3` |
| 17 | `R7` | **Resistor `1 kΩ` ±1%** | 1 | `R_0805` | `C17513` | Basic | Pembatas arus LED `OK-BEEP` |
| 18 | `R5` | **Resistor `2,2 kΩ` ±1%** | 1 | `R_0805` | `C17520` | Basic | Pembagi atas sinyal RF 433 MHz (5V → ~2,8V) |
| 19 | `R6` | **Resistor `3,3 kΩ` ±1%** | 1 | `R_0805` | `C294703` | Basic/Ext | Pembagi bawah sinyal RF 433 MHz |
| 20 | `R9` | **Resistor `47 kΩ` ±1%** | 1 | `R_0805` | `C17713` | Basic | RC tunda *boot-safe* `JOK` |
| 21 | `R10` | **Resistor `1 MΩ` ±1%** | 1 | `R_0805` | `C17514` | Basic | Bleeder RC `JOK` |
| 22 | `R11` | **Resistor `470 Ω` ±1%** | 1 | `R_0805` | `C17710` | Basic | Pembatas arus kolektor `Q1` (`MMBT3904`) |

---

## Bagian B — Komponen Through-Hole & Modul (Pasang Manual di Bengkel)

| No | Designator | Nilai / Tipe | Qty | Footprint | Kode LCSC | Keterangan & Tips Belanja |
| :-: | :--- | :--- | :-: | :--- | :---: | :--- |
| 1 | `K1`–`K6` | **HKE `CMA51H-S-DC12V-C`** | 6 | 5-pin 12,2×15,6 mm | `C125689` | Relay otomotif 12V SPDT 15A (600 mW, *sealed*). Pilih akhiran **`-C`** (Form C). |
| 2 | `U2` | **Modul `MP1584 Fixed 5V` (`2PH116602A`)** | 1 | `22,1 × 16,8 mm` (4×2 pin) | — | **WAJIB versi Fixed 5V (tanpa trimpot putar!)**. Pasang rata/tidur memakai **4× pin header male `1×2` 2,54 mm** (atau kaki kawat kaku di 4 sudut) agar kokoh terhadap getaran. Perhatikan arah silkscreen **`IN --> OUT`**. |
| 3 | `U1` | **WeMos D1 Mini (ESP8266)** | 1 | Modul 2×8 pin | `C718237` | Pasang memakai **2× female header `1×8` 2,54 mm** agar mudah dicabut/ganti. |
| 4 | `JP1`, `JP2` | **Pin Header Male `1×3` 2,54 mm** | 2 | Pitch 2,54 mm vertikal | — | Konektor `RF433` (`JP1`) & sensor getar `HW-072` (`JP2`). |

### Modul & Casing Pelengkap
- **Box Plastik Hitam X3** (`100 × 75 × 35 mm` / `100 × 76 × 33 mm` / `103 × 78 × 35 mm`) — PCB `90 × 65 mm` dengan 4 coakan sudut `6,5 × 6,5 mm` langsung masuk pas!
- **Receiver RF 433 MHz** superheterodyne **`RXB6`** / **`SRX882`** + antena pegas 433 MHz → `JP1`.
- **Sensor Getar `HW-072`** (SW-420 + LM393, 3 pin `VCC/GND/DO`) → `JP2`.
- **Sirine Aktif `SFM-27`** (12 V DC, 95 dB) → pad `J7` (`BEEP`).
- **Kabel otomotif AVS 16–18 AWG** → disolder langsung ke pad `J1`–`J7` (bor 1,4–1,6 mm) + pengikat kabel (*strain relief*).
