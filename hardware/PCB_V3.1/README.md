# PCB Sarama Smart Key Controller — V3.1-X3-SMD (Box Hitam X3 Edition)

Desain PCB produksi **V3.1-X3-SMD** yang dirancang khusus agar **pas masuk ke dalam Box Plastik Hitam X3 (`100 × 75 × 35 mm` / `100 × 76 × 33 mm`)** untuk proyek **Bikora / Sarama Smart Key Controller**, siap **JLCPCB SMT Assembly (PCBA)** maupun solder tangan (`0805`), serta **100% kompatibel dengan firmware `v3.0.0-sarama-ota`** (`firmware/Sarama_SmartKey/config.h` tanpa perubahan pin).

---

## Ringkasan Spesifikasi

| Parameter | Spesifikasi |
| :--- | :--- |
| **Ukuran PCB** | **90,0 × 65,0 mm** dengan **4 coakan sudut `6,5 × 6,5 mm`** (pas melewati 4 tiang baut tutup Box Hitam X3 + sisa ruang `~2 mm` keliling untuk tekukan kabel; masuk tarif promo JLCPCB ≤ 100×100 mm) |
| **Teknologi Perakitan** | **SMD (`0805` / `SOIC-16` / `SMDIP-4` / `SOT-23` / `SMA` / `SMB` / `SOD-123` / `Fuse 2410` / Elco SMD)** untuk seluruh logika, proteksi, driver & tombol `RESET`; **THT** khusus komponen daya/modul (6× relay, pad kabel, soket WeMos, modul `MP1584 Fixed 5V`, header sensor) |
| **Catu Daya 5V** | **Modul `MP1584 Fixed 5V` (`2PH116602A`, `22,1 × 16,8 mm`, tanpa trimpot)** dipasang rata/tidur via 4 pasang lubang bor `1,15 mm` (`IN ↔ OUT = 18,54 mm`, `- ↔ + = 10,67 mm`) — hemat aki >50% dibanding 7805 & kebal getaran mesin |
| **Proteksi Otomotif SMD** | `F1` Sekring SMD **2410 2A 250V** → `D2` **`SS34`** (anti aki terbalik tanpa putus sekring) → `D1` TVS **`SMBJ15A`** (600W, `V_C = 24,4V < 28V` batas `MP1584EN`!) + `C1` Elco SMD **470 µF/35 V** (anti WeMos restart saat starter) |
| **Tombol RESET Eksternal** | **`SW1` Omron `B3U-3000P`** (SMD tekan samping) tepat di **tepi kiri PCB** (menarik `RST` ↔ `GND`, mudah ditekan lewat lubang kecil di dinding Box X3 seperti PCB V3.0) |
| **Koneksi Kabel Motor** | **Pad solder kabel harness langsung** (`J2`–`J7` bor **1,6 mm** pitch `5,00 mm` untuk kabel body 16–18 AWG; `J1` bor **1,4 mm** pitch `3,81 mm`) |
| **MCU** | **WeMos D1 Mini (ESP8266)** pada soket female header 2×8 pin (port USB menghadap tepi bawah, zona *no-copper keepout* khusus di bawah antena WiFi) |
| **Relay** | **6× HKE `CMA51H-S-DC12V-C`** (12 VDC, 600 mW / 50 mA, SPDT 1 Form C, 15A@14VDC, 60A *inrush*, LCSC `C125689`) |
| **Driver Relay** | **`ULN2003ADR` (SOIC-16)** dengan dioda *flyback* internal terhubung ke `+12V` |
| **Jalur Arus Besar Relay** | Lebar **2,4 mm ganda (Top `F.Cu` + Bottom `B.Cu` = setara 4,8 mm)** langsung lurus tanpa belok dari kaki relay ke pad kabel |

---

## Peningkatan V3.1-X3-SMD

