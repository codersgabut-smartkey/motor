#pragma once

// ============================================================================
// BLE 5.0 GATT SERVER (NimBLE-Arduino) — KONEKSI KEYLESS TANPA HOTSPOT HP
// Menggunakan Challenge-Response HMAC-SHA256 yang sama persis dengan WebSocket
// ============================================================================

#include <NimBLEDevice.h>

static NimBLEServer*         bikoraBleServer      = nullptr;
static NimBLECharacteristic* bikoraBleStatusChar  = nullptr;
static String                blePendingCmdQueue   = "";
static bool                  blePendingChallenge  = false;
static portMUX_TYPE          bleMux               = portMUX_INITIALIZER_UNLOCKED;

void notifyBleStatus();

class BikoraBleServerCallbacks : public NimBLEServerCallbacks {
  void onConnect(NimBLEServer* pServer, NimBLEConnInfo& connInfo) override {
    (void)pServer;
    (void)connInfo;
    portENTER_CRITICAL(&bleMux);
    bleClientConnected = true;
    bleClientAuthed = !REQUIRE_SERIAL_LOCK;
    bleClientNonce[0] = '\0';
    blePendingChallenge = true;
    portEXIT_CRITICAL(&bleMux);
    bleLastConnectedMs = millis();
  }

  void onDisconnect(NimBLEServer* pServer, NimBLEConnInfo& connInfo, int reason) override {
    (void)pServer;
    (void)connInfo;
    (void)reason;
    portENTER_CRITICAL(&bleMux);
    bleClientConnected = false;
    bleClientAuthed = false;
    bleClientNonce[0] = '\0';
    blePendingChallenge = false;
    portEXIT_CRITICAL(&bleMux);
    NimBLEDevice::startAdvertising();
  }
};

class BikoraBleCmdCallbacks : public NimBLECharacteristicCallbacks {
  void onWrite(NimBLECharacteristic* pCharacteristic, NimBLEConnInfo& connInfo) override {
    (void)connInfo;
    std::string val = pCharacteristic->getValue();
    if (val.empty() || val.size() > 160) return;
    portENTER_CRITICAL(&bleMux);
    blePendingCmdQueue = String(val.c_str());
    portEXIT_CRITICAL(&bleMux);
  }
};

void sendBleRawText(const char* text, size_t len) {
  if (!bleClientConnected || bikoraBleStatusChar == nullptr || text == nullptr || len == 0) return;
  bikoraBleStatusChar->setValue(reinterpret_cast<const uint8_t*>(text), len);
  bikoraBleStatusChar->notify();
}

void sendBleChallenge() {
  if (!bleClientConnected) return;
  generateRandomNonceHex(bleClientNonce);
  char challengeBuf[112];
  int len = snprintf(
    challengeBuf,
    sizeof(challengeBuf),
    "{\"type\":\"challenge\",\"alg\":\"hmac-sha256\",\"nonce\":\"%s\"}",
    bleClientNonce
  );
  if (len > 0 && len < (int)sizeof(challengeBuf)) {
    sendBleRawText(challengeBuf, (size_t)len);
  }
}

void notifyBleStatus() {
  if (!bleClientConnected || !bleClientAuthed) return;
  static char bleStatusBuf[520];
  size_t len = formatWsStatusJson(bleStatusBuf, sizeof(bleStatusBuf), nullptr);
  if (len > 0) {
    sendBleRawText(bleStatusBuf, len);
  }
}

