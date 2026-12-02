"""
Sarama Smart Key PCB V3.1-X3-SMD (Box Hitam X3 — SMD Edition) — single source of truth.
Ukuran: 90.0 x 65.0 mm dengan 4 coakan sudut 6.5 x 6.5 mm agar PAS masuk
ke dalam Box Plastik Hitam X3 (100 x 75 x 35 mm / 100 x 76 x 33 mm).

Seluruh komponen logika, proteksi otomotif, driver, dan tombol RESET menggunakan SMD
(0805 / SOIC-16 / SMDIP-4 / SOT-23 / SMA / SMB / SOD-123 / Fuse 2410 / Elco SMD)
sehingga ruang sangat lega, tahan getaran mesin motor, dan siap JLCPCB PCBA (SMT).
Komponen daya/mekanis tetap Through-Hole: 6x relay HKE CMA51H-S-DC12V-C, pad kabel
harness (J1-J7), soket WeMos D1 Mini, modul MP1584 Fixed 5V (22x17mm), serta header
JP1 (RF433) & JP2 (HW-072).

Pinout MCU identik dengan firmware `firmware/Sarama_SmartKey/config.h`
(langsung kompatibel dengan firmware v5.5.3-sarama-ota tanpa ubah pin):
  RST         <- SW1 Tombol RESET SMD tekan samping (Omron B3U-3000P, tepi kiri PCB)
  D6 (GPIO12) -> ULN2003ADR IN2/OUT2        -> Relay K1 KONTAK (Active-HIGH)
  D5 (GPIO14) -> ULN2003ADR IN1+IN6/OUT1+6  -> Relay K2 STARTER + K3 REM paralel (Active-HIGH)
  D7 (GPIO13) -> ULN2003ADR IN5/OUT5        -> Relay K4 STANDAR (Active-HIGH)
  D3 (GPIO0)  -> RC tunda + MMBT3904 -> ULN2003ADR IN4/OUT4 -> Relay K5 JOK (boot-safe)
  D4 (GPIO2)  -> OK-BEEP PC817SC -> ULN2003ADR IN3/OUT3     -> Relay K6 BEEP/Sirine (Active-LOW)
  D1 (GPIO5)  <- JP1 RF 433 MHz DATA (pembagi tegangan 2k2/3k3 -> ~2.8V)
  D2 (GPIO4)  <- OK-IN PC817SC (sensor kunci kontak 12V, pull-down 10k)
  D0 (GPIO16) <- JP2 Sensor getar HW-072 DO (VCC=3V3, GND=G, DO=D0)
  A0 (ADC)    <- Tombol starter stang kabel kuning (M7/1N4007 + pull-up 10k ke 3V3)
"""

# ---------------------------------------------------------------------------
# Footprint shortcuts (SMD untuk logika/proteksi; THT untuk modul/relay/kabel)
# ---------------------------------------------------------------------------
FP_R0805 = "Resistor_SMD:R_0805_2012Metric"
FP_C0805 = "Capacitor_SMD:C_0805_2012Metric"
FP_CP10 = "Capacitor_SMD:CP_Elec_10x10.5"
FP_CP6 = "Capacitor_SMD:CP_Elec_6.3x7.7"
FP_LED0805 = "LED_SMD:LED_0805_2012Metric"
FP_SOD123 = "Diode_SMD:D_SOD-123"
FP_SMA = "Diode_SMD:D_SMA"
FP_SMB = "Diode_SMD:D_SMB"
FP_FUSE2410 = "Sarama:Fuse_2410_6125Metric"
FP_OPTO_SMD = "Package_DIP:SMDIP-4_W9.53mm"
FP_SOIC16 = "Package_SO:SOIC-16_3.9x9.9mm_P1.27mm"
FP_SOT23 = "Package_TO_SOT_SMD:SOT-23"
FP_SW_SIDE = "Button_Switch_SMD:SW_SPST_B3U-3000P"

