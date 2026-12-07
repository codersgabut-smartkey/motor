package com.sarama.motor

import com.sarama.motor.network.ApkUpdateInstaller
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkUpdateInstallerTest {

    @Test
    fun isTrustedApkDownloadUrl_acceptsOnlyOfficialReleaseApks() {
        assertTrue(
            ApkUpdateInstaller.isTrustedApkDownloadUrl(
                "https://github.com/codersgabut/Bikora-Releases/releases/download/v3.3.14-release/Bikora-v3.3.14-release.apk"
            )
        )
        assertTrue(
            ApkUpdateInstaller.isTrustedApkDownloadUrl(
                "https://github.com/codersgabut-smartkey/motor/releases/download/v2.6.6/Bikora-v2.6.6.apk"
            )
        )
        assertFalse(
            ApkUpdateInstaller.isTrustedApkDownloadUrl(
                "http://github.com/codersgabut/Bikora-Releases/releases/download/v3.3.14-release/Bikora-v3.3.14-release.apk"
            )
        )
        assertFalse(
            ApkUpdateInstaller.isTrustedApkDownloadUrl(
                "https://github.com/evil/Repo/releases/download/v1.0/app.apk"
            )
        )
        assertFalse(
            ApkUpdateInstaller.isTrustedApkDownloadUrl(
                "https://github.com/codersgabut/Bikora-Releases/releases/download/v3.3.14-release/firmware.bin"
            )
        )
        assertFalse(
            ApkUpdateInstaller.isTrustedApkDownloadUrl(
                "https://github.com/codersgabut/Bikora-Releases/releases/download/../../evil.apk"
            )
        )
    }

    @Test
    fun sanitizeApkFileName_cleansUnsafeCharacters() {
        assertEquals(
            "Bikora-v3.3.14-release.apk",
            ApkUpdateInstaller.sanitizeApkFileName("Bikora-v3.3.14-release.apk")
        )
        assertEquals(
            "evil.apk",
            ApkUpdateInstaller.sanitizeApkFileName("../../evil.apk")
        )
        assertEquals(
            "Bikora-update.apk",
            ApkUpdateInstaller.sanitizeApkFileName(null)
        )
        assertEquals(
            "update_file.apk",
            ApkUpdateInstaller.sanitizeApkFileName("update file")
        )
    }
}
