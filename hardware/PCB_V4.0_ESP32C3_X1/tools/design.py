"""
Sarama Smart Key PCB V4.0-ESP32C3-X1 (Box Hitam X1 — 70.0 x 45.0 mm, BLE 5.0 + Wi-Fi + ADC Aki 12V).
Single source of truth untuk skematik, PCB, BOM, dan JLCPCB 1-Side Bottom SMT PCBA (SMD 0805).
100% drop-in replacement kabel motor dengan PCB_V3.1_X1 (0 kabel tambahan di motor!).

Pinout ESP32-C3 SuperMini 100% sinkron dengan `firmware/Sarama_SmartKey_ESP32C3/config.h` (v4.0.0-esp32c3-ble):
  Pin 1  (GPIO5)  -> ULN2003ADR IN2/OUT2        -> Relay K1 KONTAK (C=B+, NO=PUTIH ke ECU)
  Pin 2  (GPIO6)  -> ULN2003ADR IN1+IN6/OUT1+6  -> Relay K2 STARTER (2x ORANGE) + K3 REM (2x BIRU)
  Pin 3  (GPIO7)  -> ULN2003ADR IN5/OUT5        -> Relay K4 STANDAR (2x HIJAU)
  Pin 4  (GPIO8)  -> NC (strapping / onboard LED)
  Pin 5  (GPIO9)  -> NC (strapping / BOOT)
  Pin 6  (GPIO10) <- JP1 RF 433 MHz DATA (SRX882/RX500, pembagi 2k2/3k3 -> ~3.0V)
  Pin 7  (GPIO20) -> ULN2003ADR IN4/OUT4        -> Relay K5 JOK (C=B+, NO=UNGU, bebas boot-glitch)
  Pin 8  (GPIO21) -> ULN2003ADR IN3/OUT3        -> Relay K6 BEEP (C=B+, NO=TOSKA, Active-HIGH langsung!)
  Pin 9  (GPIO0)  <- J_BTN Tombol starter stang 2x KUNING (M7 + pull-up 10k ke 3V3 + 100nF)
  Pin 10 (GPIO1)  <- Sensor Voltase Aki 12V internal (R17 100k / R18 15k + C12 100nF dr +12V)
  Pin 11 (GPIO2)  -> NC (cadangan)
  Pin 12 (GPIO3)  <- OK-IN PC817SC (sensor kunci kontak PINK, pull-down 10k + 100nF)
  Pin 13 (GPIO4)  <- U6 TLV7031DBVR Push-Pull (SW-420 on-board: diam=LOW, getar=HIGH)
  Pin 14 (3V3)    -> +3V3
  Pin 15 (GND)    -> GND
  Pin 16 (5V)     <- +5V (dr TPS54302 -> D7 SS34)
"""

# ---------------------------------------------------------------------------
# Footprint shortcuts (100% SMD 0805 Basic Parts JLCPCB di Bottom)
# ---------------------------------------------------------------------------
FP_R0805 = "Resistor_SMD:R_0805_2012Metric"
FP_C0805 = "Capacitor_SMD:C_0805_2012Metric"
FP_LED0805 = "LED_SMD:LED_0805_2012Metric"
FP_SOD123 = "Diode_SMD:D_SOD-123"
FP_SMA = "Diode_SMD:D_SMA"
FP_SMB = "Diode_SMD:D_SMB"
FP_FUSE2410 = "Sarama:Fuse_2410_6125Metric"
FP_OPTO_SMD = "Package_DIP:SMDIP-4_W9.53mm"
FP_SOIC8 = "Package_SO:SOIC-8_3.9x4.9mm_P1.27mm"
FP_SOIC16 = "Package_SO:SOIC-16_3.9x9.9mm_P1.27mm"
FP_SOT23 = "Package_TO_SOT_SMD:SOT-23"
FP_SOT23_5 = "Package_TO_SOT_SMD:SOT-23-5"
FP_SOT23_6 = "Package_TO_SOT_SMD:SOT-23-6"
FP_IND_7X6 = "Inductor_SMD:L_Bourns_SRP7028A_7.3x6.6mm"
FP_TRIMPOT = "Potentiometer_SMD:Potentiometer_Bourns_TC33X_Vertical"
FP_SJ_BRIDGED = "Jumper:SolderJumper-2_P1.3mm_Bridged_Pad1.0x1.5mm"

# Through-Hole mekanis & modul (Sisi Atas / Top)
FP_CP_RAD8 = "Capacitor_THT:CP_Radial_D8.0mm_P3.50mm"
FP_SW420 = "Sarama:SW420_Vertical_D5.0mm_P2.54mm"
FP_WP1 = "Sarama:WirePad_1x01_D1.6mm"
FP_HDR4 = "Connector_PinHeader_2.54mm:PinHeader_1x04_P2.54mm_Vertical"
FP_RELAY = "Sarama:RELAY-TH_CMA51H-S-DCXX-C"
FP_ESP32C3 = "Sarama:ESP32C3_SuperMini_2x8"

