#pragma once
#include <Arduino.h>
#include <NimBLEDevice.h>
#include "config.h"
#include "crypto_auth.h"
#include "state_globals.h"
#include "car_storage.h"
#include "car_actions.h"

void sendBleRawText(const char* text, size_t len) {
  bool connected = false;
  portENTER_CRITICAL(&bleMux);
  connected = bleClientConnected;
  portEXIT_CRITICAL(&bleMux);
  if (!connected || !carBleStatusChar || !text || len == 0) return;
  carBleStatusChar->setValue((const uint8_t*)text, len);
  carBleStatusChar->notify();
}

void sendBleChallenge() {
  generateRandomNonceHex(bleClientNonce);
  char buf[140];
  int len = snprintf(buf, sizeof(buf), "{\"type\":\"challenge\",\"vehicleType\":\"" VEHICLE_TYPE "\",\"alg\":\"hmac-sha256\",\"nonce\":\"%s\"}", bleClientNonce);
  if (len > 0) sendBleRawText(buf, (size_t)len);
}

static bool bleDisconnectStopStarter = false;

class CarBleServerCallbacks : public NimBLEServerCallbacks {
  void onConnect(NimBLEServer* pServer, NimBLEConnInfo& connInfo) override {
    (void)pServer;
    portENTER_CRITICAL(&bleMux);
    bleClientConnected = true;
    bleClientAuthed = !REQUIRE_SERIAL_LOCK;
    bleConnHandle = connInfo.getConnHandle();
    bleClientNonce[0] = '\0';
    blePendingChallenge = true;
    bleDisconnectAutoLockArmed = false;
    bleDisconnectStopStarter = false;
    portEXIT_CRITICAL(&bleMux);
  }
  void onDisconnect(NimBLEServer* pServer, NimBLEConnInfo& connInfo, int reason) override {
    (void)pServer; (void)connInfo; (void)reason;
    portENTER_CRITICAL(&bleMux);
    bool wasAuthed = bleClientAuthed;
    bleClientConnected = false;
    bleClientAuthed = false;
    bleConnHandle = 0xFFFF;
    bleLastRssi = -127;
    bleClientNonce[0] = '\0';
    if (wasAuthed) {
      bleDisconnectAutoLockArmed = true;
      bleDisconnectStopStarter = true;
      bleDisconnectedAtMs = millis();
    }
    portEXIT_CRITICAL(&bleMux);
    NimBLEDevice::startAdvertising();
  }
};

class CarBleCmdCallbacks : public NimBLECharacteristicCallbacks {
  void onWrite(NimBLECharacteristic* pChar, NimBLEConnInfo& connInfo) override {
    (void)connInfo;
    std::string val = pChar->getValue();
    if (val.empty() || val.size() >= sizeof(blePendingCmd)) return;
    portENTER_CRITICAL(&bleMux);
    memcpy(blePendingCmd, val.data(), val.size());
    blePendingCmd[val.size()] = '\0';
    portEXIT_CRITICAL(&bleMux);
  }
};

void startBleService() {
  char bleName[24];
  snprintf(bleName, sizeof(bleName), "%s%04X", BLE_NAME_PREFIX, (unsigned int)(getDeviceChipId32() & 0xFFFFU));
  NimBLEDevice::init(bleName);
  NimBLEDevice::setPower(9);
  NimBLEDevice::setMTU(512);
  NimBLEDevice::setSecurityAuth(true, true, true); // Bonding + MITM + LE Secure Connections

  carBleServer = NimBLEDevice::createServer();
  carBleServer->setCallbacks(new CarBleServerCallbacks());

  NimBLEService* svc = carBleServer->createService(CAR_BLE_SERVICE_UUID);
  NimBLECharacteristic* cmdChar = svc->createCharacteristic(
    CAR_BLE_CMD_CHAR_UUID,
    NIMBLE_PROPERTY::WRITE | NIMBLE_PROPERTY::WRITE_NR | NIMBLE_PROPERTY::WRITE_ENC
  );
  cmdChar->setCallbacks(new CarBleCmdCallbacks());

  carBleStatusChar = svc->createCharacteristic(
    CAR_BLE_STATUS_CHAR_UUID,
    NIMBLE_PROPERTY::READ | NIMBLE_PROPERTY::READ_ENC | NIMBLE_PROPERTY::NOTIFY
  );
  svc->start();

  NimBLEAdvertising* adv = NimBLEDevice::getAdvertising();
  adv->addServiceUUID(CAR_BLE_SERVICE_UUID);
  adv->setName(bleName);
  adv->setMinInterval(160); // 100 ms (0.625 ms * 160) — koneksi cepat namun hemat aki mobil
  adv->setMaxInterval(320); // 200 ms (0.625 ms * 320)
  adv->start();

  Serial.print(F("[BLE 5.0] Aktif sebagai: "));
  Serial.println(bleName);
}

