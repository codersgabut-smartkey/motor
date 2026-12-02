#pragma once

// ============================================================================
// HTTP REST API, UPDATE FIRMWARE OTA & HALAMAN PAIRING REMOTE RF
// ============================================================================

String jsonEscapeSimple(const String& src);

void sendStatusResponse() {
  lastConnectedActivityMs = millis();
  String titleVal = alarmTriggered ? String(F("2")) : buildStatusCode5Bit();
  String html;
  html.reserve(112);
  html += F("<!DOCTYPE html><html><head><title>");
  html += titleVal;
  html += F("</title></head><body><p>");
  html += titleVal;
  html += F("</p></body></html>");
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("text/html"), html);
  updateBeepTimer(millis());
}

void handleHandshake() {
  if (!checkHttpAuthAllowed()) return;
  lastConnectedActivityMs = millis();
  String json = buildHandshakeJson();
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("application/json"), json);
}

inline bool rejectIfInSetupApMode() {
  if (!inSetupApMode) return false;
  server.sendHeader(F("Connection"), F("close"));
  server.send(409, F("text/plain"), F("Modul sedang dalam Mode Setup WiFi (192.168.4.1). Atur Hotspot terlebih dahulu."));
  return true;
}

void handleStatus()         { if (!checkHttpAuthAllowed()) return; sendStatusResponse(); }
void handleKontakOn()       { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionKontakOn();       sendStatusResponse(); }
void handleKontakOff()      { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionKontakOff();      sendStatusResponse(); }
void handleLangsungHidup()  { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionLangsungHidup();  sendStatusResponse(); }
void handleModeAman()       { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionModeAman();       sendStatusResponse(); }
void handleModeNormal()     { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionModeNormal();     sendStatusResponse(); }
void handleBukaJok()        { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionBukaJok();        sendStatusResponse(); }
void handleStarterPress()   { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionStarterPress();   sendStatusResponse(); }
void handleStarterRelease() { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionStarterRelease(); sendStatusResponse(); }
void handleAutoStartOn()    { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionAutoStartOn();    sendStatusResponse(); }
void handleAutoStartOff()   { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionAutoStartOff();   sendStatusResponse(); }
void handleModeBunyi()      { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionModeBunyi();      sendStatusResponse(); }
void handleModeSenyap()     { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionModeSenyap();     sendStatusResponse(); }
void handleRemotOn()        { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionRemotOn();        sendStatusResponse(); }
void handleRemotOff()       { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionRemotOff();       sendStatusResponse(); }
void handleGetarOn()        { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionGetarOn();        sendStatusResponse(); }
void handleGetarOff()       { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionGetarOff();       sendStatusResponse(); }
void handleJarakPlus()      { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionJarakPlus();      sendStatusResponse(); }
void handleJarakMin()       { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionJarakMin();       sendStatusResponse(); }
void handleCariMotor()      { if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return; actionCariMotor();      sendStatusResponse(); }

void handleSleep() {
  if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return;
  if (kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(409, F("application/json"), F("{\"ok\":false,\"message\":\"Matikan kontak dan mesin motor terlebih dahulu sebelum masuk Mode Hemat Daya.\"}"));
    return;
  }
  if (cfg.rfNormal == 0) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(409, F("application/json"), F("{\"ok\":false,\"message\":\"Remote RF belum terpasang — Mode Hemat Daya dinonaktifkan agar perangkat tidak terkunci.\"}"));
    return;
  }
  if (!cfg.modeAman) {
    cfg.modeAman = true;
    saveConfig();
  }
  flushConfigNow();
  allRelaysOffSafe();
  sendStatusResponse();
  sleepPending = true;
  sleepPendingAtMs = millis() + 80UL;
}

void handleStarterCal() {
  if (!checkHttpAuthAllowed() || rejectIfInSetupApMode()) return;
  lastConnectedActivityMs = millis();
  if (server.hasArg("crank") || server.hasArg("pump")) {
    int crankVal = server.hasArg("crank") ? server.arg("crank").toInt() : (int)cfg.starterCrankMs;
    int pumpVal  = server.hasArg("pump")  ? server.arg("pump").toInt()  : (int)cfg.fuelPumpDelayMs;
    if (!actionSetStarterCalibration(
          (uint16_t)constrain(crankVal, (int)STARTER_CRANK_MIN_MS, (int)STARTER_CRANK_MAX_MS),
          (uint16_t)constrain(pumpVal, (int)FUEL_PUMP_MIN_MS, (int)FUEL_PUMP_MAX_MS))) {
      server.sendHeader(F("Connection"), F("close"));
      server.send(409, F("application/json"), F("{\"ok\":false,\"message\":\"Tunggu proses starter selesai terlebih dahulu.\"}"));
      return;
    }
  }
  char respBuf[160];
  snprintf_P(
    respBuf,
    sizeof(respBuf),
    PSTR("{\"ok\":true,\"starterCrankMs\":%u,\"fuelPumpDelayMs\":%u,\"a0Baseline\":%d}"),
    (unsigned int)cfg.starterCrankMs,
    (unsigned int)cfg.fuelPumpDelayMs,
    starterA0Baseline
  );
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("application/json"), respBuf);
}