1. **Siap Produksi Massal (JLCPCB PCBA) & Tahan Getaran Motor:** Seluruh 31 komponen logika/proteksi/driver sudah SMD (dominan **JLCPCB Basic Parts**), ukuran `0805` tetap nyaman disolder manual, dan profil rendah lega di dalam Box Hitam X3.
2. **Hemat Daya Aki Saat Parkir:**
   - Menggunakan step-down *switching* **`MP1584 Fixed 5V`** (efisiensi ~90%, arus diam ~0,15 mA).
   - Resistor LED indikator daya `R1` dinaikkan ke **`4,7 kΩ`** (arus LED hanya ~0,4 mA dengan LED Emerald Green 430 mcd, menghemat ~2,6 mA nonstop 24 jam).
3. **Proteksi Wajib Khusus `MP1584EN` (28V max):**
   - `F1` sekring SMD `2410` 2A (tahan suhu panas ruang jok motor, tidak *derating* seperti PPTC).
   - `D2` `SS34` dipasang *sebelum* TVS: kabel aki terbalik langsung diblokir aman **tanpa memutuskan sekring**.
   - `D1` TVS **`SMBJ15A`** (`V_RWM = 15,0 V` aman di pengisian kiprok 14,8 V, `V_C = 24,4 V` mengunci lonjakan *load-dump* tetap di bawah batas 28 V IC `MP1584EN`).
   - `D7` `SS34` anti arus balik USB 5 V ke output `MP1584` saat *flashing* firmware di meja tanpa aki.
4. **Tombol `RESET` Samping SMD (`SW1`):** Di tepi kiri bawah PCB, bebas dari coakan sudut Box X3 `6,5 × 6,5 mm`.
5. **Driver Relay `JOK` (`D3`/GPIO0) 100% *Boot-Safe* SMD:** RC tunda `R9` (47 kΩ) + `C7` (**4,7 µF/25V MLCC 0805** — tidak bisa kering oleh panas mesin) + `D6` (`1N4148W`) + `Q1` (**`MMBT3904` SOT-23**, pin `1=B, 2=E, 3=C`) → `ULN2003ADR` IN4.
6. **Header Sensor Getar `HW-072` (`JP2` → `D0`) & RF 433 MHz (`JP1` → `D1` via `2k2/3k3`).**

---

## Struktur File Siap Cetak & PCBA di Folder Ini

| File / Folder | Fungsi |
| :--- | :--- |
| `output/Sarama_V3.1_Gerber_JLCPCB.zip` | **File produksi PCB siap upload langsung ke JLCPCB / PCBWay** (Gerber + Excellon Drill) |
| `output/Sarama_V3.1_BOM_PCBA_SMT.csv` | **BOM khusus komponen SMD** siap upload ke **JLCPCB SMT Assembly (PCBA)** |
| `output/Sarama_V3.1_CPL_PCBA_SMT.csv` | **CPL (*Pick & Place*) khusus komponen SMD** siap upload ke **JLCPCB SMT Assembly (PCBA)** |
| `output/Sarama_V3.1_BOM_JLCPCB.csv` | Daftar lengkap seluruh komponen (SMD + THT/Modul) beserta kolom `Assembly` |
| `output/Sarama_V3.1_CPL.csv` | File posisi lengkap ekspor langsung KiCad |
| `output/Sarama_V3.1_Import_EasyEDA_Pro.zip` | **Paket proyek untuk dibuka/diedit di EasyEDA Pro** (`File → Import → KiCad`) |
| `output/Sarama_V3.1_Schematic.pdf` | Skematik rangkaian A3 siap cetak |
| `output/Sarama_V3.1_Top.png` & `_Bottom.png` | Pratinjau visual lapisan atas & bawah PCB |
| `output/Sarama_V3.1_Wiring_Diagram.png` | **Gambar skema wiring lengkap sesuai posisi fisik PCB & 6 relay** (siap cetak/simpan HP bengkel) |
| `Sarama_V3.1.kicad_pro`, `.kicad_sch`, `.kicad_pcb` | Sumber proyek KiCad 7 lengkap |
| `lib/` | Simbol & footprint lokal: relay `HKE CMA51H`, modul `MP1584 Fixed 5V (22×17mm)`, sekring `Fuse 2410`, pad kabel `1,4/1,6 mm` |
| `tools/` | Skrip Python pembangkit skematik, PCB, DRC, dan ekspor (*reproducible build*) |

