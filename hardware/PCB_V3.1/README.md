# PCB Sarama Smart Key Controller — V3.1 (Box Hitam X3 Edition)

Desain PCB produksi **V3.1-X3 (100% Through-Hole / THT)** yang dirancang khusus agar **pas masuk ke dalam Box Plastik Hitam X3 (`100 × 75 × 35 mm` / `100 × 76 × 33 mm`)** untuk proyek **Bikora / Sarama Smart Key Controller**, serta **100% kompatibel dengan firmware `v5.5.3-sarama-ota`** (`firmware/Sarama_SmartKey/config.h` tanpa perubahan pin).

---

## Ringkasan Spesifikasi

| Parameter | Spesifikasi |
| :--- | :--- |
| **Ukuran PCB** | **90,0 × 65,0 mm** dengan **4 coakan sudut `6,5 × 6,5 mm`** (pas melewati 4 tiang baut tutup Box Hitam X3 + sisa ruang `~2 mm` keliling untuk tekukan kabel; masuk tarif promo JLCPCB ≤ 100×100 mm) |
| **Tinggi Maksimum Komponen** | **≤ 20 mm** (lega di dalam rongga Box X3 setinggi ~28,5–30 mm; pilih Elco `C1 470 µF/35 V` tinggi ≤ 16 mm) |
| **Teknologi Perakitan** | **100% Through-Hole (THT)** — seluruh komponen bisa disolder manual tanpa solder uap/SMD |
| **Koneksi Kabel Motor** | **Pad solder kabel harness langsung** (`J2`–`J7` lubang bor **1,6 mm** pitch `5,00 mm` untuk kabel body 16–18 AWG; `J1` lubang bor **1,4 mm** pitch `3,81 mm`) — persis gaya PCB V3.0 sehingga hemat ruang di Box X3 |
| **MCU** | **WeMos D1 Mini (ESP8266)** pada soket female header 2×8 pin (port USB menghadap tepi bawah, zona *no-copper keepout* khusus di bawah antena WiFi) |
| **Relay** | **6× HKE `CMA51H-S-DC12V-C`** (12 VDC, 600 mW / 50 mA, SPDT 1 Form C, 15A@14VDC, 60A *inrush*, LCSC `C125689`) |
| **Driver Relay** | **ULN2003AN (DIP-16)** dengan dioda *flyback* internal terhubung ke `+12V` |
| **Jalur Arus Besar Relay** | Lebar **2,4 mm ganda (Top `F.Cu` + Bottom `B.Cu` = setara 4,8 mm)** langsung lurus tanpa belok dari kaki relay ke pad kabel |

---

## Peningkatan V3.1-X3 dibanding PCB V3.0

1. **Header Khusus Sensor Getar HW-072 (`JP2` → `D0`/GPIO16)** — diletakkan tepat di sebelah pin `D0` & `3V3` WeMos (sisi kiri bawah), tidak perlu lagi menyolder kabel jumper ke kaki WeMos.
2. **Proteksi Kelistrikan Otomotif Lengkap:**
   - Sekring mini blade **2A (`F1`)** di jalur masuk `+12V` rangkaian logika & koil.
   - Dioda Schottky **3A/40V `1N5822` (`D2`, bisa pakai `SR560` 5A/60V)** dipasang *sebelum* TVS: jika kabel aki terpasang terbalik, rangkaian langsung memblokir arus secara aman **tanpa memutuskan sekring**.
   - Dioda **TVS `P6KE18A` (`D1`, 600 W 18 V)** meredam lonjakan tegangan *load-dump* dari kiprok & solenoid starter.
   - Step-down switching **MORNSUN `K7805M-1000R3` (`U2`, 7–36 V → 5 V 1 A)** + elco *bulk* **470 µF/35 V (`C1`)** & **220 µF/16 V (`C3`)** agar ESP8266 tidak *reboot* saat tegangan aki *drop* ketika starter berputar.
