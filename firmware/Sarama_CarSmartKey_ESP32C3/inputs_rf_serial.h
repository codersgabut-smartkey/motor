#pragma once
#include <Arduino.h>
#include <WiFi.h>
#include "config.h"
#include "crypto_auth.h"
#include "state_globals.h"
#include "car_storage.h"
#include "car_actions.h"

void prosesInputFisikMobil(unsigned long now) {
  // 0. Tombol RESET Fisik (SW1 di GPIO9, tahan 5 detik = Reset Wi-Fi & masuk Setup AP)
  //    Keamanan: Ditolak saat Mode Aman (immobilizer aktif) agar pencuri tidak bisa reset modul.
  if (!cfg.modeAman && digitalRead(PIN_RESET_BTN) == LOW) {
    if (resetBtnHoldStart == 0) {
      resetBtnHoldStart = now;
    } else if (elapsedSince(now, resetBtnHoldStart) >= RESET_HOLD_MS) {
      resetBtnHoldStart = 0;
      cfg.ssid[0] = '\0';
      cfg.pass[0] = '\0';
      cfg.wifiProvisioned = false;
      saveConfig();
      flushConfigNow();
      bip(3, 180, 120, true);
      kedipSein(3);
      Serial.println(F("[RESET] Tombol RESET ditahan 5 dtk -> Reset Wi-Fi & Restart ke Setup AP!"));
      otaRebootPending = true;
      otaRebootAtMs = now + 900UL;
      return;
    }
  } else {
    resetBtnHoldStart = 0;
  }

  // 1. Debounce Pedal Rem (U4 PC817 -> 4k7) & Rem Tangan/Netral HBK (U7 PC817 -> 15k) via ADC GPIO3
  //    Level (pull-down 10k): 0mV = off, ~1260mV = HBK only, ~2140mV = REM only (atau 3150mV di PCB V4.1), ~2320mV = REM+HBK
  uint32_t remAdcMv = (uint32_t)analogReadMilliVolts(PIN_REM);
  bool rawRem = (remAdcMv >= 1750UL);
  bool rawHandbrake = (remAdcMv >= 700UL && remAdcMv < 1750UL) || (remAdcMv >= 2240UL && remAdcMv < 2650UL);
  if (rawHandbrake != handbrakeLastRaw) {
    handbrakeLastRaw = rawHandbrake;
    handbrakeChangedMs = now;
  }
  if (elapsedSince(now, handbrakeChangedMs) >= DEBOUNCE_INPUT_MS && rawHandbrake != handbrakeStable) {
    handbrakeStable = rawHandbrake;
    broadcastStatusAll();
  }

  if (rawRem != remLastRaw) {
    remLastRaw = rawRem;
    remChangedMs = now;
  }
  if (elapsedSince(now, remChangedMs) >= DEBOUNCE_INPUT_MS && rawRem != remStable) {
    remStable = rawRem;
    if (remStable) {
      if (alarmRemAktif && siapAlarmRem) {
        alarmRemBunyi = true;
        siapAlarmRem  = false;
        bip(30, 100, 150, true);
      }
      if (mesinHidup) {
        countInjakRem++;
        if (countInjakRem == 2 && !pintuTerkunci && cfg.autoLockRem) {
          countInjakRem = 0;
          aksiKunciPintu();
        } else if (countInjakRem >= 3) {
          countInjakRem = 0;
        }
      }
    }
  }

  // 2. Debounce Tombol Push Start/Stop (GPIO1 ADC1_CH1, Active-LOW ke GND)
  if (!cfg.modeAman) {
    int adcTombol = analogRead(PIN_TOMBOL);
    bool rawTombol = tombolLastRaw ? (adcTombol < 2400) : (adcTombol < 1400);
    if (rawTombol != tombolLastRaw) {
      tombolLastRaw = rawTombol;
      tombolChangedMs = now;
    }
    if (elapsedSince(now, tombolChangedMs) >= DEBOUNCE_INPUT_MS && rawTombol != tombolStable) {
      tombolStable = rawTombol;
      if (tombolStable) {
        if (remStable) {
          if (!mesinHidup && startState == START_IDLE) {
            aksiStartMesin();
          } else {
            aksiMatikanMesin(true);
          }
        } else {
          if (!mesinHidup && startState == START_IDLE) {
            countPushNonRem++;
            if (countPushNonRem == 1 && !acHidup) {
              aksiAcOn();
            } else if (countPushNonRem == 2 && !kontakHidup) {
              aksiKontakOn();
            } else if (countPushNonRem >= 3) {
              aksiMatikanMesin(false);
            }
          }
        }
      }
    }
  }

  // 3. Sensor Pintu (U5 PC817 -> R25 2k2) & Sensor Getar SW-420 (U6 LM393DR -> R26 10k)
  //    via ADC ladder pada GPIO4 (ADC1_CH4) + filter median 5 sampel & debounce anti-EMI:
  //    - Diam & Pintu Tutup : ~0.00V (ADC ~0)
  //    - Getar SW-420 saja  : ~1.17V (ADC ~1450) -> band 900..2099
  //    - Pintu Dibuka       : ~2.15V (ADC ~2670) -> band >=2100
  //    - Pintu + Getar      : ~2.55V (ADC ~3160) -> band >=2100
  static unsigned long vibStartMs = 0;
  static unsigned long doorStartMs = 0;
  int samples[5];
  for (int i = 0; i < 5; i++) samples[i] = analogRead(PIN_SENSOR);
  for (int i = 0; i < 4; i++) {
    for (int j = i + 1; j < 5; j++) {
      if (samples[j] < samples[i]) { int t = samples[i]; samples[i] = samples[j]; samples[j] = t; }
    }
  }
  int adcSensor = samples[2]; // Median 5 sampel (kebal spike EMI busi/alternator)
  bool pintuBuka = (adcSensor >= 2100);
  bool getarAktif = (adcSensor >= 900 && adcSensor < 2100);

  if (pintuTerkunci && !mesinHidup && !alarmPintuAktif) {
    if (pintuBuka) {
      vibStartMs = 0;
      if (doorStartMs == 0) doorStartMs = now;
      else if (elapsedSince(now, doorStartMs) >= DEBOUNCE_INPUT_MS) {
        doorStartMs = 0;
        alarmPintuAktif = true;
        setModeAman(true);
        broadcastStatusAll();
      }
    } else if (getarAktif) {
      doorStartMs = 0;
      if (vibStartMs == 0) vibStartMs = now;
      else if (elapsedSince(now, vibStartMs) >= 60UL) {
        vibStartMs = 0;
        alarmPintuAktif = true;
        setModeAman(true);
        broadcastStatusAll();
      }
    } else {
      doorStartMs = 0;
      vibStartMs = 0;
    }
  } else {
    doorStartMs = 0;
    vibStartMs = 0;
  }
}