void handleDiag() {
  if (!checkHttpAuthAllowed()) return;
  lastConnectedActivityMs = millis();
  char codeBuf[6];
  formatStatusCode5Bit(codeBuf);
  const int d0Raw = digitalRead(PIN_VIBRATION_SENSOR);
  const int d2Raw = digitalRead(PIN_KONTAK_FISIK);
  const int a0Raw = analogRead(PIN_STARTER_FISIK);
  const unsigned int gpf16Val = (unsigned int)GPF16;
  const unsigned int gp16cVal = (unsigned int)GPC16;
  const unsigned int gp16eVal = (unsigned int)(GP16E & 0x01U);
  const unsigned int gp16iVal = (unsigned int)(GP16I & 0x01U);

  char respBuf[512];
  snprintf_P(
    respBuf,
    sizeof(respBuf),
    PSTR("{\"ok\":true,\"firmware\":\"" FIRMWARE_VERSION "\",\"uptimeMs\":%lu,\"status\":\"%s\",\"d0Raw\":%d,\"d2Raw\":%d,\"a0Raw\":%d,\"a0Base\":%d,\"modeAman\":%s,\"kontakOn\":%s,\"alarm\":%s,\"silent\":%s,\"vibOn\":%s,\"vibCanMonitor\":%s,\"vibArmed\":%s,\"vibInGrace\":%s,\"vibInQuiet\":%s,\"vibInCool\":%s,\"vibAudioBusy\":%s,\"vibRawActive\":%s,\"vibPulseCount\":%u,\"vibHighDurMs\":%lu,\"gpf16\":%u,\"gp16c\":%u,\"gp16e\":%u,\"gp16i\":%u}"),
    millis(),
    codeBuf,
    d0Raw,
    d2Raw,
    a0Raw,
    starterA0Baseline,
    cfg.modeAman ? "true" : "false",
    kontakOn ? "true" : "false",
    alarmTriggered ? "true" : "false",
    cfg.silentMode ? "true" : "false",
    cfg.vibrationSensorOn ? "true" : "false",
    vibDiagCanMonitor ? "true" : "false",
    vibDiagArmed ? "true" : "false",
    vibDiagInGrace ? "true" : "false",
    vibDiagInQuiet ? "true" : "false",
    vibDiagInCool ? "true" : "false",
    vibDiagAudioBusy ? "true" : "false",
    vibDiagRawActive ? "true" : "false",
    (unsigned int)vibDiagPulseCount,
    vibDiagHighDurMs,
    gpf16Val,
    gp16cVal,
    gp16eVal,
    gp16iVal
  );
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("application/json"), respBuf);
}

// --- Endpoint Update Firmware OTA ---
void handleOtaInfo() {
  if (!checkHttpAuthAllowed()) return;
  lastConnectedActivityMs = millis();
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("application/json"), F("{\"ok\":true,\"ota\":true,\"md5Supported\":true,\"board\":\"Wemos D1 Mini\",\"firmware\":\"" FIRMWARE_VERSION "\"}"));
}

void handleOtaUploadChunk() {
  HTTPUpload& upload = server.upload();
  if (upload.status == UPLOAD_FILE_START) {
    lastConnectedActivityMs = millis();
    otaUploadSeen = true;
    otaUpdateAuthorized = false;
    otaUpdateSucceeded = false;
    otaErrorMessage = "";

    if (isAuthLocked(millis())) {
      otaErrorMessage = "Terlalu banyak percobaan Serial salah. Tunggu 20 detik.";
      return;
    }
    resetAuthFailures();

    if (inSetupApMode) {
      otaErrorMessage = "Keluar dari Mode Setup WiFi terlebih dahulu sebelum update OTA.";
      return;
    }
    if (cfg.modeAman) {
      otaErrorMessage = "Matikan Mode Aman (UNLOCK) terlebih dahulu sebelum update OTA.";
      return;
    }
    if (kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE || jokActive) {
      otaErrorMessage = "Matikan kontak dan mesin motor terlebih dahulu sebelum update OTA.";
      return;
    }

    String expectedMd5 = server.hasHeader("X-Firmware-MD5")
      ? server.header("X-Firmware-MD5")
      : (server.hasArg("md5") ? server.arg("md5") : "");
    expectedMd5.trim();
    expectedMd5.toLowerCase();
    if (expectedMd5.length() > 0 && !isValidMd5Hex32(expectedMd5)) {
      otaErrorMessage = "Format checksum MD5 firmware tidak valid.";
      return;
    }

    flushConfigNow();
    allRelaysOffSafe();
    rfSwitch.disableReceive();
    otaUpdateAuthorized = true;

    uint32_t maxSketchSpace = (ESP.getFreeSketchSpace() - 0x1000) & 0xFFFFF000;
    if (!Update.begin(maxSketchSpace, U_FLASH)) {
      otaUpdateAuthorized = false;
      rfSwitch.enableReceive(digitalPinToInterrupt(PIN_RF_RECEIVER));
      otaErrorMessage = "Memori flash tidak mencukupi (err=" + String(Update.getError()) + ").";
      return;
    }
    if (expectedMd5.length() == 32) {
      Update.setMD5(expectedMd5.c_str());
    }
  } else if (upload.status == UPLOAD_FILE_WRITE) {
    if (otaUpdateAuthorized && !Update.hasError()) {
      ESP.wdtFeed();
      if (upload.totalSize == 0) {
        bool validMagic = upload.currentSize >= 2 &&
                          ((upload.buf[0] == 0xE9) || (upload.buf[0] == 0x1F && upload.buf[1] == 0x8B));
        if (!validMagic) {
          Update.end(false);
          otaUpdateAuthorized = false;
          rfSwitch.enableReceive(digitalPinToInterrupt(PIN_RF_RECEIVER));
          otaErrorMessage = "File firmware bukan biner ESP8266/gzip yang valid.";
          return;
        }
      }
      if (Update.write(upload.buf, upload.currentSize) != upload.currentSize) {
        otaErrorMessage = "Gagal menulis firmware ke flash (err=" + String(Update.getError()) + ", bytes=" + String(upload.totalSize) + ").";
      }
    }
  } else if (upload.status == UPLOAD_FILE_END) {
    if (otaUpdateAuthorized) {
      if (otaErrorMessage.length() == 0 && upload.totalSize < 4096) {
        Update.end(false);
        otaErrorMessage = "Data firmware tidak lengkap atau terlalu kecil.";
      } else if (otaErrorMessage.length() == 0) {
        if (Update.end(true)) {
          otaUpdateSucceeded = true;
        } else {
          otaErrorMessage = "Validasi checksum/firmware gagal (err=" + String(Update.getError()) + ", bytes=" + String(upload.totalSize) + ").";
        }
      } else {
        Update.end(false);
      }
      if (!otaUpdateSucceeded) {
        rfSwitch.enableReceive(digitalPinToInterrupt(PIN_RF_RECEIVER));
      }
    }
  } else if (upload.status == UPLOAD_FILE_ABORTED) {
    if (otaUpdateAuthorized) {
      Update.end(false);
      otaUpdateAuthorized = false;
      rfSwitch.enableReceive(digitalPinToInterrupt(PIN_RF_RECEIVER));
      otaErrorMessage = "Upload firmware dibatalkan sebelum selesai.";
    }
  }
}