void updateBleService(unsigned long now) {
  bool needChallenge = false;
  bool needNotify = false;
  bool needStopStarter = false;
  char incoming[168] = {0};

  portENTER_CRITICAL(&bleMux);
  if (blePendingChallenge) { needChallenge = true; blePendingChallenge = false; }
  if (bleStatusNotifyPending) { needNotify = true; bleStatusNotifyPending = false; }
  if (bleDisconnectStopStarter) { needStopStarter = true; bleDisconnectStopStarter = false; }
  if (blePendingCmd[0] != '\0') {
    strncpy(incoming, blePendingCmd, sizeof(incoming) - 1);
    blePendingCmd[0] = '\0';
  }
  portEXIT_CRITICAL(&bleMux);

  if (needStopStarter && startState == START_CRANKING && manualCrankActive) {
    Serial.println(F("[BLE] Koneksi putus saat starter aktif -> hentikan starter segera."));
    aksiLepasStarter();
  }
  if (needChallenge) sendBleChallenge();

  if (incoming[0] != '\0') {
    String cmd(incoming);
    cmd.trim();
    if (isAuthLocked(now)) {
      const char* err = "{\"type\":\"error\",\"code\":\"RATE_LIMITED\"}";
      sendBleRawText(err, strlen(err));
    } else if (cmd.equalsIgnoreCase("challenge") || cmd.equalsIgnoreCase("hello")) {
      sendBleChallenge();
    } else if (cmd.startsWith("auth:") || cmd.startsWith("AUTH:")) {
      String token = cmd.substring(5);
      token.trim();
      char expectedHex[65];
      computeHmacSha256Hex(cfg.deviceSerial, bleClientNonce, expectedHex);
      if (bleClientNonce[0] != '\0' && token.length() == 64 && constantTimeEqualsHex(token.c_str(), expectedHex, 64)) {
        resetAuthFailures();
        bleClientAuthed = true;
        bleClientNonce[0] = '\0';
        needNotify = true;
      } else {
        recordAuthFailure(now);
        const char* err = "{\"type\":\"error\",\"code\":\"UNAUTHORIZED\"}";
        sendBleRawText(err, strlen(err));
      }
    } else if (bleClientAuthed) {
      eksekusiPerintah(cmd);
      needNotify = true;
    } else {
      recordAuthFailure(now);
      const char* err = "{\"type\":\"error\",\"code\":\"AUTH_REQUIRED\"}";
      sendBleRawText(err, strlen(err));
    }
  }

  if (needNotify && bleClientConnected && bleClientAuthed) {
    String st = buildStatusJson();
    sendBleRawText(st.c_str(), st.length());
  }

  bool discArmed = false;
  unsigned long discAt = 0;
  portENTER_CRITICAL(&bleMux);
  discArmed = bleDisconnectAutoLockArmed;
  discAt = bleDisconnectedAtMs;
  portEXIT_CRITICAL(&bleMux);

  if (discArmed) {
    if (bleClientConnected || !cfg.modeProximity || cfg.modeAman || kontakHidup || bengkelModeActive || WiFi.status() == WL_CONNECTED) {
      portENTER_CRITICAL(&bleMux);
      bleDisconnectAutoLockArmed = false;
      portEXIT_CRITICAL(&bleMux);
    } else if (elapsedSince(now, discAt) >= 5000UL) {
      portENTER_CRITICAL(&bleMux);
      bleDisconnectAutoLockArmed = false;
      portEXIT_CRITICAL(&bleMux);
      autoLockedByAway = true;
      setModeAman(true);
      aksiKunciPintu();
      Serial.println(F("[BLE PROX] BLE terputus 5 dtk -> Auto-Lock & Mode Aman Aktif!"));
    }
  }

  static unsigned long lastBleRssiMs = 0;
  static uint8_t nearTicks = 0, awayTicks = 0;
  if (!bleClientConnected || !bleClientAuthed || bleConnHandle == 0xFFFF || !cfg.modeProximity || kontakHidup || bengkelModeActive) {
    nearTicks = awayTicks = 0;
    return;
  }
  if (elapsedSince(now, lastBleRssiMs) >= 1000UL) {
    lastBleRssiMs = now;
    int8_t rssi = -127;
    if (ble_gap_conn_rssi(bleConnHandle, &rssi) == 0 && rssi < 0 && rssi > -120) {
      bleLastRssi = rssi;
      if (pintuTerkunci && rssi >= BLE_PROXIMITY_UNLOCK_RSSI) {
        awayTicks = 0;
        if (++nearTicks >= 2) {
          nearTicks = 0;
          autoLockedByAway = false;
          setModeAman(false);
          aksiBukaPintu();
        }
      } else if (!pintuTerkunci && rssi <= BLE_PROXIMITY_LOCK_RSSI) {
        nearTicks = 0;
        if (++awayTicks >= 3) {
          awayTicks = 0;
          autoLockedByAway = true;
          setModeAman(true);
          aksiKunciPintu();
        }
      } else {
        nearTicks = awayTicks = 0;
      }
    }
  }
}