# Through-Hole mekanis & modul
FP_WP3 = "Sarama:WirePad_1x03_P5.00mm_D1.6mm"
FP_WP4 = "Sarama:WirePad_1x04_P3.81mm_D1.4mm"
FP_HDR3 = "Connector_PinHeader_2.54mm:PinHeader_1x03_P2.54mm_Vertical"
FP_RELAY = "Sarama:RELAY-TH_CMA51H-S-DCXX-C"
FP_WEMOS = "Module:WEMOS_D1_mini_light"
FP_MP1584 = "Sarama:MP1584_Fixed5V_22x17mm"

# ---------------------------------------------------------------------------
# Board geometry (mm) — Pas masuk Box Hitam X3 (100x75x35 mm) & promo JLCPCB <=100x100
# ---------------------------------------------------------------------------
BOARD_W = 90.0
BOARD_H = 65.0
CORNER_NOTCH = 6.5  # Coakan 4 sudut 6.5x6.5 mm bebas tiang baut tutup Box X3

# 3 kolom relay (pitch 15.5 mm; tepat selaras dengan 3-pin 5.00 mm wire solder pad)
RELAY_X = [45.0, 60.5, 76.0]
TB_TOP_Y = 3.2
RELAY_TOP_Y = 14.2
RELAY_BOT_Y = BOARD_H - 14.2   # 50.8
TB_BOT_Y = BOARD_H - 3.2       # 61.8

# ---------------------------------------------------------------------------
# Relay channels (semua HKE CMA51H-S-DC12V-C, SPDT 1 Form C, 12VDC 600mW)
#   Solder pad 3-pin kabel harness (lubang 1.6 mm): 1=NO, 2=COM, 3=NC
# ---------------------------------------------------------------------------
RELAYS = [
    # name      K     J     row   col
    ("KONTAK",  "K1", "J2", "top", 0),
    ("STARTER", "K2", "J3", "top", 1),
    ("REM",     "K3", "J4", "top", 2),
    ("STANDAR", "K4", "J5", "bot", 0),
    ("JOK",     "K5", "J6", "bot", 1),
    ("BEEP",    "K6", "J7", "bot", 2),
]

# ---------------------------------------------------------------------------
# Parts registry
#   pcb = (x, y, rot_deg_ccw)  — KiCad 7 convention: positive rot = CCW on screen
#   sch = (x, y)               — mm on A3 sheet
#   smt = True jika dipasang otomatis di lini SMT JLCPCB (PCBA)
# ---------------------------------------------------------------------------
PARTS = {}


def part(ref, lib, value, fp, pins, pcb, sch, lcsc="", mpn="", desc="", smt=True):
    PARTS[ref] = dict(lib=lib, value=value, fp=fp, pins=pins, pcb=pcb, sch=sch,
                      lcsc=lcsc, mpn=mpn or value, desc=desc, smt=smt)


# ==== 1. POWER INPUT, AUTOMOTIVE PROTECTION (SMD) & MP1584 FIXED 5V =======
# J1: 4 pad solder kabel langsung (1.4mm drill) di sisi kiri y=10.0..21.43
part("J1", "Connector_Generic:Conn_01x04", "PWR/IN", FP_WP4,
     {"1": "+12V_IN", "2": "GND", "3": "IGN_IN", "4": "STR_BTN"},
     pcb=(3.0, 10.0, -90), sch=(30.48, 50.8), smt=False,
     mpn="Pad solder kabel 4-pin (drill 1.4mm, pitch 3.81mm)",
     desc="Kabel utama: 1=+12V AKI, 2=GND, 3=IGN (kunci kontak ON), 4=Kabel kuning starter")

part("F1", "Device:Fuse", "2A 2410", FP_FUSE2410,
     {"1": "+12V_IN", "2": "+12V_F"},
     pcb=(12.5, 3.8, 0), sch=(50.8, 43.18),
     lcsc="C5220732", mpn="JKSEMI 2410 T2A/250V (atau Littelfuse 0451002.MRL 2A 125V SMD 2410)",
     desc="Sekring SMD 2410 (6125) 2A tahan suhu tinggi bawah jok motor")

