# Daftar Belanja Komponen (BOM) — PCB Sarama Smart Key V3.1 (Box Hitam X3)

Seluruh komponen **100% Through-Hole (THT)** sehingga mudah dibeli di toko elektronik lokal (Tokopedia/Shopee/Glodok) maupun LCSC/JLCPCB, dan dapat disolder manual tanpa solder uap. Versi **Box Hitam X3 (`90 × 65 mm`)** menggunakan **pad solder kabel harness langsung** sehingga tidak perlu membeli terminal blok sekrup.

| No | Designator | Nilai / Tipe | Qty | Footprint | Kode LCSC | Keterangan & Tips Belanja |
| :-: | :--- | :--- | :-: | :--- | :--- | :--- |
| 1 | `K1`–`K6` | **HKE `CMA51H-S-DC12V-C`** | 6 | 5-pin 12,2×15,6 mm | `C125689` | Relay otomotif 12V SPDT 15A (600 mW, *sealed*). Pilih akhiran **`-C`** (5 pin Form C). |
| 2 | `U1` | **WeMos D1 Mini (ESP8266)** | 1 | Modul 2×8 pin | — | Disarankan pakai **2× female header 1×8 pin 2,54 mm** (`C718237`) agar WeMos mudah dicabut/ganti. |
| 3 | `U2` | **MORNSUN `K7805M-1000R3`** | 1 | SIP-3 (P 2,54 mm) | `C5369649` | Step-down 12V→5V 1A (input 7–36V). Alternatif pin-kompatibel: **RECOM `R-78E5.0-0.5`**. |
| 4 | `U3` | **`ULN2003AN` (DIP-16)** | 1 | DIP-16 W7,62 mm | `C18723564` | Driver relay 7-kanal. Disarankan pakai **soket IC 16 pin** agar mudah servis. |
| 5 | `U4`, `U5` | **`PC817C` (DIP-4)** | 2 | DIP-4 W7,62 mm | `C3025068` | Optocoupler (`U4` = OK-IN kunci kontak, `U5` = OK-BEEP sirine). |
| 6 | `Q1` | **`BC547B` (TO-92)** | 1 | TO-92 Inline Wide | `C713613` | Transistor NPN buffer JOK (*boot-safe*). **Urutan kaki: 1=C, 2=B, 3=E**. |
| 7 | `F1` | **Holder Sekring Mini Blade + Sekring 2A** | 1 | Keystone 3568 | — | Holder sekring tancap mini (*mini blade PCB holder*) + sekring motor 2A (maks 3A). |
| 8 | `D1` | **`P6KE18A`** | 1 | DO-15 (P 10,16 mm) | — | Dioda TVS 600 W 18 V searah (*unidirectional*). Garis katoda di pin 1 (`+12V`). |
| 9 | `D2` | **`1N5822`** *(atau `SR560`)* | 1 | DO-201AD (P 15,24 mm) | — | Dioda Schottky 3A/40V (lebih mantap `SR560` 5A/60V, ukuran kaki sama). |
| 10 | `D7` | **`1N5819`** | 1 | DO-41 (P 10,16 mm) | `C402218` | Dioda Schottky 1A/40V anti arus balik USB 5V ke `U2`. |
| 11 | `D5` | **`1N4007`** | 1 | DO-41 (P 10,16 mm) | `C144970` | Dioda 1A/1000V pengaman pin `A0` dari lonjakan koil starter stang. |
| 12 | `D4`, `D6` | **`1N4148`** | 2 | DO-35 (P 7,62 mm) | `C116001` | Dioda sinyal cepat (`D4` proteksi LED `OK-IN`, `D6` pengosong cepat RC `JOK`). |
| 13 | `D3` | **LED 3 mm Hijau** | 1 | LED D3,0 mm | — | Indikator catu daya `+5V` ON. |
| 14 | `C1` | **Elco `470 µF / 35 V`** | 1 | Radial D10 P5,0 mm | `C106703` | Pilih tipe **105 °C low-ESR, tinggi ≤ 16 mm** agar tutup Box X3 menutup lega. |
| 15 | `C3` | **Elco `220 µF / 16 V`** | 1 | Radial D6,3 P2,5 mm | — | Buffer `+5V` WeMos (105 °C). |
| 16 | `C7` | **Elco `4,7 µF / 16 V–50 V`** | 1 | Radial D6,3 P2,5 mm | — | Kapasitor tunda *boot-safe* relay JOK (~220 ms). |
| 17 | `C2`, `C4`, `C5`, `C6` | **Kapasitor `100 nF / 50 V`** | 4 | Keramik/MLCC P5,0 mm | — | Decoupling & filter noise EMI (`104`). |
| 18 | `R1`, `R7` | **Resistor `1 kΩ` 1/4 W** | 2 | Axial berdiri P2,54 mm | — | Metal film 1% (`102`). Pasang berdiri (kaki ditekuk `U`). |
| 19 | `R5` | **Resistor `2,2 kΩ` 1/4 W** | 1 | Axial berdiri P2,54 mm | — | Pembagi atas data RF 433 MHz. |
| 20 | `R6` | **Resistor `3,3 kΩ` 1/4 W** | 1 | Axial berdiri P2,54 mm | — | Pembagi bawah data RF 433 MHz. |
| 21 | `R2` | **Resistor `4,7 kΩ` 1/4 W** | 1 | Axial berdiri P2,54 mm | — | Pembatas arus LED optocoupler `OK-IN` (1/4 W aman, disipasi < 0,04 W). |
| 22 | `R3`, `R4`, `R8` | **Resistor `10 kΩ` 1/4 W** | 3 | Axial berdiri P2,54 mm | — | Pull-down `D2`, pull-up `A0`, pull-down `ULN IN3`. |
| 23 | `R9` | **Resistor `47 kΩ` 1/4 W** | 1 | Axial berdiri P2,54 mm | — | Resistor RC tunda *boot-safe* `JOK`. |
| 24 | `R10` | **Resistor `1 MΩ` 1/4 W** | 1 | Axial berdiri P2,54 mm | — | Bleeder RC `JOK`. |
| 25 | `R11` | **Resistor `470 Ω` 1/4 W** | 1 | Axial berdiri P2,54 mm | — | Pembatas arus kolektor `Q1` (`BC547B`). |
| 26 | `JP1`, `JP2` | **Pin Header Male 1×3 2,54 mm** | 2 | Pitch 2,54 mm vertikal | — | Untuk konektor modul `RF433` (`JP1`) & `HW-072` (`JP2`). |

### Modul & Casing Pelengkap
- **Box Plastik Hitam X3** (`100 × 75 × 35 mm` / `100 × 76 × 33 mm` / `103 × 78 × 35 mm`) — PCB `90 × 65 mm` dengan 4 coakan sudut `6,5 × 6,5 mm` langsung masuk pas!
- **Receiver RF 433 MHz** tipe superheterodyne **`RXB6`** atau **`SRX882`** + antena pegas 433 MHz → colok ke `JP1`.
- **Sensor Getar `HW-072`** (SW-420 + LM393, 3 pin `VCC/GND/DO`) → colok ke `JP2` (bisa pakai kabel dupont pendek & ditempel ke dinding dalam Box X3 dengan *double-tape* 3M).
- **Sirine Aktif `SFM-27`** (12 V DC, 95 dB) → sambung ke pad `J7` (`BEEP`).
- **Kabel otomotif AVS 16–18 AWG** → disolder langsung ke pad `J1`–`J7` (bor 1,4–1,6 mm) lalu diberi lem tembak / *heatshrink* + ikat kabel ties sebagai penahan tarikan (*strain relief*) di lubang keluar Box X3.
