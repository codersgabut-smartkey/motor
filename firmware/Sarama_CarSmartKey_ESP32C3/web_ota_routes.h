#pragma once
#include <Arduino.h>
#include <Update.h>
#include "config.h"
#include "state_globals.h"
#include "car_storage.h"
#include "car_actions.h"

void kirimHttpStatus() {
  String payload = buildStatusJson();
  server.sendHeader("Connection", "close");
  server.send(200, "application/json", payload);
}

static bool otaMarkerVerified = false;
static char otaScanTail[40]   = {0};

inline bool checkCarHttpAllowed(bool blockInSetupAp = true) {
  unsigned long now = millis();
  if (isAuthLocked(now)) {
    server.sendHeader("Connection", "close");
    server.send(429, "text/plain", "Terlalu banyak percobaan gagal. Tunggu 20 detik.");
    return false;
  }
  if (blockInSetupAp && inSetupApMode) {
    server.sendHeader("Connection", "close");
    server.send(409, "text/plain", "Modul dalam Mode Setup AP. Selesaikan pengaturan hotspot terlebih dahulu.");
    return false;
  }
  return true;
}

void handleSetupPage() {
  if (!inSetupApMode && REQUIRE_SERIAL_LOCK) {
    server.sendHeader("Connection", "close");
    server.send(403, "text/plain", "Halaman setup hanya dapat diakses saat Mode Setup AP.");
    return;
  }
  String html = F("<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'><title>Setup Autora Pro</title></head><body style='font-family:sans-serif;max-width:420px;margin:20px auto;padding:0 16px'>");
  html += F("<h2>Pengaturan Hotspot & Serial Mobil</h2><form method='POST' action='/setup/save'>");
  html += F("Serial Perangkat (kosongkan jika tidak diubah):<br><input name='serial' placeholder='CAR...' style='width:100%;padding:8px'><br><br>");
  html += "SSID Hotspot HP:<br><input name='ssid' value='" + String(cfg.ssid) + "' style='width:100%;padding:8px'><br><br>";
  html += F("Password Hotspot:<br><input name='pass' type='password' placeholder='Masukkan password hotspot' style='width:100%;padding:8px'><br><br>");
  html += F("<button type='submit' style='padding:10px 18px'>Simpan & Restart</button></form></body></html>");
  server.send(200, "text/html", html);
}

void handleSetupSave() {
  if (!inSetupApMode && REQUIRE_SERIAL_LOCK) {
    server.send(403, "text/plain", "Hanya dapat diubah saat Mode Setup AP.");
    return;
  }
  if (server.hasArg("ssid")) {
    strncpy(cfg.ssid, server.arg("ssid").c_str(), sizeof(cfg.ssid) - 1);
    cfg.ssid[sizeof(cfg.ssid) - 1] = '\0';
    cfg.wifiProvisioned = (strlen(cfg.ssid) > 0);
  }
  if (server.hasArg("pass") && server.arg("pass").length() > 0) {
    strncpy(cfg.pass, server.arg("pass").c_str(), sizeof(cfg.pass) - 1);
    cfg.pass[sizeof(cfg.pass) - 1] = '\0';
  }
  if (server.hasArg("serial") && server.arg("serial").length() >= 8) {
    strncpy(cfg.deviceSerial, server.arg("serial").c_str(), sizeof(cfg.deviceSerial) - 1);
    cfg.deviceSerial[sizeof(cfg.deviceSerial) - 1] = '\0';
  }
  saveConfig();
  flushConfigNow();
  bip(2, 120, 120, true);
  kedipSein(2);
  server.send(200, "text/plain", "Konfigurasi tersimpan! Modul akan restart...");
  otaRebootPending = true;
  otaRebootAtMs = millis() + 800UL;
}

