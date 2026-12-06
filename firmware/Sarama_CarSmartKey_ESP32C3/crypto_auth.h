#pragma once
#include <Arduino.h>
#include <WiFi.h>
#include <esp_random.h>
#include <mbedtls/md.h>
#include <mbedtls/sha256.h>

inline unsigned long elapsedSince(unsigned long now, unsigned long startMs) {
  return (unsigned long)(now - startMs);
}

inline uint32_t getDeviceChipId32() {
  uint64_t mac = ESP.getEfuseMac();
  return (uint32_t)((mac >> 24) ^ (mac & 0xFFFFFFFFULL));
}

inline uint16_t computeCrc16(const uint8_t* data, size_t len) {
  uint16_t crc = 0xFFFFU;
  for (size_t i = 0; i < len; i++) {
    crc ^= (uint16_t)data[i] << 8;
    for (uint8_t bit = 0; bit < 8; bit++) {
      crc = (crc & 0x8000U) ? (uint16_t)((crc << 1) ^ 0x1021U) : (uint16_t)(crc << 1);
    }
  }
  return crc;
}

inline void generateRandomNonceHex(char outHex[33]) {
  static const char HEX_CHARS[] = "0123456789abcdef";
  for (size_t i = 0; i < 4; i++) {
    uint32_t r = esp_random();
    for (uint8_t b = 0; b < 4; b++) {
      uint8_t val = (uint8_t)((r >> (b * 8)) & 0xFFU);
      outHex[(i * 4 + b) * 2]     = HEX_CHARS[(val >> 4) & 0x0F];
      outHex[(i * 4 + b) * 2 + 1] = HEX_CHARS[val & 0x0F];
    }
  }
  outHex[32] = '\0';
}

inline bool constantTimeEqualsHex(const char* a, const char* b, size_t len) {
  if (!a || !b) return false;
  uint8_t diff = 0;
  for (size_t i = 0; i < len; i++) {
    char ca = a[i], cb = b[i];
    if (ca == '\0' || cb == '\0') return false;
    if (ca >= 'A' && ca <= 'F') ca += 32;
    if (cb >= 'A' && cb <= 'F') cb += 32;
    diff |= (uint8_t)(ca ^ cb);
  }
  return (diff == 0) && (a[len] == '\0') && (b[len] == '\0');
}

inline void computeHmacSha256Hex(const char* rawKey, const char* message, char outHex[65]) {
  static const char HEX_CHARS[] = "0123456789abcdef";
  char upperKey[32] = {0};
  size_t kLen = 0;
  if (rawKey) {
    while (rawKey[kLen] != '\0' && kLen < sizeof(upperKey) - 1) {
      char c = rawKey[kLen];
      if (c >= 'a' && c <= 'z') c -= 32;
      upperKey[kLen++] = c;
    }
  }
  uint8_t digest[32];
  const mbedtls_md_info_t* mdInfo = mbedtls_md_info_from_type(MBEDTLS_MD_SHA256);
  mbedtls_md_hmac(mdInfo, (const unsigned char*)upperKey, kLen,
                  (const unsigned char*)(message ? message : ""),
                  message ? strlen(message) : 0, digest);
  for (size_t i = 0; i < 32; i++) {
    outHex[i * 2]     = HEX_CHARS[(digest[i] >> 4) & 0x0F];
    outHex[i * 2 + 1] = HEX_CHARS[digest[i] & 0x0F];
  }
  outHex[64] = '\0';
}

inline void generateFactorySerial(char* outBuf, size_t outSize) {
  uint8_t rnd[8] = {0};
  esp_fill_random(rnd, sizeof(rnd));
  snprintf(outBuf, outSize, "CAR%02X%02X%02X%02X%02X%02X%02X%02X",
           rnd[0], rnd[1], rnd[2], rnd[3], rnd[4], rnd[5], rnd[6], rnd[7]);
}
