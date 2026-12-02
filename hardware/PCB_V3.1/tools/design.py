"""
Sarama Smart Key PCB V3.1 (Box Hitam X3 Edition) — single source of truth.
Ukuran: 90.0 x 65.0 mm dengan 4 coakan sudut 6.5 x 6.5 mm agar PAS masuk
ke dalam Box Plastik Hitam X3 (100 x 75 x 35 mm / 100 x 76 x 33 mm).

100% Through-Hole (THT) — mudah disolder manual di bengkel, bebas komponen SMD.
Relay: 6x HKE CMA51H-S-DC12V-C (LCSC C125689, 12VDC 600mW, SPDT 1 Form C).

Pinout MCU identik dengan firmware `firmware/Sarama_SmartKey/config.h`
(langsung kompatibel dengan firmware v5.5.3-sarama-ota tanpa ubah pin):
  D6 (GPIO12) -> ULN2003A IN2/OUT2        -> Relay K1 KONTAK (Active-HIGH)
  D5 (GPIO14) -> ULN2003A IN1+IN6/OUT1+6  -> Relay K2 STARTER + K3 REM paralel (Active-HIGH)
  D7 (GPIO13) -> ULN2003A IN5/OUT5        -> Relay K4 STANDAR (Active-HIGH)
  D3 (GPIO0)  -> RC tunda + BC547B -> ULN2003A IN4/OUT4 -> Relay K5 JOK (Active-HIGH, boot-safe)
  D4 (GPIO2)  -> OK-BEEP PC817 -> ULN2003A IN3/OUT3     -> Relay K6 BEEP/Sirine (Active-LOW)
  D1 (GPIO5)  <- JP1 RF 433 MHz DATA (pembagi tegangan 2k2/3k3 -> ~2.8V)
  D2 (GPIO4)  <- OK-IN PC817 (sensor kunci kontak 12V, pull-down 10k)
  D0 (GPIO16) <- JP2 Sensor getar HW-072 DO (VCC=3V3, GND=G, DO=D0)
  A0 (ADC)    <- Tombol starter stang kabel kuning (1N4007 + pull-up 10k ke 3V3)
"""

# ---------------------------------------------------------------------------
# Footprint shortcuts (100% Through-Hole — ramah solder tangan)
# ---------------------------------------------------------------------------
FP_R = "Resistor_THT:R_Axial_DIN0207_L6.3mm_D2.5mm_P7.62mm_Horizontal"
FP_RV = "Resistor_THT:R_Axial_DIN0207_L6.3mm_D2.5mm_P2.54mm_Vertical"
FP_C = "Capacitor_THT:C_Disc_D5.0mm_W2.5mm_P5.00mm"
FP_CP10 = "Capacitor_THT:CP_Radial_D10.0mm_P5.00mm"
FP_CP6 = "Capacitor_THT:CP_Radial_D6.3mm_P2.50mm"
FP_LED = "LED_THT:LED_D3.0mm"
FP_DO35 = "Diode_THT:D_DO-35_SOD27_P7.62mm_Horizontal"
FP_DO41 = "Diode_THT:D_DO-41_SOD81_P10.16mm_Horizontal"
FP_DO15 = "Diode_THT:D_DO-15_P10.16mm_Horizontal"
FP_DO201 = "Diode_THT:D_DO-201AD_P15.24mm_Horizontal"
FP_DIP4 = "Package_DIP:DIP-4_W7.62mm"
FP_DIP16 = "Package_DIP:DIP-16_W7.62mm"
FP_TO92 = "Package_TO_SOT_THT:TO-92_Inline_Wide"
FP_WP3 = "Sarama:WirePad_1x03_P5.00mm_D1.6mm"
FP_WP4 = "Sarama:WirePad_1x04_P3.81mm_D1.4mm"
FP_HDR3 = "Connector_PinHeader_2.54mm:PinHeader_1x03_P2.54mm_Vertical"
FP_RELAY = "Sarama:RELAY-TH_CMA51H-S-DCXX-C"
FP_WEMOS = "Module:WEMOS_D1_mini_light"
FP_DCDC = "Converter_DCDC:Converter_DCDC_RECOM_R-78E-0.5_THT"
FP_FUSE = "Fuse:Fuseholder_Blade_Mini_Keystone_3568"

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
# ---------------------------------------------------------------------------
PARTS = {}


