package com.sarama.motor.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

sealed interface ApkInstallLaunchResult {
    data object Launched : ApkInstallLaunchResult
    data object NeedsInstallPermission : ApkInstallLaunchResult
    data class Error(val message: String) : ApkInstallLaunchResult
}

object ApkUpdateInstaller {
    private val TRUSTED_DOWNLOAD_PREFIXES = listOf(
        "https://github.com/codersgabut-smartkey/motor/releases/download/",
        "https://github.com/codersgabut/Motor/releases/download/",
        "https://github.com/codersgabut/Bikora-Releases/releases/download/"
    )
    private const val UPDATES_DIR_NAME = "updates"
    private const val MAX_APK_BYTES = 150L * 1024L * 1024L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun isTrustedApkDownloadUrl(url: String): Boolean {
        val clean = url.trim()
        return TRUSTED_DOWNLOAD_PREFIXES.any { clean.startsWith(it, ignoreCase = true) } &&
            clean.endsWith(".apk", ignoreCase = true) &&
            !clean.contains("..")
    }

    fun sanitizeApkFileName(rawName: String?): String {
        val base = rawName
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.replace(Regex("[^A-Za-z0-9._-]"), "_")
            ?.takeIf { it.isNotBlank() }
            ?: "Bikora-update.apk"
        return if (base.endsWith(".apk", ignoreCase = true)) base else "$base.apk"
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        fileName: String?,
        userAgentVersion: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!isTrustedApkDownloadUrl(downloadUrl)) {
            return@withContext Result.failure(
                IllegalArgumentException("Tautan unduhan pembaruan tidak valid.")
            )
        }

        runCatching {
            val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME).apply { mkdirs() }
            updatesDir.listFiles()?.forEach { old ->
                if (old.isFile && old.name.endsWith(".apk", ignoreCase = true)) {
                    old.delete()
                }
            }

            val safeName = sanitizeApkFileName(fileName)
            val tempFile = File(updatesDir, "$safeName.part")
            val finalFile = File(updatesDir, safeName)
            if (tempFile.exists()) tempFile.delete()

            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "Bikora-SmartKey/$userAgentVersion")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Gagal mengunduh pembaruan (HTTP ${response.code}). Coba lagi nanti.")
                }
                val body = response.body
                    ?: throw IllegalStateException("File pembaruan kosong.")
                val totalBytes = body.contentLength()
                if (totalBytes > MAX_APK_BYTES) {
                    throw IllegalStateException("Ukuran file pembaruan melebihi batas aman.")
                }

                var downloaded = 0L
                var lastReported = -1
                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            downloaded += read
                            if (downloaded > MAX_APK_BYTES) {
                                throw IllegalStateException("Ukuran file pembaruan melebihi batas aman.")
                            }
                            output.write(buffer, 0, read)
                            if (totalBytes > 0) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                if (pct != lastReported) {
                                    lastReported = pct
                                    onProgress(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (finalFile.exists()) finalFile.delete()
            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }
            onProgress(100)
            finalFile
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): ApkInstallLaunchResult {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return ApkInstallLaunchResult.Error("File pembaruan tidak ditemukan. Silakan unduh ulang.")
        }
        if (!context.packageManager.canRequestPackageInstalls()) {
            return ApkInstallLaunchResult.NeedsInstallPermission
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ApkInstallLaunchResult.Launched
        }.getOrElse {
            ApkInstallLaunchResult.Error("Tidak dapat membuka pemasang aplikasi di perangkat ini.")
        }
    }

    fun openUnknownSourcesSettings(context: Context): Boolean = runCatching {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
