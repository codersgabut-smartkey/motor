#pragma once
#include <Arduino.h>
#include "config.h"
#include "crypto_auth.h"
#include "state_globals.h"
#include "car_storage.h"

// ============================================================================
// BUZZER (K6) & SEIN/HAZARD (K7) NON-BLOCKING ENGINE
// ============================================================================
void onCarBuzCutoffTimer() {
  digitalWrite(PIN_BUZZER, LOW);
  buzHardwareCutoffFired = true;
}

inline void disarmCarBuzCutoff() {
  buzCutoffTicker.detach();
  buzHardwareCutoffFired = false;
}

inline void armCarBuzCutoff(int durasiOn) {
  buzCutoffTicker.detach();
  buzHardwareCutoffFired = false;
  uint32_t safeMs = (durasiOn <= 0) ? 120U : (durasiOn > 500 ? 500U : (uint32_t)durasiOn);
  buzCutoffTicker.once_ms(safeMs, onCarBuzCutoffTimer);
}

void bip(int jumlah, int durasiOn = 120, int durasiOff = 180, bool force = false) {
  if (jumlah <= 0 || durasiOn <= 0) return;
  if ((!force && cfg.modeSilent) || alarmPintuAktif) return;
  sirineManualAktif = false;
  disarmCarBuzCutoff();
  buzSisaBip     = jumlah;
  buzOnMs        = (durasiOn > 500) ? 500 : durasiOn;
  buzOffMs       = (durasiOff < 0) ? 0 : durasiOff;
  buzSedangNyala = true;
  buzTimer       = millis();
  digitalWrite(PIN_BUZZER, HIGH);
  armCarBuzCutoff(buzOnMs);
}

void kedipSein(int jumlah) {
  if (hazardAktif || alarmPintuAktif) return;
  seinSisaKedip   = jumlah;
  seinSedangNyala = true;
  seinTimer       = millis();
  digitalWrite(PIN_SEIN, HIGH);
}

void updateBuzzer() {
  unsigned long now = millis();
  if (alarmPintuAktif) {
    disarmCarBuzCutoff();
    if (buzSedangNyala && elapsedSince(now, buzTimer) >= 250) {
      digitalWrite(PIN_BUZZER, LOW);
      buzSedangNyala = false;
      buzTimer = now;
    } else if (!buzSedangNyala && elapsedSince(now, buzTimer) >= 120) {
      digitalWrite(PIN_BUZZER, HIGH);
      buzSedangNyala = true;
      buzTimer = now;
    }
    return;
  }
  if (buzSisaBip <= 0) {
    if (sirineManualAktif) {
      if (buzHardwareCutoffFired || elapsedSince(now, sirineManualStartMs) >= SIRINE_MANUAL_MAX_MS) {
        disarmCarBuzCutoff();
        sirineManualAktif = false;
        buzSedangNyala = false;
        digitalWrite(PIN_BUZZER, LOW);
        broadcastStatusAll();
      }
      return;
    }
    if (buzSedangNyala || buzHardwareCutoffFired) {
      disarmCarBuzCutoff();
      buzSedangNyala = false;
    }
    digitalWrite(PIN_BUZZER, LOW);
    return;
  }
  if (buzSedangNyala && (buzHardwareCutoffFired || elapsedSince(now, buzTimer) >= (unsigned long)buzOnMs)) {
    disarmCarBuzCutoff();
    digitalWrite(PIN_BUZZER, LOW);
    buzSedangNyala = false;
    buzSisaBip--;
    buzTimer = now;
  } else if (!buzSedangNyala && buzSisaBip > 0 && elapsedSince(now, buzTimer) >= (unsigned long)buzOffMs) {
    buzSedangNyala = true;
    buzTimer = now;
    digitalWrite(PIN_BUZZER, HIGH);
    armCarBuzCutoff(buzOnMs);
  }
}

void updateSein() {
  unsigned long now = millis();
  if (hazardAktif || alarmPintuAktif) {
    unsigned long interval = alarmPintuAktif ? 260UL : 450UL;
    if (elapsedSince(now, seinTimer) >= interval) {
      seinSedangNyala = !seinSedangNyala;
      digitalWrite(PIN_SEIN, seinSedangNyala ? HIGH : LOW);
      seinTimer = now;
    }
    return;
  }
  if (seinSisaKedip <= 0) return;
  if (seinSedangNyala && elapsedSince(now, seinTimer) >= 240UL) {
    digitalWrite(PIN_SEIN, LOW);
    seinSedangNyala = false;
    seinSisaKedip--;
    seinTimer = now;
  } else if (!seinSedangNyala && seinSisaKedip > 0 && elapsedSince(now, seinTimer) >= 220UL) {
    digitalWrite(PIN_SEIN, HIGH);
    seinSedangNyala = true;
    seinTimer = now;
  }
}