3. **Proteksi Arus Balik USB (`D7`, `1N5819`)** — teknisi dapat mencolokkan kabel USB ke WeMos D1 Mini untuk *flashing* firmware di meja tanpa melepas modul dan tanpa merusak step-down `K7805M`.
4. **Driver Relay JOK (`D3`/GPIO0) 100% *Boot-Safe* & 100% THT:**
   - Rangkaian RC tunda **`R9` (47 kΩ) + `C7` (4,7 µF)** + dioda pengosong cepat **`D6` (`1N4148`)** + buffer emitter-follower **`Q1` (`BC547B`)** ke **`ULN2003A` IN4/OUT4**.
   - Saat *power-on*, tegangan `GPIO0` terjaga di ~2,72 V (ESP8266 100% selalu boot normal) dan relay JOK **tidak pernah klik saat boot/reset**.
   - Saat tombol **Buka Jok** ditekan (pulsa 1.000 ms), selenoid jok aktif mantap ~700 ms lalu lepas seketika (< 1 ms lewat `D6`).
5. **Pengaman Tombol Starter Stang `A0` (`D5`, `1N4007`)** — rating balik 1.000 V untuk menahan lonjakan induktif koil bendik starter motor.
6. **Level-Shifter RF 433 MHz (`R5` 2,2 kΩ / `R6` 3,3 kΩ)** — menurunkan sinyal data 5 V dari receiver RF (`JP1`) menjadi ~2,8 V yang aman untuk pin `D1` ESP8266.
7. **LED Indikator Daya `+5V` (`D3` hijau)** di sisi kanan untuk diagnosa cepat saat tutup Box X3 dibuka.

---

## Struktur File Siap Cetak di Folder Ini

| File / Folder | Fungsi |
| :--- | :--- |
| `output/Sarama_V3.1_Gerber_JLCPCB.zip` | **File produksi siap upload langsung ke JLCPCB / PCBWay** (Gerber + Excellon Drill — tinggal cetak!) |
| `output/Sarama_V3.1_Import_EasyEDA_Pro.zip` | **Paket proyek untuk dibuka/diedit di EasyEDA Pro** (`File → Import → KiCad`) |
| `output/Sarama_V3.1_BOM_JLCPCB.csv` | Daftar komponen (BOM) dengan kode part LCSC & spesifikasi |
| `output/Sarama_V3.1_CPL.csv` | Koordinat komponen (*Pick & Place*) |
| `output/Sarama_V3.1_Schematic.pdf` | Skematik rangkaian A3 siap cetak |
| `output/Sarama_V3.1_Top.png` & `_Bottom.png` | Pratinjau visual lapisan atas & bawah PCB |
| `Sarama_V3.1.kicad_pro`, `.kicad_sch`, `.kicad_pcb` | Sumber proyek KiCad 7 lengkap |
| `lib/` | Simbol, footprint, dan model 3D resmi relay HKE `CMA51H-S-DC12V-C` + pad kabel 1,6 mm |
| `tools/` | Skrip Python pembangkit skematik, PCB, DRC, dan ekspor (*reproducible build*) |

---

## Cara Cetak Langsung di JLCPCB (Tinggal Upload!)

1. Buka `https://cart.jlcpcb.com/quote` lalu unggah **`output/Sarama_V3.1_Gerber_JLCPCB.zip`**.
2. Setelan yang disarankan untuk ketahanan otomotif di motor:
   - **Layers:** `2` | **Dimensions:** `90 × 65 mm` (otomatis terbaca, tarif promo ≤ 100×100 mm)
   - **PCB Thickness:** `1.6 mm`
   - **Outer Copper Weight:** **`2 oz`** *(sangat disarankan agar jalur kontak relay Kontak/Starter/Jok dingin sampai >25 A; `1 oz` tetap aman sampai ~12–15 A)*
   - **Surface Finish:** `HASL(with lead)` atau `LeadFree HASL` (mudah disolder manual)
   - **Solder Mask Color:** Hijau / Hitam / Biru sesuai selera (Hijau paling cepat & murah)

## Cara Buka & Edit di EasyEDA Pro (Opsional)

1. Buka **EasyEDA Pro** (`https://pro.easyeda.com` atau aplikasi desktop).
2. Pilih menu **File → Import → KiCad…**
3. Pilih file **`output/Sarama_V3.1_Import_EasyEDA_Pro.zip`** (atau ekstrak lalu pilih `.kicad_pro`, `.kicad_sch`, `.kicad_pcb`).

---

## Peta Pad Kabel & Konektor