# ---------------------------------------------------------------------------
# Board geometry (mm) — Pas masuk Box Hitam X1 (75 x 50 x 25 mm)
# ---------------------------------------------------------------------------
BOARD_W = 70.0
BOARD_H = 45.0
CORNER_NOTCH = 6.5

PARTS = {}


def part(ref, lib, value, fp, pins, pcb, sch, side="bot", lcsc="", mpn="", desc="", smt=True):
    PARTS[ref] = dict(lib=lib, value=value, fp=fp, pins=pins, pcb=pcb, sch=sch,
                      side=side, lcsc=lcsc, mpn=mpn or value, desc=desc, smt=smt)


# ===========================================================================
# 1. TOP SIDE (Hybrid: 4x Relay HKE + ESP32-C3 + C1 + SW2 + JP1 + 15 Pad Kabel)
#    (K5 JOK & K6 BEEP kini menggunakan P-MOSFET SMD di sisi Bottom!)
# ===========================================================================
part("K4", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_STANDAR_L", "3": "STANDAR_COM", "4": "STANDAR_NO", "5": "NC"},
     pcb=(13.9, 8.4, 90), sch=(256.54, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay STANDAR (2x HIJAU paralel switch standar samping)")

part("K3", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_REM_L", "3": "REM_COM", "4": "REM_NO", "5": "NC"},
     pcb=(26.55, 8.4, 90), sch=(332.74, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay REM (2x BIRU paralel switch rem matic)")

part("K2", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_STARTER_L", "3": "STARTER_COM", "4": "STARTER_NO", "5": "NC"},
     pcb=(39.2, 8.4, 90), sch=(294.64, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay STARTER (2x ORANGE -> kabel body/bendik starter)")

part("K1", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_KONTAK_L", "3": "B_PLUS", "4": "KONTAK_NO", "5": "NC"},
     pcb=(51.85, 8.4, 90), sch=(256.54, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay KONTAK (COM=B+ internal, NO=PUTIH ke ECU/body motor)")

# MCU ESP32-C3 SuperMini (Vertikal di tengah-bawah, USB-C & antena tepat di tepi bawah PCB -> colok USB-C tanpa cabut!)
part("U1", "Sarama:ESP32-C3-SuperMini", "ESP32-C3 SuperMini", FP_ESP32C3,
     {
         "1": "DRV_KONTAK", "2": "DRV_STARTER", "3": "DRV_STANDAR", "4": "NC",
         "5": "NC", "6": "RF_DATA", "7": "DRV_JOK", "8": "DRV_BEEP",
         "9": "A0_IN", "10": "BATT_ADC", "11": "NC", "12": "IGN_SENSE",
         "13": "VIB", "14": "+3V3", "15": "GND", "16": "+5V",
     },
     pcb=(28.5, 31.2, 180), sch=(48.26, 139.70), side="top", smt=False,
     mpn="ESP32-C3 SuperMini + 2x Female Header 1x8 2.54mm",
     desc="MCU BLE 5.0 + Wi-Fi; 5 jalur output di GPIO non-strapping (5,6,7,20,21), ADC aki di GPIO1")

part("C1", "Device:C_Polarized", "330uF/35V", FP_CP_RAD8,
     {"1": "+12V", "2": "GND"},
     pcb=(55.0, 39.5, 0), sch=(93.98, 53.34), side="top", smt=False,
     lcsc="C3022296", mpn="330uF 35V 105C Low-ESR Radial 8x11.5mm",
     desc="Elko bulk +12V (tinggi <=12mm < relay 15mm; anti brownout saat starter)")

part("SW2", "Switch:SW_SPST", "SW-420", FP_SW420,
     {"1": "VIB_SENS", "2": "GND"},
     pcb=(10.5, 37.5, 0), sch=(91.44, 215.90), side="top", smt=False,
     mpn="Kapsul Sensor Getar SW-420 (NC, D4.5x12mm)",
     desc="Sensor getar on-board berdiri (tinggi 12mm < 15mm relay)")

part("JP1", "Connector_Generic:Conn_01x04", "RF433 (RX500 Direct-Plug)", FP_HDR4,
     {"1": "GND", "2": "RF_OUT", "3": "RF_OUT", "4": "+5V"},
     pcb=(3.5, 19.0, 0), sch=(91.44, 177.80), side="top", smt=False,
     lcsc="C2337", mpn="Pin Header 1x4 2.54mm (Direct Plug-In RX500: 1=GND, 2=DO, 3=DO, 4=+5V)",
     desc="Slot tancap langsung tanpa kabel modul RF 433 MHz RX500 (23.5x9mm berdiri, tinggi 9mm)")

# --- 15 Pad Kabel Harness Motor Zig-Zag di Sisi Kanan (IDENTIK 100% dengan PCB_V3.1_X1!) ---
part("J_BAT", "Connector_Generic:Conn_01x01", "MERAH (B+12V)", FP_WP1,
     {"1": "B_PLUS"}, pcb=(63.6, 9.0, 0), sch=(30.48, 43.18), side="top", smt=False,
     mpn="Pad kabel 1.6mm (MERAH - +12V Aki via Sekring Luar 15A)",
     desc="Kabel MERAH: +12V Aki via sekring luar 15A -> suplai PCB, ADC aki, & C KONTAK/JOK/BEEP")

part("J_KON", "Connector_Generic:Conn_01x01", "PUTIH (ECU)", FP_WP1,
     {"1": "KONTAK_NO"}, pcb=(63.6, 12.6, 0), sch=(276.86, 58.42), side="top", smt=False,
     mpn="Pad kabel 1.6mm (PUTIH - Output Kontak ke ECU/Body)",
     desc="Kabel PUTIH: ke kabel output kontak arah ECU/kelistrikan body motor")

part("J_BEEP", "Connector_Generic:Conn_01x01", "TOSKA (+SIR)", FP_WP1,
     {"1": "BEEP_NO"}, pcb=(63.6, 16.2, 0), sch=(353.06, 134.62), side="top", smt=False,
     mpn="Pad kabel 1.6mm (TOSKA - ke + Sirine SFM-27 12V)",
     desc="Kabel TOSKA: ke kutub (+) Sirine SFM-27 12V")

part("J_JOK", "Connector_Generic:Conn_01x01", "UNGU (+JOK)", FP_WP1,
     {"1": "JOK_NO"}, pcb=(63.6, 19.8, 0), sch=(314.96, 134.62), side="top", smt=False,
     mpn="Pad kabel 1.6mm (UNGU - ke + Selenoid Pembuka Jok)",
     desc="Kabel UNGU: ke kutub (+) selenoid pembuka jok (opsional)")

part("J_STD1", "Connector_Generic:Conn_01x01", "HIJAU (STD1)", FP_WP1,
     {"1": "STANDAR_NO"}, pcb=(63.6, 23.4, 0), sch=(276.86, 134.62), side="top", smt=False,
     mpn="Pad kabel 1.6mm (HIJAU 1 - Paralel Switch Standar)",
     desc="Kabel HIJAU 1: paralel switch standar samping")

part("J_STRT1", "Connector_Generic:Conn_01x01", "ORANGE (STR1)", FP_WP1,
     {"1": "STARTER_NO"}, pcb=(63.6, 27.0, 0), sch=(314.96, 58.42), side="top", smt=False,
     mpn="Pad kabel 1.6mm (ORANGE 1 - ke Body/Bendik Starter)",
     desc="Kabel ORANGE 1: ke kabel starter arah body/bendik")

part("J_REM1", "Connector_Generic:Conn_01x01", "BIRU (REM1)", FP_WP1,
     {"1": "REM_NO"}, pcb=(63.6, 30.6, 0), sch=(353.06, 58.42), side="top", smt=False,
     mpn="Pad kabel 1.6mm (BIRU 1 - Paralel Switch Rem)",
     desc="Kabel BIRU 1: paralel switch rem motor matic")

part("J_BTN1", "Connector_Generic:Conn_01x01", "KUNING (BTN1)", FP_WP1,
     {"1": "STR_BTN"}, pcb=(63.6, 34.2, 0), sch=(30.48, 76.20), side="top", smt=False,
     mpn="Pad kabel 1.6mm (KUNING 1 - Tombol Starter Stang)",
     desc="Kabel KUNING 1 (STR_BTN): ke tombol starter fisik stang")

part("J_GND", "Connector_Generic:Conn_01x01", "HITAM (GND)", FP_WP1,
     {"1": "GND"}, pcb=(67.0, 10.8, 0), sch=(30.48, 53.34), side="top", smt=False,
     mpn="Pad kabel 1.6mm (HITAM - Massa / Negatif Aki)",
     desc="Kabel HITAM: ke kutub negatif (-) aki langsung")

part("J_IGN", "Connector_Generic:Conn_01x01", "PINK (IGN)", FP_WP1,
     {"1": "IGN_IN"}, pcb=(67.0, 14.4, 0), sch=(30.48, 63.50), side="top", smt=False,
     mpn="Pad kabel 1.6mm (PINK - Output Rumah Kunci Kontak)",
     desc="Kabel PINK: ke output rumah kunci kontak")

part("J_BEEP_GND", "Connector_Generic:Conn_01x01", "HITAM (-SIR)", FP_WP1,
     {"1": "GND"}, pcb=(67.0, 18.0, 0), sch=(353.06, 144.78), side="top", smt=False,
     mpn="Pad kabel 1.6mm (HITAM - ke - Sirine SFM-27 12V)",
     desc="Kabel HITAM (-SIR): kutub negatif (-) Sirine SFM-27")

part("J_STD2", "Connector_Generic:Conn_01x01", "HIJAU (STD2)", FP_WP1,
     {"1": "STANDAR_COM"}, pcb=(67.0, 21.6, 0), sch=(276.86, 144.78), side="top", smt=False,
     mpn="Pad kabel 1.6mm (HIJAU 2 - Paralel Switch Standar)",
     desc="Kabel HIJAU 2: paralel switch standar samping")

part("J_STRT2", "Connector_Generic:Conn_01x01", "ORANGE (STR2)", FP_WP1,
     {"1": "STARTER_COM"}, pcb=(67.0, 25.2, 0), sch=(314.96, 68.58), side="top", smt=False,
     mpn="Pad kabel 1.6mm (ORANGE 2 - ke Body/Bendik Starter)",
     desc="Kabel ORANGE 2: ke kabel starter arah body/bendik")

part("J_REM2", "Connector_Generic:Conn_01x01", "BIRU (REM2)", FP_WP1,
     {"1": "REM_COM"}, pcb=(67.0, 28.8, 0), sch=(353.06, 68.58), side="top", smt=False,
     mpn="Pad kabel 1.6mm (BIRU 2 - Paralel Switch Rem)",
     desc="Kabel BIRU 2: paralel switch rem motor matic")

part("J_BTN2", "Connector_Generic:Conn_01x01", "KUNING (BTN2)", FP_WP1,
     {"1": "GND"}, pcb=(67.0, 32.4, 0), sch=(30.48, 86.36), side="top", smt=False,
     mpn="Pad kabel 1.6mm (KUNING 2 - GND Tombol Starter Stang)",
     desc="Kabel KUNING 2 (GND): ke sisi lain tombol starter fisik stang")

# ===========================================================================
# 2. BOTTOM SIDE (100% SMD 0805 <= 3.5 mm — 1-SIDE BOTTOM SMT PCBA JLCPCB!)
# ===========================================================================
# --- 2a. Proteksi Otomotif SMD ---
part("F1", "Device:Fuse", "2A 2410", FP_FUSE2410,
     {"1": "B_PLUS", "2": "+12V_F"},
     pcb=(51.85, 5.5, 0), sch=(48.26, 43.18), side="bot",
     lcsc="C5220732", mpn="JKSEMI 2410 T2A/250V (SMD 2410 / 6125)",
     desc="Sekring SMD 2410 2A khusus jalur logika/koil")

part("D2", "Device:D", "SS34", FP_SMA,
     {"1": "+12V", "2": "+12V_F"},
     pcb=(51.85, 9.2, 0), sch=(63.50, 43.18), side="bot",
     lcsc="C8678", mpn="SS34 (Schottky 3A 40V SMA, JLCPCB Basic)",
     desc="Anti aki terbalik tanpa putus sekring")

part("D1", "Device:D_Zener", "SMBJ15A", FP_SMB,
     {"1": "+12V", "2": "GND"},
     pcb=(52.9, 25.4, 90), sch=(78.74, 53.34), side="bot",
     lcsc="C2688171", mpn="SMBJ15A (TVS 600W 15VWM Vc=24.4V SMB)",
     desc="TVS 600W pelindung TPS54302 (clamping <24.4V)")

# --- 2b. Synchronous Eco-Mode Buck On-Board (TI TPS54302DDCR, 5.18V -> D7 -> ~4.88V) ---
part("U2", "Regulator_Switching:TPS54302", "TPS54302DDCR", FP_SOT23_6,
     {"1": "GND", "2": "BUCK_SW", "3": "+12V", "4": "BUCK_FB", "5": "NC", "6": "BUCK_BOOT"},
     pcb=(42.0, 20.8, 0), sch=(127.00, 45.72), side="bot",
     lcsc="C311983", mpn="TI TPS54302DDCR (SOT-23-6, 4.5-28V, 3A, Iq=45uA Eco-Mode)",
     desc="Buck converter synchronous hemat aki on-board (~86% efisiensi beban ringan)")

part("L1", "Device:L", "10uH 3A", FP_IND_7X6,
     {"1": "BUCK_SW", "2": "+5V_BUCK"},
     pcb=(44.0, 29.8, 90), sch=(152.40, 45.72), side="bot",
     lcsc="C436542", mpn="PSPMAA0603-100M-ANF (10uH 3A Molded Shielded 7.1x6.6x3.0mm)",
     desc="Induktor daya shielded 10uH profil tipis 3.0mm")

part("C2", "Device:C", "10uF/25V", FP_C0805,
     {"1": "+12V", "2": "GND"},
     pcb=(46.2, 20.0, 0), sch=(104.14, 53.34), side="bot",
     lcsc="C15850", mpn="10uF 25V X5R 0805 MLCC (JLCPCB Basic)",
     desc="Kapasitor keramik input TPS54302")

part("C2B", "Device:C", "100nF", FP_C0805,
     {"1": "+12V", "2": "GND"},
     pcb=(46.2, 22.2, 0), sch=(111.76, 53.34), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)",
     desc="Decoupling frekuensi tinggi input VIN TPS54302")

part("C8", "Device:C", "100nF", FP_C0805,
     {"1": "BUCK_BOOT", "2": "BUCK_SW"},
     pcb=(39.2, 26.8, 90), sch=(142.24, 38.10), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)",
     desc="Kapasitor bootstrap TPS54302")

part("R12", "Device:R", "100k", FP_R0805,
     {"1": "+5V_BUCK", "2": "BUCK_FB"},
     pcb=(40.9, 35.5, 0), sch=(165.10, 58.42), side="bot",
     lcsc="C149504", mpn="100k 1% 0805 (JLCPCB Basic)",
     desc="Resistor feedback atas TPS54302 (Vbuck = 5.18V)")

part("C9", "Device:C", "100pF", FP_C0805,
     {"1": "+5V_BUCK", "2": "BUCK_FB"},
     pcb=(40.9, 37.8, 0), sch=(172.72, 58.42), side="bot",
     lcsc="C1790", mpn="100pF 50V C0G 0805 (JLCPCB Basic)",
     desc="Kapasitor feedforward feedback TPS54302")

part("R13", "Device:R", "13k", FP_R0805,
     {"1": "BUCK_FB", "2": "GND"},
     pcb=(39.2, 31.0, 90), sch=(165.10, 68.58), side="bot",
     lcsc="C17455", mpn="13k 1% 0805 (JLCPCB Basic)",
     desc="Resistor feedback bawah TPS54302")

part("C3A", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V_BUCK", "2": "GND"},
     pcb=(44.5, 35.8, 0), sch=(162.56, 45.72), side="bot",
     lcsc="C45783", mpn="22uF 25V X5R 0805 MLCC (JLCPCB Basic)",
     desc="Kapasitor output utama TPS54302")

part("C3B", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V_BUCK", "2": "GND"},
     pcb=(44.5, 38.0, 0), sch=(170.18, 45.72), side="bot",
     lcsc="C45783", mpn="22uF 25V X5R 0805 MLCC (JLCPCB Basic)",
     desc="Kapasitor output paralel TPS54302")

part("D7", "Device:D", "SS34", FP_SMA,
     {"1": "+5V", "2": "+5V_BUCK"},
     pcb=(49.5, 37.8, 90), sch=(185.42, 43.18), side="bot",
     lcsc="C8678", mpn="SS34 (Schottky 3A 40V SMA, JLCPCB Basic)",
     desc="Anti arus balik 5V USB-C saat flashing ESP32-C3")

part("C3C", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V", "2": "GND"},
     pcb=(44.5, 40.3, 0), sch=(198.12, 53.34), side="bot",
     lcsc="C45783", mpn="22uF 25V X5R 0805 MLCC (JLCPCB Basic)",
     desc="Filter output +5V setelah D7")

part("C4", "Device:C", "100nF", FP_C0805,
     {"1": "+5V", "2": "GND"},
     pcb=(44.5, 42.5, 0), sch=(205.74, 53.34), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)")

part("SJ1", "Jumper:SolderJumper_2_Bridged", "LED_EN", FP_SJ_BRIDGED,
     {"1": "+5V", "2": "LED_EN"},
     pcb=(49.5, 42.9, 0), sch=(215.90, 43.18), side="bot", smt=False,
     mpn="Jumper tembaga bawaan PCB (terhubung default; potong tipis bila ingin LED 0 mA total)",
     desc="Pemutus opsional LED daya D3")

part("R1", "Device:R", "10k", FP_R0805,
     {"1": "LED_EN", "2": "LED_PWR"},
     pcb=(53.5, 42.6, 0), sch=(226.06, 48.26), side="bot",
     lcsc="C17414", mpn="10k 1% 0805 (JLCPCB Basic)",
     desc="Resistor LED daya (~0.2 mA)")

part("D3", "Device:LED", "HIJAU PWR", FP_LED0805,
     {"1": "GND", "2": "LED_PWR"},
     pcb=(57.5, 42.6, 0), sch=(226.06, 60.96), side="bot",
     lcsc="C2297", mpn="LED Hijau 0805 (JLCPCB Basic)",
     desc="LED indikator suplai 5V aktif")

# --- 2c. Sensor Getar On-Board Nanopower (SW-420 + TLV7031DBVR -> GPIO4) ---
part("U6", "Comparator:MCP6561-OT", "TLV7031DBVR", FP_SOT23_5,
     {"1": "VIB", "2": "GND", "3": "VIB_SENS", "4": "VIB_REF", "5": "+3V3"},
     pcb=(55.2, 18.6, 180), sch=(127.00, 215.90), side="bot",
     lcsc="C2869832", mpn="TI TLV7031DBVR (SOT-23-5, 315nA, Push-Pull)",
     desc="Komparator nanopower sensor getar -> GPIO4")

part("RV1", "Device:R_Potentiometer_Trim", "100k SENS", FP_TRIMPOT,
     {"1": "+3V3", "2": "VIB_REF", "3": "GND"},
     pcb=(57.8, 25.0, 90), sch=(111.76, 226.06), side="bot",
     lcsc="C719186", mpn="Bourns TC33X-2-104E (Trimpot SMD 100k)",
     desc="Trimpot penyetel sensitivitas getar on-board")

part("R14", "Device:R", "100k", FP_R0805,
     {"1": "+3V3", "2": "VIB_SENS"},
     pcb=(10.5, 42.0, 0), sch=(101.60, 210.82), side="bot",
     lcsc="C149504", mpn="100k 1% 0805 (JLCPCB Basic)",
     desc="Pull-up hemat daya SW-420")

part("C10", "Device:C", "100nF", FP_C0805,
     {"1": "VIB_SENS", "2": "GND"},
     pcb=(14.5, 42.0, 0), sch=(101.60, 223.52), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)",
     desc="Filter RC sensor getar")

part("C11", "Device:C", "100nF", FP_C0805,
     {"1": "+3V3", "2": "GND"},
     pcb=(58.6, 33.2, 0), sch=(127.00, 231.14), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)",
     desc="Decoupling +3V3 dekat TLV7031DBVR")

part("R16", "Device:R", "2k2", FP_R0805,
     {"1": "VIB", "2": "VIB_LED"},
     pcb=(57.8, 35.6, 0), sch=(144.78, 215.90), side="bot",
     lcsc="C17520", mpn="2.2k 1% 0805 (JLCPCB Basic)",
     desc="Resistor LED indikator getar D8")

part("D8", "Device:LED", "HIJAU VIB", FP_LED0805,
     {"1": "GND", "2": "VIB_LED"},
     pcb=(53.0, 36.4, 0), sch=(154.94, 215.90), side="bot",
     lcsc="C2297", mpn="LED Hijau 0805 (JLCPCB Basic)",
     desc="LED indikator getar (0 mA saat diam)")

# --- 2d. Driver Relay ULN2003ADR (5 jalur langsung dari GPIO5,6,7,20,21 — tanpa OK-BEEP & Q1!) ---
part("U3", "Transistor_Array:ULN2003", "ULN2003ADR", FP_SOIC16,
     {
         "1": "DRV_STARTER", "2": "DRV_KONTAK", "3": "DRV_BEEP", "4": "DRV_JOK",
         "5": "DRV_STANDAR", "6": "DRV_STARTER", "7": "GND",
         "8": "GND", "9": "+12V",
         "10": "NC", "11": "K_REM_L", "12": "K_STANDAR_L", "13": "K_JOK_L",
         "14": "K_BEEP_L", "15": "K_KONTAK_L", "16": "K_STARTER_L",
     },
     pcb=(29.0, 30.2, 0), sch=(215.90, 129.54), side="bot",
     lcsc="C7512", mpn="TI ULN2003ADR (SOIC-16, JLCPCB Basic)",
     desc="Driver 6 relay langsung Active-HIGH dari ESP32-C3 (GPIO5,6,7,20,21)")

# --- 2e. Optocoupler Kunci Kontak Fisik (OK-IN -> GPIO3) ---
part("U4", "Isolator:PC817", "PC817SC (OK-IN)", FP_OPTO_SMD,
     {"1": "IGN_LED_A", "2": "GND", "3": "IGN_SENSE", "4": "+3V3"},
     pcb=(39.3, 7.1, 0), sch=(121.92, 106.68), side="bot",
     lcsc="C20612450", mpn="Sharp/Everlight PC817SC (SMDIP-4 W9.53mm)",
     desc="Optocoupler OK-IN sensor kunci kontak fisik (12V -> GPIO3)")

part("R2", "Device:R", "4k7", FP_R0805,
     {"1": "IGN_IN", "2": "IGN_LED_A"},
     pcb=(21.8, 5.4, 90), sch=(99.06, 104.14), side="bot",
     lcsc="C17673", mpn="4.7k 1% 0805 (JLCPCB Basic)")

part("D4", "Device:D", "1N4148W", FP_SOD123,
     {"1": "IGN_LED_A", "2": "GND"},
     pcb=(24.4, 6.0, 90), sch=(111.76, 119.38), side="bot",
     lcsc="C81598", mpn="1N4148W (SOD-123, JLCPCB Basic)")

part("R3", "Device:R", "10k", FP_R0805,
     {"1": "IGN_SENSE", "2": "GND"},
     pcb=(27.0, 5.4, 90), sch=(137.16, 114.30), side="bot",
     lcsc="C17414", mpn="10k 1% 0805 (JLCPCB Basic)")

part("C5", "Device:C", "100nF", FP_C0805,
     {"1": "IGN_SENSE", "2": "GND"},
     pcb=(29.6, 5.4, 90), sch=(144.78, 114.30), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)")

# --- 2f. Sensor Voltase Aki 12V Real-Time (GPIO1 ADC1_CH1: 100k / 15k + 100nF) ---
part("R17", "Device:R", "100k", FP_R0805,
     {"1": "+12V", "2": "BATT_ADC"},
     pcb=(24.2, 9.6, 0), sch=(165.10, 147.32), side="bot",
     lcsc="C149504", mpn="100k 1% 0805 (JLCPCB Basic)",
     desc="Pembagi atas sensor voltase aki 12V (15V -> 1.96V ke GPIO1)")

part("R18", "Device:R", "15k", FP_R0805,
     {"1": "BATT_ADC", "2": "GND"},
     pcb=(29.0, 9.6, 0), sch=(182.88, 154.94), side="bot",
     lcsc="C17471", mpn="15k 1% 0805 (JLCPCB Basic)",
     desc="Pembagi bawah sensor voltase aki 12V")

part("C12", "Device:C", "100nF", FP_C0805,
     {"1": "BATT_ADC", "2": "GND"},
     pcb=(27.2, 11.8, 0), sch=(193.04, 154.94), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)",
     desc="Filter low-pass ADC voltase aki GPIO1")

# --- 2g. Pembagi RF433 (GPIO10) ---
part("R5", "Device:R", "2k2", FP_R0805,
     {"1": "RF_OUT", "2": "RF_DATA"},
     pcb=(7.8, 20.5, 90), sch=(109.22, 177.80), side="bot",
     lcsc="C17520", mpn="2.2k 1% 0805 (JLCPCB Basic)")

part("R6", "Device:R", "3k3", FP_R0805,
     {"1": "RF_DATA", "2": "GND"},
     pcb=(7.8, 25.0, 90), sch=(124.46, 187.96), side="bot",
     lcsc="C294703", mpn="3.3k 1% 0805 (UNI-ROYAL)")

# --- 2h. Pengaman Starter Stang (GPIO0 ADC1_CH0) ---
part("D5", "Device:D", "M7 (1N4007)", FP_SMA,
     {"1": "STR_BTN", "2": "A0_IN"},
     pcb=(28.5, 37.5, 180), sch=(114.30, 144.78), side="bot",
     lcsc="C95872", mpn="M7 (1N4007 SMD SMA 1A 1000V, JLCPCB Basic)",
     desc="Isolasi tegangan tinggi input starter stang GPIO0")

part("R4", "Device:R", "10k", FP_R0805,
     {"1": "+3V3", "2": "A0_IN"},
     pcb=(17.5, 26.0, 90), sch=(99.06, 144.78), side="bot",
     lcsc="C17414", mpn="10k 1% 0805 (JLCPCB Basic)")

part("C6", "Device:C", "100nF", FP_C0805,
     {"1": "A0_IN", "2": "GND"},
     pcb=(17.5, 30.5, 90), sch=(127.00, 144.78), side="bot",
     lcsc="C49678", mpn="100nF 50V X7R 0805 (JLCPCB Basic)")

# --- 2i. Hybrid P-MOSFET High-Side Drivers untuk JOK (AO4407A 12A) & BEEP (AO3401A 4A) ---
# Menggantikan relay mekanis K5 & K6 -> hemat 2 relay, 100% senyap, 0 ubah kabel & firmware!
part("Q1", "Sarama:AO4407A", "AO4407A (-30V 12A)", FP_SOIC8,
     {"1": "B_PLUS", "2": "B_PLUS", "3": "B_PLUS", "4": "JOK_GATE",
      "5": "JOK_NO", "6": "JOK_NO", "7": "JOK_NO", "8": "JOK_NO"},
     pcb=(12.6, 28.5, 90), sch=(294.64, 134.62), side="bot",
     lcsc="C18193", mpn="AOS AO4407A (P-MOSFET -30V -12A 14mOhm SOIC-8, JLCPCB Basic)",
     desc="Sakelar P-MOSFET High-Side JOK (pengganti relay K5, 12A, langsung dr B+)")

part("R21", "Device:R", "10k", FP_R0805,
     {"1": "B_PLUS", "2": "JOK_GATE"},
     pcb=(10.0, 17.8, 0), sch=(279.40, 124.46), side="bot",
     lcsc="C17414", mpn="10k 1% 0805 (JLCPCB Basic)",
     desc="Pull-up & pembagi gate P-MOSFET JOK (aman Vgs < 7V @ 14.8V)")

part("R22", "Device:R", "10k", FP_R0805,
     {"1": "JOK_GATE", "2": "K_JOK_L"},
     pcb=(14.5, 17.8, 0), sch=(279.40, 139.70), side="bot",
     lcsc="C17414", mpn="10k 1% 0805 (JLCPCB Basic)",
     desc="Resistor drive gate JOK dari ULN2003ADR OUT4")

part("D6", "Device:D", "SS34", FP_SMA,
     {"1": "JOK_NO", "2": "GND"},
     pcb=(12.6, 21.8, 0), sch=(309.88, 144.78), side="bot",
     lcsc="C8678", mpn="SS34 (Schottky 3A 40V SMA, JLCPCB Basic)",
     desc="Dioda flyback pelindung P-MOSFET JOK dari tendangan induktif selenoid")

part("Q2", "Device:Q_PMOS_GSD", "AO3401A (-30V 4A)", FP_SOT23,
     {"1": "BEEP_GATE", "2": "+12V", "3": "BEEP_NO"},
     pcb=(24.5, 19.3, 0), sch=(335.28, 134.62), side="bot",
     lcsc="C15127", mpn="AOS AO3401A (P-MOSFET -30V -4A SOT-23, JLCPCB Basic)",
     desc="Sakelar P-MOSFET High-Side BEEP/Sirine (pengganti relay K6, 100% senyap)")

part("R19", "Device:R", "10k", FP_R0805,
     {"1": "+12V", "2": "BEEP_GATE"},
     pcb=(19.5, 19.2, 0), sch=(322.58, 124.46), side="bot",
     lcsc="C17414", mpn="10k 1% 0805 (JLCPCB Basic)",
     desc="Pull-up & pembagi gate P-MOSFET BEEP (Vgs aman < 7V @ 14.8V)")

part("R20", "Device:R", "10k", FP_R0805,
     {"1": "BEEP_GATE", "2": "K_BEEP_L"},
     pcb=(24.5, 22.2, 0), sch=(322.58, 139.70), side="bot",
     lcsc="C17414", mpn="10k 1% 0805 (JLCPCB Basic)",
     desc="Resistor drive gate BEEP dari ULN2003ADR OUT3")

part("D9", "Device:D", "1N4148W", FP_SOD123,
     {"1": "BEEP_NO", "2": "GND"},
     pcb=(29.5, 19.3, 0), sch=(347.98, 144.78), side="bot",
     lcsc="C81598", mpn="1N4148W (SOD-123, JLCPCB Basic)",
     desc="Dioda flyback pelindung P-MOSFET BEEP/Sirine")

# ---------------------------------------------------------------------------
# Netclass rules (JLCPCB 2-layer 1oz / 2oz friendly)
# ---------------------------------------------------------------------------
NETCLASSES = [
    ("HighCurrent", 1.20, 0.18, ["B_PLUS", "KONTAK_NO"]),
    ("Actuator",    0.65, 0.18, ["JOK_NO"]),
    ("Power12V",    0.48, 0.18, ["+12V", "+12V_F"]),
    ("RelaySignal", 0.45, 0.18, ["STARTER_*", "REM_*", "STANDAR_*"]),
    ("Power5V",     0.40, 0.18, ["BEEP_NO", "+5V", "+5V_BUCK", "BUCK_SW", "+3V3", "GND"]),
    ("Coil",        0.30, 0.18, ["K_*_L"]),
    ("Default",     0.22, 0.18, ["*"]),
]

SCH_TITLE = "Sarama Smart Key Bikora Pro ESP32-C3 (Box X1 70x45mm)"
REVISION = "PRO-V1.0-ESP32C3-X1"
