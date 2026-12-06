"""
Single source of truth untuk PCB Sarama CarSmartKey ESP32-C3 — AUTORA PRO V1.0 (Box Hitam X1 — 70.0 x 45.0 mm)
- Ukuran: 70.0 x 45.0 mm (sama persis PCB Motor X1, 4 lubang sudut Box X1)
- 100% Komponen mudah dicari di Shopee & Tokopedia Indonesia:
    * XL1509-5.0E1 (SOP-8, 4.5-40V Fixed 5V 2A) + SS34 + 47uH 2A SMD
    * LM393DR / LM393D (SOIC-8 Dual Comparator) + SW-420 Berbaring + Trimpot 100k + LED Getar
    * ULN2003ADR (SOIC-16) + 2x PC817C SMD (SOP-4) + SMBJ18A + SS34 + M7 + 1N4148W
- Full 7x Relay HKE CMA51H-S-DC12V-C (0 MOSFET) + 12 Pad Zig-Zag Kanan + Jalur Arus Besar 2.0 mm!
"""

# Footprint SMD 0805 (Bottom 1-Side PCBA JLCPCB / Mudah disolder)
FP_R0805 = "Resistor_SMD:R_0805_2012Metric"
FP_C0805 = "Capacitor_SMD:C_0805_2012Metric"
FP_LED0805 = "LED_SMD:LED_0805_2012Metric"
FP_SOD123 = "Diode_SMD:D_SOD-123"
FP_SMA = "Diode_SMD:D_SMA"
FP_SMB = "Diode_SMD:D_SMB"
FP_FUSE2410 = "Fuse:Fuse_2410_6125Metric"
FP_OPTO_SMD = "Package_SO:SOP-4_4.4x2.6mm_P1.27mm"
FP_SOIC8 = "Package_SO:SOIC-8_3.9x4.9mm_P1.27mm"
FP_SOIC16 = "Package_SO:SOIC-16_3.9x9.9mm_P1.27mm"
FP_IND_7X6 = "Inductor_SMD:L_Bourns_SRP7028A_7.3x6.6mm"
FP_TRIMPOT = "Potentiometer_SMD:Potentiometer_Bourns_TC33X_Vertical"
FP_SJ_BRIDGED = "Jumper:SolderJumper-2_P1.3mm_Bridged_Pad1.0x1.5mm"

# Footprint Through-Hole / Top Side
FP_CP_RAD6 = "Capacitor_THT:CP_Radial_D6.3mm_P2.50mm"
FP_SW420 = "Sarama:SW420_Horizontal_D5.0mm_L12mm"
FP_WP1 = "Sarama:WirePad_1x01_D1.6mm"
FP_HDR4 = "Connector_PinHeader_2.54mm:PinHeader_1x04_P2.54mm_Vertical"
FP_HDR3 = "Connector_PinHeader_2.54mm:PinHeader_1x03_P2.54mm_Vertical"
FP_SW_RESET = "Button_Switch_SMD:SW_SPST_B3U-1000P"
FP_RELAY = "Sarama:RELAY-TH_CMA51H-S-DCXX-C"
FP_ESP32C3 = "Sarama:ESP32C3_SuperMini_2x8"

BOARD_W = 70.0
BOARD_H = 45.0
CORNER_NOTCH = 6.5

PARTS = {}


def part(ref, lib, value, fp, pins, pcb, sch, side="bot", lcsc="", mpn="", desc="", smt=True):
    PARTS[ref] = dict(lib=lib, value=value, fp=fp, pins=pins, pcb=pcb, sch=sch,
                      side=side, lcsc=lcsc, mpn=mpn or value, desc=desc, smt=smt)