// ============================================================================
// FORMAT STATUS JSON (SINKRON DENGAN BIKORA APP MULTI-MODUL)
// ============================================================================
String buildStatusJson() {
  String json;
  json.reserve(460);
  json += "{\"type\":\"status\",";
  json += "\"vehicleType\":\"" VEHICLE_TYPE "\",";
  json += "\"device\":\"" + String(DEVICE_NAME) + "\",";
  json += "\"firmware\":\"" FIRMWARE_VERSION "\",";
  json += "\"kontak\":"        + String(kontakHidup ? "true" : "false") + ",";
  json += "\"ac\":"            + String(acHidup ? "true" : "false") + ",";
  json += "\"mesin\":"         + String((mesinHidup || engineDetectedByVolt) ? "true" : "false") + ",";
  json += "\"terkunci\":"      + String(pintuTerkunci ? "true" : "false") + ",";
  json += "\"sein\":"          + String(hazardAktif ? "true" : "false") + ",";
  json += "\"mode_aman\":"     + String(cfg.modeAman ? "true" : "false") + ",";
  json += "\"immobilizer\":"   + String(cfg.modeAman ? "true" : "false") + ",";
  json += "\"silent\":"        + String(cfg.modeSilent ? "true" : "false") + ",";
  json += "\"proximity\":"     + String(cfg.modeProximity ? "true" : "false") + ",";
  json += "\"auto_lock_rem\":" + String(cfg.autoLockRem ? "true" : "false") + ",";
  json += "\"rf_aktif\":"      + String(cfg.remoteRFAktif ? "true" : "false") + ",";
  json += "\"alarm_pintu\":"   + String(alarmPintuAktif ? "true" : "false") + ",";
  json += "\"alarm_rem\":"     + String(alarmRemAktif ? "true" : "false") + ",";
  json += "\"handbrake\":"     + String(handbrakeStable ? "true" : "false") + ",";
  json += "\"battV\":"         + String(cachedBatteryVolts, 2) + ",";
  json += "\"tempC\":"         + String(cachedTempC, 1) + ",";
  json += "\"battLow\":"       + String(batteryLowActive ? "true" : "false") + ",";
  json += "\"battHigh\":"      + String(batteryOverchargeActive ? "true" : "false") + ",";
  json += "\"ble\":"           + String(bleClientConnected ? "true" : "false") + ",";
  json += "\"sta_terhubung\":" + String(WiFi.status() == WL_CONNECTED ? "true" : "false") + ",";
  json += "\"rssi\":"          + String(WiFi.status() == WL_CONNECTED ? WiFi.RSSI() : bleLastRssi);
  json += "}";
  return json;
}

void broadcastStatusAll() {
  String payload = buildStatusJson();
  for (uint8_t i = 0; i < WEBSOCKETS_SERVER_CLIENT_MAX; i++) {
    if (wsClientAuthed[i]) {
      webSocket.sendTXT(i, payload);
    }
  }
  portENTER_CRITICAL(&bleMux);
  bleStatusNotifyPending = true;
  portEXIT_CRITICAL(&bleMux);
}

// ============================================================================
// AKSI KONTROL MOBIL (K1..K7 FULL RELAY)
// ============================================================================
void setModeAman(bool aktif) {
  cfg.modeAman = aktif;
  saveConfig();
}

void mulaiPulsaPintu(uint8_t pin) {
  digitalWrite(PIN_BUKA, LOW);
  digitalWrite(PIN_KUNCI, LOW);
  digitalWrite(pin, HIGH);
  pinPulsaAktif = pin;
  pulsaTimer    = millis();
}

void updatePulsaPintu() {
  if (pinPulsaAktif != 255 && elapsedSince(millis(), pulsaTimer) >= PULSA_PINTU_MS) {
    digitalWrite(pinPulsaAktif, LOW);
    pinPulsaAktif = 255;
  }
}