def part(ref, lib, value, fp, pins, pcb, sch, lcsc="", mpn="", desc=""):
    PARTS[ref] = dict(lib=lib, value=value, fp=fp, pins=pins, pcb=pcb, sch=sch,
                      lcsc=lcsc, mpn=mpn or value, desc=desc)


# ==== 1. POWER INPUT & AUTOMOTIVE PROTECTION (Top-Left, bebas coakan X3) ===
# J1: 4 pad solder kabel langsung (1.4mm drill) di sisi kiri y=10.0..21.43
part("J1", "Connector_Generic:Conn_01x04", "PWR/IN", FP_WP4,
     {"1": "+12V_IN", "2": "GND", "3": "IGN_IN", "4": "STR_BTN"},
     pcb=(3.0, 10.0, -90), sch=(30.48, 50.8),
     mpn="Pad solder kabel 4-pin (drill 1.4mm, pitch 3.81mm)",
     desc="Kabel utama: 1=+12V AKI, 2=GND, 3=IGN (kunci kontak ON), 4=Kabel kuning starter")

part("F1", "Device:Fuse", "2A MINI", FP_FUSE,
     {"1": "+12V_IN", "2": "+12V_F"},
     pcb=(11.5, 3.2, 0), sch=(50.8, 43.18),
     mpn="Keystone 3568 + sekring mini blade 2A",
     desc="Sekring mini blade 2A (proteksi rangkaian logika & koil relay)")

# D2 SEBELUM D1: bila aki terbalik (-12V), D2 blok penuh (sekring TIDAK putus!)
part("D2", "Device:D", "1N5822", FP_DO201,
     {"1": "+12V", "2": "+12V_F"},
     pcb=(24.5, 12.0, 180), sch=(68.58, 43.18),
     mpn="1N5822 (atau SR560 5A/60V DO-201AD)",
     desc="Schottky 3A/40V (atau SR560 5A/60V): anti aki terbalik tanpa putus sekring")

part("D1", "Device:D_Zener", "P6KE18A", FP_DO15,
     {"1": "+12V", "2": "GND"},
     pcb=(9.0, 17.5, 0), sch=(83.82, 53.34),
     mpn="P6KE18A (TVS 600W 18V DO-15)",
     desc="TVS 600W 18V: redam lonjakan load-dump kiprok/starter (<25V)")

part("C1", "Device:C_Polarized", "470uF/35V", FP_CP10,
     {"1": "+12V", "2": "GND"},
     pcb=(24.5, 20.5, 0), sch=(96.52, 53.34),
     lcsc="C106703", mpn="470uF 35V 105C low-ESR (D10 P5mm, tinggi <=16mm)",
     desc="Elco bulk +12V: tahan tegangan drop saat starter (tinggi <=16mm agar lega di Box X3)")

part("C2", "Device:C", "100nF", FP_C,
     {"1": "+12V", "2": "GND"},
     pcb=(10.0, 21.8, 0), sch=(106.68, 53.34),
     mpn="100nF 50V keramik/MLCC P5mm")

# U2 K7805M-1000R3 (rot=90 -> x=[27.2..36.3], y=[1.9..14.1])
part("U2", "Regulator_Switching:R-78E5.0-0.5", "K7805M-1000R3", FP_DCDC,
     {"1": "+12V", "2": "GND", "3": "+5V_BUCK"},
     pcb=(34.0, 10.5, 90), sch=(121.92, 43.18),
     lcsc="C5369649", mpn="MORNSUN K7805M-1000R3 (atau RECOM R-78E5.0-0.5)",
     desc="Step-down 12V->5V 1A (input 7-36V), hemat daya & dingin")

# D7: cegah arus balik USB 5V ke K7805M saat flash firmware di meja tanpa aki 12V
# Dipasang sejajar horizontal dengan katoda (+5V) mengarah ke KANAN menuju C3 & WeMos 5V!
part("D7", "Device:D", "1N5819", FP_DO41,
     {"1": "+5V", "2": "+5V_BUCK"},
     pcb=(21.5, 27.3, 180), sch=(139.7, 43.18),
     lcsc="C402218", mpn="1N5819 (Schottky 1A 40V DO-41)",
     desc="Anti arus balik 5V USB ke step-down saat flashing tanpa aki 12V")

