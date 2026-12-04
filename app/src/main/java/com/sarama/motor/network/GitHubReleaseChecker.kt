package com.sarama.motor.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class GitHubReleaseInfo(
    val tagName: String,
    val normalizedVersion: String,
    val title: String,
    val releaseUrl: String,
    val apkAssetName: String?,
    val apkDownloadUrl: String?,
    val firmwareAssetName: String?,
    val firmwareDownloadUrl: String?,
    val publishedAt: String?
)

sealed interface ReleaseCheckResult {
    data class UpdateAvailable(val release: GitHubReleaseInfo) : ReleaseCheckResult
    data class UpToDate(val release: GitHubReleaseInfo) : ReleaseCheckResult
    data class Error(val message: String) : ReleaseCheckResult
}

object GitHubReleaseChecker {
    const val RELEASES_PAGE_URL = "https://github.com/codersgabut/Bikora-Releases/releases/latest"
    private const val LATEST_RELEASE_API_URL = "https://api.github.com/repos/codersgabut/Bikora-Releases/releases/latest"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun checkLatestRelease(currentVersionName: String): ReleaseCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(LATEST_RELEASE_API_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Bikora-SmartKey/$currentVersionName")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@withContext ReleaseCheckResult.Error(
                        "Belum ada rilis publik tersedia di Bikora-Releases."
                    )
                }
                if (!response.isSuccessful) {
                    return@withContext ReleaseCheckResult.Error(
                        "Server GitHub merespons HTTP ${response.code}. Coba lagi nanti."
                    )
                }
                val body = response.body?.string().orEmpty()
                val release = parseLatestReleaseJson(body)
                    ?: return@withContext ReleaseCheckResult.Error(
                        "Format data rilis GitHub tidak dikenali."
                    )

                if (isNewerVersion(release.normalizedVersion, currentVersionName)) {
                    ReleaseCheckResult.UpdateAvailable(release)
                } else {
                    ReleaseCheckResult.UpToDate(release)
                }
            }
        }.getOrElse {
            ReleaseCheckResult.Error(
                "Gagal memeriksa pembaruan. Pastikan koneksi internet aktif."
            )
        }
    }

    fun normalizeVersion(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
        val core = trimmed.substringBefore('-').substringBefore('+').trim()
        return core.ifBlank { trimmed }
    }

    fun isNewerVersion(candidate: String, current: String): Boolean {
        val candidateParts = parseNumericParts(normalizeVersion(candidate))
        val currentParts = parseNumericParts(normalizeVersion(current))
        if (candidateParts.isEmpty() || currentParts.isEmpty()) return false
        val maxLen = maxOf(candidateParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val c = candidateParts.getOrElse(i) { 0 }
            val cur = currentParts.getOrElse(i) { 0 }
            if (c != cur) return c > cur
        }
        return false
    }

    internal fun parseLatestReleaseJson(json: String): GitHubReleaseInfo? {
        if (json.isBlank()) return null
        val tagName = extractTopLevelString(json, "tag_name")?.takeIf { it.isNotBlank() } ?: return null
        val title = extractTopLevelString(json, "name").orEmpty().ifBlank { tagName }
        val releaseUrl = extractTopLevelString(json, "html_url")
            ?.takeIf { it.startsWith("https://github.com/") }
            ?: RELEASES_PAGE_URL
        val publishedAt = extractTopLevelString(json, "published_at")?.takeIf { it.isNotBlank() }

        val downloadUrls = Regex(""""browser_download_url"\s*:\s*"(https://github\.com/[^"]+)"""")
            .findAll(json)
            .map { unescapeJsonString(it.groupValues[1]) }
            .toList()

        val apkUrl = downloadUrls.firstOrNull { it.endsWith(".apk", ignoreCase = true) }
        val firmwareUrl = downloadUrls.firstOrNull { it.endsWith(".bin", ignoreCase = true) }

        return GitHubReleaseInfo(
            tagName = tagName,
            normalizedVersion = normalizeVersion(tagName),
            title = title,
            releaseUrl = releaseUrl,
            apkAssetName = apkUrl?.substringAfterLast('/'),
            apkDownloadUrl = apkUrl,
            firmwareAssetName = firmwareUrl?.substringAfterLast('/'),
            firmwareDownloadUrl = firmwareUrl,
            publishedAt = publishedAt
        )
    }

    private fun parseNumericParts(version: String): List<Int> =
        version.split('.')
            .mapNotNull { part -> part.takeWhile { it.isDigit() }.toIntOrNull() }

    private fun extractTopLevelString(json: String, key: String): String? {
        val pattern = Regex(""""$key"\s*:\s*"((?:\\.|[^"\\])*)"""")
        val match = pattern.find(json) ?: return null
        return unescapeJsonString(match.groupValues[1])
    }

    private fun unescapeJsonString(value: String): String =
        value.replace("\\/", "/")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
}