void aksiKunciPintu() {
  pintuTerkunci      = true;
  siapBukaProximity  = true;
  siapKunciProximity = false;
  mulaiPulsaPintu(PIN_KUNCI);
  bip(1, 180, 0);
  kedipSein(1);
  broadcastStatusAll();
}

void aksiBukaPintu() {
  pintuTerkunci      = false;
  siapKunciProximity = true;
  siapBukaProximity  = false;
  alarmPintuAktif    = false;
  alarmRemAktif      = false;
  alarmRemBunyi      = false;
  sirineManualAktif  = false;
  disarmCarBuzCutoff();
  digitalWrite(PIN_BUZZER, LOW);
  if (!hazardAktif) digitalWrite(PIN_SEIN, LOW);
  mulaiPulsaPintu(PIN_BUKA);
  bip(2, 120, 180);
  kedipSein(2);
  broadcastStatusAll();
}

void aksiAcOn() {
  if (cfg.modeAman) return;
  acHidup         = true;
  alarmRemAktif   = false;
  alarmRemBunyi   = false;
  countPushNonRem = 1;
  digitalWrite(PIN_AC, HIGH);
  bip(1, 150, 0);
  broadcastStatusAll();
}

void aksiAcOff() {
  acHidup         = false;
  countPushNonRem = 0;
  digitalWrite(PIN_AC, LOW);
  bip(1, 150, 0);
  broadcastStatusAll();
}

void aksiKontakOn() {
  if (cfg.modeAman) return;
  kontakHidup     = true;
  acHidup         = true;
  countPushNonRem = 2;
  alarmRemAktif   = false;
  alarmRemBunyi   = false;
  siapAlarmRem    = true;
  digitalWrite(PIN_KONTAK, HIGH);
  digitalWrite(PIN_AC, HIGH);
  bip(2, 120, 180);
  broadcastStatusAll();
}

static unsigned long crankTimestamps[STARTER_COOLDOWN_MAX_CRANKS] = {0};
static uint8_t       crankTimestampCount = 0;
static unsigned long starterCooldownUntilMs = 0;

bool canSafelyCrankEngine(unsigned long now) {
  if (cfg.modeAman || startState != START_IDLE || mesinHidup || engineDetectedByVolt) {
    return false;
  }
  if (readBatteryVoltageV() >= BATTERY_ENGINE_RUNNING_V) {
    engineDetectedByVolt = true;
    Serial.println(F("[STARTER] Ditolak: Mesin terdeteksi sudah hidup (>=13.4V)!"));
    return false;
  }
  if (starterCooldownUntilMs != 0 && (long)(now - starterCooldownUntilMs) < 0) {
    Serial.println(F("[STARTER] Ditolak: Dinamo starter dalam masa jeda pendinginan 5 dtk."));
    return false;
  }
  // Hitung jumlah crank dalam 20 detik terakhir
  uint8_t recent = 0;
  for (uint8_t i = 0; i < crankTimestampCount; i++) {
    if (elapsedSince(now, crankTimestamps[i]) <= STARTER_COOLDOWN_WINDOW_MS) {
      crankTimestamps[recent++] = crankTimestamps[i];
    }
  }
  crankTimestampCount = recent;
  if (crankTimestampCount >= STARTER_COOLDOWN_MAX_CRANKS) {
    starterCooldownUntilMs = now + STARTER_COOLDOWN_LOCK_MS;
    crankTimestampCount = 0;
    Serial.println(F("[STARTER] Batas 3x crank/20dtk tercapai -> jeda pendinginan 5 dtk!"));
    return false;
  }
  crankTimestamps[crankTimestampCount++] = now;
  return true;
}

void aksiStartMesin() {
  unsigned long now = millis();
  if (!canSafelyCrankEngine(now)) {
    broadcastStatusAll();
    return;
  }
  kontakHidup   = true;
  acHidup       = false;
  mesinHidup    = true;
  countPushRem  = 1;
  alarmRemAktif = false;
  alarmRemBunyi = false;
  siapAlarmRem  = true;

  digitalWrite(PIN_KONTAK, HIGH);
  digitalWrite(PIN_AC, LOW);
  bip(2, 120, 180);
  kedipSein(2);

  startState = START_WAIT_ECU;
  startTimer = now;
  broadcastStatusAll();
}

