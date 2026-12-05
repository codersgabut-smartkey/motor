# Daftar Belanja & BOM — Bikora V4.0-ESP32C3-X1 (Box Hitam X1, SMD `0805`)

## A. Komponen SMD Bottom (Pasang Otomatis JLCPCB PCBA — `0805` Basic Parts)

| Ref | Nilai / Tipe | Paket | Qty | LCSC | Keterangan |
| :--- | :--- | :--- | :---: | :--- | :--- |
| `U2` | `TPS54302DDCR` | SOT-23-6 | 1 | `C311983` | Buck synchronous 4,5–28V 3A ultra-hemat (`Iq=45 µA`) |
| `L1` | `10 µH 3A Shielded` | 6.6×7.1×3.0mm | 1 | `C436542` | Induktor buck (tinggi 3,0 mm, muat di Box X1) |
| `U3` | `ULN2003ADR` | SOIC-16 | 1 | `C7512` | Driver 6 relay (IN1..IN6 langsung dari ESP32-C3) |
| `U4` | `PC817SC` (EL817C) | SMDIP-4 | 1 | `C22552` | Optocoupler sensor kunci kontak fisik (`OK-IN` → `GPIO3`) |
| `U6` | `TLV7031DBVR` | SOT-23-5 | 1 | `C2869832` | Komparator nanopower sensor getar on-board (`315 nA`) |
| `RV1` | `100 kΩ` Trimpot SMD | TC33X-2-104E | 1 | `C719186` | Penyetel sensitivitas sensor getar (`SENS`) |
| `F1` | Sekring SMD `2A 250V` | 2410 | 1 | `C5220732` | Proteksi arus lebih jalur +12V |
| `D1` | TVS `SMBJ15A` | SMB | 1 | `C78389` | Proteksi lonjakan *load-dump* 600W (`Vc=24,4V < 28V`) |
| `D2, D7` | Schottky `SS34` (3A 40V) | SMA | 2 | `C8678` | Anti aki terbalik (`D2`) & anti arus balik USB (`D7`) |
| `D4` | `1N4148W` | SOD-123 | 1 | `C81598` | Proteksi reverse LED optocoupler `OK-IN` |
| `D5` | `M7` (1N4007) | SMA | 1 | `C95872` | Isolasi input starter stang `GPIO0` |
| `D3, D8` | LED Hijau Emerald | 0805 | 2 | `C2297` | Indikator daya (`PWR`) & indikator getar (`VIB`) |
| `R1, R16` | `10 kΩ` 1% | 0805 | 2 | `C17414` | Resistor LED `PWR` (0,2 mA) & LED `VIB` |
| `R2` | `2,2 kΩ` 1% | 0805 | 1 | `C17520` | Pembatas arus LED `OK-IN` 12V |
| `R3, R4` | `10 kΩ` 1% | 0805 | 2 | `C17414` | Pull-down `OK-IN` (`GPIO3`) & pull-up starter (`GPIO0`) |
| `R5` | `2,2 kΩ` 1% | 0805 | 1 | `C17520` | Pembagi atas data RF433 (`GPIO10`) |
| `R6` | `3,3 kΩ` 1% | 0805 | 1 | `C294703` | Pembagi bawah data RF433 (`GPIO10`) |
| `R10, R14, R17` | `100 kΩ` 1% | 0805 | 3 | `C149504` | Feedback atas `TPS54302`, pull-up `SW-420`, pembagi atas Aki (`GPIO1`) |
| `R11` | `13 kΩ` 1% | 0805 | 1 | `C17456` | Feedback bawah `TPS54302` (`5,18 V` → `~4,88 V` via `D7`) |
| `R18` | `15 kΩ` 1% | 0805 | 1 | `C17471` | Pembagi bawah sensor voltase Aki (`GPIO1`) |
| `C2, C3A, C3B, C3C` | `22 µF / 25V` MLCC | 0805 | 4 | `C45783` | Input & output bulk MLCC `TPS54302` + `+5V` |
| `C4, C6, C10, C11, C12` | `100 nF / 50V` X7R | 0805 | 5 | `C49678` | Bootstrap `TPS54302`, filter `GPIO0`, `SW-420`, `GPIO1` Aki |

## B. Komponen THT Top (Solder Manual / Lokal)

| Ref | Komponen | Qty | Keterangan |
| :--- | :--- | :---: | :--- |
| `U1` | **`ESP32-C3 SuperMini`** + 2× Female Header 1×8 (2,54 mm) | 1 | Jarak antar baris pin `15,24 mm` (6×2,54 mm) |
| `K1`–`K6` | Relay Otomotif **HKE `CMA51H-S-DC12V-C`** (12V 15A) | 6 | LCSC `C125689` (`KONTAK`, `STARTER`, `REM`, `STANDAR`, `JOK`, `BEEP`) |
| `C1` | Elko Radial `330 µF / 35V` Low-ESR (`Ø8 × 11,5 mm`) | 1 | Tinggi < relay `13,9 mm` |
| `SW2` | Kapsul Sensor Getar **`SW-420`** (`Ø4,5 × 12 mm`) | 1 | Dipasang berdiri di PCB |
| `JP1` | Pin Header 1×4 `2,54 mm` + Receiver RF 433 MHz **`SRX882`** | 1 | Disarankan `SRX882` (~2,5 mA) + antena 17,3 cm |
| Box | Box Plastik Hitam **X1** (`75 × 50 × 25 mm`) | 1 | Pas dengan PCB `70 × 45 mm` + 4 coakan sudut `6,5 × 6,5 mm` |
