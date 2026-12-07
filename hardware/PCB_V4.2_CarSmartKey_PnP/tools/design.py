"""
Single source of truth untuk PCB Sarama CarSmartKey ESP32-C3 — AUTORA PRO V2.0 OEM PnP (94.0 x 55.0 mm, Box X2/X3)
- 4 Soket Siku 90° Berkunci (OEM Plug-and-Play) sejajar di tepi bawah:
    1. J_PWR  (VH 3.96mm 6P Siku): MERAH(B+12V), HITAM(GND), BIRU(ACC), PUTIH(ON), KUNING(START), COKLAT(SEIN)
    2. J_CL   (XH 2.54mm 6P Siku): ORANYE(UL-NC), PUTIH(UL-C), KUNING(UL-NO), ORANYE/HTM(LK-NC), PUTIH/HTM(LK-C), KUNING/HTM(LK-NO)
    3. J_SENS (XH 2.54mm 5P Siku): ORANYE(REM+12V), BIRU(PNT GND), UNGU(HBK/NETRAL GND), PINK(+BZ), HITAM(-BZ)
    4. J_BTN  (XH 2.54mm 3P Siku): KUNING(BTN), MERAH(+5V), HITAM(GND)
- 3x Optocoupler PC817C SMD (REM + PINTU + HBK/NETRAL Mobil Manual via ADC 2-Level GPIO3)
- Full 7x Relay HKE CMA51H-S-DC12V-C (15A; untuk beban >15A tambah relay 40A eksternal)
- 100% Komponen mudah dicari di Shopee & Tokopedia + Bottom 1-Side PCBA JLCPCB!
"""

# Footprint SMD 0805 (Bottom 1-Side PCBA JLCPCB)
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

# Footprint Through-Hole / Top Side (OEM Right-Angle Locking Connectors)
FP_CP_RAD6 = "Capacitor_THT:CP_Radial_D6.3mm_P2.50mm"
FP_SW420 = "Sarama:SW420_Horizontal_D5.0mm_L12mm"
FP_HDR4 = "Connector_PinHeader_2.54mm:PinHeader_1x04_P2.54mm_Vertical"
FP_VH6_RA = "Connector_JST:JST_VH_S6P-VH_1x06_P3.96mm_Horizontal"
FP_XH6_RA = "Connector_JST:JST_XH_S6B-XH-A_1x06_P2.50mm_Horizontal"
FP_XH5_RA = "Connector_JST:JST_XH_S5B-XH-A_1x05_P2.50mm_Horizontal"
FP_XH3_RA = "Connector_JST:JST_XH_S3B-XH-A_1x03_P2.50mm_Horizontal"
FP_SW_RESET = "Button_Switch_SMD:SW_SPST_B3U-1000P"
FP_RELAY = "Sarama:RELAY-TH_CMA51H-S-DCXX-C"
FP_ESP32C3 = "Sarama:ESP32C3_SuperMini_2x8"

BOARD_W = 94.0
BOARD_H = 55.0
CORNER_NOTCH = 6.5

PARTS = {}


def part(ref, lib, value, fp, pins, pcb, sch, side="bot", lcsc="", mpn="", desc="", smt=True):
    PARTS[ref] = dict(lib=lib, value=value, fp=fp, pins=pins, pcb=pcb, sch=sch,
                      side=side, lcsc=lcsc, mpn=mpn or value, desc=desc, smt=smt)


