#pragma once

// ============================================================================
// RECEIVER RF 433MHz, INPUT FISIK (D2/A0), TIMER SAFETY & SERIAL MONITOR
// ============================================================================

void setRfLearnMode(RfLearnTarget target, unsigned long now) {
  bool enteringLearn = (target != RF_LEARN_NONE && rfLearnTarget != target);
  rfLearnTarget = target;
  rfLearnStartedMs = (target == RF_LEARN_NONE) ? 0 : now;
  rfSwitch.setReceiveTolerance((target == RF_LEARN_NONE) ? RF_TOLERANCE_NORMAL : RF_TOLERANCE_LEARN);
  if (enteringLearn) {
    forceBeepCount(1); // 1x Beep Pendek (115ms) tanda modul siap menerima sinyal tombol remote RF
  }
}

void updateRf433Receiver(unsigned long now) {
  if (lastRfCode != 0 && (elapsedSince(now, lastRfMs) >= RF_DEBOUNCE_MS)) {
    lastRfCode = 0;
  }

  // Reset status tahan Tombol 1 (LOCK) bila tombol sudah dilepas
  if (rfLockLastPacketMs != 0 && (elapsedSince(now, rfLockLastPacketMs) > RF_HOLD_PACKET_GAP_MS)) {
    rfLockHoldStartMs       = 0;
    rfLockLastPacketMs      = 0;
    rfLockHoldSleepFired    = false;
    rfLockHoldStartedKontak = false;
  }

  // Reset status tahan Tombol 2 (UNLOCK) bila tombol sudah dilepas
  if (rfUnlockLastPacketMs != 0 && (elapsedSince(now, rfUnlockLastPacketMs) > RF_HOLD_PACKET_GAP_MS)) {
    rfUnlockHoldStartMs   = 0;
    rfUnlockLastPacketMs  = 0;
    rfUnlockHoldWakeFired = false;
  }

  // Reset urutan kombinasi Tombol 4 bila tombol sudah dilepas melebihi batas waktu urutan (2,2 detik)
  if (rfStartStopLastPacketMs != 0 && (elapsedSince(now, rfStartStopLastPacketMs) > RF_BTN4_SEQ_TIMEOUT_MS)) {
    rfStartStopHoldStartMs  = 0;
    rfStartStopLastPacketMs = 0;
    rfStartStopHoldFired    = false;
    rfBtn4SeqCount          = 0;
  }

  // Auto-batal mode rekam RF jika melewati batas 15 detik atau motor terkunci/kontak menyala
  if (rfLearnTarget != RF_LEARN_NONE) {
    if (cfg.modeAman || kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
      setRfLearnMode(RF_LEARN_NONE, now);
      Serial.println(F("[RF] Mode rekam dibatalkan demi keamanan (Mode Aman/Kontak aktif)."));
    } else if (rfLearnStartedMs != 0 && (elapsedSince(now, rfLearnStartedMs) >= RF_LEARN_TIMEOUT_MS)) {
      setRfLearnMode(RF_LEARN_NONE, now);
      Serial.println(F("[RF] Waktu rekam habis (15 detik), mode rekam otomatis dibatalkan."));
    }
  }

  if (!rfSwitch.available()) return;

  unsigned long code = rfSwitch.getReceivedValue();
  rfSwitch.resetAvailable();
  if (code == 0) return;

  lastSeenRfCode = code;

  // Mode Rekam / Pairing Kode Remote RF (cukup tekan singkat untuk semua slot 1..4)
  if (rfLearnTarget != RF_LEARN_NONE) {
    if (code == lastRfCode && elapsedSince(now, lastRfMs) < 350UL) return;
    lastRfCode = code;
    lastRfMs   = now;
    uint32_t learnedCode = (uint32_t)code;
    // Cegah duplikasi kode antar tombol (mis. jika Tombol 1 & Tombol 2 ditukar ulang)
    if (cfg.rfAman      == learnedCode) cfg.rfAman      = 0;
    if (cfg.rfNormal    == learnedCode) cfg.rfNormal    = 0;
    if (cfg.rfBeep      == learnedCode) cfg.rfBeep      = 0;
    if (cfg.rfStartStop == learnedCode) cfg.rfStartStop = 0;
    switch (rfLearnTarget) {
      case RF_LEARN_AMAN:      cfg.rfAman      = learnedCode; Serial.print(F("[RF] Tombol 1 (LOCK / AMAN)       = ")); break;
      case RF_LEARN_NORMAL:    cfg.rfNormal    = learnedCode; Serial.print(F("[RF] Tombol 2 (UNLOCK / NORMAL)   = ")); break;
      case RF_LEARN_BEEP:      cfg.rfBeep      = learnedCode; Serial.print(F("[RF] Tombol 3 (FINDER MOTOR)      = ")); break;
      case RF_LEARN_STARTSTOP: cfg.rfStartStop = learnedCode; Serial.print(F("[RF] Tombol 4 (START/STOP TAHAN)  = ")); break;
      default: break;
    }
    Serial.println(learnedCode);
    setRfLearnMode(RF_LEARN_NONE, now);
    rfLockHoldStartMs       = 0;
    rfLockLastPacketMs      = 0;
    rfLockHoldSleepFired    = false;
    rfLockHoldStartedKontak = false;
    rfUnlockHoldStartMs     = 0;
    rfUnlockLastPacketMs    = 0;
    rfUnlockHoldWakeFired   = false;
    rfStartStopHoldStartMs  = 0;
    rfStartStopLastPacketMs = 0;
    rfStartStopHoldFired    = false;
    rfBtn4SeqCount          = 0;
    saveConfig();
    flushConfigNow();
    forceBeepCount(2); // 2x Beep Pendek (115ms) tanda kode tombol remote RF berhasil tersimpan
    return;
  }

  if (!cfg.remoteFisikOn && !sleepModeActive) return;

  // Tombol 4:
  // - 1x Tahan Panjang (~2,4 detik): Start / Stop Mesin (WiFi tetap sesuai status saat ini)
  // - Kombinasi 3x Pencet Cepat (tanpa bunyi) + Pencet ke-4 Tahan Panjang (~2,4 detik): Reset WiFi ke Mode Setup AP (Ganti HP)
  if (cfg.rfStartStop != 0 && code == cfg.rfStartStop) {
    rfLockHoldStartMs       = 0;
    rfLockLastPacketMs      = 0;
    rfLockHoldSleepFired    = false;
    rfLockHoldStartedKontak = false;
    rfUnlockHoldStartMs     = 0;
    rfUnlockLastPacketMs    = 0;
    rfUnlockHoldWakeFired   = false;
    lastConnectedActivityMs = now;
    bool isNewPress = (rfStartStopLastPacketMs == 0) || (elapsedSince(now, rfStartStopLastPacketMs) > RF_BTN4_PRESS_GAP_MS);
    if (isNewPress) {
      // Jika setelah aksi tahan selesai tombol baru ditekan lagi dalam jeda <900ms, abaikan pantulan
      if (rfStartStopHoldFired && elapsedSince(now, lastRfMs) < RF_DEBOUNCE_MS) return;
      if (rfStartStopLastPacketMs != 0 && (elapsedSince(now, rfStartStopLastPacketMs) > RF_BTN4_SEQ_TIMEOUT_MS)) {
        rfBtn4SeqCount = 0;
      }
      // Jika pencetan sebelumnya ditahan terlalu lama (>1,1 dtk), bukan pencetan cepat sehingga urutan diulang dari 1
      if (rfBtn4SeqCount > 0 && rfStartStopHoldStartMs != 0 &&
          (elapsedSince(rfStartStopLastPacketMs, rfStartStopHoldStartMs) > 1100UL)) {
        rfBtn4SeqCount = 0;
      }
      rfBtn4SeqCount++;
      rfStartStopHoldStartMs  = now;
      rfStartStopLastPacketMs = now;
      rfStartStopHoldFired    = false;
      if (rfBtn4SeqCount == 1) {
        Serial.println(F("[RF] Tombol 4 ditekan — tahan 2-3 dtk (Start/Stop) atau 3x cepat + 1x panjang (Reset WiFi)..."));
      } else {
        Serial.print(F("[RF] Kombinasi cepat Tombol 4 ke-"));
        Serial.println(rfBtn4SeqCount);
      }
    } else {
      rfStartStopLastPacketMs = now;
      if (!rfStartStopHoldFired && (elapsedSince(now, rfStartStopHoldStartMs) >= RF_STARTSTOP_HOLD_MS)) {
        rfStartStopHoldFired = true;
        uint8_t completedSeq = rfBtn4SeqCount;
        rfBtn4SeqCount       = 0;
        lastRfCode           = code;
        lastRfMs             = now;

        if (completedSeq >= 4) {
          if (!cfg.modeAman && !kontakOn && !starterOn && !starterPreDelayActive && dsPhase == DS_IDLE) {
            Serial.println(F("[RF] Tombol 4 (3x Cepat + 1x Panjang) -> Reset WiFi ke Mode Setup AP!"));
            enterWifiSetupApMode(true, true);
          } else {
            Serial.println(F("[RF] Reset WiFi via Tombol 4 ditolak: pastikan Mode Normal (UNLOCK) & Kontak OFF."));
          }
        } else if (completedSeq == 1) {
          Serial.println(F("[RF] Tombol 4 ditahan 2.4 detik -> Eksekusi Start/Stop!"));
          if (kontakOn || dsPhase != DS_IDLE || starterOn || starterPreDelayActive) {
            actionKontakOff();
          } else {
            actionLangsungHidupFromRf();
          }
        }
      }
    }
    return;
  }

  // Tombol lain ditekan -> batalkan urutan kombinasi Tombol 4
  rfBtn4SeqCount          = 0;
  rfStartStopHoldStartMs  = 0;
  rfStartStopLastPacketMs = 0;
  rfStartStopHoldFired    = false;

  // Tombol 1: LOCK
  // - Tekan 1x singkat: Kunci Mode Aman (1x Beep Tegas 240 ms)
  // - Tahan ~2,4 detik (saat Kontak OFF): Kunci Mode Aman + Masuk Mode Hemat Daya (3x Beep Pendek, WiFi OFF)
  if (cfg.rfAman != 0 && code == cfg.rfAman) {
    rfUnlockHoldStartMs   = 0;
    rfUnlockLastPacketMs  = 0;
    rfUnlockHoldWakeFired = false;
    bool isNewLockPress = (rfLockLastPacketMs == 0) || (elapsedSince(now, rfLockLastPacketMs) > RF_HOLD_PACKET_GAP_MS);
    if (isNewLockPress) {
      if (code == lastRfCode && elapsedSince(now, lastRfMs) < RF_DEBOUNCE_MS) return;
      lastRfCode              = code;
      lastRfMs                = now;
      lastConnectedActivityMs = now;
      rfLockHoldStartMs       = now;
      rfLockLastPacketMs      = now;
      rfLockHoldSleepFired    = false;
      rfLockHoldStartedKontak = (kontakOn || dsPhase != DS_IDLE || starterOn || starterPreDelayActive);
      Serial.print(F("[RF] Tombol 1 (LOCK) diterima: "));
      Serial.println(code);
      actionModeAman();
    } else {
      rfLockLastPacketMs      = now;
      lastRfCode              = code;
      lastRfMs                = now;
      lastConnectedActivityMs = now;
      if (!rfLockHoldSleepFired &&
          !rfLockHoldStartedKontak &&
          !sleepModeActive &&
          cfg.rfNormal != 0 &&
          !kontakOn &&
          !starterOn &&
          !starterPreDelayActive &&
          dsPhase == DS_IDLE &&
          (elapsedSince(now, rfLockHoldStartMs) >= RF_LOCK_SLEEP_HOLD_MS)) {
        rfLockHoldSleepFired = true;
        Serial.println(F("[RF] Tombol 1 (LOCK) ditahan 2.4 detik -> Kunci Mode Aman & Masuk Mode Hemat Daya!"));
        enterPowerSaveSleep();
      }
    }
    return;
  }

  // Tombol selain Tombol 1 -> reset status tahan Tombol 1
  rfLockHoldStartMs       = 0;
  rfLockLastPacketMs      = 0;
  rfLockHoldSleepFired    = false;
  rfLockHoldStartedKontak = false;

  // Tombol 2: UNLOCK
  // - Tekan 1x singkat: Buka Mode Normal (2x Beep Pendek 115 ms — WiFi tetap mati bila sedang di Mode Hemat)
  // - Tahan ~2,4 detik: Buka Mode Normal + Bangunkan WiFi dari Mode Hemat Daya (1x Beep Panjang 450 ms, WiFi ON)
  if (cfg.rfNormal != 0 && code == cfg.rfNormal) {
    bool isNewUnlockPress = (rfUnlockLastPacketMs == 0) || (elapsedSince(now, rfUnlockLastPacketMs) > RF_HOLD_PACKET_GAP_MS);
    if (isNewUnlockPress) {
      if (code == lastRfCode && elapsedSince(now, lastRfMs) < RF_DEBOUNCE_MS) return;
      lastRfCode              = code;
      lastRfMs                = now;
      lastConnectedActivityMs = now;
      rfUnlockHoldStartMs     = now;
      rfUnlockLastPacketMs    = now;
      rfUnlockHoldWakeFired   = false;
      Serial.print(F("[RF] Tombol 2 (UNLOCK) diterima: "));
      Serial.println(code);
      actionModeNormal();
      if (WiFi.status() != WL_CONNECTED) {
        // Cegah timer failsafe 10 detik putus hotspot mengunci ulang secara otomatis setelah pengguna membuka kunci via Tombol 2
        failSafeTriggered = true;
      }
    } else {
      rfUnlockLastPacketMs    = now;
      lastRfCode              = code;
      lastRfMs                = now;
      lastConnectedActivityMs = now;
      if (!rfUnlockHoldWakeFired &&
          sleepModeActive &&
          (elapsedSince(now, rfUnlockHoldStartMs) >= RF_UNLOCK_WAKE_HOLD_MS)) {
        rfUnlockHoldWakeFired = true;
        Serial.println(F("[RF] Tombol 2 (UNLOCK) ditahan 2.4 detik -> Bangunkan WiFi dari Mode Hemat Daya!"));
        wakeFromPowerSaveSleep();
      }
    }
    return;
  }

  // Tombol selain Tombol 2 -> reset status tahan Tombol 2
  rfUnlockHoldStartMs   = 0;
  rfUnlockLastPacketMs  = 0;
  rfUnlockHoldWakeFired = false;

  // Tombol 3 menggunakan debounce anti-dobel tekan
  if (code == lastRfCode && elapsedSince(now, lastRfMs) < RF_DEBOUNCE_MS) return;
  lastRfCode = code;
  lastRfMs   = now;
  lastConnectedActivityMs = now;

  // Tombol 3 (Finder Motor: 1x pencet = 3 beep pendek, jeda 3 detik, 3x siklus) — tetap bekerja di Mode Hemat tanpa menyalakan WiFi
  if (cfg.rfBeep != 0 && code == cfg.rfBeep) {
    Serial.println(F("[RF] Tombol 3 (Finder Motor) -> 3x3 Beep"));
    actionCariMotor();
    return;
  }
}