---

## Cara Cetak & Pasang SMD (PCBA) di JLCPCB

1. Buka `https://cart.jlcpcb.com/quote` lalu unggah **`output/Sarama_V3.1_Gerber_JLCPCB.zip`**.
2. Setelan PCB yang disarankan:
   - **Layers:** `2` | **Dimensions:** `90 × 65 mm` (promo ≤ 100×100 mm)
   - **PCB Thickness:** `1.6 mm` | **Outer Copper Weight:** **`2 oz`** *(sangat disarankan untuk jalur kontak relay 15 A; `1 oz` tetap aman sampai ~12–15 A)*
   - **Surface Finish:** `HASL(with lead)` atau `ENIG` (jika menggunakan PCBA)
3. *(Opsional — untuk langsung dipasang komponen SMD dari pabrik)* Aktifkan toggle **PCB Assembly → Top Side**, lalu unggah:
   - **BOM File:** `output/Sarama_V3.1_BOM_PCBA_SMT.csv`
   - **CPL File:** `output/Sarama_V3.1_CPL_PCBA_SMT.csv`
   - **PENTING:** Selalu cek tampilan **3D Placement Preview** di JLCPCB (khususnya arah titik pin 1 `U3`/`U4`/`U5`, garis katoda `D1`–`D7`, tanda `+` `C1`/`C3`, dan arah tekan `SW1` menghadap **tepi kiri PCB**) sebelum konfirmasi bayar!
4. Setelah PCB tiba, teknisi cukup menyolder manual 4 jenis bagian THT/modul: **6× Relay HKE**, **Modul `MP1584 Fixed 5V`**, **Soket WeMos**, dan **2× Header `JP1`/`JP2`**.

## Cara Buka & Edit di EasyEDA Pro (Opsional)

1. Buka **EasyEDA Pro** (`https://pro.easyeda.com` atau aplikasi desktop).
2. Pilih menu **File → Import → KiCad…**
3. Pilih **`output/Sarama_V3.1_Import_EasyEDA_Pro.zip`**.

---

## Peta Pad Kabel & Konektor

### Pad Kabel Utama `J1` (Tepi Kiri Atas, 4 Lubang Bor 1,4 mm)
| Pin | Label PCB | Warna Skema Umum | Sambungan ke Motor |
| :---: | :---: | :---: | :--- |
| 1 | `+12V` | **Merah** | Aki `+12V` *standby* (sebelum kunci kontak, via sekring luar) |
| 2 | `GND` | **Hitam** (+1 **Kuning**) | Massa / negatif aki (`-`) + salah satu kaki tombol starter fisik (terpisah dari body) |
| 3 | `IGN` | **Pink** | Kabel output **rumah kunci kontak fisik** (dipisah dari body — pakai soket PNP agar tanpa potong) |
| 4 | `STR` | **Kuning** | Kaki satunya dari **tombol starter fisik stang** (terpisah dari body; tertarik ke `GND` saat ditekan) |

### 6 Kelompok Pad Kabel Relay `J2`–`J7` (Tepi Atas & Bawah, 3 Lubang Bor 1,6 mm)
Urutan pad tertera jelas di silkscreen tepi PCB (`NO`, `C`, `NC`; pad kotak = Pin 1 = `NO`). Untuk semua 6 fungsi Sarama, gunakan **`C` (tengah)** & **`NO` (kotak)**, sedangkan **`NC` dibiarkan kosong**:

| Pad | Relay | Warna Skema Umum | Pin MCU | Fungsi & Sambungan di Motor |
| :---: | :---: | :---: | :---: | :--- |
| `J2` | `K1` **KONTAK** | **Merah** (`C`) & **Putih** (`NO`) | `D6` (GPIO12) | `C` → `+12V` Aki (via sekring 15A), `NO` → kabel output kontak arah **ECU/body** *(dipisah dari rumah kunci, bisa pakai soket PNP)* |
| `J3` | `K2` **STARTER** | **Orange** (`C` & `NO`) | `D5` (GPIO14) | **2 kabel starter arah body/ECU/bendik** *(dipisah dari tombol starter stang agar fitur 3× klik matikan mesin tidak memutar gigi dinamo!)* |
| `J4` | `K3` **REM** | **Biru** (`C` & `NO`) | `D5` (paralel) | **Paralel** 2 kabel switch rem depan/belakang *(tanpa potong; motor non-matic boleh kosong)* |
| `J5` | `K4` **STANDAR** | **Hijau** (`NO` & `C`) | `D7` (GPIO13) | **Paralel** 2 kabel switch standar samping *(tanpa potong; motor tanpa switch standar boleh kosong)* |
| `J6` | `K5` **JOK** | *(Opsional)* | `D3` (GPIO0) | `C` → `+12V` Aki (sekring), `NO` → `+` selenoid pembuka jok (`-` ke GND; pulsa 1 dtk, *boot-safe*) |
| `J7` | `K6` **BEEP** | *(Sirine)* | `D4` (GPIO2) | `C` → `+12V` Aki (sekring), `NO` → `+` sirine aktif SFM-27 12V (`-` ke GND) |

### Header Sensor, RF & Tombol Reset
| Bagian | Posisi | Pinout | Modul / Fungsi |
| :---: | :---: | :--- | :--- |
| `JP1` (**RF433**) | Tepi kanan atas | `1=+5V`, `2=GND`, `3=DATA` (`D1` via 2k2/3k3) | Receiver RF 433 MHz (`RXB6` / `SRX882`) |
| `JP2` (**HW072**) | Tepi kiri bawah | `1=+3V3`, `2=GND`, `3=DO` (`D0` / GPIO16) | Sensor Getar `HW-072` (SW-420 + LM393) |
| `SW1` (**RST**) | Tepi kiri bawah | `1=RST`, `2=GND` (tekan samping arah kiri) | Reset hardware WeMos D1 Mini tanpa buka soket |
| `U2` (**MP1584 5V**) | Zona power atas | `IN+`/`IN-` atas, `OUT+`/`OUT-` bawah (ikuti panah `IN --> OUT`) | Modul `MP1584EN Fixed 5V` (`2PH116602A`, `22×17 mm`) |

> **Catatan Penyetelan `HW-072` (`SW-420` + `LM393`):** LED kedua (`开关`) bersifat *Active-LOW*. Saat motor **diam**, setel trimpot biru hingga **kedua LED menyala stabil** (`DO = LOW / 0 V`). Saat motor **digoyang**, LED kedua akan **berkedip padam** (`DO = HIGH / 3,3 V`) dan langsung memicu alarm.

---

## Urutan Tes Wajib Sebelum Pasang ke Motor

1. **Tes modul `MP1584 Fixed 5V` sebelum disolder ke PCB:** Beri 12 V ke `IN+`/`IN-` modul `MP1584` di meja dan pastikan multimeter membaca **5,00 V ± 0,1 V** (jangan sampai salah beli versi 3,3 V atau 9 V!).
2. **Tes PCB tanpa WeMos:** Beri suplai DC 12 V ke `J1.1 (+12V)` dan `J1.2 (GND)`. Pastikan LED hijau `D3` menyala, arus diam rendah, dan tegangan di soket WeMos pin `5V` ≈ **4,65–4,75 V** (normal karena jatuh tegangan Schottky `D7`).
3. **Tes polaritas terbalik (opsional):** Balik suplai 12 V sejenak → LED padam, arus 0 mA, sekring SMD `F1` **tidak putus**.
4. **Tes *boot-safe* & `SW1` RESET:** Pasang WeMos (`v3.0.0-sarama-ota`), tekan tombol samping `SW1` → pastikan WeMos reboot normal dan **tidak ada** relay yang klik saat *boot* (`K5` JOK dan `K6` BEEP tetap diam).
5. **Sekring beban utama motor:** Jalur beban motor yang masuk ke kontak `C`/`NO` pada `J2` (KONTAK), `J3` (STARTER), dan `J6` (JOK) tetap harus memakai sekring kabel otomotif tersendiri (misal 15 A).