# D2 SEBELUM D1: bila aki terbalik (-12V), D2 blok penuh (sekring TIDAK putus!)
part("D2", "Device:D", "SS34", FP_SMA,
     {"1": "+12V", "2": "+12V_F"},
     pcb=(12.5, 8.6, 180), sch=(68.58, 43.18),
     lcsc="C8678", mpn="SS34 (Schottky 3A 40V SMA/DO-214AC, JLCPCB Basic)",
     desc="Anti aki terbalik tanpa putus sekring (dipakai juga di D7 untuk hemat jenis BOM)")

# D1 SMBJ15A: Vrwm=15.0V (aman di 14.8V pengisian motor), Vc=24.4V (<28V maks MP1584EN!)
part("D1", "Device:D_Zener", "SMBJ15A", FP_SMB,
     {"1": "+12V", "2": "GND"},
     pcb=(11.8, 13.8, 180), sch=(83.82, 53.34),
     lcsc="C2688171", mpn="SMBJ15A (TVS 600W 15VWM Vc=24.4V SMB/DO-214AA)",
     desc="TVS 600W wajib pelindung MP1584EN (28V max): pangkas load-dump kiprok di <24.4V")

part("C1", "Device:C_Polarized", "470uF/35V", FP_CP10,
     {"1": "+12V", "2": "GND"},
     pcb=(12.8, 22.8, 0), sch=(96.52, 53.34),
     lcsc="C22387780", mpn="470uF 35V 105C SMD 10x10.5mm (EFVH035ADA471M10B0)",
     desc="Elco SMD bulk +12V: tahan drop tegangan saat starter agar WeMos tidak restart")

part("C2", "Device:C", "100nF", FP_C0805,
     {"1": "+12V", "2": "GND"},
     pcb=(17.8, 13.8, 90), sch=(106.68, 53.34),
     lcsc="C49678", mpn="100nF 50V X7R 0805 (YAGEO CC0805KRX7R9BB104, JLCPCB Basic)")

# U2: Modul jadi MP1584 Fixed 5V (2PH116602A, 22.1x16.8mm, dipasang rata/tidur via pin header 1x2)
# rot=-90 -> x=[20.35..37.65], y=[0.70..23.30]; IN+=kiri atas, IN-=kanan atas, OUT+=kiri bawah, OUT-=kanan bawah
part("U2", "Sarama:MP1584_Module", "MP1584 Fixed 5V", FP_MP1584,
     {"1": "+12V", "2": "GND", "3": "+5V_BUCK", "4": "GND"},
     pcb=(29.0, 12.0, -90), sch=(124.46, 45.72), smt=False,
     mpn="Modul MP1584EN Fixed 5V Output 22x17mm (2PH116602A tanpa trimpot) + 4x pin header 1x2",
     desc="Step-down switching 12V->5V Fixed (hemat aki >50% vs 7805, kebal getaran motor)")

# D7: cegah arus balik USB 5V ke output MP1584 saat flashing di meja tanpa aki 12V
part("D7", "Device:D", "SS34", FP_SMA,
     {"1": "+5V", "2": "+5V_BUCK"},
     pcb=(24.5, 26.2, 180), sch=(144.78, 43.18),
     lcsc="C8678", mpn="SS34 (Schottky 3A 40V SMA/DO-214AC, JLCPCB Basic)",
     desc="Anti arus balik 5V USB ke MP1584 saat flashing (Vf rendah ~0.28V @200mA)")

part("C4", "Device:C", "100nF", FP_C0805,
     {"1": "+5V", "2": "GND"},
     pcb=(30.4, 26.2, 90), sch=(157.48, 53.34),
     lcsc="C49678", mpn="100nF 50V X7R 0805 (YAGEO CC0805KRX7R9BB104, JLCPCB Basic)")

part("C3", "Device:C_Polarized", "220uF/16V", FP_CP6,
     {"1": "+5V", "2": "GND"},
     pcb=(43.2, 26.2, 0), sch=(167.64, 53.34),
     lcsc="C22383734", mpn="220uF 16V 105C low-ESR SMD 6.3x7.7mm (GVZ1C227M0608CN)",
     desc="Elco SMD buffer +5V untuk WeMos saat aki drop")

