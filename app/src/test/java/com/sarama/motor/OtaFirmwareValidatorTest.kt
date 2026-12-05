package com.sarama.motor

import com.sarama.motor.network.OtaFirmwareValidationResult
import com.sarama.motor.network.OtaFirmwareValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OtaFirmwareValidatorTest {

    private fun buildSampleFirmware(
        magic: Byte = 0xE9.toByte(),
        size: Int = 80_000,
        embeddedMarker: String = "BIKORA_SMARTKEY_ESP8266_V2|3.0.0-sarama-ota;"
    ): ByteArray {
        val buf = ByteArray(size) { 0x55 }
        if (buf.isNotEmpty()) buf[0] = magic
        val markerBytes = embeddedMarker.toByteArray(Charsets.US_ASCII)
        if (size > 1024 + markerBytes.size) {
            markerBytes.copyInto(buf, destinationOffset = 1024)
        }
        return buf
    }

    @Test
    fun validate_acceptsOfficialBikoraFirmwareAndExtractsVersion() {
        val bin = buildSampleFirmware()
        val result = OtaFirmwareValidator.validate(bin)
        assertTrue(result is OtaFirmwareValidationResult.Valid)
        val valid = result as OtaFirmwareValidationResult.Valid
        assertEquals("3.0.0-sarama-ota", valid.detectedVersion)
        assertEquals(32, valid.md5Hex.length)
        assertTrue(valid.hasSignedMarker)
    }

    @Test
    fun acceptsOfficialEsp32C3FirmwareWithSignedMarker() {
        val bin = buildSampleFirmware(
            size = 900_000,
            embeddedMarker = "BIKORA_SMARTKEY_ESP32C3_V3|4.0.0-esp32c3-ble;"
        )
        val result = OtaFirmwareValidator.validate(bin)
        assertTrue(result is OtaFirmwareValidationResult.Valid)
        val valid = result as OtaFirmwareValidationResult.Valid
        assertEquals("4.0.0-esp32c3-ble", valid.detectedVersion)
        assertEquals(32, valid.md5Hex.length)
        assertTrue(valid.hasSignedMarker)
    }

    @Test
    fun validate_acceptsLegacyOfficialFirmware() {
        val bin = buildSampleFirmware(
            embeddedMarker = "5.5.3-sarama-ota ... wsChallengeAuth"
        )
        val result = OtaFirmwareValidator.validate(bin)
        assertTrue(result is OtaFirmwareValidationResult.Valid)
        val valid = result as OtaFirmwareValidationResult.Valid
        assertEquals("5.5.3-sarama-ota", valid.detectedVersion)
        assertFalse(valid.hasSignedMarker)
    }

    @Test
    fun validate_rejectsForeignEsp8266BinaryWithoutBikoraMarker() {
        val foreignBin = buildSampleFirmware(embeddedMarker = "GenericBlinkSketch_ESP8266")
        val result = OtaFirmwareValidator.validate(foreignBin)
        assertTrue(result is OtaFirmwareValidationResult.Invalid)
    }

    @Test
    fun validate_rejectsNonEsp8266MagicByte() {
        val fakeBin = buildSampleFirmware(magic = 0x47.toByte())
        val result = OtaFirmwareValidator.validate(fakeBin)
        assertTrue(result is OtaFirmwareValidationResult.Invalid)
    }

    @Test
    fun validate_rejectsTooSmallFile() {
        val tinyBin = buildSampleFirmware(size = 4096)
        val result = OtaFirmwareValidator.validate(tinyBin)
        assertTrue(result is OtaFirmwareValidationResult.Invalid)
    }
}
