package com.sarama.motor.network

import java.security.MessageDigest

sealed interface OtaFirmwareValidationResult {
    data class Valid(
        val detectedVersion: String?,
        val md5Hex: String,
        val sizeBytes: Int,
        val hasSignedMarker: Boolean,
        val targetChip: String? = null
    ) : OtaFirmwareValidationResult

    data class Invalid(val reason: String) : OtaFirmwareValidationResult
}

/**
 * Validates ESP8266 and ESP32-C3 OTA firmware binaries (.bin) before uploading to the motorcycle module.
 * Rejects renamed non-binary files, foreign projects, and truncated files.
 */
object OtaFirmwareValidator {
    const val MIN_FIRMWARE_BYTES = 65_536
    const val MAX_FIRMWARE_BYTES = 2_097_152
    private const val ESP_IMAGE_MAGIC_BYTE: Byte = 0xE9.toByte()

    private val OFFICIAL_ESP8266_MARKER_BYTES = "BIKORA_SMARTKEY_ESP8266_V2".toByteArray(Charsets.US_ASCII)
    private val OFFICIAL_ESP8266_STAMP_PREFIX_BYTES = "BIKORA_SMARTKEY_ESP8266_V2|".toByteArray(Charsets.US_ASCII)
    private val OFFICIAL_ESP32C3_MARKER_BYTES = "BIKORA_SMARTKEY_ESP32C3_V3".toByteArray(Charsets.US_ASCII)
    private val OFFICIAL_ESP32C3_STAMP_PREFIX_BYTES = "BIKORA_SMARTKEY_ESP32C3_V3|".toByteArray(Charsets.US_ASCII)
    private val LEGACY_VERSION_SUFFIX_BYTES = "-sarama-ota".toByteArray(Charsets.US_ASCII)
    private val LEGACY_PROTOCOL_MARKER_BYTES = "wsChallengeAuth".toByteArray(Charsets.US_ASCII)

    fun validate(bytes: ByteArray): OtaFirmwareValidationResult {
        if (bytes.size < MIN_FIRMWARE_BYTES) {
            return OtaFirmwareValidationResult.Invalid(
                "File pembaruan terlalu kecil atau tidak lengkap (minimal 64 KB)."
            )
        }
        if (bytes.size > MAX_FIRMWARE_BYTES) {
            return OtaFirmwareValidationResult.Invalid(
                "Ukuran file terlalu besar (maksimal 2 MB untuk perangkat motor)."
            )
        }
        if (bytes[0] != ESP_IMAGE_MAGIC_BYTE) {
            return OtaFirmwareValidationResult.Invalid(
                "File ditolak: bukan biner perangkat Bikora SmartKey yang valid."
            )
        }

        val hasEsp8266Marker = indexOfBytes(bytes, OFFICIAL_ESP8266_MARKER_BYTES) >= 0
        val hasEsp32C3Marker = indexOfBytes(bytes, OFFICIAL_ESP32C3_MARKER_BYTES) >= 0
        val hasOfficialMarker = hasEsp8266Marker || hasEsp32C3Marker
        val hasLegacyMarkers = indexOfBytes(bytes, LEGACY_VERSION_SUFFIX_BYTES) >= 0 &&
            indexOfBytes(bytes, LEGACY_PROTOCOL_MARKER_BYTES) >= 0

        if (!hasOfficialMarker && !hasLegacyMarkers) {
            return OtaFirmwareValidationResult.Invalid(
                "File ditolak: tidak ditemukan penanda resmi firmware Bikora SmartKey."
            )
        }

        val detectedVersion = extractEmbeddedVersion(bytes)
        val md5Hex = computeMd5Hex(bytes)
        val targetChip = when {
            hasEsp32C3Marker -> "ESP32-C3"
            hasEsp8266Marker || hasLegacyMarkers -> "ESP8266"
            else -> null
        }

        return OtaFirmwareValidationResult.Valid(
            detectedVersion = detectedVersion,
            md5Hex = md5Hex,
            sizeBytes = bytes.size,
            hasSignedMarker = hasOfficialMarker,
            targetChip = targetChip
        )
    }

    internal fun extractEmbeddedVersion(bytes: ByteArray): String? {
        for (prefix in listOf(OFFICIAL_ESP32C3_STAMP_PREFIX_BYTES, OFFICIAL_ESP8266_STAMP_PREFIX_BYTES)) {
            val stampIdx = indexOfBytes(bytes, prefix)
            if (stampIdx >= 0) {
                val start = stampIdx + prefix.size
                val end = (start until minOf(bytes.size, start + 40))
                    .firstOrNull { bytes[it] == ';'.code.toByte() || bytes[it] == 0.toByte() }
                    ?: minOf(bytes.size, start + 32)
                if (end > start) {
                    val ver = String(bytes, start, end - start, Charsets.US_ASCII).trim()
                    if (ver.isNotBlank()) return ver
                }
            }
        }

        val legacyIdx = indexOfBytes(bytes, LEGACY_VERSION_SUFFIX_BYTES)
        if (legacyIdx > 0) {
            var start = legacyIdx
            while (start > 0 && (legacyIdx - start) < 16) {
                val c = bytes[start - 1].toInt().toChar()
                if (c.isDigit() || c == '.') {
                    start--
                } else {
                    break
                }
            }
            if (start < legacyIdx) {
                val ver = String(
                    bytes,
                    start,
                    (legacyIdx + LEGACY_VERSION_SUFFIX_BYTES.size) - start,
                    Charsets.US_ASCII
                ).trim()
                if (ver.isNotBlank()) return ver
            }
        }
        return null
    }

    internal fun computeMd5Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("MD5").digest(bytes)
        return buildString(digest.size * 2) {
            for (b in digest) {
                val v = b.toInt() and 0xFF
                append("0123456789abcdef"[v ushr 4])
                append("0123456789abcdef"[v and 0x0F])
            }
        }
    }

    private fun indexOfBytes(haystack: ByteArray, needle: ByteArray): Int {
        if (needle.isEmpty() || haystack.size < needle.size) return -1
        val first = needle[0]
        val maxStart = haystack.size - needle.size
        var i = 0
        while (i <= maxStart) {
            if (haystack[i] == first) {
                var matched = true
                for (j in 1 until needle.size) {
                    if (haystack[i + j] != needle[j]) {
                        matched = false
                        break
                    }
                }
                if (matched) return i
            }
            i++
        }
        return -1
    }
}