# R1=4.7k (hemat aki! arus LED ~0.4mA dengan LED emerald green 430mcd, hemat ~2.6mA nonstop)
part("R1", "Device:R", "4k7", FP_R0805,
     {"1": "+5V", "2": "LED_PWR"},
     pcb=(85.8, 44.5, 90), sch=(177.8, 50.8),
     lcsc="C17673", mpn="4.7k 1% 1/8W 0805 (UNI-ROYAL 0805W8F4701T5E, JLCPCB Basic)",
     desc="Pembatas arus LED PWR hemat aki (~0.4mA nonstop)")

part("D3", "Device:LED", "HIJAU PWR", FP_LED0805,
     {"1": "GND", "2": "LED_PWR"},
     pcb=(85.8, 49.0, -90), sch=(177.8, 63.5),
     lcsc="C2297", mpn="KT-0805G (LED Emerald Green 0805 430mcd, JLCPCB Basic)",
     desc="Indikator catu daya +5V aktif")

# ==== 2. MCU WEMOS D1 MINI & TOMBOL RESET SAMPING SMD =====================
# CrtYd: x=[8.9..35.0], y=[29.5..64.3]; Keepout antena WiFi: x=[9.7..34.1], y=[29.3..36.3]
part("U1", "MCU_Module:WeMos_D1_mini", "WeMos D1 mini", FP_WEMOS,
     {"1": "RST", "2": "A0_IN", "3": "VIB", "4": "DRV_STARTER", "5": "DRV_KONTAK",
      "6": "DRV_STANDAR", "7": "NC", "8": "+3V3", "9": "+5V", "10": "GND",
      "11": "BEEP_N", "12": "JOK_GPIO0", "13": "IGN_SENSE", "14": "RF_DATA",
      "15": "NC", "16": "NC"},
     pcb=(10.5, 38.0, 0), sch=(50.8, 137.16), smt=False,
     lcsc="C718237", mpn="WeMos D1 mini (ESP8266) + 2x female header 1x8 2.54mm",
     desc="MCU dipasang di soket female header 1x8 (port USB menghadap tepi bawah)")

# SW1: Tombol RESET SMD tekan samping di tepi kiri (aktuator menghadap KIRI x=0, bebas coakan X3)
part("SW1", "Switch:SW_Push", "RESET", FP_SW_SIDE,
     {"1": "RST", "2": "GND"},
     pcb=(2.6, 54.0, 90), sch=(25.4, 121.92),
     lcsc="C963349", mpn="OMRON B3U-3000P (Tactile Switch SMD tekan samping 3x2.5mm)",
     desc="Tombol hardware RESET eksternal di tepi kiri PCB (menarik pin RST ke GND)")

# ==== 3. INPUTS (SMD 0805/SMA/SOD-123/SMDIP-4) ============================
# 3a. OK-IN: Kunci kontak fisik 12V -> PC817SC -> D2 (Active-HIGH)
part("R2", "Device:R", "4k7", FP_R0805,
     {"1": "IGN_IN", "2": "IGN_LED_A"},
     pcb=(37.8, 34.5, 90), sch=(101.6, 104.14),
     lcsc="C17673", mpn="4.7k 1% 1/8W 0805 (UNI-ROYAL 0805W8F4701T5E, JLCPCB Basic)",
     desc="Pembatas arus LED optocoupler kunci kontak (disipasi ~39mW @14.8V, aman di 0805 125mW)")

part("D4", "Device:D", "1N4148W", FP_SOD123,
     {"1": "IGN_LED_A", "2": "GND"},
     pcb=(37.8, 39.2, 90), sch=(114.3, 116.84),
     lcsc="C81598", mpn="1N4148W SOD-123 (JLCPCB Basic)",
     desc="Proteksi tegangan balik LED optocoupler OK-IN")

part("U4", "Isolator:PC817", "PC817SC (OK-IN)", FP_OPTO_SMD,
     {"1": "IGN_LED_A", "2": "GND", "3": "IGN_SENSE", "4": "+3V3"},
     pcb=(46.5, 40.0, 0), sch=(127.0, 104.14),
     lcsc="C20612450", mpn="PC817SC / EL817S(C) SMD-4 (SMDIP-4 2.54mm)",
     desc="Optocoupler SMD sensor kunci kontak fisik")