void prosesRemoteRF(unsigned long now) {
  if (rfMesinLastPkt != 0 && elapsedSince(now, rfMesinLastPkt) > RF_PACKET_GAP_MS) {
    rfMesinHoldStart = 0;
    rfMesinLastPkt   = 0;
    rfMesinFired     = false;
  }

  if (rfLearnSlot != RF_LEARN_NONE && elapsedSince(now, rfLearnStartMs) >= RF_LEARN_TIMEOUT_MS) {
    rfLearnSlot = RF_LEARN_NONE;
  }

  if (!mySwitch.available()) return;
  unsigned long val = mySwitch.getReceivedValue();
  mySwitch.resetAvailable();
  if (val == 0) return;

  if (rfLearnSlot != RF_LEARN_NONE) {
    if (val == lastRfCode && elapsedSince(now, lastRfMs) < 400UL) return;
    lastRfCode = val;
    lastRfMs   = now;
    if (rfLearnSlot == RF_LEARN_KUNCI) cfg.rfKunci    = (uint32_t)val;
    if (rfLearnSlot == RF_LEARN_BUKA)  cfg.rfBuka     = (uint32_t)val;
    if (rfLearnSlot == RF_LEARN_MESIN) cfg.rfMesin    = (uint32_t)val;
    if (rfLearnSlot == RF_LEARN_AMAN)  cfg.rfModeAman = (uint32_t)val;
    rfLearnSlot = RF_LEARN_NONE;
    saveConfig();
    flushConfigNow();
    bip(2, 120, 120, true);
    kedipSein(2);
    broadcastStatusAll();
    return;
  }

  if (!cfg.remoteRFAktif) return;

  // Anti-replay: RF 433MHz static code hanya boleh unlock/start jika BLE terautentikasi
  // terhubung dekat ATAU flag RF_STATIC_ALLOW_UNLOCK_START diaktifkan secara eksplisit.
  const bool rfSensitiveAllowed = RF_STATIC_ALLOW_UNLOCK_START || (bleClientConnected && bleClientAuthed);

  if (cfg.rfMesin != 0 && val == cfg.rfMesin) {
    if (rfMesinLastPkt == 0) {
      rfMesinHoldStart = now;
      rfMesinFired     = false;
    }
    rfMesinLastPkt = now;
    if (!rfMesinFired && elapsedSince(now, rfMesinHoldStart) >= RF_HOLD_START_MS) {
      rfMesinFired = true;
      lastRfCode = val;
      lastRfMs   = now;
      if (mesinHidup || kontakHidup) {
        aksiMatikanMesin(false);
      } else if (rfSensitiveAllowed) {
        setModeAman(false);
        aksiStartMesin();
      } else {
        Serial.println(F("[RF] Remote Start ditolak (anti-replay: hubungkan BLE terautentikasi)."));
      }
    }
    return;
  }

  if (val == lastRfCode && elapsedSince(now, lastRfMs) < 700UL) return;
  lastRfCode = val;
  lastRfMs   = now;

  if (cfg.rfKunci != 0 && val == cfg.rfKunci) {
    setModeAman(true);
    aksiKunciPintu();
  } else if (cfg.rfBuka != 0 && val == cfg.rfBuka) {
    if (rfSensitiveAllowed) {
      setModeAman(false);
      aksiBukaPintu();
    } else {
      Serial.println(F("[RF] Unlock ditolak (anti-replay: hubungkan BLE terautentikasi)."));
    }
  } else if (cfg.rfModeAman != 0 && val == cfg.rfModeAman) {
    if (!cfg.modeAman) {
      setModeAman(true);
      bip(3, 120, 120);
      kedipSein(3);
      broadcastStatusAll();
    } else if (rfSensitiveAllowed) {
      setModeAman(false);
      bip(2, 120, 120);
      kedipSein(2);
      broadcastStatusAll();
    } else {
      Serial.println(F("[RF] Nonaktifkan Mode Aman ditolak (anti-replay: butuh BLE terautentikasi)."));
    }
  }
}

void prosesProximityWiFi() {
  if (!cfg.modeProximity || bleClientConnected || WiFi.status() != WL_CONNECTED) return;
  int rssi = WiFi.RSSI();
  if (siapBukaProximity && !mesinHidup && rssi >= cfg.rssiBuka && rssi < 0) {
    setModeAman(false);
    aksiBukaPintu();
  } else if (siapKunciProximity && rssi <= cfg.rssiKunci) {
    setModeAman(true);
    aksiKunciPintu();
  }
}
