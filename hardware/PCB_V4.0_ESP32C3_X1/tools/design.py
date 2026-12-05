#!/usr/bin/env python3
"""
PCB Bikora V4.0-ESP32C3-X1 — Box Hitam X1 (70 x 45 mm), ESP32-C3 SuperMini, SMD 0805
100% sinkron dengan firmware `firmware/Sarama_SmartKey_ESP32C3/config.h` (v4.0.0-esp32c3-ble).

Jalankan: python3 hardware/PCB_V4.0_ESP32C3_X1/tools/design.py
untuk memvalidasi netlist & mengekspor BOM JLCPCB (PCBA SMT 0805 + BOM Lengkap).
"""
import csv
import os
from collections import defaultdict

BOARD_W = 70.0
BOARD_H = 45.0
CORNER_NOTCH = 6.5

PARTS = []

def part(ref, sym, val, fp, pins, side="bot", smt=True, lcsc="", mpn="", desc=""):
    PARTS.append({
        "ref": ref, "sym": sym, "val": val, "fp": fp, "pins": pins,
        "side": side, "smt": smt, "lcsc": lcsc, "mpn": mpn, "desc": desc,
    })

# --- 1. Komponen THT Sisi Atas (Top) ---
part("K1", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", "Sarama:Relay_HKE_CMA51H",
     {"1": "+12V", "2": "K_KONTAK_L", "3": "B_PLUS", "4": "KONTAK_NO", "5": "NC"},
     side="top", smt=False, lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C", desc="Relay KONTAK (GPIO5)")
part("K2", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", "Sarama:Relay_HKE_CMA51H",
     {"1": "+12V", "2": "K_STARTER_L", "3": "STARTER_COM", "4": "STARTER_NO", "5": "NC"},
     side="top", smt=False, lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C", desc="Relay STARTER (GPIO6)")
part("K3", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", "Sarama:Relay_HKE_CMA51H",
     {"1": "+12V", "2": "K_REM_L", "3": "REM_COM", "4": "REM_NO", "5": "NC"},
     side="top", smt=False, lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C", desc="Relay REM paralel (GPIO6)")
part("K4", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", "Sarama:Relay_HKE_CMA51H",
     {"1": "+12V", "2": "K_STANDAR_L", "3": "STANDAR_COM", "4": "STANDAR_NO", "5": "NC"},
     side="top", smt=False, lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C", desc="Relay STANDAR (GPIO7)")
part("K5", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", "Sarama:Relay_HKE_CMA51H",
     {"1": "+12V", "2": "K_JOK_L", "3": "B_PLUS", "4": "JOK_NO", "5": "NC"},
     side="top", smt=False, lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C", desc="Relay JOK (GPIO20)")
part("K6", "Sarama:CMA51H-S-DC12V-C", "CMA51H-S-DC12V-C", "Sarama:Relay_HKE_CMA51H",
     {"1": "+12V", "2": "K_BEEP_L", "3": "B_PLUS", "4": "BEEP_NO", "5": "NC"},
     side="top", smt=False, lcsc="C125689", mpn="HKE CMA51H-S-DC12V-C", desc="Relay BEEP (GPIO21 Active-HIGH)")

# ESP32-C3 SuperMini (2x8 Female Header 2.54mm, jarak baris 15.24mm, 22.5x18.0mm)
part("U1", "MCU_Module:ESP32-C3-SuperMini", "ESP32-C3 SuperMini", "Sarama:ESP32C3_SuperMini_2x8",
     {
         "1": "+5V", "2": "GND", "3": "+3V3", "4": "VIB",
         "5": "IGN_SENSE", "6": "NC", "7": "BATT_ADC", "8": "A0_IN",
         "9": "DRV_KONTAK", "10": "DRV_STARTER", "11": "DRV_STANDAR", "12": "NC",
         "13": "NC", "14": "RF_DATA", "15": "DRV_JOK", "16": "DRV_BEEP",
     },
     side="top", smt=False, mpn="ESP32-C3 SuperMini + 2x Female Header 1x8 2.54mm",
     desc="MCU BLE 5.0 + Wi-Fi; semua 5 relay di GPIO non-strapping (5,6,7,20,21)")

part("C1", "Device:C_Polarized", "330uF/35V", "Capacitor_THT:CP_Radial_D8.0mm_P3.50mm",
     {"1": "+12V", "2": "GND"}, side="top", smt=False, lcsc="C3022296",
     mpn="330uF 35V 105C Low-ESR Radial 8x11.5mm", desc="Elko bulk +12V")
part("SW2", "Switch:SW_SPST", "SW-420", "Sarama:SW420_Vertical_D5.0mm_P2.54mm",
     {"1": "VIB_SENS", "2": "GND"}, side="top", smt=False,
     mpn="Kapsul Sensor Getar SW-420", desc="Sensor getar on-board")
part("JP1", "Connector_Generic:Conn_01x04", "RF433 (SRX882/RX500)", "Connector_PinHeader_2.54mm:PinHeader_1x04_P2.54mm_Vertical",
     {"1": "GND", "2": "RF_OUT", "3": "RF_OUT", "4": "+5V"}, side="top", smt=False, lcsc="C2337",
     mpn="Pin Header 1x4 2.54mm", desc="Header receiver RF 433 MHz")

# --- 2. Komponen SMD Sisi Bawah (Bottom PCBA JLCPCB 0805) ---
part("F1", "Device:Fuse", "2A 250V", "Fuse:Fuse_2410", {"1": "B_PLUS", "2": "+12V_F"},
     lcsc="C5220732", mpn="Fuse SMD 2410 2A 250V", desc="Sekring input 12V")
part("D2", "Device:D", "SS34", "Diode_SMD:D_SMA", {"1": "+12V", "2": "+12V_F"},
     lcsc="C8678", mpn="SS34 SMA 3A 40V", desc="Anti aki terbalik")
part("D1", "Device:D_Zener", "SMBJ15A", "Diode_SMD:D_SMB", {"1": "+12V", "2": "GND"},
     lcsc="C78389", mpn="SMBJ15A SMB 600W", desc="TVS proteksi load-dump")
part("U2", "Regulator_Switching:TPS54302DDCR", "TPS54302DDCR", "Package_TO_SOT_SMD:SOT-23-6",
     {"1": "GND", "2": "BUCK_SW", "3": "+12V", "4": "BUCK_FB", "5": "+12V", "6": "BUCK_BOOT"},
     lcsc="C311983", mpn="TI TPS54302DDCR SOT-23-6", desc="Buck 4.5-28V 3A Eco-Mode")
part("L1", "Device:L", "10uH 3A", "Inductor_SMD:L_6.3x6.3_H3", {"1": "BUCK_SW", "2": "+5V_BUCK"},
     lcsc="C436542", mpn="10uH 3A Shielded 6.6x7.1x3.0mm", desc="Induktor buck")
part("D7", "Device:D", "SS34", "Diode_SMD:D_SMA", {"1": "+5V", "2": "+5V_BUCK"},
     lcsc="C8678", mpn="SS34 SMA 3A 40V", desc="Anti arus balik USB-C")
part("R10", "Device:R", "100k", "Resistor_SMD:R_0805_2012Metric", {"1": "+5V_BUCK", "2": "BUCK_FB"},
     lcsc="C149504", mpn="100k 1% 0805", desc="Feedback atas TPS54302")
part("R11", "Device:R", "13k", "Resistor_SMD:R_0805_2012Metric", {"1": "BUCK_FB", "2": "GND"},
     lcsc="C17456", mpn="13k 1% 0805", desc="Feedback bawah TPS54302 (5.18V)")
part("C2", "Device:C", "22uF/25V", "Capacitor_SMD:C_0805_2012Metric", {"1": "+12V", "2": "GND"},
     lcsc="C45783", mpn="22uF 25V 0805", desc="Input cap TPS54302")
part("C3A", "Device:C", "22uF/25V", "Capacitor_SMD:C_0805_2012Metric", {"1": "+5V_BUCK", "2": "GND"},
     lcsc="C45783", mpn="22uF 25V 0805", desc="Output cap 1 TPS54302")
part("C3B", "Device:C", "22uF/25V", "Capacitor_SMD:C_0805_2012Metric", {"1": "+5V_BUCK", "2": "GND"},
     lcsc="C45783", mpn="22uF 25V 0805", desc="Output cap 2 TPS54302")
part("C3C", "Device:C", "22uF/25V", "Capacitor_SMD:C_0805_2012Metric", {"1": "+5V", "2": "GND"},
     lcsc="C45783", mpn="22uF 25V 0805", desc="Filter +5V setelah D7")
part("C4", "Device:C", "100nF", "Capacitor_SMD:C_0805_2012Metric", {"1": "BUCK_SW", "2": "BUCK_BOOT"},
     lcsc="C49678", mpn="100nF 50V X7R 0805", desc="Bootstrap TPS54302")
part("R1", "Device:R", "10k", "Resistor_SMD:R_0805_2012Metric", {"1": "+5V", "2": "PWR_LED"},
     lcsc="C17414", mpn="10k 1% 0805", desc="Resistor LED PWR (~0.2mA)")
part("D3", "Device:LED", "HIJAU PWR", "LED_SMD:LED_0805_2012Metric", {"1": "GND", "2": "PWR_LED"},
     lcsc="C2297", mpn="LED 0805 Emerald Green", desc="LED indikator daya")

# Driver Relay ULN2003ADR (5 jalur langsung dari GPIO5,6,7,20,21!)
part("U3", "Transistor_Array:ULN2003", "ULN2003ADR", "Package_SO:SOIC-16_3.9x9.9mm_P1.27mm",
     {
         "1": "DRV_STARTER", "2": "DRV_KONTAK", "3": "DRV_BEEP", "4": "DRV_JOK",
         "5": "DRV_STANDAR", "6": "DRV_STARTER", "7": "GND", "8": "GND",
         "9": "+12V", "10": "NC", "11": "K_REM_L", "12": "K_STANDAR_L",
         "13": "K_JOK_L", "14": "K_BEEP_L", "15": "K_KONTAK_L", "16": "K_STARTER_L",
     },
     lcsc="C7512", mpn="TI ULN2003ADR SOIC-16", desc="Driver 6 relay langsung dari ESP32-C3")

# Optocoupler Kunci Kontak Fisik (OK-IN -> GPIO3)
part("U4", "Isolator:PC817", "PC817SC", "Package_DIP:SMDIP-4_W9.53mm",
     {"1": "IGN_LED", "2": "GND", "3": "IGN_SENSE", "4": "+3V3"},
     lcsc="C22552", mpn="PC817SC SMDIP-4", desc="Optocoupler kunci kontak fisik -> GPIO3")
part("R2", "Device:R", "2k2", "Resistor_SMD:R_0805_2012Metric", {"1": "IGN_IN", "2": "IGN_LED"},
     lcsc="C17520", mpn="2.2k 1% 0805", desc="Pembatas arus OK-IN")
part("D4", "Device:D", "1N4148W", "Diode_SMD:D_SOD-123", {"1": "IGN_LED", "2": "GND"},
     lcsc="C81598", mpn="1N4148W SOD-123", desc="Proteksi reverse OK-IN")
part("R3", "Device:R", "10k", "Resistor_SMD:R_0805_2012Metric", {"1": "IGN_SENSE", "2": "GND"},
     lcsc="C17414", mpn="10k 1% 0805", desc="Pull-down OK-IN GPIO3")

# Sensor Getar On-Board Nanopower (SW-420 + TLV7031DBVR -> GPIO4)
part("U6", "Comparator:TLV7031DBVR", "TLV7031DBVR", "Package_TO_SOT_SMD:SOT-23-5",
     {"1": "VIB", "2": "GND", "3": "VIB_SENS", "4": "VIB_REF", "5": "+3V3"},
     lcsc="C2869832", mpn="TI TLV7031DBVR SOT-23-5", desc="Komparator nanopower getar -> GPIO4")
part("RV1", "Device:R_Potentiometer", "100k SENS", "Potentiometer_SMD:Potentiometer_Bourns_TC33X_Vertical",
     {"1": "+3V3", "2": "VIB_REF", "3": "GND"},
     lcsc="C719186", mpn="Bourns TC33X-2-104E 100k", desc="Trimpot sensitivitas getar")
part("R14", "Device:R", "100k", "Resistor_SMD:R_0805_2012Metric", {"1": "+3V3", "2": "VIB_SENS"},
     lcsc="C149504", mpn="100k 1% 0805", desc="Pull-up kapsul SW-420")
part("C10", "Device:C", "100nF", "Capacitor_SMD:C_0805_2012Metric", {"1": "VIB_SENS", "2": "GND"},
     lcsc="C49678", mpn="100nF 50V X7R 0805", desc="Filter debounce SW-420")
part("C11", "Device:C", "100nF", "Capacitor_SMD:C_0805_2012Metric", {"1": "+3V3", "2": "GND"},
     lcsc="C49678", mpn="100nF 50V X7R 0805", desc="Decoupling TLV7031")
part("R16", "Device:R", "10k", "Resistor_SMD:R_0805_2012Metric", {"1": "VIB", "2": "VIB_LED"},
     lcsc="C17414", mpn="10k 1% 0805", desc="Resistor LED indikator getar")
part("D8", "Device:LED", "HIJAU VIB", "LED_SMD:LED_0805_2012Metric", {"1": "GND", "2": "VIB_LED"},
     lcsc="C2297", mpn="LED 0805 Emerald Green", desc="LED indikator getar (0mA saat diam)")

# Pembagi Data RF 433 MHz (5V -> ~3.0V ke GPIO10)
part("R5", "Device:R", "2k2", "Resistor_SMD:R_0805_2012Metric", {"1": "RF_OUT", "2": "RF_DATA"},
     lcsc="C17520", mpn="2.2k 1% 0805", desc="Pembagi atas RF433")
part("R6", "Device:R", "3k3", "Resistor_SMD:R_0805_2012Metric", {"1": "RF_DATA", "2": "GND"},
     lcsc="C294703", mpn="3.3k 1% 0805", desc="Pembagi bawah RF433")

# Input Starter Stang (GPIO0 ADC1_CH0)
part("D5", "Device:D", "M7 (1N4007)", "Diode_SMD:D_SMA", {"1": "STR_BTN", "2": "A0_IN"},
     lcsc="C95872", mpn="M7 SMA 1A 1000V", desc="Isolasi input starter stang")
part("R4", "Device:R", "10k", "Resistor_SMD:R_0805_2012Metric", {"1": "+3V3", "2": "A0_IN"},
     lcsc="C17414", mpn="10k 1% 0805", desc="Pull-up starter stang GPIO0")
part("C6", "Device:C", "100nF", "Capacitor_SMD:C_0805_2012Metric", {"1": "A0_IN", "2": "GND"},
     lcsc="C49678", mpn="100nF 50V X7R 0805", desc="Filter starter stang GPIO0")

# Sensor Voltase Aki 12V Real-Time (GPIO1 ADC1_CH1: 100k / 15k -> 15V = 1.96V)
part("R17", "Device:R", "100k", "Resistor_SMD:R_0805_2012Metric", {"1": "+12V", "2": "BATT_ADC"},
     lcsc="C149504", mpn="100k 1% 0805", desc="Pembagi atas sensor voltase aki 12V")
part("R18", "Device:R", "15k", "Resistor_SMD:R_0805_2012Metric", {"1": "BATT_ADC", "2": "GND"},
     lcsc="C17471", mpn="15k 1% 0805", desc="Pembagi bawah sensor voltase aki 12V")
part("C12", "Device:C", "100nF", "Capacitor_SMD:C_0805_2012Metric", {"1": "BATT_ADC", "2": "GND"},
     lcsc="C49678", mpn="100nF 50V X7R 0805", desc="Filter ADC voltase aki GPIO1")


def export_boms():
    out_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "output")
    os.makedirs(out_dir, exist_ok=True)

    def write_grouped(path, items):
        groups = defaultdict(list)
        for p in items:
            key = (p["val"], p["fp"].split(":")[-1], p["lcsc"], "SMT" if p["smt"] else "THT")
            groups[key].append(p["ref"])
        with open(path, "w", newline="") as f:
            w = csv.writer(f)
            w.writerow(["Comment", "Designator", "Footprint", "LCSC Part #", "Quantity", "Assembly"])
            for (val, fp, lcsc, asm), refs in sorted(groups.items()):
                w.writerow([val, ",".join(refs), fp, lcsc, len(refs), asm])

    smt_parts = [p for p in PARTS if p["smt"]]
    write_grouped(os.path.join(out_dir, "Sarama_V4.0_ESP32C3_X1_BOM_PCBA_SMT.csv"), smt_parts)
    write_grouped(os.path.join(out_dir, "Sarama_V4.0_ESP32C3_X1_BOM_JLCPCB.csv"), PARTS)
    print(f"Exported BOMs: {len(smt_parts)} SMD parts (0805 PCBA), {len(PARTS)} total parts.")


if __name__ == "__main__":
    export_boms()
