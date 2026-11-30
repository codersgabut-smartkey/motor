#pragma once

#include <bearssl/bearssl_hash.h>
#include <bearssl/bearssl_hmac.h>

// ============================================================================
// UTILITAS KRIPTOGRAFI & INTEGRITAS (CRC16-CCITT, NONCE & HMAC-SHA256)
// Menggunakan BearSSL bawaan ESP8266 Arduino Core tanpa library tambahan.
// ============================================================================

inline uint16_t computeCrc16Ccitt(const uint8_t* data, size_t len) {
  uint16_t crc = 0xFFFFU;
  for (size_t i = 0; i < len; i++) {
    crc ^= (uint16_t)data[i] << 8;
    for (uint8_t bit = 0; bit < 8; bit++) {
      if (crc & 0x8000U) {
        crc = (uint16_t)((crc << 1) ^ 0x1021U);
      } else {
        crc = (uint16_t)(crc << 1);
      }
    }
  }
  return crc;
}

inline void generateRandomNonceHex(char outHex[33]) {
  static const char HEX_DIGITS[] = "0123456789abcdef";
  uint32_t entropy = ESP.getCycleCount() ^ micros() ^ ESP.getChipId();
  for (size_t i = 0; i < 16; i++) {
    uint32_t hwRand = RANDOM_REG32;
    uint8_t byteVal = (uint8_t)((hwRand ^ (entropy >> ((i & 3) * 8)) ^ (i * 0x5AU)) & 0xFFU);
    entropy = (entropy * 1664525UL) + 1013904223UL + hwRand;
    outHex[i * 2]     = HEX_DIGITS[(byteVal >> 4) & 0x0F];
    outHex[i * 2 + 1] = HEX_DIGITS[byteVal & 0x0F];
  }
  outHex[32] = '\0';
}

inline bool constantTimeEqualsIgnoreCaseHex(const char* a, const char* b, size_t len) {
  if (a == nullptr || b == nullptr) return false;
  uint8_t diff = 0;
  for (size_t i = 0; i < len; i++) {
    char ca = a[i];
    char cb = b[i];
    if (ca == '\0' || cb == '\0') return false;
    if (ca >= 'A' && ca <= 'F') ca = (char)(ca + 32);
    if (cb >= 'A' && cb <= 'F') cb = (char)(cb + 32);
    diff |= (uint8_t)(ca ^ cb);
  }
  return (diff == 0) && (a[len] == '\0') && (b[len] == '\0');
}

inline void computeHmacSha256HexUpperKey(const char* rawKey, const char* message, char outHex[65]) {
  static const char HEX_DIGITS[] = "0123456789abcdef";
  char upperKey[32];
  size_t keyLen = 0;
  if (rawKey != nullptr) {
    while (rawKey[keyLen] != '\0' && keyLen < sizeof(upperKey) - 1) {
      char c = rawKey[keyLen];
      if (c >= 'a' && c <= 'z') c = (char)(c - 32);
      upperKey[keyLen++] = c;
    }
  }
  upperKey[keyLen] = '\0';

  br_hmac_key_context keyCtx;
  br_hmac_context hmacCtx;
  br_hmac_key_init(&keyCtx, &br_sha256_vtable, upperKey, keyLen);
  br_hmac_init(&hmacCtx, &keyCtx, 32);
  if (message != nullptr) {
    br_hmac_update(&hmacCtx, message, strlen(message));
  }
  uint8_t digest[32];
  br_hmac_out(&hmacCtx, digest);

  for (size_t i = 0; i < 32; i++) {
    outHex[i * 2]     = HEX_DIGITS[(digest[i] >> 4) & 0x0F];
    outHex[i * 2 + 1] = HEX_DIGITS[digest[i] & 0x0F];
  }
  outHex[64] = '\0';
}

inline bool isValidMd5Hex32(const String& s) {
  if (s.length() != 32) return false;
  for (size_t i = 0; i < 32; i++) {
    char c = s[i];
    bool ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    if (!ok) return false;
  }
  return true;
}

inline String sanitizeAckIdToken(const String& raw) {
  String clean;
  clean.reserve(16);
  for (size_t i = 0; i < raw.length() && clean.length() < 16; i++) {
    char c = raw[i];
    bool ok = (c >= '0' && c <= '9') ||
              (c >= 'A' && c <= 'Z') ||
              (c >= 'a' && c <= 'z') ||
              c == '_' || c == '-';
    if (ok) {
      clean += c;
    }
  }
  return clean;
}