void startBleService() {
  char bleName[24];
  snprintf(bleName, sizeof(bleName), "%s%04X", BLE_NAME_PREFIX, (unsigned int)(getDeviceChipId32() & 0xFFFFU));
  NimBLEDevice::init(bleName);
  NimBLEDevice::setPower(9); // +9 dBm (NimBLE v2.x dBm) untuk jangkauan kuat menembus bodi motor
  NimBLEDevice::setMTU(247);

  bikoraBleServer = NimBLEDevice::createServer();
  bikoraBleServer->setCallbacks(new BikoraBleServerCallbacks());

  NimBLEService* service = bikoraBleServer->createService(BIKORA_BLE_SERVICE_UUID);
  NimBLECharacteristic* cmdChar = service->createCharacteristic(
    BIKORA_BLE_CMD_CHAR_UUID,
    NIMBLE_PROPERTY::WRITE | NIMBLE_PROPERTY::WRITE_NR
  );
  cmdChar->setCallbacks(new BikoraBleCmdCallbacks());

  bikoraBleStatusChar = service->createCharacteristic(
    BIKORA_BLE_STATUS_CHAR_UUID,
    NIMBLE_PROPERTY::READ | NIMBLE_PROPERTY::NOTIFY
  );

  service->start();
  NimBLEAdvertising* adv = NimBLEDevice::getAdvertising();
  adv->addServiceUUID(BIKORA_BLE_SERVICE_UUID);
  adv->setName(bleName);
  adv->start();

  Serial.print(F("[BLE] BLE 5.0 aktif & mengiklankan diri sebagai: "));
  Serial.println(bleName);
}

void processBleCommand(String cmd, unsigned long now) {
  if (isAuthLocked(now)) {
    const char* err = "{\"type\":\"error\",\"code\":\"RATE_LIMITED\",\"message\":\"Tunggu 20 detik.\"}";
    sendBleRawText(err, strlen(err));
    return;
  }

  cmd.trim();
  if (startsWithIgnoreCase(cmd, "challenge") || startsWithIgnoreCase(cmd, "hello")) {
    sendBleChallenge();
    return;
  }

  const char* serialActive = activeSerialPrefix();
  if (startsWithIgnoreCase(cmd, "auth:")) {
    String token = cmd.substring(5);
    token.trim();
    if (!REQUIRE_SERIAL_LOCK || strlen(serialActive) == 0) {
      resetAuthFailures();
      bleClientAuthed = true;
      notifyBleStatus();
      return;
    }
    char expectedHex[65];
    computeHmacSha256HexUpperKey(serialActive, bleClientNonce, expectedHex);
    if (bleClientNonce[0] != '\0' &&
        token.length() == 64 &&
        constantTimeEqualsIgnoreCaseHex(token.c_str(), expectedHex, 64)) {
      resetAuthFailures();
      bleClientAuthed = true;
      bleClientNonce[0] = '\0';
      lastConnectedActivityMs = now;
      notifyBleStatus();
      return;
    }
    recordAuthFailure(now);
    bleClientAuthed = false;
    const char* err = "{\"type\":\"error\",\"code\":\"UNAUTHORIZED\",\"message\":\"Verifikasi BLE gagal.\"}";
    sendBleRawText(err, strlen(err));
    return;
  }

  if (!bleClientAuthed) {
    recordAuthFailure(now);
    const char* err = "{\"type\":\"error\",\"code\":\"UNAUTHORIZED\",\"message\":\"Autentikasi BLE diperlukan.\"}";
    sendBleRawText(err, strlen(err));
    return;
  }

  // Sesi BLE sudah terautentikasi HMAC -> eksekusi perintah dengan prefix Serial internal
  String authedCmd = (REQUIRE_SERIAL_LOCK && strlen(serialActive) > 0)
    ? (String(serialActive) + ":" + cmd)
    : cmd;
  executeModuleCommandToken(authedCmd, 255, false);
  notifyBleStatus();
}

void updateBleService(unsigned long now) {
  bool needChallenge = false;
  String incoming = "";
  portENTER_CRITICAL(&bleMux);
  if (blePendingChallenge) {
    needChallenge = true;
    blePendingChallenge = false;
  }
  if (blePendingCmdQueue.length() > 0) {
    incoming = blePendingCmdQueue;
    blePendingCmdQueue = "";
  }
  portEXIT_CRITICAL(&bleMux);

  if (needChallenge) {
    sendBleChallenge();
  }
  if (incoming.length() > 0) {
    processBleCommand(incoming, now);
  }
}