void updateStartMesin() {
  if (startState == START_IDLE) return;
  unsigned long now = millis();

  if (startState == START_WAIT_ECU && elapsedSince(now, startTimer) >= cfg.durasiEcuMs) {
    digitalWrite(PIN_AC, LOW);
    acHidup = false;
    digitalWrite(PIN_STARTER, HIGH);
    startState = START_CRANKING;
    startTimer = now;
    broadcastStatusAll();
  } else if (startState == START_CRANKING) {
    unsigned long crankElapsed = elapsedSince(now, startTimer);
    bool engineFiredEarly = false;
    if (crankElapsed >= SMART_CRANK_MIN_MS) {
      float liveV = readBatteryVoltageV();
      if (liveV >= BATTERY_ENGINE_RUNNING_V) {
        cachedBatteryVolts = liveV;
        engineDetectedByVolt = true;
        engineFiredEarly = true;
        Serial.println(F("[STARTER] Mesin terdeteksi hidup (>=13.4V) -> cut-off starter otomatis!"));
      }
    }
    if (engineFiredEarly || crankElapsed >= cfg.durasiCrankMs) {
      digitalWrite(PIN_STARTER, LOW);
      startState = START_WAIT_AC;
      startTimer = now;
      broadcastStatusAll();
    }
  } else if (startState == START_WAIT_AC && elapsedSince(now, startTimer) >= DURASI_AC_JEDA_MS) {
    digitalWrite(PIN_AC, HIGH);
    acHidup = true;
    startState = START_IDLE;
    broadcastStatusAll();
  }
}

void aksiCrankSaja() {
  unsigned long now = millis();
  if (!canSafelyCrankEngine(now)) {
    broadcastStatusAll();
    return;
  }
  kontakHidup = true;
  acHidup     = false;
  mesinHidup  = true;
  digitalWrite(PIN_KONTAK, HIGH);
  digitalWrite(PIN_AC, LOW);
  digitalWrite(PIN_STARTER, HIGH);
  startState = START_CRANKING;
  startTimer = now;
  broadcastStatusAll();
}

void aksiMatikanMesin(bool autoUnlockPintu) {
  bool sebelumnyaHidup = mesinHidup;
  startState           = START_IDLE;
  kontakHidup          = false;
  acHidup              = false;
  mesinHidup           = false;
  engineDetectedByVolt = false;
  countPushNonRem      = 0;
  countPushRem         = 0;
  countInjakRem        = 0;

  digitalWrite(PIN_KONTAK, LOW);
  digitalWrite(PIN_AC, LOW);
  digitalWrite(PIN_STARTER, LOW);
  bip(1, 200, 0);

  if (sebelumnyaHidup && autoUnlockPintu) {
    aksiBukaPintu();
  } else {
    broadcastStatusAll();
  }
}