# ===========================================================================
# 1. TOP SIDE (70.0 x 45.0 mm Box Hitam X1 — persis ukuran PCB Motor!)
# ===========================================================================
# --- Baris Atas Relay (4 relay sejajar, pitch 12.80mm -> celah 0.60mm) ---
part("K6", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_BUZZER_L", "3": "B_PLUS", "4": "BUZZER_NO", "5": "NC"},
     pcb=(13.7, 8.2, 90), sch=(256.54, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K6: Buzzer / Sirine TOA 12V")

part("K3", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_STARTER_L", "3": "B_PLUS", "4": "STARTER_NO", "5": "NC"},
     pcb=(26.5, 8.2, 90), sch=(332.74, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K3: Starter Dinamo Mobil (Kabel 4 Hijau)")

part("K1", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_KONTAK_L", "3": "B_PLUS", "4": "KONTAK_NO", "5": "NC"},
     pcb=(39.3, 8.2, 90), sch=(256.54, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K1: ON / Ignition Mobil (Kabel 3 Biru)")

part("K2", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_ACC_L", "3": "B_PLUS", "4": "ACC_NO", "5": "NC"},
     pcb=(52.1, 8.2, 90), sch=(294.64, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K2: ACC / AC Mobil (Kabel 2 Coklat)")

# --- 2 Relay Bawah-Kanan (K4 UNLOCK & K5 LOCK) ---
part("K4", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_UNLOCK_L", "3": "UNLOCK_COM", "4": "UNLOCK_NO", "5": "UNLOCK_NC"},
     pcb=(50.4, 23.1, 0), sch=(332.74, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K4: Central Lock UNLOCK SPDT (Kabel 7-9)")

part("K5", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_LOCK_L", "3": "LOCK_COM", "4": "LOCK_NO", "5": "LOCK_NC"},
     pcb=(50.4, 35.8, 0), sch=(370.84, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K5: Central Lock LOCK SPDT (Kabel 10-12)")

# --- Relay ke-7 (K7 SEIN) di kiri-tengah bawah K6 ---
part("K7", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_SEIN_L", "3": "B_PLUS", "4": "SEIN_NO", "5": "NC"},
     pcb=(13.7, 24.6, 90), sch=(294.64, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K7: Sein / Hazard (+) (Kabel 5 Pink)")

# --- MCU ESP32-C3 SuperMini (tengah-bawah, USB-C menghadap bawah) ---
part("U1", "Sarama:ESP32-C3-SuperMini", "ESP32-C3 SuperMini", FP_ESP32C3,
     {
         "1":  "DRV_KONTAK",  "2":  "DRV_ACC",     "3":  "DRV_STARTER", "4":  "DRV_SEIN",
         "5":  "RESET_BTN",   "6":  "RF_DATA",     "7":  "DRV_UNLOCK",  "8":  "DRV_LOCK",
         "9":  "BATT_ADC",    "10": "BTN_ADC",     "11": "DRV_BUZZER",  "12": "REM_SENSE",
         "13": "DOOR_SENSE",  "14": "+3V3",        "15": "GND",         "16": "+5V",
     },
     pcb=(30.2, 32.4, 180), sch=(165.10, 129.54), side="top", smt=False,
     mpn="ESP32-C3 SuperMini (Header 2x8 Female 2.54mm)",
     desc="MCU ESP32-C3 SuperMini BLE 5.0 + Wi-Fi")

# --- Elko Utama (6.3mm), Slot RX500, Konektor Atas U1, Tombol Reset SMD, & Kapsul SW-420 Berbaring ---
part("C1", "Device:C_Polarized", "220uF/25V", FP_CP_RAD6,
     {"1": "+12V", "2": "GND"},
     pcb=(10.2, 36.2, 0), sch=(88.90, 53.34), side="top", smt=False,
     lcsc="C176653", mpn="220uF/330uF 25V 105C Radial 6.3x11mm (Shopee/Tokopedia)",
     desc="Elko penyangga tegangan aki saat cranking starter mobil")

part("JP1", "Connector_Generic:Conn_01x04", "RX500 RF433", FP_HDR4,
     {"1": "GND", "2": "RF_OUT", "3": "RF_OUT", "4": "+5V"},
     pcb=(3.5, 19.0, 0), sch=(30.48, 177.80), side="top", smt=False,
     mpn="Slot Direct-Plug Modul RF 433MHz RX500")

part("J_SENS", "Connector_Generic:Conn_01x04", "REM/PNT/BUZ", FP_HDR4,
     {"1": "REM_IN", "2": "DOOR_IN", "3": "BUZZER_NO", "4": "GND"},
     pcb=(22.6, 18.4, 90), sch=(30.48, 106.68), side="top", smt=False,
     mpn="Header 1x4 2.54mm (REM, PNT, +BUZ, GND)")

part("J_BTN", "Connector_Generic:Conn_01x03", "START BTN", FP_HDR3,
     {"1": "BTN_IN", "2": "+5V", "3": "GND"},
     pcb=(34.6, 18.4, 90), sch=(30.48, 144.78), side="top", smt=False,
     mpn="Header 1x3 2.54mm (BTN, +5V, GND)")

part("SW1", "Switch:SW_Push", "RESET", FP_SW_RESET,
     {"1": "RESET_BTN", "2": "GND"},
     pcb=(17.6, 36.2, 270), sch=(104.14, 165.10), side="top", smt=False,
     lcsc="C136657", mpn="Tactile SMD Mini 3x4mm / B3U-1000P (Tombol RESET)")

part("SW2", "Switch:SW_SPST", "SW-420", FP_SW420,
     {"1": "VIB_SENS", "2": "GND"},
     pcb=(13.6, 42.2, 0), sch=(91.44, 215.90), side="top", smt=False,
     mpn="Kapsul Sensor Getar SW-420 Berbaring/Horizontal (D4.6x11.5mm)",
     desc="Sensor getar on-board mobil dipasang berbaring/horizontal")

# --- 12 Pad Kabel Utama Sisi Kanan Zig-Zag (X=63.6 / 67.0, identik Motor X1) ---
part("J_01_BAT", "Connector_Generic:Conn_01x01", "1.MERAH (+12V)", FP_WP1,
     {"1": "B_PLUS"}, pcb=(63.6, 8.8, 0), sch=(30.48, 43.18), side="top", smt=False)
part("J_02_ACC", "Connector_Generic:Conn_01x01", "2.COKLAT (ACC)", FP_WP1,
     {"1": "ACC_NO"}, pcb=(67.0, 11.3, 0), sch=(314.96, 58.42), side="top", smt=False)
part("J_03_ON", "Connector_Generic:Conn_01x01", "3.BIRU (ON)", FP_WP1,
     {"1": "KONTAK_NO"}, pcb=(63.6, 13.8, 0), sch=(276.86, 58.42), side="top", smt=False)
part("J_04_STRT", "Connector_Generic:Conn_01x01", "4.HIJAU (START)", FP_WP1,
     {"1": "STARTER_NO"}, pcb=(67.0, 16.3, 0), sch=(353.06, 58.42), side="top", smt=False)
part("J_05_SEIN", "Connector_Generic:Conn_01x01", "5.PINK (SEIN)", FP_WP1,
     {"1": "SEIN_NO"}, pcb=(63.6, 18.8, 0), sch=(314.96, 134.62), side="top", smt=False)
part("J_06_GND", "Connector_Generic:Conn_01x01", "6.HITAM (GND)", FP_WP1,
     {"1": "GND"}, pcb=(67.0, 21.3, 0), sch=(30.48, 53.34), side="top", smt=False)
part("J_07_UL_NC", "Connector_Generic:Conn_01x01", "7.KUNING (CL1-NC)", FP_WP1,
     {"1": "UNLOCK_NC"}, pcb=(63.6, 23.8, 0), sch=(353.06, 129.54), side="top", smt=False)
part("J_08_UL_COM", "Connector_Generic:Conn_01x01", "8.PUTIH (CL1-COM)", FP_WP1,
     {"1": "UNLOCK_COM"}, pcb=(67.0, 26.3, 0), sch=(353.06, 134.62), side="top", smt=False)
part("J_09_UL_NO", "Connector_Generic:Conn_01x01", "9.ORANGE (CL1-NO)", FP_WP1,
     {"1": "UNLOCK_NO"}, pcb=(63.6, 28.8, 0), sch=(353.06, 139.70), side="top", smt=False)
part("J_10_LK_NC", "Connector_Generic:Conn_01x01", "10.KUNING (CL2-NC)", FP_WP1,
     {"1": "LOCK_NC"}, pcb=(67.0, 31.3, 0), sch=(391.16, 129.54), side="top", smt=False)
part("J_11_LK_COM", "Connector_Generic:Conn_01x01", "11.PUTIH (CL2-COM)", FP_WP1,
     {"1": "LOCK_COM"}, pcb=(63.6, 33.8, 0), sch=(391.16, 134.62), side="top", smt=False)
part("J_12_LK_NO", "Connector_Generic:Conn_01x01", "12.ORANGE (CL2-NO)", FP_WP1,
     {"1": "LOCK_NO"}, pcb=(67.0, 36.3, 0), sch=(391.16, 139.70), side="top", smt=False)

# ===========================================================================
# 2. BOTTOM SIDE (100% Komponen Shopee/Tokopedia — XL1509-5.0E1 + LM393DR + ULN2003 + PC817C SMD)
# ===========================================================================
part("F1", "Device:Fuse", "2A 2410", FP_FUSE2410,
     {"1": "B_PLUS", "2": "+12V_F"},
     pcb=(52.1, 5.2, 0), sch=(48.26, 43.18), side="bot", lcsc="C5220732")
part("D2", "Device:D", "SS34", FP_SMA,
     {"1": "+12V", "2": "+12V_F"},
     pcb=(52.1, 8.8, 0), sch=(63.50, 43.18), side="bot", lcsc="C8678")
part("D1", "Device:D_Zener", "SMBJ18A", FP_SMB,
     {"1": "+12V", "2": "GND"},
     pcb=(13.7, 7.6, 0), sch=(78.74, 53.34), side="bot", lcsc="C115342")

# --- Buck XL1509-5.0E1 (SOP-8, 4.5-40V Fixed 5V 2A) + D9 SS34 + L1 47uH ---
part("U2", "Regulator_Switching:XL1509-3.3", "XL1509-5.0E1", FP_SOIC8,
     {"1": "+12V", "2": "BUCK_SW", "3": "+5V_BUCK", "4": "GND",
      "5": "GND", "6": "GND", "7": "GND", "8": "GND"},
     pcb=(42.0, 29.0, 90), sch=(127.00, 45.72), side="bot", lcsc="C61063",
     mpn="XLSEMI XL1509-5.0E1 (SOP-8, 4.5-40V, 5.0V Fixed 2A)")
part("D9", "Device:D", "SS34", FP_SMA,
     {"1": "BUCK_SW", "2": "GND"},
     pcb=(40.8, 36.8, 90), sch=(142.24, 53.34), side="bot", lcsc="C8678")
part("L1", "Device:L", "47uH 2A", FP_IND_7X6,
     {"1": "BUCK_SW", "2": "+5V_BUCK"},
     pcb=(51.5, 22.8, 90), sch=(152.40, 45.72), side="bot", lcsc="C167222",
     mpn="CD75 / 7x7mm 47uH 2A SMD Shielded Inductor")
part("C2", "Device:C", "10uF/25V", FP_C0805,
     {"1": "+12V", "2": "GND"},
     pcb=(41.2, 22.8, 90), sch=(104.14, 53.34), side="bot", lcsc="C15850")
part("C2B", "Device:C", "100nF", FP_C0805,
     {"1": "+12V", "2": "GND"},
     pcb=(41.2, 42.4, 90), sch=(111.76, 53.34), side="bot", lcsc="C49678")

part("C3A", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V_BUCK", "2": "GND"},
     pcb=(54.5, 33.2, 0), sch=(162.56, 45.72), side="bot", lcsc="C45783")
part("C3B", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V_BUCK", "2": "GND"},
     pcb=(54.5, 35.8, 0), sch=(170.18, 45.72), side="bot", lcsc="C45783")
part("D7", "Device:D", "SS34", FP_SMA,
     {"1": "+5V", "2": "+5V_BUCK"},
     pcb=(50.6, 35.8, 90), sch=(185.42, 43.18), side="bot", lcsc="C8678")
part("C3C", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V", "2": "GND"},
     pcb=(54.5, 38.4, 0), sch=(198.12, 53.34), side="bot", lcsc="C45783")
part("C4", "Device:C", "100nF", FP_C0805,
     {"1": "+5V", "2": "GND"},
     pcb=(49.2, 43.25, 0), sch=(205.74, 53.34), side="bot", lcsc="C49678")
part("SJ1", "Jumper:SolderJumper_2_Bridged", "LED_EN", FP_SJ_BRIDGED,
     {"1": "+5V", "2": "LED_EN"},
     pcb=(50.5, 40.9, 0), sch=(215.90, 43.18), side="bot", smt=False)
part("R1", "Device:R", "10k", FP_R0805,
     {"1": "LED_EN", "2": "LED_PWR"},
     pcb=(53.8, 43.25, 0), sch=(226.06, 48.26), side="bot", lcsc="C17414")
part("D3", "Device:LED", "HIJAU PWR", FP_LED0805,
     {"1": "GND", "2": "LED_PWR"},
     pcb=(59.8, 42.9, 0), sch=(226.06, 60.96), side="bot", lcsc="C2297")

# --- Driver 7 Relay ULN2003ADR + Boot-Safe Pull-Up ---
part("U3", "Transistor_Array:ULN2003", "ULN2003ADR", FP_SOIC16,
     {
         "1": "DRV_KONTAK",  "2": "DRV_ACC",     "3": "DRV_STARTER", "4": "DRV_UNLOCK",
         "5": "DRV_LOCK",    "6": "DRV_BUZZER",  "7": "DRV_SEIN",
         "8": "GND",         "9": "+12V",
         "10": "K_SEIN_L",   "11": "K_BUZZER_L", "12": "K_LOCK_L",   "13": "K_UNLOCK_L",
         "14": "K_STARTER_L","15": "K_ACC_L",    "16": "K_KONTAK_L",
     },
     pcb=(30.2, 31.2, 0), sch=(215.90, 129.54), side="bot", lcsc="C7512")
part("R23", "Device:R", "1k8", FP_R0805,
     {"1": "+3V3", "2": "DRV_BUZZER"},
     pcb=(28.0, 24.5, 0), sch=(193.04, 144.78), side="bot", lcsc="C17513")
part("R24", "Device:R", "1k8", FP_R0805,
     {"1": "+3V3", "2": "DRV_SEIN"},
     pcb=(32.4, 24.5, 0), sch=(193.04, 152.40), side="bot", lcsc="C17513")

# --- 2x Optocoupler PC817C SMD (SOP-4) di bawah K1 & K2 ---
part("U4", "Isolator:PC817", "PC817C (REM)", FP_OPTO_SMD,
     {"1": "REM_LED_A", "2": "GND", "3": "REM_SENSE", "4": "+3V3"},
     pcb=(39.3, 6.2, 0), sch=(121.92, 106.68), side="bot", lcsc="C29981",
     mpn="PC817C / EL817C SMD SOP-4 (Melimpah di Shopee/Tokopedia)")
part("R2", "Device:R", "4k7", FP_R0805,
     {"1": "REM_IN", "2": "REM_LED_A"},
     pcb=(36.2, 9.4, 0), sch=(99.06, 104.14), side="bot", lcsc="C17673")
part("D4", "Device:D", "1N4148W", FP_SOD123,
     {"1": "REM_LED_A", "2": "GND"},
     pcb=(40.4, 9.4, 0), sch=(111.76, 119.38), side="bot", lcsc="C81598")
part("R3", "Device:R", "10k", FP_R0805,
     {"1": "REM_SENSE", "2": "GND"},
     pcb=(28.0, 22.0, 0), sch=(137.16, 114.30), side="bot", lcsc="C17414")
part("C5", "Device:C", "100nF", FP_C0805,
     {"1": "REM_SENSE", "2": "GND"},
     pcb=(32.4, 22.0, 0), sch=(144.78, 114.30), side="bot", lcsc="C49678")

part("U5", "Isolator:PC817", "PC817C (PINTU)", FP_OPTO_SMD,
     {"1": "DOOR_LED_A", "2": "DOOR_IN", "3": "DOOR_RAW", "4": "+3V3"},
     pcb=(26.5, 6.2, 0), sch=(121.92, 129.54), side="bot", lcsc="C29981",
     mpn="PC817C / EL817C SMD SOP-4 (Melimpah di Shopee/Tokopedia)")
part("R7", "Device:R", "4k7", FP_R0805,
     {"1": "+12V", "2": "DOOR_LED_A"},
     pcb=(9.5, 15.7, 0), sch=(99.06, 127.00), side="bot", lcsc="C17673")
part("D6", "Device:D", "1N4148W", FP_SOD123,
     {"1": "DOOR_LED_A", "2": "DOOR_IN"},
     pcb=(13.7, 18.4, 0), sch=(111.76, 139.70), side="bot", lcsc="C81598")
part("R8", "Device:R", "10k", FP_R0805,
     {"1": "DOOR_RAW", "2": "GND"},
     pcb=(18.5, 15.7, 0), sch=(137.16, 134.62), side="bot", lcsc="C17414")
part("C7", "Device:C", "100nF", FP_C0805,
     {"1": "DOOR_SENSE", "2": "GND"},
     pcb=(19.8, 8.0, 90), sch=(144.78, 134.62), side="bot", lcsc="C49678")

# --- ADC Ladder Pintu + Getar SW-420 ke GPIO4 (ADC1_CH4) ---
part("R25", "Device:R", "2k2", FP_R0805,
     {"1": "DOOR_RAW", "2": "DOOR_SENSE"},
     pcb=(24.2, 9.4, 0), sch=(144.78, 129.54), side="bot", lcsc="C17520")
part("R26", "Device:R", "10k", FP_R0805,
     {"1": "VIB", "2": "DOOR_SENSE"},
     pcb=(28.6, 9.4, 0), sch=(144.78, 137.16), side="bot", lcsc="C17414")
part("R27", "Device:R", "10k", FP_R0805,
     {"1": "DOOR_SENSE", "2": "GND"},
     pcb=(20.4, 24.5, 90), sch=(144.78, 144.78), side="bot", lcsc="C17414")

# --- Komparator Sensor Getar SW-420: LM393DR (SOIC-8) di bawah K7 ---
part("U6", "Comparator:LM2903", "LM393DR", FP_SOIC8,
     {"1": "VIB", "2": "VIB_REF", "3": "VIB_SENS", "4": "GND",
      "5": "VIB_REF", "6": "VIB_SENS", "7": "VIB_LED_L", "8": "+3V3"},
     pcb=(13.7, 23.0, 0), sch=(127.00, 215.90), side="bot", lcsc="C7950",
     mpn="TI/ST LM393DR / LM393D (SOIC-8 Dual Comparator)")
part("R15", "Device:R", "10k", FP_R0805,
     {"1": "+3V3", "2": "VIB"},
     pcb=(11.9, 27.2, 0), sch=(137.16, 215.90), side="bot", lcsc="C17414")
part("RV1", "Device:R_Potentiometer_Trim", "100k SENS", FP_TRIMPOT,
     {"1": "+3V3", "2": "VIB_REF", "3": "GND"},
     pcb=(16.5, 34.5, 0), sch=(111.76, 226.06), side="bot", lcsc="C719186")
part("R14", "Device:R", "100k", FP_R0805,
     {"1": "+3V3", "2": "VIB_SENS"},
     pcb=(12.2, 40.6, 0), sch=(101.60, 210.82), side="bot", lcsc="C149504")
part("C10", "Device:C", "100nF", FP_C0805,
     {"1": "VIB_SENS", "2": "GND"},
     pcb=(16.2, 40.6, 0), sch=(101.60, 223.52), side="bot", lcsc="C49678")
part("C11", "Device:C", "100nF", FP_C0805,
     {"1": "+3V3", "2": "GND"},
     pcb=(15.5, 27.2, 0), sch=(127.00, 231.14), side="bot", lcsc="C49678")
part("R16", "Device:R", "2k2", FP_R0805,
     {"1": "+3V3", "2": "VIB_LED"},
     pcb=(12.2, 42.8, 0), sch=(144.78, 215.90), side="bot", lcsc="C17520")
part("D8", "Device:LED", "HIJAU VIB", FP_LED0805,
     {"1": "VIB_LED_L", "2": "VIB_LED"},
     pcb=(16.2, 42.8, 0), sch=(154.94, 215.90), side="bot", lcsc="C2297")

# --- Sensor Voltase Aki 12V ---
part("R17", "Device:R", "100k", FP_R0805,
     {"1": "+12V", "2": "BATT_ADC"},
     pcb=(20.4, 31.8, 90), sch=(175.26, 144.78), side="bot", lcsc="C149504")
part("R18", "Device:R", "15k", FP_R0805,
     {"1": "BATT_ADC", "2": "GND"},
     pcb=(20.4, 36.0, 90), sch=(182.88, 154.94), side="bot", lcsc="C17474")
part("C12", "Device:C", "100nF", FP_C0805,
     {"1": "BATT_ADC", "2": "GND"},
     pcb=(20.4, 40.2, 90), sch=(193.04, 154.94), side="bot", lcsc="C49678")

# --- Pembagi RF433 & Pengaman Tombol Start ---
part("R5", "Device:R", "2k2", FP_R0805,
     {"1": "RF_OUT", "2": "RF_DATA"},
     pcb=(6.0, 29.0, 270), sch=(109.22, 177.80), side="bot", lcsc="C17520")
part("R6", "Device:R", "3k3", FP_R0805,
     {"1": "RF_DATA", "2": "GND"},
     pcb=(6.0, 33.2, 90), sch=(124.46, 187.96), side="bot", lcsc="C294703")

part("D5", "Device:D", "M7 (1N4007)", FP_SMA,
     {"1": "BTN_IN", "2": "BTN_ADC"},
     pcb=(30.2, 38.2, 180), sch=(114.30, 144.78), side="bot", lcsc="C95872")
part("R4", "Device:R", "10k", FP_R0805,
     {"1": "+3V3", "2": "BTN_ADC"},
     pcb=(16.5, 38.2, 0), sch=(99.06, 144.78), side="bot", lcsc="C17414")
part("C6", "Device:C", "100nF", FP_C0805,
     {"1": "BTN_ADC", "2": "GND"},
     pcb=(12.2, 38.2, 0), sch=(127.00, 144.78), side="bot", lcsc="C49678")

# ---------------------------------------------------------------------------
# Netclass rules (Heavy-Duty Car 1.8-2.0mm High-Current di Box Hitam X1!)
# ---------------------------------------------------------------------------
NETCLASSES = [
    ("CarHighCurrent", 2.00, 0.20, ["B_PLUS", "KONTAK_NO", "STARTER_NO"]),
    ("CarACC",         1.40, 0.18, ["ACC_NO"]),
    ("CarLockSein",    0.80, 0.18, ["SEIN_NO", "BUZZER_NO", "UNLOCK_*", "LOCK_*"]),
    ("Power12V",       0.50, 0.16, ["+12V", "+12V_F"]),
    ("Power5V",        0.30, 0.15, ["+5V", "+5V_BUCK", "BUCK_SW", "+3V3", "GND"]),
    ("Coil",           0.25, 0.15, ["K_*_L"]),
    ("Default",        0.20, 0.15, ["*"]),
]

SCH_TITLE = "Sarama CarSmartKey Autora Pro ESP32-C3 (70x45mm Box X1 - 2mm High-Current)"
REVISION = "AUTORA-PRO-V1.0-X1"