void handleOtaFinished() {
  server.sendHeader(F("Connection"), F("close"));
  bool authLockedNow = isAuthLocked(millis());
  bool seenUpload = otaUploadSeen;
  bool succeeded = seenUpload && otaUpdateSucceeded && !authLockedNow;
  String errMsg = otaErrorMessage;

  // Bersihkan state global OTA setelah request selesai agar tidak bocor ke request berikutnya
  otaUploadSeen = false;
  otaUpdateSucceeded = false;
  otaUpdateAuthorized = false;
  otaErrorMessage = "";

  if (authLockedNow) {
    server.send(429, F("application/json"), F("{\"ok\":false,\"message\":\"Terlalu banyak percobaan Serial salah. Tunggu 20 detik.\"}"));
    return;
  }
  if (!seenUpload) {
    server.send(400, F("application/json"), F("{\"ok\":false,\"message\":\"File firmware (.bin) tidak ditemukan pada permintaan OTA.\"}"));
    return;
  }
  if (succeeded) {
    forceBeepCount(3); // 3x Beep Pendek (115ms) tanda update firmware OTA selesai & modul akan restart
    server.send(200, F("application/json"), F("{\"ok\":true,\"message\":\"Firmware berhasil diperbarui. Modul sedang restart...\"}"));
    otaRebootPending = true;
    otaRebootAtMs = millis() + 850UL; // Beri waktu 850ms agar 3x beep selesai berbunyi utuh sebelum restart
  } else {
    String finalErr = errMsg.length() > 0 ? errMsg : String(F("Update firmware OTA gagal."));
    int httpCode = (finalErr.indexOf(F("kontak")) >= 0 ||
                    finalErr.indexOf(F("Mode Aman")) >= 0 ||
                    finalErr.indexOf(F("Setup WiFi")) >= 0) ? 409 : 400;
    String json = F("{\"ok\":false,\"message\":\"");
    json += jsonEscapeSimple(finalErr);
    json += F("\"}");
    server.send(httpCode, F("application/json"), json);
  }
}