void eksekusiPerintah(String cmd) {
  cmd.trim();
  if (cmd.equalsIgnoreCase("sistem/status")) {
    broadcastStatusAll();
    return;
  }

  static unsigned long lastCarCmdMs = 0UL;
  unsigned long now = millis();
  bool isSafetyCmd = cmd.equalsIgnoreCase("mesin/stop") ||
                     cmd.equalsIgnoreCase("kontak/off") ||
                     cmd.equalsIgnoreCase("starter/lepas") ||
                     cmd.equalsIgnoreCase("keamanan/aman") ||
                     cmd.equalsIgnoreCase("pencarian/sirine/off");
  if (!isSafetyCmd && lastCarCmdMs != 0UL && (unsigned long)(now - lastCarCmdMs) < 350UL) {
    broadcastStatusAll(); // Cooldown senyap (tanpa beep error/tabrakan relay)
    return;
  }
  if (!isSafetyCmd && startState != START_IDLE) {
    broadcastStatusAll(); // Transisi starter sedang aktif (senyap tanpa beep error)
    return;
  }
  lastCarCmdMs = now;

  if      (cmd.equalsIgnoreCase("pintu/kunci"))             { aksiKunciPintu(); }
  else if (cmd.equalsIgnoreCase("pintu/buka"))              { aksiBukaPintu(); }
  else if (cmd.equalsIgnoreCase("mesin/start"))             { aksiStartMesin(); }
  else if (cmd.equalsIgnoreCase("mesin/stop"))              { aksiMatikanMesin(false); }
  else if (cmd.equalsIgnoreCase("starter/tekan"))           { aksiCrankSaja(); }
  else if (cmd.equalsIgnoreCase("starter/lepas"))           { digitalWrite(PIN_STARTER, LOW); if (startState == START_CRANKING) { startState = START_IDLE; } broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("kontak/on"))               { aksiKontakOn(); }
  else if (cmd.equalsIgnoreCase("kontak/off"))              { aksiMatikanMesin(false); }
  else if (cmd.equalsIgnoreCase("ac/on"))                   { aksiAcOn(); }
  else if (cmd.equalsIgnoreCase("ac/off"))                  { aksiAcOff(); }
  else if (cmd.equalsIgnoreCase("lampu/sein/on"))           { hazardAktif = true; seinTimer = millis(); digitalWrite(PIN_SEIN, HIGH); seinSedangNyala = true; broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("lampu/sein/off"))          { hazardAktif = false; seinSisaKedip = 0; digitalWrite(PIN_SEIN, LOW); seinSedangNyala = false; broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("lampu/hazard"))            { hazardAktif = !hazardAktif; seinTimer = millis(); digitalWrite(PIN_SEIN, hazardAktif ? HIGH : LOW); seinSedangNyala = hazardAktif; broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("keamanan/aman"))           { setModeAman(true); aksiKunciPintu(); }
  else if (cmd.equalsIgnoreCase("keamanan/normal"))         { setModeAman(false); aksiBukaPintu(); }
  else if (cmd.equalsIgnoreCase("pencarian/sirine/on"))     { disarmCarBuzCutoff(); buzSisaBip = 0; buzSedangNyala = false; sirineManualAktif = true; sirineManualStartMs = millis(); digitalWrite(PIN_BUZZER, HIGH); buzCutoffTicker.once_ms(SIRINE_MANUAL_MAX_MS, onCarBuzCutoffTimer); kedipSein(3); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("pencarian/sirine/off"))    { disarmCarBuzCutoff(); sirineManualAktif = false; digitalWrite(PIN_BUZZER, LOW); buzSisaBip = 0; buzSedangNyala = false; alarmPintuAktif = false; alarmRemAktif = false; alarmRemBunyi = false; if (!hazardAktif) digitalWrite(PIN_SEIN, LOW); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/alarm_rem/on"))      { alarmRemAktif = true; broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/alarm_rem/off"))     { alarmRemAktif = false; alarmRemBunyi = false; siapAlarmRem = true; buzSisaBip = 0; broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/senyap/on"))         { cfg.modeSilent = true; saveConfig(); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/senyap/off"))        { cfg.modeSilent = false; saveConfig(); bip(1, 120, 0, true); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/kunci_otomatis/on")) { cfg.autoLockRem = true; saveConfig(); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/kunci_otomatis/off")){ cfg.autoLockRem = false; saveConfig(); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/remote_rf/on"))      { cfg.remoteRFAktif = true; saveConfig(); bip(2); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/remote_rf/off"))     { cfg.remoteRFAktif = false; saveConfig(); bip(1); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/proximity/on"))      { cfg.modeProximity = true; saveConfig(); bip(2); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/proximity/off"))     { cfg.modeProximity = false; saveConfig(); bip(1); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/proximity/dekat"))   { cfg.rssiBuka = -60; cfg.rssiKunci = -68; saveConfig(); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("fitur/proximity/jauh"))    { cfg.rssiBuka = -65; cfg.rssiKunci = -78; saveConfig(); broadcastStatusAll(); }
  else if (cmd.equalsIgnoreCase("remote_rf/rekam/kunci"))   { rfLearnSlot = RF_LEARN_KUNCI; rfLearnStartMs = millis(); bip(1, 120, 0, true); }
  else if (cmd.equalsIgnoreCase("remote_rf/rekam/buka"))    { rfLearnSlot = RF_LEARN_BUKA;  rfLearnStartMs = millis(); bip(1, 120, 0, true); }
  else if (cmd.equalsIgnoreCase("remote_rf/rekam/mesin"))   { rfLearnSlot = RF_LEARN_MESIN; rfLearnStartMs = millis(); bip(1, 120, 0, true); }
  else if (cmd.equalsIgnoreCase("remote_rf/rekam/aman"))    { rfLearnSlot = RF_LEARN_AMAN;  rfLearnStartMs = millis(); bip(1, 120, 0, true); }
}