# ===========================================================================
# 1. TOP SIDE (94.0 x 55.0 mm — OEM PnP, 4 Soket Siku 90° di Tepi Bawah!)
# ===========================================================================
# --- Baris Atas: 4 Relay Daya Utama langsung di atas soket J_PWR ---
part("K2", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_ACC_L", "3": "B_PLUS", "4": "ACC_NO", "5": "NC"},
     pcb=(16.0, 9.0, 90), sch=(294.64, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K2: ACC / Audio / AC Mobil (Kabel 3 Biru)")

part("K1", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_KONTAK_L", "3": "B_PLUS", "4": "KONTAK_NO", "5": "NC"},
     pcb=(29.2, 9.0, 90), sch=(256.54, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K1: ON / Ignition ECU Mobil (Kabel 4 Putih)")

part("K3", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_STARTER_L", "3": "B_PLUS", "4": "STARTER_NO", "5": "NC"},
     pcb=(42.4, 9.0, 90), sch=(332.74, 58.42), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K3: Starter Dinamo Mobil (Kabel 5 Kuning)")

part("K7", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_SEIN_L", "3": "B_PLUS", "4": "SEIN_NO", "5": "NC"},
     pcb=(55.6, 9.0, 90), sch=(294.64, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K7: Lampu Sein / Hazard (+) (Kabel 6 Coklat)")

# --- Baris Tengah: 3 Relay Central Lock & Buzzer langsung di atas J_CL & J_SENS ---
part("K4", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_UNLOCK_L", "3": "UNLOCK_COM", "4": "UNLOCK_NO", "5": "UNLOCK_NC"},
     pcb=(39.0, 26.5, 90), sch=(332.74, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K4: Central Lock UNLOCK SPDT (J_CL Pin 1-3)")

part("K5", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_LOCK_L", "3": "LOCK_COM", "4": "LOCK_NO", "5": "LOCK_NC"},
     pcb=(52.2, 26.5, 90), sch=(370.84, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K5: Central Lock LOCK SPDT (J_CL Pin 4-6)")

part("K6", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", FP_RELAY,
     {"1": "+12V", "2": "K_BUZZER_L", "3": "B_PLUS", "4": "BUZZER_NO", "5": "NC"},
     pcb=(65.4, 26.5, 90), sch=(256.54, 134.62), side="top", smt=False,
     lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C (12V SPDT 15A)",
     desc="Relay K6: Buzzer / Sirine TOA 12V (J_SENS Pin 4 Pink)")

# --- MCU ESP32-C3 SuperMini (kanan-atas, USB-C menghadap atas agar mudah diakses) ---
part("U1", "Sarama:ESP32-C3-SuperMini", "ESP32-C3 SuperMini", FP_ESP32C3,
     {
         "1":  "DRV_KONTAK",  "2":  "DRV_ACC",     "3":  "DRV_STARTER", "4":  "DRV_SEIN",
         "5":  "RESET_BTN",   "6":  "RF_DATA",     "7":  "DRV_UNLOCK",  "8":  "DRV_LOCK",
         "9":  "BATT_ADC",    "10": "BTN_ADC",     "11": "DRV_BUZZER",  "12": "REM_SENSE",
         "13": "DOOR_SENSE",  "14": "+3V3",        "15": "GND",         "16": "+5V",
     },
     pcb=(81.5, 19.0, 0), sch=(165.10, 129.54), side="top", smt=False,
     mpn="ESP32-C3 SuperMini (Header 2x8 Female 2.54mm)",
     desc="MCU ESP32-C3 SuperMini BLE 5.0 + Wi-Fi + Sensor Suhu Internal")

# --- Elko Utama, Slot RX500 (tepi kiri), Tombol Reset SMD, & Kapsul SW-420 Berbaring ---
part("JP1", "Connector_Generic:Conn_01x04", "RX500 RF433", FP_HDR4,
     {"1": "GND", "2": "RF_OUT", "3": "RF_OUT", "4": "+5V"},
     pcb=(4.5, 20.0, 0), sch=(30.48, 177.80), side="top", smt=False,
     mpn="Slot Direct-Plug Modul RF 433MHz RX500")

part("C1", "Device:C_Polarized", "220uF/25V", FP_CP_RAD6,
     {"1": "+12V", "2": "GND"},
     pcb=(14.5, 24.0, 0), sch=(88.90, 53.34), side="top", smt=False,
     lcsc="C176653", mpn="220uF/330uF 25V 105C Radial 6.3x11mm",
     desc="Elko penyangga tegangan aki saat cranking starter mobil")

part("SW1", "Switch:SW_Push", "RESET", FP_SW_RESET,
     {"1": "RESET_BTN", "2": "GND"},
     pcb=(24.5, 24.0, 270), sch=(104.14, 165.10), side="top", smt=False,
     lcsc="C136657", mpn="Tactile SMD Mini 3x4mm / B3U-1000P (Tombol RESET)")

part("SW2", "Switch:SW_SPST", "SW-420", FP_SW420,
     {"1": "VIB_SENS", "2": "GND"},
     pcb=(21.0, 32.5, 0), sch=(91.44, 215.90), side="top", smt=False,
     mpn="Kapsul Sensor Getar SW-420 Berbaring/Horizontal (D4.6x11.5mm)",
     desc="Sensor getar on-board mobil dipasang berbaring/horizontal")

# --- 4 SOKET SIKU 90° OEM PnP BERJAJAR DI TEPI BAWAH (Y=55.0 mm) ---
part("J_PWR", "Connector_Generic:Conn_01x06", "VH3.96-6P PWR", FP_VH6_RA,
     {
         "1": "B_PLUS",     # MERAH  (+12V Aki via sekring 30A)
         "2": "GND",        # HITAM  (Massa Utama)
         "3": "ACC_NO",     # BIRU   (ACC / Audio / AC)
         "4": "KONTAK_NO",  # PUTIH  (ON / Ignition ECU)
         "5": "STARTER_NO", # KUNING (START Dinamo)
         "6": "SEIN_NO",    # COKLAT (SEIN / HAZARD +)
     },
     pcb=(12.5, 41.0, 0), sch=(30.48, 43.18), side="top", smt=False,
     mpn="Wafer Header VH 3.96mm 6P Siku 90° (B+, GND, ACC, ON, STR, SEIN)",
     desc="Soket Daya Utama OEM 6-Pin (Kabel Tebal 16AWG)")

part("J_CL", "Connector_Generic:Conn_01x06", "XH2.54-6P LOCK", FP_XH6_RA,
     {
         "1": "UNLOCK_NC",  # ORANYE
         "2": "UNLOCK_COM", # PUTIH
         "3": "UNLOCK_NO",  # KUNING
         "4": "LOCK_NC",    # ORANYE/HITAM
         "5": "LOCK_COM",   # PUTIH/HITAM
         "6": "LOCK_NO",    # KUNING/HITAM
     },
     pcb=(39.5, 45.2, 0), sch=(353.06, 129.54), side="top", smt=False,
     mpn="Wafer Header JST-XH 2.54mm 6P Siku 90° (Central Lock Universal)",
     desc="Soket Central Lock Universal 6-Pin (Cocok kabel CL pasaran)")

part("J_SENS", "Connector_Generic:Conn_01x05", "XH2.54-5P SENS", FP_XH5_RA,
     {
         "1": "REM_IN",     # ORANYE (Pedal Rem +12V)
         "2": "DOOR_IN",    # BIRU   (Switch Pintu GND)
         "3": "HBK_IN",     # UNGU   (Rem Tangan / Netral Manual GND)
         "4": "BUZZER_NO",  # PINK   (+12V Sirine/Buzzer)
         "5": "GND",        # HITAM  (-GND Sirine/Buzzer)
     },
     pcb=(59.5, 45.2, 0), sch=(30.48, 106.68), side="top", smt=False,
     mpn="Wafer Header JST-XH 2.54mm 5P Siku 90° (REM, PNT, HBK, +BZ, -BZ)",
     desc="Soket Sensor Rem, Pintu, Rem Tangan/Netral & Sirine")

part("J_BTN", "Connector_Generic:Conn_01x03", "XH2.54-3P BTN", FP_XH3_RA,
     {
         "1": "BTN_IN",     # KUNING (Signal Tombol Start-Stop)
         "2": "+5V",        # MERAH  (+5V LED Tombol)
         "3": "GND",        # HITAM  (GND Tombol)
     },
     pcb=(77.0, 45.2, 0), sch=(30.48, 144.78), side="top", smt=False,
     mpn="Wafer Header JST-XH 2.54mm 3P Siku 90° (Tombol Push Start-Stop)",
     desc="Soket Terpisah Tombol Push Start-Stop Engine 3-Pin")

# ===========================================================================
# 2. BOTTOM SIDE (1-Side PCBA JLCPCB — 100% THT-Free Corridors, 0 Collisions!)
# ===========================================================================
part("F1", "Device:Fuse", "2A 2410", FP_FUSE2410,
     {"1": "B_PLUS", "2": "+12V_F"},
     pcb=(16.0, 50.5, 0), sch=(48.26, 43.18), side="bot", lcsc="C5220732")
part("D2", "Device:D", "SS34", FP_SMA,
     {"1": "+12V", "2": "+12V_F"},
     pcb=(24.5, 50.5, 0), sch=(63.50, 43.18), side="bot", lcsc="C8678")
part("D1", "Device:D_Zener", "SMBJ18A", FP_SMB,
     {"1": "+12V", "2": "GND"},
     pcb=(16.0, 7.5, 0), sch=(78.74, 53.34), side="bot", lcsc="C115342")

# --- Buck XL1509-5.0E1 (SOP-8, 4.5-40V Fixed 5V 2A) + D9 SS34 + L1 47uH ---
part("U2", "Regulator_Switching:XL1509-3.3", "XL1509-5.0E1", FP_SOIC8,
     {"1": "+12V", "2": "BUCK_SW", "3": "+5V_BUCK", "4": "GND",
      "5": "GND", "6": "GND", "7": "GND", "8": "GND"},
     pcb=(29.2, 7.5, 0), sch=(127.00, 45.72), side="bot", lcsc="C61063",
     mpn="XLSEMI XL1509-5.0E1 (SOP-8, 4.5-40V, 5.0V Fixed 2A)")
part("D9", "Device:D", "SS34", FP_SMA,
     {"1": "BUCK_SW", "2": "GND"},
     pcb=(39.0, 26.5, 0), sch=(142.24, 53.34), side="bot", lcsc="C8678")
part("L1", "Device:L", "47uH 2A", FP_IND_7X6,
     {"1": "BUCK_SW", "2": "+5V_BUCK"},
     pcb=(42.4, 7.75, 0), sch=(152.40, 45.72), side="bot", lcsc="C167222",
     mpn="CD75 / 7x7mm 47uH 2A SMD Shielded Inductor")
part("C2", "Device:C", "10uF/25V", FP_C0805,
     {"1": "+12V", "2": "GND"},
     pcb=(22.5, 6.2, 0), sch=(104.14, 53.34), side="bot", lcsc="C15850")
part("C2B", "Device:C", "100nF", FP_C0805,
     {"1": "+12V", "2": "GND"},
     pcb=(22.5, 8.8, 0), sch=(111.76, 53.34), side="bot", lcsc="C49678")

part("C3A", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V_BUCK", "2": "GND"},
     pcb=(50.5, 6.2, 0), sch=(162.56, 45.72), side="bot", lcsc="C45783")
part("C3B", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V_BUCK", "2": "GND"},
     pcb=(50.5, 8.8, 0), sch=(170.18, 45.72), side="bot", lcsc="C45783")
part("D7", "Device:D", "SS34", FP_SMA,
     {"1": "+5V", "2": "+5V_BUCK"},
     pcb=(56.0, 7.5, 0), sch=(185.42, 43.18), side="bot", lcsc="C8678")
part("C3C", "Device:C", "22uF/25V", FP_C0805,
     {"1": "+5V", "2": "GND"},
     pcb=(62.5, 6.2, 0), sch=(198.12, 53.34), side="bot", lcsc="C45783")
part("C4", "Device:C", "100nF", FP_C0805,
     {"1": "+5V", "2": "GND"},
     pcb=(62.5, 8.8, 0), sch=(205.74, 53.34), side="bot", lcsc="C49678")
part("SJ1", "Jumper:SolderJumper_2_Bridged", "LED_EN", FP_SJ_BRIDGED,
     {"1": "+5V", "2": "LED_EN"},
     pcb=(67.5, 6.2, 0), sch=(215.90, 43.18), side="bot", smt=False)
part("R1", "Device:R", "10k", FP_R0805,
     {"1": "LED_EN", "2": "LED_PWR"},
     pcb=(67.5, 9.2, 0), sch=(226.06, 48.26), side="bot", lcsc="C17414")
part("D3", "Device:LED", "HIJAU PWR", FP_LED0805,
     {"1": "GND", "2": "LED_PWR"},
     pcb=(67.5, 11.8, 0), sch=(226.06, 60.96), side="bot", lcsc="C2297")

# --- Driver 7 Relay ULN2003ADR + Boot-Safe Pull-Up (di kolong tengah U1, bebas pin!) ---
part("U3", "Transistor_Array:ULN2003", "ULN2003ADR", FP_SOIC16,
     {
         "1": "DRV_KONTAK",  "2": "DRV_ACC",     "3": "DRV_STARTER", "4": "DRV_UNLOCK",
         "5": "DRV_LOCK",    "6": "DRV_BUZZER",  "7": "DRV_SEIN",
         "8": "GND",         "9": "+12V",
         "10": "K_SEIN_L",   "11": "K_BUZZER_L", "12": "K_LOCK_L",   "13": "K_UNLOCK_L",
         "14": "K_STARTER_L","15": "K_ACC_L",    "16": "K_KONTAK_L",
     },
     pcb=(81.5, 19.0, 0), sch=(215.90, 129.54), side="bot", lcsc="C7512")
part("R23", "Device:R", "1k8", FP_R0805,
     {"1": "+3V3", "2": "DRV_BUZZER"},
     pcb=(81.5, 27.5, 0), sch=(193.04, 144.78), side="bot", lcsc="C17513")
part("R24", "Device:R", "1k8", FP_R0805,
     {"1": "+3V3", "2": "DRV_SEIN"},
     pcb=(81.5, 30.0, 0), sch=(193.04, 152.40), side="bot", lcsc="C17513")

# --- 3x Optocoupler PC817C SMD: U5 (PINTU), U4 (REM), U7 (HBK/NETRAL) di koridor bawah Y=50.5 ---
part("U5", "Isolator:PC817", "PC817C (PINTU)", FP_OPTO_SMD,
     {"1": "DOOR_LED_A", "2": "DOOR_IN", "3": "DOOR_RAW", "4": "+3V3"},
     pcb=(44.0, 50.5, 0), sch=(121.92, 129.54), side="bot", lcsc="C29981",
     mpn="PC817C / EL817C SMD SOP-4")
part("R7", "Device:R", "4k7", FP_R0805,
     {"1": "+12V", "2": "DOOR_LED_A"},
     pcb=(36.5, 49.5, 0), sch=(99.06, 127.00), side="bot", lcsc="C17673")
part("D6", "Device:D", "1N4148W", FP_SOD123,
     {"1": "DOOR_LED_A", "2": "DOOR_IN"},
     pcb=(36.5, 52.0, 0), sch=(111.76, 139.70), side="bot", lcsc="C81598")
part("R8", "Device:R", "10k", FP_R0805,
     {"1": "DOOR_RAW", "2": "GND"},
     pcb=(52.2, 25.0, 0), sch=(137.16, 134.62), side="bot", lcsc="C17414")
part("C7", "Device:C", "100nF", FP_C0805,
     {"1": "DOOR_SENSE", "2": "GND"},
     pcb=(52.2, 27.6, 0), sch=(144.78, 134.62), side="bot", lcsc="C49678")

part("R25", "Device:R", "2k2", FP_R0805,
     {"1": "DOOR_RAW", "2": "DOOR_SENSE"},
     pcb=(46.5, 36.5, 0), sch=(144.78, 129.54), side="bot", lcsc="C17520")
part("R26", "Device:R", "10k", FP_R0805,
     {"1": "VIB", "2": "DOOR_SENSE"},
     pcb=(41.5, 36.5, 0), sch=(144.78, 137.16), side="bot", lcsc="C17414")
part("R27", "Device:R", "10k", FP_R0805,
     {"1": "DOOR_SENSE", "2": "GND"},
     pcb=(36.5, 36.5, 0), sch=(144.78, 144.78), side="bot", lcsc="C17414")

# U4: Pedal Rem (+12V) -> 4k7 (R28) -> REM_SENSE (GPIO3 ADC1_CH3)
part("U4", "Isolator:PC817", "PC817C (REM)", FP_OPTO_SMD,
     {"1": "REM_LED_A", "2": "GND", "3": "REM_RAW", "4": "+3V3"},
     pcb=(58.0, 50.5, 0), sch=(121.92, 106.68), side="bot", lcsc="C29981",
     mpn="PC817C / EL817C SMD SOP-4")
part("R2", "Device:R", "4k7", FP_R0805,
     {"1": "REM_IN", "2": "REM_LED_A"},
     pcb=(51.2, 49.5, 0), sch=(99.06, 104.14), side="bot", lcsc="C17673")
part("D4", "Device:D", "1N4148W", FP_SOD123,
     {"1": "REM_LED_A", "2": "GND"},
     pcb=(51.2, 52.0, 0), sch=(111.76, 119.38), side="bot", lcsc="C81598")
part("R28", "Device:R", "4k7", FP_R0805,
     {"1": "REM_RAW", "2": "REM_SENSE"},
     pcb=(58.0, 36.5, 0), sch=(132.08, 106.68), side="bot", lcsc="C17673")

# U7: Rem Tangan / Netral Manual (GND Active-LOW) -> 15k (R29) -> REM_SENSE (GPIO3 ADC1_CH3)
part("U7", "Isolator:PC817", "PC817C (HBK)", FP_OPTO_SMD,
     {"1": "HBK_LED_A", "2": "HBK_IN", "3": "HBK_RAW", "4": "+3V3"},
     pcb=(72.0, 50.5, 0), sch=(121.92, 165.10), side="bot", lcsc="C29981",
     mpn="PC817C / EL817C SMD SOP-4 (Sensor Rem Tangan / Netral Manual)")
part("R30", "Device:R", "4k7", FP_R0805,
     {"1": "+12V", "2": "HBK_LED_A"},
     pcb=(65.2, 49.5, 0), sch=(99.06, 165.10), side="bot", lcsc="C17673")
part("D10", "Device:D", "1N4148W", FP_SOD123,
     {"1": "HBK_LED_A", "2": "HBK_IN"},
     pcb=(65.2, 52.0, 0), sch=(111.76, 172.72), side="bot", lcsc="C81598")
part("R29", "Device:R", "15k", FP_R0805,
     {"1": "HBK_RAW", "2": "REM_SENSE"},
     pcb=(64.0, 36.5, 0), sch=(132.08, 165.10), side="bot", lcsc="C17474")

# Pull-down & Filter untuk REM_SENSE (GPIO3 ADC 2-Level: REM + HBK)
part("R3", "Device:R", "10k", FP_R0805,
     {"1": "REM_SENSE", "2": "GND"},
     pcb=(70.0, 36.5, 0), sch=(137.16, 114.30), side="bot", lcsc="C17414")
part("C5", "Device:C", "100nF", FP_C0805,
     {"1": "REM_SENSE", "2": "GND"},
     pcb=(75.0, 36.5, 0), sch=(144.78, 114.30), side="bot", lcsc="C49678")

# --- Komparator Sensor Getar SW-420: LM393DR (SOIC-8) ---
part("U6", "Comparator:LM2903", "LM393DR", FP_SOIC8,
     {"1": "VIB", "2": "VIB_REF", "3": "VIB_SENS", "4": "GND",
      "5": "VIB_REF", "6": "VIB_SENS", "7": "VIB_LED_L", "8": "+3V3"},
     pcb=(24.0, 29.0, 0), sch=(127.00, 215.90), side="bot", lcsc="C7950",
     mpn="TI/ST LM393DR / LM393D (SOIC-8 Dual Comparator)")
part("R15", "Device:R", "10k", FP_R0805,
     {"1": "+3V3", "2": "VIB"},
     pcb=(30.5, 29.0, 0), sch=(137.16, 215.90), side="bot", lcsc="C17414")
part("RV1", "Device:R_Potentiometer_Trim", "100k SENS", FP_TRIMPOT,
     {"1": "+3V3", "2": "VIB_REF", "3": "GND"},
     pcb=(11.5, 36.5, 0), sch=(111.76, 226.06), side="bot", lcsc="C719186")
part("R14", "Device:R", "100k", FP_R0805,
     {"1": "+3V3", "2": "VIB_SENS"},
     pcb=(30.5, 31.8, 0), sch=(101.60, 210.82), side="bot", lcsc="C149504")
part("C10", "Device:C", "100nF", FP_C0805,
     {"1": "VIB_SENS", "2": "GND"},
     pcb=(30.5, 34.5, 0), sch=(101.60, 223.52), side="bot", lcsc="C49678")
part("C11", "Device:C", "100nF", FP_C0805,
     {"1": "+3V3", "2": "GND"},
     pcb=(29.0, 23.0, 0), sch=(127.00, 231.14), side="bot", lcsc="C49678")
part("R16", "Device:R", "2k2", FP_R0805,
     {"1": "+3V3", "2": "VIB_LED"},
     pcb=(18.5, 36.5, 0), sch=(144.78, 215.90), side="bot", lcsc="C17520")
part("D8", "Device:LED", "HIJAU VIB", FP_LED0805,
     {"1": "VIB_LED_L", "2": "VIB_LED"},
     pcb=(23.5, 36.5, 0), sch=(154.94, 215.90), side="bot", lcsc="C2297")

# --- Sensor Voltase Aki 12V (di bawah K6, bebas pin) ---
part("R17", "Device:R", "100k", FP_R0805,
     {"1": "+12V", "2": "BATT_ADC"},
     pcb=(65.4, 24.5, 0), sch=(175.26, 144.78), side="bot", lcsc="C149504")
part("R18", "Device:R", "15k", FP_R0805,
     {"1": "BATT_ADC", "2": "GND"},
     pcb=(65.4, 27.0, 0), sch=(182.88, 154.94), side="bot", lcsc="C17474")
part("C12", "Device:C", "100nF", FP_C0805,
     {"1": "BATT_ADC", "2": "GND"},
     pcb=(65.4, 29.5, 0), sch=(193.04, 154.94), side="bot", lcsc="C49678")

# --- Pembagi RF433 & Pengaman Tombol Start ---
part("R5", "Device:R", "2k2", FP_R0805,
     {"1": "RF_OUT", "2": "RF_DATA"},
     pcb=(9.5, 20.0, 90), sch=(109.22, 177.80), side="bot", lcsc="C17520")
part("R6", "Device:R", "3k3", FP_R0805,
     {"1": "RF_DATA", "2": "GND"},
     pcb=(9.5, 24.5, 90), sch=(124.46, 187.96), side="bot", lcsc="C294703")

part("D5", "Device:D", "M7 (1N4007)", FP_SMA,
     {"1": "BTN_IN", "2": "BTN_ADC"},
     pcb=(81.5, 50.5, 0), sch=(114.30, 144.78), side="bot", lcsc="C95872")
part("R4", "Device:R", "10k", FP_R0805,
     {"1": "+3V3", "2": "BTN_ADC"},
     pcb=(81.5, 34.0, 0), sch=(99.06, 144.78), side="bot", lcsc="C17414")
part("C6", "Device:C", "100nF", FP_C0805,
     {"1": "BTN_ADC", "2": "GND"},
     pcb=(81.5, 36.5, 0), sch=(127.00, 144.78), side="bot", lcsc="C49678")

# ---------------------------------------------------------------------------
# Netclass rules (Heavy-Duty Car 2.0mm High-Current + OEM PnP Connectors!)
# ---------------------------------------------------------------------------
NETCLASSES = [
    ("CarHighCurrent", 2.00, 0.22, ["B_PLUS", "KONTAK_NO", "STARTER_NO"]),
    ("CarACC",         1.40, 0.20, ["ACC_NO"]),
    ("CarLockSein",    0.80, 0.18, ["SEIN_NO", "BUZZER_NO", "UNLOCK_*", "LOCK_*"]),
    ("Power12V",       0.50, 0.18, ["+12V", "+12V_F"]),
    ("Power5V",        0.35, 0.16, ["+5V", "+5V_BUCK", "BUCK_SW", "+3V3", "GND"]),
    ("Coil",           0.25, 0.15, ["K_*_L"]),
    ("Default",        0.22, 0.15, ["*"]),
]

SCH_TITLE = "Sarama CarSmartKey Autora Pro V2.0 OEM PnP (94x55mm - 4 Soket Bawah + HBK)"
REVISION = "AUTORA-PRO-V2.0-PNP"