part("R3", "Device:R", "10k", FP_R0805,
     {"1": "IGN_SENSE", "2": "GND"},
     pcb=(55.2, 39.8, 90), sch=(144.78, 111.76),
     lcsc="C17414", mpn="10k 1% 1/8W 0805 (UNI-ROYAL 0805W8F1002T5E, JLCPCB Basic)",
     desc="Pull-down D2 (103A di V3.0)")

part("C5", "Device:C", "100nF", FP_C0805,
     {"1": "IGN_SENSE", "2": "GND"},
     pcb=(58.2, 39.8, 90), sch=(154.94, 111.76),
     lcsc="C49678", mpn="100nF 50V X7R 0805 (YAGEO CC0805KRX7R9BB104, JLCPCB Basic)")

# 3b. A0: Tombol starter fisik stang (kabel kuning) -> diam >900, tekan <350
part("D5", "Device:D", "M7 (1N4007)", FP_SMA,
     {"1": "STR_BTN", "2": "A0_IN"},
     pcb=(3.2, 27.5, -90), sch=(119.38, 152.4),
     lcsc="C95872", mpn="M7 / 1N4007 SMA (1000V 1A DO-214AC, JLCPCB Basic)",
     desc="Blok +12V & lonjakan induktif 1000V dari tombol starter stang")

part("R4", "Device:R", "10k", FP_R0805,
     {"1": "+3V3", "2": "A0_IN"},
     pcb=(3.2, 33.5, 0), sch=(101.6, 144.78),
     lcsc="C17414", mpn="10k 1% 1/8W 0805 (UNI-ROYAL 0805W8F1002T5E, JLCPCB Basic)",
     desc="Pull-up A0 ke 3V3 (103B di V3.0)")

part("C6", "Device:C", "100nF", FP_C0805,
     {"1": "A0_IN", "2": "GND"},
     pcb=(3.2, 36.5, 0), sch=(132.08, 152.4),
     lcsc="C49678", mpn="100nF 50V X7R 0805 (YAGEO CC0805KRX7R9BB104, JLCPCB Basic)")

# 3c. RF 433 MHz receiver header JP1 (tepi kanan atas, bebas coakan X3)
part("JP1", "Connector_Generic:Conn_01x03", "RF433", FP_HDR3,
     {"1": "+5V", "2": "GND", "3": "RF_OUT"},
     pcb=(86.8, 12.5, 0), sch=(101.6, 190.5), smt=False,
     mpn="Pin header 1x3 2.54mm",
     desc="JP1: 1=+5V, 2=GND, 3=DATA receiver RF 433MHz (RXB6/SRX882)")

part("R5", "Device:R", "2k2", FP_R0805,
     {"1": "RF_OUT", "2": "RF_DATA"},
     pcb=(85.8, 22.8, 90), sch=(119.38, 190.5),
     lcsc="C17520", mpn="2.2k 1% 1/8W 0805 (UNI-ROYAL 0805W8F2201T5E, JLCPCB Basic)",
     desc="Level-shifter atas RF 5V->3V")

part("R6", "Device:R", "3k3", FP_R0805,
     {"1": "RF_DATA", "2": "GND"},
     pcb=(85.8, 27.2, 90), sch=(134.62, 198.12),
     lcsc="C294703", mpn="3.3k 1% 1/8W 0805 (FH RS-05K3301FT / UNI-ROYAL 0805W8F3301T5E)",
     desc="Level-shifter bawah RF 5V->3V")

# 3d. Sensor getar HW-072 header JP2 (tepi kiri, dekat pin D0 & 3V3 WeMos)
part("JP2", "Connector_Generic:Conn_01x03", "HW-072", FP_HDR3,
     {"1": "+3V3", "2": "GND", "3": "VIB"},
     pcb=(3.5, 42.5, 0), sch=(101.6, 226.06), smt=False,
     mpn="Pin header 1x3 2.54mm",
     desc="JP2: 1=3V3, 2=GND, 3=DO sensor getar HW-072 -> D0 (GPIO16)")