### Pad Kabel Utama `J1` (Tepi Kiri Atas, 4 Lubang Bor 1,4 mm)
| Pin | Label PCB | Sambungan ke Motor |
| :---: | :---: | :--- |
| 1 | `+12V` | Aki `+12V` *standby* (wajib pasang sekring utama motor untuk jalur beban relay Kontak/Starter!) |
| 2 | `GND` | Massa / negatif aki (`-`) |
| 3 | `IGN` | Kabel output kunci kontak fisik (`+12V` saat anak kunci diputar ON) |
| 4 | `STR` | Kabel kuning tombol starter stang (aktif hubung ke GND saat ditekan) |

### 6 Kelompok Pad Kabel Relay `J2`–`J7` (Tepi Atas & Bawah, 3 Lubang Bor 1,6 mm)
Urutan pad tertera jelas di silkscreen tepi PCB (`NO`, `C`, `NC`; pad kotak = Pin 1 = `NO`):

| Pad | Relay | Pin MCU | Fungsi di Motor |
| :---: | :---: | :---: | :--- |
| `J2` | `K1` **KONTAK** | `D6` (GPIO12) | Memutus/menyambung jalur utama kunci kontak (5–15 A) |
| `J3` | `K2` **STARTER** | `D5` (GPIO14) | Memicu bendik/solenoid starter motor |
| `J4` | `K3` **REM** | `D5` (paralel) | Bypass switch rem saat starter jarak jauh dari HP/RF |
| `J5` | `K4` **STANDAR** | `D7` (GPIO13) | Bypass switch standar samping selama kontrol App/RF |
| `J6` | `K5` **JOK** | `D3` (GPIO0) | Selenoid pembuka jok/bagasi (pulsa 1 detik, *boot-safe*) |
| `J7` | `K6` **BEEP** | `D4` (GPIO2) | Sirine aktif SFM-27 / klakson alarm & *answer-back* |

> **Catatan Pinout Relay `HKE CMA51H-S-DC12V-C`:** Diverifikasi langsung dari datasheet resmi HKE (`CMA51-188/189`): Pin 1–2 = Koil 12 V, Pin 3 = `COM`, Pin 4 = `NO`, Pin 5 = `NC`.

### Header Sensor & RF (Pin Header 2,54 mm)
| Header | Posisi | Pin 1 | Pin 2 | Pin 3 | Modul |
| :---: | :---: | :---: | :---: | :---: | :--- |
| `JP1` (**RF433**) | Tepi kanan atas | `+5V` | `GND` | `DATA` (→ `D1` via 2k2/3k3) | Receiver RF 433 MHz (`RXB6` / `SRX882`) |
| `JP2` (**HW072**) | Tepi kiri bawah | `+3V3` | `GND` | `DO` (→ `D0` / GPIO16) | Sensor Getar `HW-072` (SW-420 + LM393) |

> **Catatan Penyetelan `HW-072` (`SW-420` + `LM393`):** LED kedua (`开关`) pada modul `HW-072` bersifat *Active-LOW*. Saat motor **diam**, setel trimpot biru hingga **kedua LED menyala stabil** (`DO = LOW / 0 V`). Saat motor **digoyang/diketuk**, LED kedua akan **berkedip padam** (`DO = HIGH / 3,3 V`) dan langsung memicu sirine alarm 10 detik.

---

## Urutan Tes Wajib Sebelum Pasang ke Motor

1. **Tes tanpa WeMos & tanpa ULN2003A:** Pasang sekring `F1` 2A, beri suplai DC 12 V ke `J1.1 (+12V)` dan `J1.2 (GND)`. Pastikan LED hijau `D3` menyala dan ukur tegangan di soket WeMos: pin `5V` ≈ **4,6–4,7 V** (normal karena jatuh tegangan Schottky `D7`), pastikan tidak ada komponen hangat.
2. **Tes polaritas terbalik (opsional):** Balik suplai 12 V sejenak → LED harus padam, arus 0 mA, sekring `F1` **tidak putus**.
3. **Tes *boot-safe* JOK & BEEP:** Pasang `ULN2003A` & WeMos (`v5.5.3-sarama-ota`), cabut-colok suplai 12 V beberapa kali → pastikan **tidak ada** relay yang klik saat *boot* (terutama `K5` JOK dan `K6` BEEP).
4. **Tes proteksi jalur beban:** Jalur kabel motor yang masuk ke kontak `C`/`NO` pada `J2` (KONTAK), `J3` (STARTER), dan `J6` (JOK) tetap harus memakai sekring kabel otomotif tersendiri sesuai kapasitas beban motor (misal 15 A).