void daftarkanRoutes() {
  String base = "/" + String(cfg.deviceSerial);

  server.on("/", HTTP_GET, handleSetupPage);
  server.on("/setup/save", HTTP_POST, handleSetupSave);
  server.on("/setup/info", HTTP_GET, []() {
    String j = "{\"device\":\"" + String(DEVICE_NAME) + "\",\"vehicleType\":\"" VEHICLE_TYPE "\",\"firmware\":\"" FIRMWARE_VERSION "\",\"setupMode\":" + String(inSetupApMode ? "true" : "false") + "}";
    server.send(200, "application/json", j);
  });

  server.on(base + "/sistem/status",         HTTP_GET, []() { if (!checkCarHttpAllowed(false)) return; kirimHttpStatus(); });
  server.on(base + "/pintu/kunci",           HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("pintu/kunci"); kirimHttpStatus(); });
  server.on(base + "/pintu/buka",            HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("pintu/buka"); kirimHttpStatus(); });
  server.on(base + "/mesin/start",           HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("mesin/start"); kirimHttpStatus(); });
  server.on(base + "/mesin/stop",            HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("mesin/stop"); kirimHttpStatus(); });
  server.on(base + "/starter/tekan",         HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("starter/tekan"); kirimHttpStatus(); });
  server.on(base + "/kontak/on",             HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("kontak/on"); kirimHttpStatus(); });
  server.on(base + "/kontak/off",            HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("kontak/off"); kirimHttpStatus(); });
  server.on(base + "/ac/on",                 HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("ac/on"); kirimHttpStatus(); });
  server.on(base + "/ac/off",                HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("ac/off"); kirimHttpStatus(); });
  server.on(base + "/lampu/sein/on",         HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("lampu/sein/on"); kirimHttpStatus(); });
  server.on(base + "/lampu/sein/off",        HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("lampu/sein/off"); kirimHttpStatus(); });
  server.on(base + "/lampu/hazard",          HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("lampu/hazard"); kirimHttpStatus(); });
  server.on(base + "/keamanan/aman",         HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("keamanan/aman"); kirimHttpStatus(); });
  server.on(base + "/keamanan/normal",       HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("keamanan/normal"); kirimHttpStatus(); });
  server.on(base + "/pencarian/sirine/on",   HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("pencarian/sirine/on"); kirimHttpStatus(); });
  server.on(base + "/pencarian/sirine/off",  HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("pencarian/sirine/off"); kirimHttpStatus(); });
  server.on(base + "/fitur/alarm_rem/on",    HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/alarm_rem/on"); kirimHttpStatus(); });
  server.on(base + "/fitur/alarm_rem/off",   HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/alarm_rem/off"); kirimHttpStatus(); });
  server.on(base + "/fitur/senyap/on",       HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/senyap/on"); kirimHttpStatus(); });
  server.on(base + "/fitur/senyap/off",      HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/senyap/off"); kirimHttpStatus(); });
  server.on(base + "/fitur/kunci_otomatis/on",  HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/kunci_otomatis/on"); kirimHttpStatus(); });
  server.on(base + "/fitur/kunci_otomatis/off", HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/kunci_otomatis/off"); kirimHttpStatus(); });
  server.on(base + "/fitur/remote_rf/on",    HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/remote_rf/on"); kirimHttpStatus(); });
  server.on(base + "/fitur/remote_rf/off",   HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/remote_rf/off"); kirimHttpStatus(); });
  server.on(base + "/fitur/proximity/on",    HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/proximity/on"); kirimHttpStatus(); });
  server.on(base + "/fitur/proximity/off",   HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/proximity/off"); kirimHttpStatus(); });
  server.on(base + "/fitur/proximity/dekat", HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/proximity/dekat"); kirimHttpStatus(); });
  server.on(base + "/fitur/proximity/jauh",  HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("fitur/proximity/jauh"); kirimHttpStatus(); });
  server.on(base + "/remote_rf/rekam/kunci", HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("remote_rf/rekam/kunci"); kirimHttpStatus(); });
  server.on(base + "/remote_rf/rekam/buka",  HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("remote_rf/rekam/buka"); kirimHttpStatus(); });
  server.on(base + "/remote_rf/rekam/mesin", HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("remote_rf/rekam/mesin"); kirimHttpStatus(); });
  server.on(base + "/remote_rf/rekam/aman",  HTTP_GET, []() { if (!checkCarHttpAllowed()) return; eksekusiPerintah("remote_rf/rekam/aman"); kirimHttpStatus(); });

  server.on(base + "/ota", HTTP_POST, []() {
    server.sendHeader("Connection", "close");
    if (Update.hasError() || !otaMarkerVerified) {
      Update.abort();
      server.send(400, "application/json", "{\"ok\":false,\"message\":\"Update OTA ditolak (binary tidak valid atau gagal)\"}");
    } else {
      bip(3, 120, 120, true);
      server.send(200, "application/json", "{\"ok\":true,\"message\":\"OTA berhasil, restart...\"}");
      otaRebootPending = true;
      otaRebootAtMs = millis() + 800UL;
    }
  }, []() {
    HTTPUpload& upload = server.upload();
    const size_t markerLen = strlen(OTA_MAGIC_MARKER);
    if (upload.status == UPLOAD_FILE_START) {
      otaMarkerVerified = false;
      otaScanTail[0] = '\0';
      if (inSetupApMode || cfg.modeAman || mesinHidup || kontakHidup) return;
      mySwitch.disableReceive();
      Update.begin(UPDATE_SIZE_UNKNOWN, U_FLASH);
    } else if (upload.status == UPLOAD_FILE_WRITE) {
      if (!Update.hasError() && Update.isRunning()) {
        if (!otaMarkerVerified) {
          // Pindai marker OTA_MAGIC_MARKER lintas batas chunk agar tidak bisa diflash firmware asing
          size_t tailLen = strlen(otaScanTail);
          for (size_t i = 0; i < upload.currentSize; i++) {
            char c = (char)upload.buf[i];
            if (tailLen < sizeof(otaScanTail) - 1) {
              otaScanTail[tailLen++] = c;
              otaScanTail[tailLen] = '\0';
            } else {
              memmove(otaScanTail, otaScanTail + 1, sizeof(otaScanTail) - 2);
              otaScanTail[sizeof(otaScanTail) - 2] = c;
              otaScanTail[sizeof(otaScanTail) - 1] = '\0';
            }
            if (tailLen >= markerLen && memcmp(otaScanTail + tailLen - markerLen, OTA_MAGIC_MARKER, markerLen) == 0) {
              otaMarkerVerified = true;
              break;
            }
          }
        }
        Update.write(upload.buf, upload.currentSize);
      }
    } else if (upload.status == UPLOAD_FILE_END) {
      if (otaMarkerVerified) {
        Update.end(true);
      } else {
        Update.abort();
      }
    }
  });
}
