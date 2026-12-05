/*
 * ============================================================================
 *  Sarama_SmartKey_ESP32C3 Firmware V4.0 (ESP32-C3 SuperMini — BLE 5.0 + Wi-Fi)
 *  Hardware : PCB Bikora V4.0-ESP32C3-X1 (Box Hitam X1, 0805)
 *  Kontrol  : BLE 5.0 GATT (HMAC-SHA256) + WebSocket (81) + HTTP (80) + RF 433MHz
 *
 *  LIBRARY WAJIB (Arduino IDE / arduino-cli):
 *  1. "NimBLE-Arduino" oleh h2zero (v2.x)
 *  2. "WebSockets"     oleh Markus Sattler (Links2004)
 *  3. "rc-switch"      oleh sui77
 *
 *  BOARD: esp32:esp32:esp32c3 (ESP32C3 Dev Module, USB CDC On Boot: Enabled)
 * ============================================================================
 */

#include <WiFi.h>
#include <WebServer.h>
#include <ESPmDNS.h>
#include <WiFiUdp.h>
#include <EEPROM.h>
#include <WebSocketsServer.h>
#include <RCSwitch.h>
#include <Update.h>

// Urutan include modul internal (jangan diubah)
#include "config.h"
#include "state_globals.h"
#include "crypto_auth.h"
#include "relay_storage.h"
#include "motor_actions.h"
#include "ws_protocol.h"
#include "ble_protocol.h"
#include "web_portal_html.h"
#include "web_ota_routes.h"
#include "wifi_manager.h"
#include "inputs_rf_serial.h"
#include "serial_cli.h"

void setup() {
  // Amankan seluruh pin output sebelum delay (semua 5 relay ESP32-C3 Active-HIGH & bebas strapping pin)
  digitalWrite(PIN_RELAY_BEEP, PIN_BEEP_ACTIVE_LOW ? HIGH : LOW);
  pinMode(PIN_RELAY_BEEP, OUTPUT);
  digitalWrite(PIN_RELAY_JOK, LOW);
  pinMode(PIN_RELAY_JOK, OUTPUT);
  digitalWrite(PIN_RELAY_KONTAK, LOW);
  pinMode(PIN_RELAY_KONTAK, OUTPUT);
  digitalWrite(PIN_RELAY_STARTER, LOW);
  pinMode(PIN_RELAY_STARTER, OUTPUT);
  digitalWrite(PIN_RELAY_STANDAR, LOW);
  pinMode(PIN_RELAY_STANDAR, OUTPUT);

  pinMode(PIN_KONTAK_FISIK, INPUT);
  pinMode(PIN_VIBRATION_SENSOR, INPUT_PULLDOWN);
  analogReadResolution(12);
  analogSetAttenuation(ADC_11db);

  WiFi.persistent(false);
  WiFi.mode(WIFI_OFF);

  Serial.begin(115200);
  delay(40);

  loadConfig();
  allRelaysOffSafe();

  Serial.println();
  Serial.print(F("=== Bikora V4.0 ESP32-C3 (BLE 5.0 + WiFi) | SN: "));
  if (cfg.modeAman) {
    char maskedSn[16];
    formatMaskedSerialHint(maskedSn, sizeof(maskedSn));
    Serial.print(maskedSn);
  } else {
    Serial.print(activeSerialPrefix());
  }
  Serial.println(cfg.wifiProvisioned ? F(" | Mode Produksi Aktif ===") : F(" | Mode Setup AP / BLE ==="));

  delay(5);
  bool keyOnAtBoot = readPhysicalKontakOn();
  physicalKeyLastRaw = keyOnAtBoot;
  physicalKeyStable = keyOnAtBoot;
  physicalKeyChangedMs = millis();
  if (keyOnAtBoot) {
    if (!cfg.modeAman) {
      physicalKeyOwnsKontak = true;
      actionKontakOnPhysicalFactory();
    } else {
      alarmTriggered = true;
      alarmTriggeredMs = millis();
      alarmLastBlinkMs = millis();
      alarmHornPulse = true;
      setRelay(PIN_RELAY_BEEP, true);
    }
  }

  calibrateStarterA0Baseline();
  cachedBatteryVolts = readBatteryVoltageV();
  bool starterAtBoot = (analogRead(PIN_STARTER_FISIK) < starterA0PressThreshold);
  physicalStarterLastRaw = starterAtBoot;
  physicalStarterStable = starterAtBoot;
  physicalStarterChangedMs = millis();
  lastStarterA0PollMs = millis();

  setupWebRoutes();
  startWifiServices();
  startBleService();

  pinMode(PIN_VIBRATION_SENSOR, INPUT_PULLDOWN);
  pinMode(PIN_RF_RECEIVER, INPUT);
  rfSwitch.setReceiveTolerance(RF_TOLERANCE_NORMAL);
  rfSwitch.enableReceive(digitalPinToInterrupt(PIN_RF_RECEIVER));

  // Tanda 1x beep pendek bahwa modul berhasil mendapat suplai daya & siap bekerja
  if (!keyOnAtBoot && !alarmTriggered) {
    forceBeepCount(1);
  }
}

void loop() {
  unsigned long now = millis();

  if (otaRebootPending) {
    updateBeepTimer(now);
    if ((long)(now - otaRebootAtMs) >= 0) {
      allRelaysOffSafe();
      delay(40);
      ESP.restart();
    } else {
      delay(2);
    }
    return;
  }

  if (sleepPending && (long)(now - sleepPendingAtMs) >= 0) {
    sleepPending = false;
    enterPowerSaveSleep();
    return;
  }

  if (wifiSwitchPending && (long)(now - wifiActionPendingAtMs) >= 0) {
    wifiSwitchPending = false;
    String targetSsid = pendingWifiSsid;
    String targetPass = pendingWifiPass;
    pendingWifiSsid = "";
    pendingWifiPass = "";
    applyProvisionedWifiCredentials(targetSsid, targetPass);
    return;
  }

  updateRf433Receiver(now);
  updateBleService(now);

  // Perbarui pembacaan voltase aki setiap 2 detik
  static unsigned long lastBattReadMs = 0;
  if (elapsedSince(now, lastBattReadMs) >= 2000UL) {
    lastBattReadMs = now;
    cachedBatteryVolts = readBatteryVoltageV();
  }

  if (!sleepModeActive) {
    updateWifiStation(millis());
    server.handleClient();
    if (udpDiscoveryRunning) {
      handleUdpDiscovery();
    }
    if (wsServerRunning) {
      webSocket.loop();
      updatePeriodicWsTelemetry(millis());
    }
    processSerialCommand();
    if (!inSetupApMode) {
      updateAutoStartRssi(millis());
    }
  } else {
    delay(2);
  }

  now = millis();
  updateTimersAndSafety(now);
  updatePhysicalInputsAndTamper(now);
  updateEepromDebounce(now);
}