# ==== 4. RELAY DRIVER (Koridor Tengah — SOIC-16 + SMDIP-4 + SOT-23) =======
# U3 ULN2003ADR SOIC-16 horizontal (rot=90): ringkas (10.5x6.5mm), koridor routing sangat lega!
part("U3", "Transistor_Array:ULN2003", "ULN2003ADR", FP_SOIC16,
     {"1": "DRV_STARTER", "2": "DRV_KONTAK", "3": "BEEP_DRV", "4": "JOK_DRV",
      "5": "DRV_STANDAR", "6": "DRV_STARTER", "7": "GND", "8": "GND", "9": "+12V",
      "10": "NC", "11": "K_REM_L", "12": "K_STANDAR_L", "13": "K_JOK_L",
      "14": "K_BEEP_L", "15": "K_KONTAK_L", "16": "K_STARTER_L"},
     pcb=(64.0, 32.0, 90), sch=(231.14, 116.84),
     lcsc="C7512", mpn="TI ULN2003ADR (SOIC-16, JLCPCB Basic)",
     desc="Driver SMD 6 relay (IN1+IN6=Starter+Rem, IN2=Kontak, IN3=Beep, IN4=Jok, IN5=Standar)")

# 4a. OK-BEEP: D4 (Active-LOW, boot-safe) -> PC817SC -> ULN2003ADR IN3
part("U5", "Isolator:PC817", "PC817SC (OK-BEEP)", FP_OPTO_SMD,
     {"1": "BEEP_LED_A", "2": "BEEP_N", "3": "BEEP_DRV", "4": "+5V"},
     pcb=(46.5, 33.4, 0), sch=(190.5, 152.4),
     lcsc="C20612450", mpn="PC817SC / EL817S(C) SMD-4 (SMDIP-4 2.54mm)",
     desc="Optocoupler SMD inverter D4 Active-LOW -> ULN IN3")

part("R7", "Device:R", "1k", FP_R0805,
     {"1": "+3V3", "2": "BEEP_LED_A"},
     pcb=(54.8, 25.8, 90), sch=(170.18, 152.4),
     lcsc="C17513", mpn="1k 1% 1/8W 0805 (UNI-ROYAL 0805W8F1001T5E, JLCPCB Basic)",
     desc="Resistor pembatas arus LED OK-BEEP")

part("R8", "Device:R", "10k", FP_R0805,
     {"1": "BEEP_DRV", "2": "GND"},
     pcb=(55.2, 31.8, 90), sch=(205.74, 160.02),
     lcsc="C17414", mpn="10k 1% 1/8W 0805 (UNI-ROYAL 0805W8F1002T5E, JLCPCB Basic)",
     desc="Pull-down input ULN2003ADR IN3")

# 4b. JOK boot-safe buffer (100% SMD!): D3/GPIO0 -> RC 47k/4.7uF + D6 -> MMBT3904 (SOT-23) -> ULN IN4
part("R9", "Device:R", "47k", FP_R0805,
     {"1": "JOK_GPIO0", "2": "JOK_RC"},
     pcb=(72.5, 36.8, 0), sch=(170.18, 198.12),
     lcsc="C17713", mpn="47k 1% 1/8W 0805 (UNI-ROYAL 0805W8F4702T5E, JLCPCB Basic)",
     desc="RC tunda boot-safe GPIO0 (V_D3=2.72V saat t=0)")

part("D6", "Device:D", "1N4148W", FP_SOD123,
     {"1": "JOK_GPIO0", "2": "JOK_RC"},
     pcb=(72.5, 40.2, 0), sch=(170.18, 187.96),
     lcsc="C81598", mpn="1N4148W SOD-123 (JLCPCB Basic)",
     desc="Pengosong cepat C7 (<1ms) saat GPIO0 LOW")

part("C7", "Device:C", "4.7uF/25V", FP_C0805,
     {"1": "JOK_RC", "2": "GND"},
     pcb=(78.0, 36.8, 0), sch=(185.42, 208.28),
     lcsc="C1779", mpn="4.7uF 25V X5R 0805 (Samsung CL21A475KAQNNNE, JLCPCB Basic)",
     desc="Kapasitor tunda boot-blanking relay JOK (~220ms, MLCC tahan panas tak bisa kering)")

