#pragma once
#include <Arduino.h>

// ============================================================================
// 1. KONFIGURASI PRODUKSI & IDENTITAS PERANGKAT MOBIL (BIKORA CAR PRO V1.0)
// ============================================================================
#define REQUIRE_SERIAL_LOCK         true
#define COMMERCIAL_LOCKED_SETUP_AP  true
#define RF_STATIC_ALLOW_UNLOCK_START false  // Anti-replay: RF 433MHz statis hanya boleh LOCK/AMAN kecuali BLE terautentikasi dekat
#define FIRMWARE_VERSION            "2.5.9"
#define OTA_MAGIC_MARKER            "SARAMA_CAR_SMARTKEY_ESP32C3_V4"
#define VEHICLE_TYPE                "car"

static const char* DEVICE_NAME       = "Sarama_CarSmartKey_C3";
static const char* DEVICE_HOSTNAME   = "SaramaCarSmartKey";
static const char* SETUP_AP_PREFIX   = "CarSmartKey_Setup_";
static const char* BLE_NAME_PREFIX   = "SaramaCar_";
static const char* SETUP_AP_PASS     = "mobil1234"; // Hanya fallback jika COMMERCIAL_LOCKED_SETUP_AP=false
static const unsigned long SETUP_AP_IDLE_TIMEOUT_MS = 600000UL; // Auto-matikan Setup AP setelah 10 mnt idle

static const char* DEFAULT_STA_SSID  = "";
static const char* DEFAULT_STA_PASS  = "";
static const char* DEFAULT_SERIAL    = "";

static const uint32_t DEFAULT_RF_KUNCI     = 0;
static const uint32_t DEFAULT_RF_BUKA      = 0;
static const uint32_t DEFAULT_RF_MESIN     = 0;
static const uint32_t DEFAULT_RF_MODE_AMAN = 0;

static const uint16_t HTTP_PORT          = 80;
static const uint16_t WS_PORT            = 81;
static const uint16_t UDP_DISCOVERY_PORT = 4210;
static const char*    UDP_DISCOVERY_MAGIC = "SARAMA_CAR_DISCOVER_V1";

// BLE 5.0 Nordic UART GATT UUIDs (sama dengan Motor agar 1 App Bikora bisa scan keduanya!)
#define CAR_BLE_SERVICE_UUID      "6e400001-b5a3-f393-e0a9-e50e24dcca9e"
#define CAR_BLE_CMD_CHAR_UUID     "6e400002-b5a3-f393-e0a9-e50e24dcca9e"
#define CAR_BLE_STATUS_CHAR_UUID  "6e400003-b5a3-f393-e0a9-e50e24dcca9e"

// ============================================================================
// 2. PEMETAAN PIN HARDWARE PCB BIKORA CAR PRO V1.0 (ESP32-C3 SUPERMINI)
//    Full 7x Relay HKE CMA51H-S-DC12V-C via ULN2003ADR (0 MOSFET)
// ============================================================================
static const uint8_t PIN_KONTAK    = 5;   // GPIO5  -> ULN2003 IN1 -> K1 ON / IGN (Kabel 3 Biru)
static const uint8_t PIN_AC        = 6;   // GPIO6  -> ULN2003 IN2 -> K2 ACC / AC (Kabel 2 Coklat)
static const uint8_t PIN_STARTER   = 7;   // GPIO7  -> ULN2003 IN3 -> K3 STARTER  (Kabel 4 Hijau)
static const uint8_t PIN_BUKA      = 20;  // GPIO20 -> ULN2003 IN4 -> K4 UNLOCK SPDT (Kabel 7-9)
static const uint8_t PIN_KUNCI     = 21;  // GPIO21 -> ULN2003 IN5 -> K5 LOCK SPDT   (Kabel 10-12)
static const uint8_t PIN_BUZZER    = 2;   // GPIO2  -> ULN2003 IN6 -> K6 BUZZER/SIRINE (+12V Pink atas, pull-up 1k8)
static const uint8_t PIN_SEIN      = 8;   // GPIO8  -> ULN2003 IN7 -> K7 SEIN/HAZARD (Kabel 5 Pink, pull-up 1k8)

// Input & Sensor Mobil
static const uint8_t PIN_BATTERY_ADC = 0;   // GPIO0 (ADC1_CH0) <- Pembagi aki 100k/15k + 100nF
static const uint8_t PIN_TOMBOL      = 1;   // GPIO1 (ADC1_CH1) <- Tombol Push Start/Stop (D5 M7 + 10k pull-up)
static const uint8_t PIN_REM         = 3;   // GPIO3 <- Optocoupler U4 PC817 Switch Rem (+12V -> HIGH)
static const uint8_t PIN_SENSOR      = 4;   // GPIO4 <- Optocoupler U5 PC817 Switch Pintu (GND -> HIGH saat buka)
static const uint8_t PIN_RESET_BTN   = 9;   // GPIO9 <- Tombol RESET fisik (SW1, Active-LOW, tahan 5 dtk = Setup AP)
static const uint8_t PIN_RF_RX       = 10;  // GPIO10 <- Receiver RF 433MHz RX500 (Direct-Plug JP1)

// ============================================================================
// 3. PARAMETER TIMING, VOLTASE AKI & PROXIMITY
// ============================================================================
static const float BATTERY_DIVIDER_RATIO       = (100.0f + 15.0f) / 15.0f; // 7.6667x
static const float BATTERY_DIODE_DROP_V        = 0.30f;
static const float BATTERY_ENGINE_RUNNING_V    = 13.40f;
static const float BATTERY_LOW_WARN_V          = 11.60f;
static const float BATTERY_OVERCHARGE_V        = 14.80f;

static const unsigned long DURASI_STARTER_MAX  = 2500UL;
static const unsigned long SMART_CRANK_MIN_MS  = 400UL;
static const uint8_t       STARTER_COOLDOWN_MAX_CRANKS = 3;
static const unsigned long STARTER_COOLDOWN_WINDOW_MS  = 20000UL;
static const unsigned long STARTER_COOLDOWN_LOCK_MS    = 5000UL;
static const unsigned long DURASI_AC_JEDA_MS   = 2500UL;
static const unsigned long PULSA_PINTU_MS      = 350UL;
static const unsigned long DEBOUNCE_INPUT_MS   = 45UL;
static const unsigned long RESET_HOLD_MS       = 5000UL;
static const unsigned long RF_HOLD_START_MS    = 2000UL;
static const unsigned long RF_PACKET_GAP_MS    = 450UL;
static const unsigned long RF_LEARN_TIMEOUT_MS = 15000UL;
static const unsigned long AUTH_LOCKOUT_MS      = 20000UL;
static const uint8_t       AUTH_MAX_FAILS       = 6;
static const unsigned long SIRINE_MANUAL_MAX_MS = 20000UL; // Pengaman auto-off sirine manual 20 dtk agar aki aman

static const int8_t BLE_PROXIMITY_UNLOCK_RSSI  = -68;
static const int8_t BLE_PROXIMITY_LOCK_RSSI    = -82;