void updateTimersAndSafety(unsigned long now) {
  if (starterPreDelayActive && (elapsedSince(now, starterPreDelayMs) >= BYPASS_PRE_STARTER_MS)) {
    starterPreDelayActive = false;
    if (kontakOn && isAppWifiControlAllowed()) {
      starterOn = true;
      engineStartedInCycle = true;
      starterStartMs = now;
      setRelay(PIN_RELAY_STARTER, true);
      broadcastWsStatus();
    } else {
      setRelay(PIN_RELAY_REM, false);
    }
  }

  if (starterOn && (elapsedSince(now, starterStartMs) >= MAX_STARTER_MS)) {
    stopStarterOutputKeepKontak();
    broadcastWsStatus();
  }

  if (dsPhase == DS_WAIT_PUMP) {
    unsigned long elapsed = elapsedSince(now, dsTimerMs);
    unsigned long pumpWaitMs = ((unsigned long)cfg.fuelPumpDelayMs < BYPASS_PRE_STARTER_MS)
      ? BYPASS_PRE_STARTER_MS
      : (unsigned long)cfg.fuelPumpDelayMs;
    if (elapsed >= (pumpWaitMs - BYPASS_PRE_STARTER_MS)) {
      setRelay(PIN_RELAY_STANDAR, true);
      setRelay(PIN_RELAY_REM, true);
    }
    if (elapsed >= pumpWaitMs) {
      starterOn = true;
      engineStartedInCycle = true;
      starterStartMs = now;
      setRelay(PIN_RELAY_STARTER, true);
      dsPhase = DS_CRANKING;
      dsTimerMs = now;
      broadcastWsStatus();
    }
  } else if (dsPhase == DS_CRANKING) {
    unsigned long crankDurMs = constrain((unsigned long)cfg.starterCrankMs, STARTER_CRANK_MIN_MS, STARTER_CRANK_MAX_MS);
    if (elapsedSince(now, dsTimerMs) >= crankDurMs) {
      stopStarterOutputKeepKontak();
      dsPhase = DS_IDLE;
      broadcastWsStatus();
    }
  }

  if (jokActive && (elapsedSince(now, jokStartMs) >= JOK_PULSE_MS)) {
    jokActive = false;
    setRelay(PIN_RELAY_JOK, false);
    broadcastWsStatus();
  }

  updateBeepTimer(now);
}