part("C3", "Device:C_Polarized", "220uF/16V", FP_CP6,
     {"1": "+5V", "2": "GND"},
     pcb=(37.5, 25.8, 0), sch=(152.4, 53.34),
     mpn="220uF 16V 105C (D6.3 P2.5mm)",
     desc="Elco buffer +5V untuk WeMos saat aki drop")

part("C4", "Device:C", "100nF", FP_C,
     {"1": "+5V", "2": "GND"},
     pcb=(25.5, 27.5, 0), sch=(162.56, 53.34),
     mpn="100nF 50V keramik/MLCC P5mm")

part("R1", "Device:R", "1k", FP_RV,
     {"1": "+5V", "2": "LED_PWR"},
     pcb=(85.5, 40.2, 0), sch=(172.72, 50.8),
     mpn="1k 1/4W (pasang berdiri P2.54mm)")

part("D3", "Device:LED", "HIJAU PWR", FP_LED,
     {"1": "GND", "2": "LED_PWR"},
     pcb=(85.5, 45.2, 0), sch=(172.72, 63.5),
     mpn="LED 3mm hijau", desc="Indikator catu daya +5V aktif")

# ==== 2. MCU WEMOS D1 MINI (Bottom-Left; USB di tepi bawah y=64.3) =========
# CrtYd: x=[10.5-1.6..10.5+24.5]=[8.9..35.0], y=[38.0-8.5..38.0+26.3]=[29.5..64.3]
# Keepout antena WiFi: x=[9.7..34.1], y=[29.3..36.3] (bebas copper pour & jalur!)
part("U1", "MCU_Module:WeMos_D1_mini", "WeMos D1 mini", FP_WEMOS,
     {"1": "NC", "2": "A0_IN", "3": "VIB", "4": "DRV_STARTER", "5": "DRV_KONTAK",
      "6": "DRV_STANDAR", "7": "NC", "8": "+3V3", "9": "+5V", "10": "GND",
      "11": "BEEP_N", "12": "JOK_GPIO0", "13": "IGN_SENSE", "14": "RF_DATA",
      "15": "NC", "16": "NC"},
     pcb=(10.5, 38.0, 0), sch=(50.8, 137.16),
     lcsc="C718237", mpn="WeMos D1 mini (ESP8266) + 2x female header 1x8 2.54mm",
     desc="MCU dipasang di soket female header 1x8 (port USB menghadap tepi bawah)")

# ==== 3. INPUTS (Sisi Kiri & Koridor Tengah) ===============================
# 3a. OK-IN: Kunci kontak fisik 12V -> PC817C -> D2 (Active-HIGH)
part("R2", "Device:R", "4k7", FP_RV,
     {"1": "IGN_IN", "2": "IGN_LED_A"},
     pcb=(46.5, 24.3, 0), sch=(101.6, 104.14),
     mpn="4.7k 1/2W (pasang berdiri P2.54mm)", desc="Pembatas arus LED optocoupler kunci kontak")

part("D4", "Device:D", "1N4148", FP_DO35,
     {"1": "IGN_LED_A", "2": "GND"},
     pcb=(54.0, 24.3, 0), sch=(114.3, 116.84),
     lcsc="C116001", mpn="1N4148 DO-35",
     desc="Proteksi tegangan balik LED optocoupler OK-IN")

part("U4", "Isolator:PC817", "PC817C (OK-IN)", FP_DIP4,
     {"1": "IGN_LED_A", "2": "GND", "3": "IGN_SENSE", "4": "+3V3"},
     pcb=(39.5, 38.2, 0), sch=(127.0, 104.14),
     lcsc="C3025068", mpn="PC817C DIP-4", desc="Optocoupler sensor kunci kontak fisik")

part("R3", "Device:R", "10k", FP_RV,
     {"1": "IGN_SENSE", "2": "GND"},
     pcb=(66.0, 24.3, 0), sch=(144.78, 111.76),
     mpn="10k 1/4W (pasang berdiri P2.54mm)", desc="Pull-down D2 (103A di V3.0)")