// --- Halaman Web Pairing 4 Tombol Remote RF ---
const char RF_PAIR_HTML[] PROGMEM = R"rawliteral(
<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Pairing Remote RF — Bikora SmartKey</title>
<style>
  body{font-family:system-ui,-apple-system,sans-serif;background:#0b1220;color:#f1f5f9;margin:0;padding:16px}
  .card{background:#151f32;border:1px solid #283750;border-radius:14px;padding:14px;margin-bottom:12px;max-width:460px;margin-inline:auto}
  h1{font-size:18px;margin:0 0 6px;color:#38bdf8}
  .sub{font-size:12px;color:#94a3b8;margin:0}
  .banner{padding:11px;border-radius:11px;font-weight:700;font-size:13px;text-align:center;margin:10px 0}
  .idle{background:#1e293b;color:#cbd5e1;border:1px solid #334155}
  .wait{background:#451a03;color:#fde68a;border:1px solid #f59e0b}
  .row{display:flex;align-items:center;justify-content:space-between;gap:10px;padding:10px 0;border-bottom:1px solid #24324a}
  .row:last-child{border-bottom:none}
  .name{font-size:14px;font-weight:700}
  .code{font-family:monospace;font-size:12px;color:#38bdf8;margin-top:2px}
  button{background:#0284c7;color:#fff;border:none;border-radius:10px;padding:8px 13px;font-size:12px;font-weight:700;cursor:pointer}
  button.warn{background:#b45309}
  button.err{background:#be123c}
  .foot{display:flex;gap:8px;margin-top:10px}
</style>
</head>
<body>
  <div class="card">
    <h1>Pairing 4 Tombol Remote RF</h1>
    <p class="sub">Receiver D1 (GPIO5) &bull; Tanpa kabel USB. Ketuk <b>Rekam</b> lalu tekan tombol di remote fisik.</p>
    <div id="bn" class="banner idle">Memuat data remote...</div>
    <div style="font-size:12px;color:#94a3b8">Kode RF terakhir terbaca: <b id="lastCode" style="color:#34d399;font-family:monospace">-</b></div>
  </div>
  <div class="card">
    <div class="row"><div><div class="name">1. LOCK / Mode Aman (Tekan = Kunci &bull; Tahan 2-3 dtk = Mode Hemat)</div><div id="c1" class="code">-</div></div><button onclick="learn(1)">Rekam</button></div>
    <div class="row"><div><div class="name">2. UNLOCK / Mode Normal (Tekan = Buka &bull; Tahan 2-3 dtk = Bangun WiFi)</div><div id="c2" class="code">-</div></div><button onclick="learn(2)">Rekam</button></div>
    <div class="row"><div><div class="name">3. Finder Motor (3x3 Beep)</div><div id="c3" class="code">-</div></div><button onclick="learn(3)">Rekam</button></div>
    <div class="row"><div><div class="name">4. Start / Stop (Tahan 2-3 dtk) &bull; Reset WiFi (3x Cepat + 1x Panjang)</div><div id="c4" class="code">-</div></div><button onclick="learn(4)">Rekam</button></div>
    <div class="foot">
      <button class="warn" style="flex:1" onclick="callApi('rfcancel')">Batal Rekam</button>
      <button class="err" style="flex:1" onclick="if(confirm('Hapus semua kode remote?'))callApi('rfclear')">Hapus Semua</button>
    </div>
  </div>
<script>
const base = location.pathname.replace(/rf$/i, '');
async function callApi(p){ try{ await fetch(base + p, {cache:'no-store'}); refresh(); }catch(e){} }
function learn(slot){ callApi('rflearn?slot=' + slot); }
async function refresh(){
  try{
    const r = await fetch(base + 'rfstate', {cache:'no-store'});
    const d = await r.json();
    document.getElementById('c1').textContent = d.aman ? ('Kode: ' + d.aman) : 'Belum disimpan';
    document.getElementById('c2').textContent = d.normal ? ('Kode: ' + d.normal) : 'Belum disimpan';
    document.getElementById('c3').textContent = d.beep ? ('Kode: ' + d.beep) : 'Belum disimpan';
    document.getElementById('c4').textContent = d.startStop ? ('Kode: ' + d.startStop) : 'Belum disimpan';
    document.getElementById('lastCode').textContent = d.lastSeen || '-';
    const bn = document.getElementById('bn');
    if(d.learning > 0){
      const labels = ['','LOCK / Mode Aman','UNLOCK / Mode Normal','Finder Motor','Start / Stop (Tahan 2-3 dtk)'];
      bn.className = 'banner wait';
      const sec = (typeof d.learnLeftSec === 'number' && d.learnLeftSec > 0) ? (' (' + d.learnLeftSec + ' dtk)') : '';
      bn.textContent = 'MENUNGGU' + sec + ': Tekan tombol "' + labels[d.learning] + '" di remote fisik...';
    } else if(d.modeAman){
      bn.className = 'banner wait';
      bn.textContent = 'TERKUNCI: Matikan Mode Aman (UNLOCK) dulu untuk pairing remote.';
    } else if(d.kontakOn){
      bn.className = 'banner wait';
      bn.textContent = 'KONTAK ON: Matikan kontak & mesin motor dulu untuk pairing remote.';
    } else {
      bn.className = 'banner idle';
      bn.textContent = 'Siap Pairing (Mode Normal) • Remote Fisik: ' + (d.remoteOn ? 'AKTIF' : 'NONAKTIF');
    }
  }catch(e){}
}
refresh();
setInterval(refresh, 750);
</script>
</body>
</html>
)rawliteral";

void handleRfPairPage() {
  if (!checkHttpAuthAllowed()) return;
  lastConnectedActivityMs = millis();
  server.sendHeader(F("Connection"), F("close"));
  server.send_P(200, PSTR("text/html"), RF_PAIR_HTML);
}

void handleRfStateJson() {
  if (!checkHttpAuthAllowed()) return;
  unsigned long now = millis();
  lastConnectedActivityMs = now;
  int learnLeftSec = 0;
  if (rfLearnTarget != RF_LEARN_NONE && rfLearnStartedMs != 0) {
    unsigned long elapsed = elapsedSince(now, rfLearnStartedMs);
    if (elapsed < RF_LEARN_TIMEOUT_MS) {
      learnLeftSec = (int)((RF_LEARN_TIMEOUT_MS - elapsed + 999UL) / 1000UL);
    }
  }
  String json;
  json.reserve(240);
  json += F("{\"ok\":true,\"remoteOn\":");
  json += (cfg.remoteFisikOn ? F("true") : F("false"));
  json += F(",\"modeAman\":");
  json += (cfg.modeAman ? F("true") : F("false"));
  json += F(",\"kontakOn\":");
  json += ((kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) ? F("true") : F("false"));
  json += F(",\"learning\":");
  json += String((int)rfLearnTarget);
  json += F(",\"learnLeftSec\":");
  json += String(learnLeftSec);
  json += F(",\"lastSeen\":");
  json += String(lastSeenRfCode);
  json += F(",\"normal\":");
  json += String(cfg.rfNormal);
  json += F(",\"aman\":");
  json += String(cfg.rfAman);
  json += F(",\"beep\":");
  json += String(cfg.rfBeep);
  json += F(",\"startStop\":");
  json += String(cfg.rfStartStop);
  json += '}';
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("application/json"), json);
}

void handleRfLearnWeb() {
  if (!checkHttpAuthAllowed()) return;
  unsigned long now = millis();
  lastConnectedActivityMs = now;
  if (cfg.modeAman) {
    setRfLearnMode(RF_LEARN_NONE, now);
    server.sendHeader(F("Connection"), F("close"));
    server.send(409, F("text/plain"), F("Matikan Mode Aman (UNLOCK) terlebih dahulu sebelum pairing remote."));
    return;
  }
  if (kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
    setRfLearnMode(RF_LEARN_NONE, now);
    server.sendHeader(F("Connection"), F("close"));
    server.send(409, F("text/plain"), F("Matikan kontak dan mesin motor terlebih dahulu sebelum pairing remote."));
    return;
  }
  int slot = server.hasArg("slot") ? server.arg("slot").toInt() : 0;
  switch (slot) {
    case 1: setRfLearnMode(RF_LEARN_AMAN, now);      break;
    case 2: setRfLearnMode(RF_LEARN_NORMAL, now);    break;
    case 3: setRfLearnMode(RF_LEARN_BEEP, now);      break;
    case 4: setRfLearnMode(RF_LEARN_STARTSTOP, now); break;
    default:
      setRfLearnMode(RF_LEARN_NONE, now);
      server.sendHeader(F("Connection"), F("close"));
      server.send(400, F("text/plain"), F("Slot remote harus 1..4."));
      return;
  }
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("text/plain"), F("OK"));
}

void handleRfCancelWeb() {
  if (!checkHttpAuthAllowed()) return;
  setRfLearnMode(RF_LEARN_NONE, millis());
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("text/plain"), F("OK"));
}

void handleRfClearWeb() {
  if (!checkHttpAuthAllowed()) return;
  if (cfg.modeAman) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(409, F("text/plain"), F("Matikan Mode Aman (UNLOCK) terlebih dahulu sebelum menghapus kode remote."));
    return;
  }
  if (kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(409, F("text/plain"), F("Matikan kontak dan mesin motor terlebih dahulu sebelum menghapus kode remote."));
    return;
  }
  setRfLearnMode(RF_LEARN_NONE, millis());
  cfg.rfNormal = cfg.rfAman = cfg.rfBeep = cfg.rfStartStop = 0;
  saveConfig();
  flushConfigNow();
  forceLongBeepCount(1); // 1x Beep Panjang (450ms) tanda seluruh kode remote RF dihapus
  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("text/plain"), F("OK"));
}

// --- Endpoint Provisioning WiFi Hotspot (Produksi Masal & OTA Tanpa Kabel USB) ---
const char SETUP_WIFI_HTML[] PROGMEM = R"rawliteral(
<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Setup Hotspot — Bikora SmartKey</title>
<style>
  body{font-family:system-ui,-apple-system,sans-serif;background:#0b1220;color:#f1f5f9;margin:0;padding:16px}
  .card{background:#151f32;border:1px solid #283750;border-radius:14px;padding:16px;max-width:440px;margin:12px auto}
  h1{font-size:18px;margin:0 0 6px;color:#38bdf8}
  .sub{font-size:12px;color:#94a3b8;margin:0 0 14px}
  .snbox{background:#0f172a;border:1px solid #0284c7;border-radius:10px;padding:10px 12px;margin-bottom:12px}
  .snlbl{font-size:11px;color:#94a3b8}
  .snval{font-family:monospace;font-size:16px;font-weight:800;color:#38bdf8;margin-top:2px}
  label{display:block;font-size:12px;font-weight:700;margin:10px 0 4px;color:#cbd5e1}
  input{width:100%;box-sizing:border-box;padding:10px 12px;border-radius:10px;border:1px solid #334155;background:#0f172a;color:#fff;font-size:14px}
  button{width:100%;margin-top:16px;background:#0284c7;color:#fff;border:none;border-radius:10px;padding:12px;font-size:14px;font-weight:700;cursor:pointer}
  .msg{margin-top:12px;font-size:13px;padding:10px;border-radius:10px;display:none}
  .ok{background:#064e3b;color:#6ee7b7;display:block}
  .err{background:#7f1d1d;color:#fecaca;display:block}
</style>
</head>
<body>
  <div class="card">
    <h1>Setup Hotspot Bikora SmartKey</h1>
    <p class="sub">Serial Number modul terdeteksi otomatis. Anda juga dapat menggantinya sesuai keinginan (6-20 huruf/angka).</p>
    <div class="snbox">
      <div class="snlbl">Serial Number Aktif Modul:</div>
      <div id="curSn" class="snval">Memuat...</div>
    </div>
    <label for="sn">Serial Number Modul (Bisa Diubah)</label>
    <input id="sn" placeholder="Contoh: SRM7A9C4E12" autocomplete="off">
    <label for="ssid">Nama Hotspot HP (2.4GHz)</label>
    <input id="ssid" placeholder="Nama WiFi / Hotspot HP">
    <label for="pass">Password Hotspot HP</label>
    <input id="pass" type="password" placeholder="Minimal 8 karakter (kosongkan jika tanpa sandi)">
    <button onclick="submitSetup()">Simpan &amp; Aktifkan Modul</button>
    <div id="msg" class="msg"></div>
  </div>
<script>
let activeSn = '';
async function loadInfo(){
  try{
    const r = await fetch('/setup/info', {cache:'no-store'});
    const d = await r.json();
    if(d && d.deviceSerial){
      activeSn = d.deviceSerial;
      document.getElementById('curSn').textContent = d.deviceSerial;
      const snInput = document.getElementById('sn');
      if(!snInput.value) snInput.value = d.deviceSerial;
    }
  }catch(_){}
}
loadInfo();
async function submitSetup(){
  const sn = document.getElementById('sn').value.trim();
  const ssid = document.getElementById('ssid').value.trim();
  const pass = document.getElementById('pass').value;
  const msg = document.getElementById('msg');
  if(sn.length < 6 || sn.length > 20 || !/^[A-Za-z0-9]+$/.test(sn)){
    msg.className='msg err'; msg.textContent='Serial Number wajib 6-20 huruf/angka tanpa spasi.'; return;
  }
  if(!ssid){ msg.className='msg err'; msg.textContent='Nama Hotspot wajib diisi.'; return; }
  if(pass.length > 0 && pass.length < 8){ msg.className='msg err'; msg.textContent='Password WPA2 minimal 8 karakter (atau kosongkan).'; return; }
  try{
    const authSn = activeSn || sn;
    const body = new URLSearchParams({ssid, pass, newSerial: sn});
    const r = await fetch('/' + encodeURIComponent(authSn) + 'setup/wifi', {method:'POST', body, cache:'no-store'});
    const txt = await r.text();
    let j = null; try{ j = JSON.parse(txt); }catch(_){}
    if(r.ok && (!j || j.ok)){
      msg.className='msg ok';
      msg.textContent = (j && j.message) ? j.message : 'Berhasil disimpan! Nyalakan Hotspot HP Anda dan buka aplikasi Bikora.';
    } else {
      msg.className='msg err';
      msg.textContent = (j && j.message) ? j.message : (txt || 'Gagal menyimpan pengaturan.');
    }
  }catch(e){
    msg.className='msg err';
    msg.textContent='Gagal menghubungi modul. Pastikan HP masih terhubung ke WiFi Setup modul.';
  }
}
</script>
</body>
</html>
)rawliteral";

String jsonEscapeSimple(const String& src) {
  String out;
  out.reserve(src.length() + 8);
  for (size_t i = 0; i < src.length(); i++) {
    char c = src[i];
    if (c == '\\' || c == '"') {
      out += '\\';
      out += c;
    } else if (c >= 0x20) {
      out += c;
    }
  }
  return out;
}

void handleSetupInfo() {
  if (!checkHttpNotLocked()) return;
  lastConnectedActivityMs = millis();
  char serialHint[16];
  formatMaskedSerialHint(serialHint, sizeof(serialHint));
  String apName = setupApSsid.length() > 0 ? setupApSsid : buildSetupApSsid();
  char tmpApPass[64];
  bool usesSerialPass = buildSetupApPassword(tmpApPass, sizeof(tmpApPass));

  String json;
  json.reserve(320);
  json += F("{\"ok\":true,\"device\":\"");
  json += DEVICE_NAME;
  json += F("\",\"firmware\":\"" FIRMWARE_VERSION "\",\"setupMode\":");
  json += (inSetupApMode ? F("true") : F("false"));
  json += F(",\"provisioned\":");
  json += (cfg.wifiProvisioned ? F("true") : F("false"));
  json += F(",\"serialHint\":\"");
  json += serialHint;
#if !COMMERCIAL_LOCKED_SETUP_AP
  if (inSetupApMode) {
    // Saat COMMERCIAL_LOCKED_SETUP_AP = false (belum cetak stiker Serial per boks), tampilkan Serial utuh
    // saat Setup AP agar aplikasi Bikora mengisi Kode Perangkat secara otomatis tanpa kabel USB.
    json += F("\",\"deviceSerial\":\"");
    json += jsonEscapeSimple(String(activeSerialPrefix()));
  }
#endif
  json += F("\",\"requireSerial\":");
  json += (REQUIRE_SERIAL_LOCK ? F("true") : F("false"));
  json += F(",\"apSsid\":\"");
  json += jsonEscapeSimple(apName);
  json += F("\",\"apPassMode\":\"");
  json += (usesSerialPass ? F("serial") : F("default"));
  json += F("\",\"apIp\":\"192.168.4.1\"}");

  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("application/json"), json);
}

void handleSetupPortalPage() {
  if (!checkHttpNotLocked()) return;
  if (!inSetupApMode) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(404, F("text/plain"), F("Akses ditolak / perintah tidak dikenali."));
    return;
  }
  lastConnectedActivityMs = millis();
  server.sendHeader(F("Connection"), F("close"));
  server.send_P(200, PSTR("text/html"), SETUP_WIFI_HTML);
}

void handleSetupWifiSubmitInternal(bool authenticatedWithSerial) {
  if (authenticatedWithSerial) {
    if (!checkHttpAuthAllowed()) return;
  } else {
    if (!checkHttpNotLocked()) return;
  }
  lastConnectedActivityMs = millis();
  if (kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(409, F("application/json"), F("{\"ok\":false,\"message\":\"Matikan kontak dan mesin motor terlebih dahulu sebelum mengubah WiFi Hotspot.\"}"));
    return;
  }

  String ssid = server.hasArg("ssid") ? server.arg("ssid") : "";
  String pass = server.hasArg("pass") ? server.arg("pass") : "";
  String newSerial = server.hasArg("newSerial") ? server.arg("newSerial") : "";
  ssid.trim();
  ssid.replace("\r", "");
  ssid.replace("\n", "");
  pass.replace("\r", "");
  pass.replace("\n", "");
  newSerial.trim();

  if (ssid.length() < 1 || ssid.length() > 32) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(400, F("application/json"), F("{\"ok\":false,\"message\":\"Nama WiFi / Hotspot harus 1 hingga 32 karakter.\"}"));
    return;
  }
  if (pass.length() > 0 && (pass.length() < 8 || pass.length() > 63)) {
    server.sendHeader(F("Connection"), F("close"));
    server.send(400, F("application/json"), F("{\"ok\":false,\"message\":\"Password Hotspot WPA2 harus 8 hingga 63 karakter (atau kosongkan jika terbuka).\"}"));
    return;
  }

  // Izinkan kustomisasi Serial Number saat berada di Mode Setup AP (192.168.4.1) jika pengguna mengisi Serial baru yang valid
  bool serialUpdated = false;
  if (inSetupApMode && newSerial.length() > 0 && !newSerial.equalsIgnoreCase(activeSerialPrefix())) {
    if (!isValidSerialString(newSerial.c_str())) {
      server.sendHeader(F("Connection"), F("close"));
      server.send(400, F("application/json"), F("{\"ok\":false,\"message\":\"Serial Number wajib 6 hingga 20 huruf/angka tanpa spasi.\"}"));
      return;
    }
    copySafeCString(cfg.deviceSerial, sizeof(cfg.deviceSerial), newSerial.c_str());
    saveConfig();
    flushConfigNow();
    serialUpdated = true;
  }

  pendingWifiSsid = ssid;
  pendingWifiPass = pass;
  wifiSwitchPending = true;
  wifiActionPendingAtMs = millis() + 550UL;
  forceBeepCount(2); // 2x Beep Pendek (115ms) tanda konfigurasi Hotspot berhasil disimpan

  String json;
  json.reserve(220);
  json += F("{\"ok\":true,\"message\":\"Hotspot '");
  json += jsonEscapeSimple(ssid);
  json += F("' & Serial '");
  json += jsonEscapeSimple(String(activeSerialPrefix()));
  json += F("' tersimpan! Nyalakan Hotspot HP Anda, lalu gunakan Auto Scan di aplikasi.\",\"mode\":\"STA\",\"deviceSerial\":\"");
  json += jsonEscapeSimple(String(activeSerialPrefix()));
  json += F("\"}");

  server.sendHeader(F("Connection"), F("close"));
  server.send(200, F("application/json"), json);
  if (serialUpdated) {
    // Jika Serial Number ikut diubah saat Setup AP, simpan WiFi dan jadwalkan restart non-blocking (600ms)
    // agar 2x Beep Pendek (115ms ON / 120ms OFF / 115ms ON) selesai berbunyi utuh sebelum modul reboot.
    copySafeCString(cfg.wifiSsid, sizeof(cfg.wifiSsid), ssid.c_str());
    copySafeCString(cfg.wifiPass, sizeof(cfg.wifiPass), pass.c_str());
    cfg.wifiProvisioned = true;
    saveConfig();
    flushConfigNow();
    wifiSwitchPending = false;
    otaRebootPending = true;
    otaRebootAtMs = millis() + 600UL;
  }
}

void handleSetupWifiSubmit() {
  handleSetupWifiSubmitInternal(true);
}

void registerSerialCaseVariants(const char* serialActive, const char* suffix, HTTPMethod method, void (*fn)()) {
  if (strlen(serialActive) == 0) return;
  String exactPath = String("/") + serialActive + suffix;
  server.on(exactPath.c_str(), method, fn);

  String serialUpper = String(serialActive);
  serialUpper.toUpperCase();
  String upperPath = String("/") + serialUpper + suffix;
  if (!upperPath.equals(exactPath)) {
    server.on(upperPath.c_str(), method, fn);
  }

  String serialLower = String(serialActive);
  serialLower.toLowerCase();
  String lowerPath = String("/") + serialLower + suffix;
  if (!lowerPath.equals(exactPath) && !lowerPath.equals(upperPath)) {
    server.on(lowerPath.c_str(), method, fn);
  }
  if (serialLower.length() > 0) {
    String serialTitle = serialLower;
    if (serialTitle[0] >= 'a' && serialTitle[0] <= 'z') {
      serialTitle.setCharAt(0, (char)(serialTitle[0] - 32));
    }
    String titlePath = String("/") + serialTitle + suffix;
    if (!titlePath.equals(exactPath) && !titlePath.equals(upperPath) && !titlePath.equals(lowerPath)) {
      server.on(titlePath.c_str(), method, fn);
    }
  }
}

void registerOtaSerialCaseVariants(const char* serialActive) {
  if (strlen(serialActive) == 0) return;
  String exactPath = String("/") + serialActive + "ota";
  server.on(exactPath.c_str(), HTTP_GET, handleOtaInfo);
  server.on(exactPath.c_str(), HTTP_POST, handleOtaFinished, handleOtaUploadChunk);

  String serialUpper = String(serialActive);
  serialUpper.toUpperCase();
  String upperPath = String("/") + serialUpper + "ota";
  if (!upperPath.equals(exactPath)) {
    server.on(upperPath.c_str(), HTTP_GET, handleOtaInfo);
    server.on(upperPath.c_str(), HTTP_POST, handleOtaFinished, handleOtaUploadChunk);
  }

  String serialLower = String(serialActive);
  serialLower.toLowerCase();
  String lowerPath = String("/") + serialLower + "ota";
  if (!lowerPath.equals(exactPath) && !lowerPath.equals(upperPath)) {
    server.on(lowerPath.c_str(), HTTP_GET, handleOtaInfo);
    server.on(lowerPath.c_str(), HTTP_POST, handleOtaFinished, handleOtaUploadChunk);
  }
  if (serialLower.length() > 0) {
    String serialTitle = serialLower;
    if (serialTitle[0] >= 'a' && serialTitle[0] <= 'z') {
      serialTitle.setCharAt(0, (char)(serialTitle[0] - 32));
    }
    String titlePath = String("/") + serialTitle + "ota";
    if (!titlePath.equals(exactPath) && !titlePath.equals(upperPath) && !titlePath.equals(lowerPath)) {
      server.on(titlePath.c_str(), HTTP_GET, handleOtaInfo);
      server.on(titlePath.c_str(), HTTP_POST, handleOtaFinished, handleOtaUploadChunk);
    }
  }
}

// --- Registrasi Route HTTP Server ---
void registerRoute(const char* cmdPath, void (*fn)()) {
  const char* serialActive = activeSerialPrefix();
  if (!REQUIRE_SERIAL_LOCK) {
    server.on(String("/") + cmdPath, HTTP_GET, fn);
  }
  if (strlen(serialActive) > 0) {
    server.on(String("/") + serialActive + cmdPath, HTTP_GET, fn);
  }
}

void setupWebRoutes() {
  const char* serialActive = activeSerialPrefix();
  static const char* COLLECTED_HEADERS[] = { "X-Firmware-MD5" };
  server.collectHeaders(COLLECTED_HEADERS, static_cast<size_t>(1));

  // Endpoint informasi provisioning (tanpa membocorkan plaintext Serial) + Portal Web Setup AP
  server.on("/setup/info", HTTP_GET, handleSetupInfo);
  server.on("/", HTTP_GET, handleSetupPortalPage);

  registerRoute("",               handleStatus);
  registerRoute("status",         handleStatus);
  registerRoute("s1on",           handleKontakOn);
  registerRoute("s1off",          handleKontakOff);
  registerRoute("s3on",           handleStarterPress);
  registerRoute("s3off",          handleStarterRelease);
  registerRoute("langsung hidup", handleLangsungHidup);
  registerRoute("mesin hidup",    handleLangsungHidup);
  registerRoute("mode aman",      handleModeAman);
  registerRoute("aman",           handleModeAman);
  registerRoute("mode normal",    handleModeNormal);
  registerRoute("normal",         handleModeNormal);
  registerRoute("jok",            handleBukaJok);
  registerRoute("autoon",         handleAutoStartOn);
  registerRoute("autooff",        handleAutoStartOff);
  registerRoute("bunyi",          handleModeBunyi);
  registerRoute("senyap",         handleModeSenyap);
  registerRoute("remotOn",        handleRemotOn);
  registerRoute("remotOff",       handleRemotOff);
  registerRoute("getaron",        handleGetarOn);
  registerRoute("getaroff",       handleGetarOff);
  registerRoute("jarakplus",      handleJarakPlus);
  registerRoute("jarakmin",       handleJarakMin);
  registerRoute("cari",           handleCariMotor);
  registerRoute("cari motor",     handleCariMotor);
  registerRoute("find",           handleCariMotor);
  registerRoute("sleep",          handleSleep);

  // Alias perintah suara
  registerRoute("kontak hidup",   handleKontakOn);
  registerRoute("kontak mati",    handleKontakOff);
  registerRoute("motor mati",     handleKontakOff);
  registerRoute("sound",          handleModeBunyi);
  registerRoute("soundoff",       handleModeSenyap);
  registerRoute("vibon",          handleGetarOn);
  registerRoute("viboff",         handleGetarOff);

  // Handshake kapabilitas & diagnostik live sensor (dilindungi Serial Lock)
  registerRoute("handshake",      handleHandshake);
  registerRoute("capabilities",   handleHandshake);
  registerRoute("diag",           handleDiag);

  // Pairing 4 Tombol Remote RF lewat Browser HP / Aplikasi (dilindungi Serial Lock)
  registerRoute("rf",             handleRfPairPage);
  registerRoute("rfstate",        handleRfStateJson);
  registerRoute("rflearn",        handleRfLearnWeb);
  registerRoute("rfcancel",       handleRfCancelWeb);
  registerRoute("rfclear",        handleRfClearWeb);
  registerRoute("startercal",     handleStarterCal);
  registerSerialCaseVariants(serialActive, "startercal", HTTP_POST, handleStarterCal);

  // Provisioning WiFi Hotspot (dilindungi Serial Lock, mendukung GET & POST)
  if (!REQUIRE_SERIAL_LOCK) {
    server.on("/setup/wifi", HTTP_GET, handleSetupWifiSubmit);
    server.on("/setup/wifi", HTTP_POST, handleSetupWifiSubmit);
  }
  registerSerialCaseVariants(serialActive, "setup/wifi", HTTP_GET, handleSetupWifiSubmit);
  registerSerialCaseVariants(serialActive, "setup/wifi", HTTP_POST, handleSetupWifiSubmit);

  // Update Firmware OTA lewat WiFi (dilindungi Serial Lock, mendukung huruf besar/kecil/campuran)
  if (!REQUIRE_SERIAL_LOCK) {
    server.on("/ota", HTTP_GET, handleOtaInfo);
    server.on("/ota", HTTP_POST, handleOtaFinished, handleOtaUploadChunk);
  }
  registerOtaSerialCaseVariants(serialActive);

  server.onNotFound([]() {
    String uri = server.uri();
    if (uri.equalsIgnoreCase(F("/favicon.ico")) || uri.equalsIgnoreCase(F("/robots.txt"))) {
      server.send(404, F("text/plain"), F("Not found"));
      return;
    }

    const char* activeSn = activeSerialPrefix();
    // Fallback HTTP GET/POST case-insensitive untuk Serial Prefix (mis. srm... / SRM...)
    if ((server.method() == HTTP_GET || server.method() == HTTP_POST) && strlen(activeSn) > 0) {
      String normUri = uri;
      while (normUri.startsWith("/")) normUri.remove(0, 1);
      normUri.replace("%20", " ");
      String prefix = String(activeSn);
      if (startsWithIgnoreCase(normUri, prefix)) {
        String subCmd = normUri.substring(prefix.length());
        while (subCmd.startsWith("/")) subCmd.remove(0, 1);
        subCmd.trim();
        if      (subCmd.equalsIgnoreCase("setup/wifi"))                                                  { handleSetupWifiSubmit(); return; }
        else if (subCmd.equalsIgnoreCase("startercal"))                                                  { handleStarterCal(); return; }
        else if (server.method() == HTTP_GET) {
          if      (subCmd.length() == 0 || subCmd.equalsIgnoreCase("status"))                            { handleStatus(); return; }
          else if (subCmd.equalsIgnoreCase("handshake") || subCmd.equalsIgnoreCase("capabilities"))      { handleHandshake(); return; }
          else if (subCmd.equalsIgnoreCase("diag"))                                                      { handleDiag(); return; }
          else if (subCmd.equalsIgnoreCase("s1on") || subCmd.equalsIgnoreCase("kontak hidup"))           { handleKontakOn(); return; }
          else if (subCmd.equalsIgnoreCase("s1off") || subCmd.equalsIgnoreCase("kontak mati") || subCmd.equalsIgnoreCase("motor mati")) { handleKontakOff(); return; }
          else if (subCmd.equalsIgnoreCase("s3on"))                                                      { handleStarterPress(); return; }
          else if (subCmd.equalsIgnoreCase("s3off"))                                                     { handleStarterRelease(); return; }
          else if (subCmd.equalsIgnoreCase("langsung hidup") || subCmd.equalsIgnoreCase("mesin hidup"))  { handleLangsungHidup(); return; }
          else if (subCmd.equalsIgnoreCase("mode aman") || subCmd.equalsIgnoreCase("aman"))              { handleModeAman(); return; }
          else if (subCmd.equalsIgnoreCase("mode normal") || subCmd.equalsIgnoreCase("normal"))          { handleModeNormal(); return; }
          else if (subCmd.equalsIgnoreCase("jok"))                                                       { handleBukaJok(); return; }
          else if (subCmd.equalsIgnoreCase("autoon"))                                                    { handleAutoStartOn(); return; }
          else if (subCmd.equalsIgnoreCase("autooff"))                                                   { handleAutoStartOff(); return; }
          else if (subCmd.equalsIgnoreCase("bunyi") || subCmd.equalsIgnoreCase("sound"))                 { handleModeBunyi(); return; }
          else if (subCmd.equalsIgnoreCase("senyap") || subCmd.equalsIgnoreCase("soundoff"))             { handleModeSenyap(); return; }
          else if (subCmd.equalsIgnoreCase("remotOn"))                                                   { handleRemotOn(); return; }
          else if (subCmd.equalsIgnoreCase("remotOff"))                                                  { handleRemotOff(); return; }
          else if (subCmd.equalsIgnoreCase("getaron") || subCmd.equalsIgnoreCase("vibon"))               { handleGetarOn(); return; }
          else if (subCmd.equalsIgnoreCase("getaroff") || subCmd.equalsIgnoreCase("viboff"))             { handleGetarOff(); return; }
          else if (subCmd.equalsIgnoreCase("jarakplus"))                                                 { handleJarakPlus(); return; }
          else if (subCmd.equalsIgnoreCase("jarakmin"))                                                  { handleJarakMin(); return; }
          else if (subCmd.equalsIgnoreCase("cari") || subCmd.equalsIgnoreCase("cari motor") || subCmd.equalsIgnoreCase("find")) { handleCariMotor(); return; }
          else if (subCmd.equalsIgnoreCase("sleep"))                                                     { handleSleep(); return; }
          else if (subCmd.equalsIgnoreCase("rf"))                                                        { handleRfPairPage(); return; }
          else if (subCmd.equalsIgnoreCase("rfstate"))                                                   { handleRfStateJson(); return; }
          else if (subCmd.equalsIgnoreCase("rflearn"))                                                   { handleRfLearnWeb(); return; }
          else if (subCmd.equalsIgnoreCase("rfcancel"))                                                  { handleRfCancelWeb(); return; }
          else if (subCmd.equalsIgnoreCase("rfclear"))                                                   { handleRfClearWeb(); return; }
          else if (subCmd.equalsIgnoreCase("ota"))                                                       { handleOtaInfo(); return; }
        }
      }
    }

#if !COMMERCIAL_LOCKED_SETUP_AP
    // Saat modul berada di Mode Setup AP (192.168.4.1) pada mode praktis (tanpa stiker Serial),
    // izinkan submit /setup/wifi langsung agar pengguna dapat menyimpan Hotspot sekaligus mengganti Serial tanpa USB.
    // Bila COMMERCIAL_LOCKED_SETUP_AP = true, submit wajib memakai prefix /<SERIAL>setup/wifi yang valid.
    if (inSetupApMode && (server.method() == HTTP_GET || server.method() == HTTP_POST)) {
      String cleanPath = uri;
      while (cleanPath.startsWith("/")) cleanPath.remove(0, 1);
      cleanPath.trim();
      if (cleanPath.equalsIgnoreCase("setup/wifi") || cleanPath.endsWith("setup/wifi")) {
        handleSetupWifiSubmitInternal(false);
        return;
      }
    }
#endif

    unsigned long now = millis();
    if (isAuthLocked(now)) {
      server.sendHeader(F("Connection"), F("close"));
      server.send(429, F("text/plain"), F("Terlalu banyak percobaan Serial salah. Tunggu 20 detik."));
      return;
    }
    recordAuthFailure(now);
    server.sendHeader(F("Connection"), F("close"));
    server.send(404, F("text/plain"), F("Akses ditolak / perintah tidak dikenali."));
  });
  server.begin();
}