void updatePhysicalInputsAndTamper(unsigned long now) {
  // 1. Sensor Kunci Kontak Fisik D2 (hanya aktif jika ENABLE_KONTAK_FISIK_D2 = true)
  bool rawKeyOn = readPhysicalKontakOn();
  
  // Abaikan kedipan LOW sesaat akibat tegangan aki drop (voltage sag) saat motor baru distarter (selama starterOn aktif atau 1500ms setelah starter)
  static bool starterSagActive = false;
  static unsigned long lastStarterActiveMs = 0;
  if (starterOn || dsPhase != DS_IDLE) {
    starterSagActive = true;
    lastStarterActiveMs = now;
  } else if (starterSagActive && elapsedSince(now, lastStarterActiveMs) >= 1500UL) {
    starterSagActive = false;
  }
  bool starterSagImmunity = starterSagActive;

  if (rawKeyOn != physicalKeyLastRaw) {
    physicalKeyLastRaw = rawKeyOn;
    physicalKeyChangedMs = now;
  }
  unsigned long debounceTime = starterSagImmunity ? 300UL : PHYSICAL_KEY_DEBOUNCE_MS;
  bool holdOffKeyOffForSag = !rawKeyOn && physicalKeyOwnsKontak && starterSagImmunity;
  if (!holdOffKeyOffForSag && elapsedSince(now, physicalKeyChangedMs) >= debounceTime && rawKeyOn != physicalKeyStable) {
    physicalKeyStable = rawKeyOn;
    if (physicalKeyStable) {
      if (!cfg.modeAman) {
        // Mode Normal: kunci kontak asli tetap berfungsi seperti standar pabrik meski WiFi dalam Mode Hemat
        if (!kontakOn) {
          physicalKeyOwnsKontak = true;
          actionKontakOnPhysicalFactory();
        } else if (!physicalKeyOwnsKontak &&
                   kontakTurnedOnAtMs > 0 &&
                   elapsedSince(now, kontakTurnedOnAtMs) >= 1500UL) {
          // Handover aman saat berkendara (mis. baterai HP hampir habis):
          // Pengendara memutar kunci kontak fisik ke ON saat mesin sudah menyala dari Aplikasi/RF.
          // Jeda >=1,5 dtk dari kontakTurnedOnAtMs memastikan bukan feedback relay D6 sesaat.
          physicalKeyOwnsKontak = true;
          smartKeyStarterActive = false;
          if (hotspotCountdownWarnActive) {
            hotspotCountdownWarnActive = false;
            hotspotWarnPulse = false;
            if (beepRemaining == 0 && !alarmTriggered && !isFinderSequenceActive()) {
              setRelay(PIN_RELAY_BEEP, false);
            }
          }
          queueBeep(1);
          Serial.println(F("[KONTAK_FISIK] Handover aktif: kendali dialihkan ke Kunci Kontak Fisik (aman bila HP padam)."));
          if (!sleepModeActive) {
            broadcastWsStatus();
          }
        }
      } else {
        // Mode Aman aktif & kunci dipaksa ON -> tahan semua relay OFF + beep peringatan 10 dtk (WiFi tetap sesuai status saat ini)
        physicalKeyOwnsKontak = false;
        if (!kontakOn) {
          starterOn = false;
          starterPreDelayActive = false;
          dsPhase = DS_IDLE;
          setRelay(PIN_RELAY_KONTAK, false);
          setRelay(PIN_RELAY_STARTER, false);
          setRelay(PIN_RELAY_STANDAR, false);
          setRelay(PIN_RELAY_REM, false);
          cancelFinderSequence();
          hotspotCountdownWarnActive = false;
          hotspotWarnPulse = false;
          beepRemaining = 0;
          beepIsHigh = false;
          alarmTriggered = true;
          alarmTriggeredMs = now;
          alarmLastBlinkMs = now;
          alarmHornPulse = true;
          setRelay(PIN_RELAY_BEEP, true);
          if (!sleepModeActive) {
            broadcastWsStatus();
          }
        }
      }
    } else {
      if (physicalKeyOwnsKontak) {
        physicalKeyOwnsKontak = false;
        if (kontakOn) {
          actionKontakOff();
        }
      }
    }
  }

  // 2. Tombol Starter Fisik A0 (Diam >900, Ditekan <350)
  //    - Di Mode Normal: 100% murni standar pabrik (hanya memutar starter saat kontak ON; tidak ada 3x klik).
  //    - Di Mode Aman: Fitur SmartKey 3x Cepat Terproteksi (Nyalakan Kontak & Matikan Motor).
  bool rfHoldInProgress = (rfStartStopLastPacketMs != 0 && !rfStartStopHoldFired) ||
                          (rfLockLastPacketMs != 0 && !rfLockHoldSleepFired) ||
                          (rfUnlockLastPacketMs != 0 && !rfUnlockHoldWakeFired);

  // Izinkan polling A0 saat Kontak ON meskipun WiFi dalam Mode Hemat (agar starter fisik standar pabrik tetap jalan setelah kunci D2 ON / RF unlock)
  bool needPollA0 = (!rfHoldInProgress || physicalStarterOwnsCrank) &&
                    (kontakOn || (!sleepModeActive && (cfg.modeAman || smartKeyStarterActive)));

  if (!needPollA0) {
    physicalStarterLastRaw = false;
    physicalStarterStable = false;
    starterClickCount = 0;
  } else if (elapsedSince(now, lastStarterA0PollMs) >= PHYSICAL_STARTER_POLL_MS) {
    lastStarterA0PollMs = now;
    int rawA0 = analogRead(PIN_STARTER_FISIK);
    bool rawPressed = physicalStarterLastRaw ? (rawA0 < starterA0ReleaseThreshold)
                                             : (rawA0 < starterA0PressThreshold);
    if (rawPressed != physicalStarterLastRaw) {
      physicalStarterLastRaw = rawPressed;
      physicalStarterChangedMs = now;
    }

    if (elapsedSince(now, physicalStarterChangedMs) >= 30UL && rawPressed != physicalStarterStable) {
      physicalStarterStable = rawPressed;

      if (physicalStarterStable) {
        // === TOMBOL BARU SAJA DITEKAN (PRESS EVENT) ===
        starterLastPressMs = now;

        // --- MODE NORMAL (MURNI STANDAR PABRIK) ---
        // Jika sedang di Mode Normal dan bukan sesi SmartKey: tombol starter murni untuk memutar dinamo starter 1x
        if (!cfg.modeAman && !smartKeyStarterActive) {
          if (kontakOn && !starterOn && !starterPreDelayActive && dsPhase == DS_IDLE) {
            physicalStarterOwnsCrank = true;
            starterPreDelayActive = false;
            starterOn = true;
            engineStartedInCycle = true;
            starterStartMs = now;
            setRelay(PIN_RELAY_STARTER, true);
            if (!sleepModeActive) {
              broadcastWsStatus();
            }
          }
          return;
        }

        // --- MODE AMAN / SESI SMARTKEY (FITUR 3X CEPAT TERPROTEKSI) ---
        if (starterLastReleaseMs == 0 || elapsedSince(now, starterLastReleaseMs) > STARTER_CLICK_GAP_MS) {
          starterClickCount = 1;
        } else {
          starterClickCount++;
        }

        Serial.print(F("[SMARTKEY_STARTER] Ketukan ke-"));
        Serial.print(starterClickCount);
        Serial.print(F(" | Kontak: "));
        Serial.println(kontakOn ? F("ON") : F("OFF"));

        // KASUS 1: KONTAK MASIH OFF (DI MODE AMAN) -> 3x Cepat untuk Nyalakan Kontak
        if (!kontakOn) {
          if (starterClickCount >= 3) {
            starterClickCount = 0;
            starterLastReleaseMs = 0;

            // OPSI 2 TERPROTEKSI: Wajib ada HP Pemilik DEKAT motor (Hotspot tersambung + RSSI >= -78 dBm) atau Remote RF
            int currentRssi = (WiFi.status() == WL_CONNECTED) ? WiFi.RSSI() : -127;
            bool phoneNearby = (WiFi.status() == WL_CONNECTED) &&
                               (currentRssi < 0) &&
                               (currentRssi >= SMARTKEY_STARTER_MIN_RSSI_DBM);
            bool isAuthorized = phoneNearby || rfAuthorizedStart;

            if (isAuthorized) {
              Serial.println(F("[SMARTKEY_STARTER] 3x Klik Terproteksi VALID (HP dekat) -> Hidupkan Kontak!"));
              actionKontakOnFromSmartStarter();
            } else {
              Serial.print(F("[SMARTKEY_STARTER] 3x Klik DITOLAK: HP Pemilik tidak dekat motor (RSSI="));
              Serial.print(currentRssi);
              Serial.println(F(" dBm)!"));
              forceBeepCount(3); // 3x beep peringatan akses ditolak
            }
          }
        }
        // KASUS 2: KONTAK SUDAH ON DARI SMARTKEY
        else if (smartKeyStarterActive) {
          // 3x Klik Cepat saat Kontak ON / Mesin Hidup -> Matikan Motor & Kunci Kembali ke Mode Aman secara halus!
          // (Pada ketukan ke-1 & ke-2, dinamo starter TIDAK langsung diputar agar gigi dinamo tidak beradu)
          if (starterClickCount >= 3) {
            starterClickCount = 0;
            starterLastReleaseMs = 0;
            Serial.println(F("[SMARTKEY_STARTER] 3x Klik Cepat saat Kontak ON -> Matikan Motor & Kunci Mode Aman!"));
            if (starterOn) {
              stopStarterOutputKeepKontak();
            }
            actionMatikanFromSmartStarter();
          }
        }
      } else {
        // === TOMBOL DILEPAS (RELEASE EVENT) ===
        starterLastReleaseMs = now;

        // Jika tombol dilepas saat starter dinamo sedang memutar
        if (physicalStarterOwnsCrank) {
          stopStarterOutputKeepKontak();
          if (!sleepModeActive) {
            broadcastWsStatus();
          }
        }
      }
    }

    // Eksekusi putar dinamo starter HANYA saat tombol benar-benar ditahan melewati ambang halus
    // - Belum hidup (!engineStartedInCycle): tahan >= 280ms (setelah pompa injeksi siap 800ms) -> putar dinamo mulus
    // - Sudah hidup (engineStartedInCycle): ketukan cepat 1x/2x/3x 100% TIDAK memutar dinamo;
    //   hanya tahan panjang darurat >= 950ms jika mesin benar-benar mati mendadak
    if (physicalStarterStable &&
        kontakOn &&
        smartKeyStarterActive &&
        starterClickCount == 1 &&
        !starterOn &&
        !starterPreDelayActive &&
        dsPhase == DS_IDLE) {
      unsigned long smartPumpWaitMs = ((unsigned long)cfg.fuelPumpDelayMs < STARTER_INJECTION_DELAY_MS)
        ? (unsigned long)cfg.fuelPumpDelayMs
        : STARTER_INJECTION_DELAY_MS;
      bool pumpPrimed = (kontakTurnedOnAtMs == 0) || (elapsedSince(now, kontakTurnedOnAtMs) >= smartPumpWaitMs);
      unsigned long requiredHoldMs = engineStartedInCycle ? STARTER_RESTART_HOLD_MS : STARTER_CRANK_HOLD_MS;
      if (pumpPrimed && elapsedSince(now, starterLastPressMs) >= requiredHoldMs) {
        Serial.println(engineStartedInCycle
          ? F("[SMARTKEY_STARTER] Tahan darurat -> Starter ulang mesin!")
          : F("[SMARTKEY_STARTER] Tahan starter valid -> Dinamo Starter Memutar Mesin!"));
        starterClickCount = 0; // Sudah menjadi aksi tahan starter, bukan urutan multi-klik
        physicalStarterOwnsCrank = true;
        starterPreDelayActive = false;
        starterOn = true;
        engineStartedInCycle = true;
        starterStartMs = now;
        setRelay(PIN_RELAY_STANDAR, true); // Bypass standar samping
        setRelay(PIN_RELAY_STARTER, true);
        if (!sleepModeActive) {
          broadcastWsStatus();
        }
      }
    }

    // Auto-reset hitungan ketukan jika jeda melebihi batas gap (550ms)
    if (starterClickCount > 0 && starterClickCount < 3 && !physicalStarterStable && starterLastReleaseMs > 0) {
      if (elapsedSince(now, starterLastReleaseMs) > STARTER_CLICK_GAP_MS) {
        starterClickCount = 0;
      }
    }
  }

  // 2b. Auto-OFF 1 Menit Khusus Kontak dari 3x Klik SmartKey
  //     Jika kontak dinyalakan lewat 3x klik namun dalam 60 detik tidak ada perintah starter sama sekali,
  //     otomatis matikan kontak dan kunci kembali ke Mode Aman agar aki tidak tekor.
  if (smartKeyStarterActive &&
      kontakOn &&
      !engineStartedInCycle &&
      !starterOn &&
      !starterPreDelayActive &&
      dsPhase == DS_IDLE &&
      kontakTurnedOnAtMs > 0 &&
      elapsedSince(now, kontakTurnedOnAtMs) >= SMARTKEY_IDLE_KONTAK_MS) {
    Serial.println(F("[SMARTKEY_STARTER] 1 menit tanpa starter -> Otomatis matikan kontak & kunci Mode Aman!"));
    actionMatikanFromSmartStarter();
  }

  // 3. Peringatan Mode Aman 10 detik saat kontak fisik D2 dipaksa (Sirine SFM-27: 180ms ON / 140ms OFF)
  if (alarmTriggered) {
    unsigned long alarmInterval = alarmHornPulse ? ALARM_ON_MS : ALARM_OFF_MS;
    if (elapsedSince(now, alarmTriggeredMs) >= MODE_AMAN_ALARM_MS) {
      alarmTriggered = false;
      alarmHornPulse = false;
      if (beepRemaining == 0 && !isFinderSequenceActive() && !hotspotCountdownWarnActive) {
        setRelay(PIN_RELAY_BEEP, false);
      }
      if (!sleepModeActive) {
        broadcastWsStatus();
      }
    } else if (beepRemaining == 0 && !isFinderSequenceActive() && (elapsedSince(now, alarmLastBlinkMs) >= alarmInterval)) {
      alarmLastBlinkMs = now;
      alarmHornPulse = !alarmHornPulse;
      setRelay(PIN_RELAY_BEEP, alarmHornPulse);
    }
  }

  // 4. Sensor Getar HW-072 pada Pin D0 (GPIO16 dengan INPUT_PULLDOWN_16)
  //    - Aktif saat ENABLE_VIBRATION_SENSOR_D0 && cfg.vibrationSensorOn && cfg.modeAman && !kontakOn
  //      (tetap aktif saat Mode Hemat Daya agar proteksi anti-maling tidak padam saat parkir lama)
  //    - Dilengkapi: Arming Delay 2,5 dtk, Buzzer/Sirine Blanking (anti-loop bunyi terus),
  //      Proteksi Pin Stuck-HIGH (trimpot terlalu sensitif), dan Filter Multi-Pulsa (anti-EMI WiFi)
  static bool          vibModeWasActive      = false;
  static unsigned long vibModeEnteredMs      = 0;
  static unsigned long vibLastAudioActiveMs  = 0;
  static unsigned long vibLastAlarmEndedMs   = 0;
  static bool          vibPrevAlarmTriggered = false;
  static bool          vibArmed              = false;
  static unsigned long vibIdleLowSinceMs     = 0;
  static bool          vibStuckWarnLogged    = false;
  static bool          vibLastActive         = false;
  static unsigned long vibHighStartMs        = 0;
  static bool          vibPulseCountedInHigh = false;
  static uint8_t       vibPulseCount         = 0;
  static unsigned long vibWindowStartMs      = 0;

  if (vibPrevAlarmTriggered && !alarmTriggered) {
    vibLastAlarmEndedMs = now;
    vibArmed = false;
    vibIdleLowSinceMs = 0;
    vibPulseCount = 0;
  }
  vibPrevAlarmTriggered = alarmTriggered;

  bool audioOrRelayBusy = alarmTriggered || (beepRemaining > 0) || isFinderSequenceActive() || hotspotCountdownWarnActive || jokActive;
  if (audioOrRelayBusy) {
    vibLastAudioActiveMs = now;
  } else if (vibLastAudioActiveMs != 0 && elapsedSince(now, vibLastAudioActiveMs) >= VIBRATION_POST_QUIET_MS) {
    vibLastAudioActiveMs = 0;
  }
  if (vibLastAlarmEndedMs != 0 && elapsedSince(now, vibLastAlarmEndedMs) >= VIBRATION_ALARM_COOLDOWN_MS) {
    vibLastAlarmEndedMs = 0;
  }

  static bool vibArmingGraceDone = false;
  bool canMonitorVibration = ENABLE_VIBRATION_SENSOR_D0 && cfg.vibrationSensorOn && cfg.modeAman && !kontakOn;
  vibDiagCanMonitor = canMonitorVibration;
  vibDiagAudioBusy  = audioOrRelayBusy;
  if (!canMonitorVibration) {
    vibModeWasActive      = false;
    vibArmingGraceDone    = false;
    vibArmed              = false;
    vibIdleLowSinceMs     = 0;
    vibStuckWarnLogged    = false;
    vibLastActive         = false;
    vibHighStartMs        = 0;
    vibPulseCountedInHigh = false;
    vibPulseCount         = 0;
    vibWindowStartMs      = 0;
    vibDiagArmed          = false;
    vibDiagInGrace        = false;
    vibDiagInQuiet        = false;
    vibDiagInCool         = false;
    vibDiagRawActive      = (digitalRead(PIN_VIBRATION_SENSOR) == (VIBRATION_SENSOR_ACTIVE_LOW ? LOW : HIGH));
    vibDiagPulseCount     = 0;
    vibDiagHighDurMs      = 0;
  } else {
    if (!vibModeWasActive) {
      vibModeWasActive      = true;
      vibModeEnteredMs      = now;
      vibArmingGraceDone    = false;
      vibArmed              = false;
      vibIdleLowSinceMs     = 0;
      vibStuckWarnLogged    = false;
      vibLastActive         = false;
      vibHighStartMs        = 0;
      vibPulseCountedInHigh = false;
      vibPulseCount         = 0;
      vibWindowStartMs      = 0;
    }

    if (!vibArmingGraceDone && elapsedSince(now, vibModeEnteredMs) >= VIBRATION_ARM_DELAY_MS) {
      vibArmingGraceDone = true;
    }
    bool inArmingGrace  = !vibArmingGraceDone;
    bool inAudioQuiet   = audioOrRelayBusy || (vibLastAudioActiveMs != 0 && elapsedSince(now, vibLastAudioActiveMs) < VIBRATION_POST_QUIET_MS);
    bool inAlarmCool    = (vibLastAlarmEndedMs != 0 && elapsedSince(now, vibLastAlarmEndedMs) < VIBRATION_ALARM_COOLDOWN_MS);
    bool rawVibActive   = (digitalRead(PIN_VIBRATION_SENSOR) == (VIBRATION_SENSOR_ACTIVE_LOW ? LOW : HIGH));

    if (inArmingGrace || inAudioQuiet || inAlarmCool) {
      // Abaikan seluruh getaran selama jeda aktivasi, bunyi buzzer/sirine/selenoid jok, dan cooldown; wajib diam stabil lagi sebelum armed
      vibArmed              = false;
      vibIdleLowSinceMs     = 0;
      vibLastActive         = rawVibActive;
      vibHighStartMs        = 0;
      vibPulseCountedInHigh = false;
      vibPulseCount         = 0;
      vibWindowStartMs      = 0;
    } else if (!vibArmed) {
      // Wajib stabil diam (LOW) minimal 350ms sebelum sensor resmi aktif (cegah bunyi nonstop jika trimpot HW-072 terlalu sensitif / kabel salah)
      if (!rawVibActive) {
        if (vibIdleLowSinceMs == 0) {
          vibIdleLowSinceMs = now;
        } else if (elapsedSince(now, vibIdleLowSinceMs) >= VIBRATION_IDLE_SETTLE_MS) {
          vibArmed           = true;
          vibStuckWarnLogged = false;
          vibLastActive      = false;
          vibHighStartMs     = 0;
          vibPulseCount      = 0;
        }
      } else {
        vibIdleLowSinceMs = 0;
        if (!vibStuckWarnLogged && elapsedSince(now, vibModeEnteredMs) >= (VIBRATION_ARM_DELAY_MS + 1000UL)) {
          vibStuckWarnLogged = true;
          Serial.println(F("[VIBRATION] Peringatan: Pin D0 tertahan aktif! Putar trimpot HW-072 hingga LED DO padam saat motor diam."));
        }
      }
    } else {
      // Sensor aktif & sudah stabil diam -> lakukan verifikasi pulsa getar nyata
      if (vibPulseCount > 0 && elapsedSince(now, vibWindowStartMs) > VIBRATION_PULSE_WINDOW_MS) {
        vibPulseCount = 0;
      }

      bool triggerVibrationAlarm = false;
      if (rawVibActive) {
        if (!vibLastActive || vibHighStartMs == 0) {
          vibHighStartMs        = now;
          vibPulseCountedInHigh = false;
        } else {
          unsigned long highDur = elapsedSince(now, vibHighStartMs);
          if (!vibPulseCountedInHigh && highDur >= VIBRATION_MIN_PULSE_MS) {
            vibPulseCountedInHigh = true;
            if (vibPulseCount == 0) {
              vibWindowStartMs = now;
            }
            vibPulseCount++;
            if (vibPulseCount >= VIBRATION_REQUIRED_PULSES) {
              triggerVibrationAlarm = true;
            }
          }
          if (highDur >= VIBRATION_SUSTAINED_MS) {
            triggerVibrationAlarm = true;
          }
        }
      } else {
        vibHighStartMs        = 0;
        vibPulseCountedInHigh = false;
      }
      vibLastActive = rawVibActive;

      if (triggerVibrationAlarm) {
        vibPulseCount         = 0;
        vibWindowStartMs      = 0;
        vibHighStartMs        = 0;
        vibPulseCountedInHigh = false;
        vibArmed              = false; // Wajib stabil diam lagi setelah siklus alarm selesai
        vibIdleLowSinceMs     = 0;
        Serial.println(F("[VIBRATION] Getaran nyata terdeteksi di Mode Aman -> Picu Sirine Alarm 10 dtk & Tamper Telemetry!"));
        cancelFinderSequence();
        hotspotCountdownWarnActive = false;
        hotspotWarnPulse = false;
        beepRemaining = 0;
        beepIsHigh = false;
        alarmTriggered = true;
        alarmTriggeredMs = now;
        alarmLastBlinkMs = now;
        alarmHornPulse = true;
        setRelay(PIN_RELAY_BEEP, true);
        if (!sleepModeActive) {
          broadcastWsStatus();
        }
      }
    }
    vibDiagArmed      = vibArmed;
    vibDiagInGrace    = inArmingGrace;
    vibDiagInQuiet    = inAudioQuiet;
    vibDiagInCool     = inAlarmCool;
    vibDiagRawActive  = rawVibActive;
    vibDiagPulseCount = vibPulseCount;
    vibDiagHighDurMs  = (rawVibActive && vibHighStartMs != 0) ? elapsedSince(now, vibHighStartMs) : 0UL;
  }
}