part("C5", "Device:C", "100nF", FP_C,
     {"1": "IGN_SENSE", "2": "GND"},
     pcb=(73.0, 24.3, 0), sch=(154.94, 111.76),
     mpn="100nF 50V keramik/MLCC P5mm")

# 3b. A0: Tombol starter fisik stang (kabel kuning) -> diam >900, tekan <350
part("D5", "Device:D", "1N4007", FP_DO41,
     {"1": "STR_BTN", "2": "A0_IN"},
     pcb=(3.2, 35.5, 90), sch=(119.38, 152.4),
     lcsc="C144970", mpn="1N4007 DO-41 (1000V)",
     desc="Blok +12V & lonjakan induktif 1000V dari tombol starter stang")

part("R4", "Device:R", "10k", FP_RV,
     {"1": "+3V3", "2": "A0_IN"},
     pcb=(3.0, 39.2, 0), sch=(101.6, 144.78),
     mpn="10k 1/4W (pasang berdiri P2.54mm)", desc="Pull-up A0 ke 3V3 (103B di V3.0)")

part("C6", "Device:C", "100nF", FP_C,
     {"1": "A0_IN", "2": "GND"},
     pcb=(6.5, 36.0, 90), sch=(132.08, 152.4),
     mpn="100nF 50V keramik/MLCC P5mm")

# 3c. RF 433 MHz receiver header JP1 (tepi kanan atas, bebas coakan X3)
part("JP1", "Connector_Generic:Conn_01x03", "RF433", FP_HDR3,
     {"1": "+5V", "2": "GND", "3": "RF_OUT"},
     pcb=(86.8, 12.5, 0), sch=(101.6, 190.5),
     mpn="Pin header 1x3 2.54mm",
     desc="JP1: 1=+5V, 2=GND, 3=DATA receiver RF 433MHz (RXB6/SRX882)")

part("R5", "Device:R", "2k2", FP_RV,
     {"1": "RF_OUT", "2": "RF_DATA"},
     pcb=(85.5, 22.8, 0), sch=(119.38, 190.5),
     mpn="2.2k 1/4W (pasang berdiri P2.54mm)", desc="Level-shifter atas RF 5V->3V")

part("R6", "Device:R", "3k3", FP_RV,
     {"1": "RF_DATA", "2": "GND"},
     pcb=(85.5, 27.0, 0), sch=(134.62, 198.12),
     mpn="3.3k 1/4W (pasang berdiri P2.54mm)", desc="Level-shifter bawah RF 5V->3V")

# 3d. Sensor getar HW-072 header JP2 (tepi kiri bawah, tepat sebelah pin D0 & 3V3 WeMos!)
part("JP2", "Connector_Generic:Conn_01x03", "HW-072", FP_HDR3,
     {"1": "+3V3", "2": "GND", "3": "VIB"},
     pcb=(3.5, 45.5, 0), sch=(101.6, 226.06),
     mpn="Pin header 1x3 2.54mm",
     desc="JP2: 1=3V3, 2=GND, 3=DO sensor getar HW-072 -> D0 (GPIO16)")

# ==== 4. RELAY DRIVER (Koridor Tengah tepat di antara 2 baris relay) =======
# U3 ULN2003A DIP-16 horizontal (rot=90): x=[51.9..72.8], y=[26.3..36.1] (buka koridor lebar di bawah!)
part("U3", "Transistor_Array:ULN2003", "ULN2003A", FP_DIP16,
     {"1": "DRV_STARTER", "2": "DRV_KONTAK", "3": "BEEP_DRV", "4": "JOK_DRV",
      "5": "DRV_STANDAR", "6": "DRV_STARTER", "7": "GND", "8": "GND", "9": "+12V",
      "10": "NC", "11": "K_REM_L", "12": "K_STANDAR_L", "13": "K_JOK_L",
      "14": "K_BEEP_L", "15": "K_KONTAK_L", "16": "K_STARTER_L"},
     pcb=(53.5, 35.0, 90), sch=(231.14, 116.84),
     lcsc="C18723564", mpn="ULN2003AN DIP-16 (+ soket IC 16 pin)",
     desc="IC2: driver 6 relay (IN1+IN6=Starter+Rem, IN2=Kontak, IN3=Beep, IN4=Jok, IN5=Standar)")