part("R10", "Device:R", "1M", FP_R0805,
     {"1": "JOK_RC", "2": "GND"},
     pcb=(78.0, 40.2, 0), sch=(195.58, 208.28),
     lcsc="C17514", mpn="1M 1% 1/8W 0805 (UNI-ROYAL 0805W8F1004T5E, JLCPCB Basic)",
     desc="Bleeder kapasitor tunda JOK")

part("R11", "Device:R", "470R", FP_R0805,
     {"1": "+5V", "2": "JOK_C"},
     pcb=(78.0, 29.8, 0), sch=(213.36, 182.88),
     lcsc="C17710", mpn="470 ohm 1% 1/8W 0805 (UNI-ROYAL 0805W8F4700T5E, JLCPCB Basic)",
     desc="Pembatas arus kolektor MMBT3904")

# PERHATIAN PINOUT SOT-23 (Device:Q_NPN_BEC): 1=B, 2=E, 3=C!
part("Q1", "Device:Q_NPN_BEC", "MMBT3904", FP_SOT23,
     {"1": "JOK_RC", "2": "JOK_DRV", "3": "JOK_C"},
     pcb=(73.5, 31.8, 180), sch=(210.82, 198.12),
     lcsc="C20526", mpn="MMBT3904 SOT-23 (JSCJ, pin 1=B, 2=E, 3=C, JLCPCB Basic)",
     desc="Buffer NPN SMD emitter-follower penggerak ULN2003ADR IN4")

# ==== 5. 6x RELAY HKE CMA51H-S-DC12V-C + SOLDER PAD KABEL 3-PIN (1.6mm) ====
for i, (name, kref, jref, row, col) in enumerate(RELAYS):
    x = RELAY_X[col]
    low = f"K_{name}_L"
    if row == "top":
        kpcb = (x, RELAY_TOP_Y, 90)          # NO=+5, COM=0, NC=-5 (menghadap ATAS)
        jpcb = (x, TB_TOP_Y, 180)            # pin1=NO(+5), pin2=COM(0), pin3=NC(-5)
    else:
        kpcb = (x, RELAY_BOT_Y, -90)         # NO=-5, COM=0, NC=+5 (menghadap BAWAH)
        jpcb = (x, TB_BOT_Y, 0)              # pin1=NO(-5), pin2=COM(0), pin3=NC(+5)

    sx = 264.16 + 48.26 * (i % 3)
    sy = 55.88 + 81.28 * (i // 3)
    part(kref, "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
         {"1": low, "2": "+12V", "3": f"{name}_COM", "4": f"{name}_NO", "5": f"{name}_NC"},
         pcb=kpcb, sch=(sx, sy), smt=False, lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C",
         desc=f"Relay {name} 12V SPDT 1C (15A@14VDC, 60A inrush)")

    part(jref, "Connector_Generic:Conn_01x03", name, FP_WP3,
         {"1": f"{name}_NO", "2": f"{name}_COM", "3": f"{name}_NC"},
         pcb=jpcb, sch=(sx + 25.4, sy - 2.54), smt=False,
         mpn="Pad solder kabel 3-pin (drill 1.6mm, pitch 5.00mm)",
         desc=f"Pad kabel relay {name}: 1=NO, 2=COM, 3=NC (langsung solder kabel body 16-18AWG)")

# ---------------------------------------------------------------------------
# Net classes (lebar jalur mm & jarak clearance mm)
# ---------------------------------------------------------------------------
NETCLASSES = [
    # name, track_mm, clearance_mm, patterns
    ("RelayContact", 2.4, 0.35, ["*_COM", "*_NO", "*_NC"]),
    ("Power", 0.8, 0.22, ["+12V*", "GND", "+5V*"]),
    ("Coil", 0.4, 0.20, ["K_*_L", "+3V3"]),
    ("Default", 0.3, 0.20, ["*"]),
]

SCH_TITLE = "Sarama Smart Key Controller (Box X3 SMD)"
REVISION = "V3.1-X3-SMD"
