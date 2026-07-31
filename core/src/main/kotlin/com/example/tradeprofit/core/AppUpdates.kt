package com.example.tradeprofit.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URI

enum class UpdatePlatform(val assetName: String) {
    ANDROID("trade-profit-android.apk"),
    WINDOWS("trade-profit-windows-x64.msi"),
    WINDOWS_PORTABLE("trade-profit-windows-portable.exe")
}

data class AppUpdate(
    val version: String,
    val releasePageUrl: String,
    val assetName: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val sha256: String?
)

@Serializable
private data class GitHubRelease(
    @SerialName("tag_name") val tagName: String,
    @SerialName("html_url") val htmlUrl: String,
    val assets: List<GitHubReleaseAsset> = emptyList()
)

@Serializable
private data class GitHubReleaseAsset(
    val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    val size: Long,
    val digest: String? = null
)

object AppUpdateChecker {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/ayoub-uta/TradeProfit/releases/latest"
    private val json = Json { ignoreUnknownKeys = true }

    fun check(currentVersion: String, platform: UpdatePlatform): AppUpdate? {
        val connection = URI(LATEST_RELEASE_URL).toURL().openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 6_000
            connection.readTimeout = 8_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            connection.setRequestProperty("User-Agent", "TradeProfit/$currentVersion")
            if (connection.responseCode == HttpURLConnection.HTTP_NOT_FOUND) return null
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "Update check failed (${connection.responseCode})."
            }
            val release = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                json.decodeFromString<GitHubRelease>(it.readText())
            }
            toUpdate(currentVersion, platform, release)
        } finally {
            connection.disconnect()
        }
    }

    private fun toUpdate(
        currentVersion: String,
        platform: UpdatePlatform,
        release: GitHubRelease
    ): AppUpdate? {
        val latestVersion = release.tagName.removePrefix("v")
        if (compareVersions(latestVersion, currentVersion) <= 0) return null
        requireTrustedGitHubUrl(release.htmlUrl, setOf("github.com"))
        val asset = release.assets.singleOrNull { it.name == platform.assetName } ?: return null
        require(asset.size in 1..250_000_000) { "The update asset has an invalid size." }
        requireTrustedGitHubUrl(asset.browserDownloadUrl, setOf("github.com"))
        val digest = asset.digest
            ?.takeIf { it.startsWith("sha256:") }
            ?.removePrefix("sha256:")
            ?.lowercase()
            ?.also { require(it.matches(Regex("[0-9a-f]{64}"))) }
        return AppUpdate(
            version = latestVersion,
            releasePageUrl = release.htmlUrl,
            assetName = asset.name,
            downloadUrl = asset.browserDownloadUrl,
            sizeBytes = asset.size,
            sha256 = digest
        )
    }

    internal fun compareVersions(left: String, right: String): Int {
        val leftParts = versionParts(left)
        val rightParts = versionParts(right)
        val count = maxOf(leftParts.size, rightParts.size)
        repeat(count) { index ->
            val difference = (leftParts.getOrElse(index) { 0 })
                .compareTo(rightParts.getOrElse(index) { 0 })
            if (difference != 0) return difference
        }
        return 0
    }

    private fun versionParts(value: String): List<Int> {
        val normalized = value.trim().removePrefix("v").substringBefore('-')
        require(normalized.matches(Regex("\\d+(\\.\\d+)*"))) {
            "Invalid application version: $value"
        }
        return normalized.split('.').map(String::toInt)
    }

    private fun requireTrustedGitHubUrl(value: String, hosts: Set<String>) {
        val uri = URI(value)
        require(uri.scheme.equals("https", ignoreCase = true))
        require(uri.userInfo == null && uri.port == -1)
        require(hosts.any { it.equals(uri.host, ignoreCase = true) })
    }
}