# 4a. OK-BEEP: D4 (Active-LOW, boot-safe) -> PC817C -> ULN2003A IN3
part("R7", "Device:R", "1k", FP_RV,
     {"1": "+3V3", "2": "BEEP_LED_A"},
     pcb=(85.5, 31.2, 0), sch=(170.18, 152.4),
     mpn="1k 1/4W (pasang berdiri P2.54mm)", desc="Resistor 102B LED OK-BEEP")

part("U5", "Isolator:PC817", "PC817C (OK-BEEP)", FP_DIP4,
     {"1": "BEEP_LED_A", "2": "BEEP_N", "3": "BEEP_DRV", "4": "+5V"},
     pcb=(39.5, 30.8, 0), sch=(190.5, 152.4),
     lcsc="C3025068", mpn="PC817C DIP-4", desc="Optocoupler inverter D4 Active-LOW -> ULN IN3")

part("R8", "Device:R", "10k", FP_RV,
     {"1": "BEEP_DRV", "2": "GND"},
     pcb=(85.5, 35.4, 0), sch=(205.74, 160.02),
     mpn="10k 1/4W (pasang berdiri P2.54mm)", desc="Pull-down input ULN2003A IN3")

# 4b. JOK boot-safe buffer (100% THT!): D3/GPIO0 -> RC 47k/4.7uF + D6 discharge -> BC547B -> ULN IN4
part("R9", "Device:R", "47k", FP_RV,
     {"1": "JOK_GPIO0", "2": "JOK_RC"},
     pcb=(52.5, 40.3, 0), sch=(170.18, 198.12),
     mpn="47k 1/4W (pasang berdiri P2.54mm)", desc="RC tunda boot-safe GPIO0 (V_D3=2.72V saat t=0)")

part("D6", "Device:D", "1N4148", FP_DO35,
     {"1": "JOK_GPIO0", "2": "JOK_RC"},
     pcb=(59.0, 40.3, 0), sch=(170.18, 187.96),
     lcsc="C116001", mpn="1N4148 DO-35",
     desc="Pengosong cepat C7 (<1ms) saat GPIO0 LOW")

part("C7", "Device:C_Polarized", "4.7uF/16V", FP_CP6,
     {"1": "JOK_RC", "2": "GND"},
     pcb=(78.5, 38.2, 0), sch=(185.42, 208.28),
     mpn="4.7uF 16V-50V elco radial (D5-6.3 P2.5mm)",
     desc="Kapasitor tunda boot-blanking relay JOK (~220ms)")

part("R10", "Device:R", "1M", FP_RV,
     {"1": "JOK_RC", "2": "GND"},
     pcb=(70.5, 40.3, 0), sch=(195.58, 208.28),
     mpn="1M 1/4W (pasang berdiri P2.54mm)", desc="Bleeder kapasitor tunda JOK")

part("R11", "Device:R", "470R", FP_RV,
     {"1": "+5V", "2": "JOK_C"},
     pcb=(81.5, 31.0, 90), sch=(213.36, 182.88),
     mpn="470 ohm 1/4W (pasang berdiri P2.54mm)", desc="Pembatas arus kolektor BC547B")

part("Q1", "Device:Q_NPN_CBE", "BC547B", FP_TO92,
     {"1": "JOK_C", "2": "JOK_RC", "3": "JOK_DRV"},
     pcb=(76.5, 32.5, 90), sch=(210.82, 198.12),
     lcsc="C713613", mpn="BC547B TO-92 (pin 1=C, 2=B, 3=E)",
     desc="Buffer emitter-follower THT penggerak ULN2003A IN4")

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
         pcb=kpcb, sch=(sx, sy), lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C",
         desc=f"Relay {name} 12V SPDT 1C (15A@14VDC, 60A inrush)")

    part(jref, "Connector_Generic:Conn_01x03", name, FP_WP3,
         {"1": f"{name}_NO", "2": f"{name}_COM", "3": f"{name}_NC"},
         pcb=jpcb, sch=(sx + 25.4, sy - 2.54),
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

SCH_TITLE = "Sarama Smart Key Controller (Box X3)"
REVISION = "V3.1-X3"