// --- Serial Monitor Produksi (Pairing RF & Info WiFi/Status) ---
void printRfList() {
  Serial.println(F("=== Kode Remote RF 433MHz ==="));
  Serial.print(F("1. LOCK (MODE AMAN)     : ")); Serial.println(cfg.rfAman);
  Serial.print(F("2. UNLOCK (MODE NORMAL) : ")); Serial.println(cfg.rfNormal);
  Serial.print(F("3. FINDER MOTOR (3x3)   : ")); Serial.println(cfg.rfBeep);
  Serial.print(F("4. START/STOP (TAHAN)   : ")); Serial.println(cfg.rfStartStop);
}

void handleSerialLine(String cmd) {
  cmd.trim();
  if (cmd.length() == 0) return;

  if (cmd.equalsIgnoreCase("help")) {
    Serial.println(F("Info      : status | wifi | rf list | rf clear | getar on | getar off"));
    Serial.println(F("Pairing   : rf learn 1 (Lock/Aman) | rf learn 2 (Unlock/Normal) | rf learn 3 (Finder) | rf learn 4 (Start/Stop & Reset WiFi)"));
    Serial.println(F("Kalibrasi : starter set <crankMs 400..2500> <pumpMs 0..4000>"));
    Serial.println(F("Produksi  : serial set <SN> | wifi set <SSID>|<PASS>"));
    return;
  }
  if (cmd.equalsIgnoreCase("getar on")) {
    actionGetarOn();
    Serial.println(F("[VIBRATION] Sensor Getar D0 diaktifkan (ON)."));
    return;
  }
  if (cmd.equalsIgnoreCase("getar off")) {
    if (cfg.modeAman) {
      Serial.println(F("[VIBRATION] Ditolak: Buka Mode Normal terlebih dahulu untuk menonaktifkan sensor getar."));
      return;
    }
    actionGetarOff();
    Serial.println(F("[VIBRATION] Sensor Getar D0 dinonaktifkan (OFF)."));
    return;
  }
  if (cmd.equalsIgnoreCase("status")) {
    Serial.print(F("Status 5-bit: "));
    Serial.println(buildStatusCode5Bit());
    Serial.print(F("D2 Kontak: "));
    Serial.print(readPhysicalKontakOn() ? F("ON") : F("OFF"));
    Serial.print(F(" | D0 Getar: "));
    Serial.print(digitalRead(PIN_VIBRATION_SENSOR) == HIGH ? F("HIGH") : F("LOW"));
    Serial.print(F(" ("));
    Serial.print(cfg.vibrationSensorOn ? F("ON") : F("OFF"));
    Serial.println(F(")"));
    Serial.print(F("Starter Crank: "));
    Serial.print(cfg.starterCrankMs);
    Serial.print(F("ms | Pompa: "));
    Serial.print(cfg.fuelPumpDelayMs);
    Serial.print(F("ms | A0 Base: "));
    Serial.println(starterA0Baseline);
    return;
  }
  if (startsWithIgnoreCase(cmd, "starter set ")) {
    if (cfg.modeAman) {
      Serial.println(F("[STARTER] Ditolak: Buka Mode Normal terlebih dahulu sebelum mengubah kalibrasi."));
      return;
    }
    String rest = cmd.substring(12);
    rest.trim();
    int sp = rest.indexOf(' ');
    if (sp <= 0) {
      Serial.println(F("[STARTER] Format: starter set <crankMs 400..2500> <pumpMs 0..4000>"));
      return;
    }
    int cVal = rest.substring(0, sp).toInt();
    int pVal = rest.substring(sp + 1).toInt();
    if (!actionSetStarterCalibration((uint16_t)constrain(cVal, (int)STARTER_CRANK_MIN_MS, (int)STARTER_CRANK_MAX_MS),
                                     (uint16_t)constrain(pVal, (int)FUEL_PUMP_MIN_MS, (int)FUEL_PUMP_MAX_MS))) {
      Serial.println(F("[STARTER] Ditolak: tunggu proses starter selesai terlebih dahulu."));
    }
    return;
  }
  if (cmd.equalsIgnoreCase("wifi")) {
    Serial.print(F("Mode   : ")); Serial.println(inSetupApMode ? F("SETUP AP") : F("CLIENT STA"));
    Serial.print(F("Serial : "));
    if (cfg.modeAman) {
      char maskedSn[16];
      formatMaskedSerialHint(maskedSn, sizeof(maskedSn));
      Serial.print(maskedSn);
      Serial.println(F(" (Mode Aman — buka Mode Normal untuk lihat penuh)"));
    } else {
      Serial.println(activeSerialPrefix());
    }
    if (inSetupApMode) {
      char apPass[64];
      bool usesSerialPass = buildSetupApPassword(apPass, sizeof(apPass));
      Serial.print(F("AP     : ")); Serial.println(setupApSsid);
      Serial.print(F("Sandi  : "));
      if (cfg.modeAman && usesSerialPass) {
        Serial.println(F("*** (tersembunyi di Mode Aman)"));
      } else {
        Serial.print(apPass);
        Serial.println(usesSerialPass ? F(" (Serial Unit)") : F(" (Default)"));
      }
      Serial.println(F("IP AP  : 192.168.4.1"));
    } else {
      Serial.print(F("SSID   : "));
      if (cfg.modeAman) {
        Serial.println(F("(tersembunyi di Mode Aman)"));
      } else {
        Serial.println(activeWifiSsid());
      }
      Serial.print(F("Konek  : ")); Serial.println(WiFi.status() == WL_CONNECTED ? F("YA") : F("BELUM"));
      Serial.print(F("IP     : ")); Serial.println(WiFi.localIP());
    }
    return;
  }
  if (startsWithIgnoreCase(cmd, "wifi set ")) {
    if (cfg.modeAman || kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
      Serial.println(F("[WIFI] Ditolak: Buka Mode Normal & matikan Kontak terlebih dahulu."));
      return;
    }
    String rest = cmd.substring(9);
    int barIdx = rest.indexOf('|');
    String ssid = (barIdx >= 0) ? rest.substring(0, barIdx) : rest;
    String pass = (barIdx >= 0) ? rest.substring(barIdx + 1) : "";
    ssid.trim();
    if (ssid.length() < 1 || ssid.length() > 32) {
      Serial.println(F("[WIFI] SSID harus 1..32 karakter. Format: wifi set <SSID>|<PASS>"));
      return;
    }
    if (pass.length() > 0 && (pass.length() < 8 || pass.length() > 63)) {
      Serial.println(F("[WIFI] Password WPA2 harus 8..63 karakter (atau kosongkan)."));
      return;
    }
    applyProvisionedWifiCredentials(ssid, pass);
    forceBeepCount(2);
    return;
  }
  if (startsWithIgnoreCase(cmd, "serial set ")) {
    if (cfg.modeAman || kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
      Serial.println(F("[SERIAL] Ditolak: Buka Mode Normal & matikan Kontak terlebih dahulu."));
      return;
    }
    String nextSn = cmd.substring(11);
    nextSn.trim();
    if (!isValidSerialString(nextSn.c_str())) {
      Serial.println(F("[SERIAL] Format SN tidak valid (wajib 6..20 huruf/angka tanpa spasi)."));
      return;
    }
    copySafeCString(cfg.deviceSerial, sizeof(cfg.deviceSerial), nextSn.c_str());
    saveConfig();
    flushConfigNow();
    Serial.print(F("[SERIAL] Serial disimpan: "));
    Serial.println(activeSerialPrefix());
    Serial.println(F("[SERIAL] Restart modul agar rute baru aktif..."));
    delay(150);
    ESP.restart();
    return;
  }
  if (cmd.equalsIgnoreCase("rf list")) {
    if (cfg.modeAman) {
      Serial.println(F("[RF] Tersembunyi di Mode Aman — buka Mode Normal untuk melihat kode remote."));
      return;
    }
    printRfList();
    return;
  }
  if (cmd.equalsIgnoreCase("rf clear")) {
    if (cfg.modeAman || kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
      Serial.println(F("[RF] Ditolak: Buka Mode Normal & matikan Kontak terlebih dahulu."));
      return;
    }
    setRfLearnMode(RF_LEARN_NONE, millis());
    cfg.rfNormal = cfg.rfAman = cfg.rfBeep = cfg.rfStartStop = 0;
    saveConfig();
    flushConfigNow();
    forceLongBeepCount(1); // 1x Beep Panjang (450ms) tanda seluruh kode remote RF dihapus
    Serial.println(F("[RF] Semua kode remote dihapus."));
    return;
  }
  if (startsWithIgnoreCase(cmd, "rf learn")) {
    if (cfg.modeAman || kontakOn || starterOn || starterPreDelayActive || dsPhase != DS_IDLE) {
      Serial.println(F("[RF] Ditolak: Buka Mode Normal & matikan Kontak terlebih dahulu sebelum pairing."));
      return;
    }
  }
  if (cmd.equalsIgnoreCase("rf learn 1") || cmd.equalsIgnoreCase("rf learn lock") || cmd.equalsIgnoreCase("rf learn aman"))     { setRfLearnMode(RF_LEARN_AMAN, millis());      Serial.println(F("Tekan TOMBOL 1 (LOCK / Mode Aman) dalam 15 dtk..."));         return; }
  if (cmd.equalsIgnoreCase("rf learn 2") || cmd.equalsIgnoreCase("rf learn unlock") || cmd.equalsIgnoreCase("rf learn normal")) { setRfLearnMode(RF_LEARN_NORMAL, millis());    Serial.println(F("Tekan TOMBOL 2 (UNLOCK / Mode Normal) dalam 15 dtk..."));     return; }
  if (cmd.equalsIgnoreCase("rf learn 3") || cmd.equalsIgnoreCase("rf learn finder") || cmd.equalsIgnoreCase("rf learn beep"))   { setRfLearnMode(RF_LEARN_BEEP, millis());      Serial.println(F("Tekan TOMBOL 3 (Finder Motor) dalam 15 dtk..."));             return; }
  if (cmd.equalsIgnoreCase("rf learn 4") || cmd.equalsIgnoreCase("rf learn start"))                                             { setRfLearnMode(RF_LEARN_STARTSTOP, millis()); Serial.println(F("Tekan TOMBOL 4 (Start/Matikan) dalam 15 dtk..."));             return; }
}

void processSerialCommand() {
  while (Serial.available() > 0) {
    char ch = (char)Serial.read();
    if (ch == '\r' || ch == '\n') {
      if (serialCmdOverflow) {
        serialCmdLen = 0;
        serialCmdOverflow = false;
        Serial.println(F("[SERIAL] Perintah terlalu panjang (maks 127 karakter) — dibatalkan."));
      } else if (serialCmdLen > 0) {
        serialCmdBuf[serialCmdLen] = '\0';
        String line(serialCmdBuf);
        serialCmdLen = 0;
        handleSerialLine(line);
      }
    } else if (!serialCmdOverflow) {
      if (serialCmdLen < sizeof(serialCmdBuf) - 1) {
        serialCmdBuf[serialCmdLen++] = ch;
      } else {
        serialCmdOverflow = true;
      }
    }
  }
}
