package com.example.tradeprofit.desktop

import com.example.tradeprofit.core.AppUpdate
import com.example.tradeprofit.core.UpdatePlatform
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

internal const val DESKTOP_APP_VERSION = "3.6.2"
internal const val PORTABLE_LAUNCHER_ENV = "TRADE_PROFIT_PORTABLE_LAUNCHER"

internal val desktopUpdatePlatform: UpdatePlatform
    get() = if (System.getenv(PORTABLE_LAUNCHER_ENV).isNullOrBlank()) {
        UpdatePlatform.WINDOWS
    } else {
        UpdatePlatform.WINDOWS_PORTABLE
    }

internal enum class DesktopUpdateLaunch {
    INSTALLER,
    PORTABLE_RESTART
}

internal object DesktopAppUpdater {
    fun downloadAndLaunch(update: AppUpdate): DesktopUpdateLaunch {
        val updateDirectory = Files.createDirectories(
            Path.of(
                System.getenv("APPDATA") ?: System.getProperty("user.home"),
                "TradeProfit",
                "updates"
            )
        )
        val finalPath = updateDirectory.resolve(update.assetName)
        val temporaryPath = updateDirectory.resolve("${update.assetName}.download")
        Files.deleteIfExists(temporaryPath)

        val connection = openTrustedDownload(update.downloadUrl)
        try {
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "Update download failed (${connection.responseCode})."
            }
            val contentLength = connection.contentLengthLong
            check(contentLength <= 0 || contentLength == update.sizeBytes) {
                "The downloaded update size does not match the release."
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var bytesWritten = 0L
            Files.newOutputStream(temporaryPath).use { output ->
                connection.inputStream.use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        bytesWritten += count
                        check(bytesWritten <= update.sizeBytes) {
                            "The update exceeded its declared size."
                        }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                }
            }
            check(bytesWritten == update.sizeBytes) { "The update download was incomplete." }
            update.sha256?.let { expected ->
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                check(actual == expected) { "The update checksum did not match GitHub." }
            }
            Files.move(
                temporaryPath,
                finalPath,
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (error: Throwable) {
            Files.deleteIfExists(temporaryPath)
            throw error
        } finally {
            connection.disconnect()
        }

        return when (update.assetName.lowercase()) {
            "trade-profit-windows-x64.msi" -> {
                ProcessBuilder("msiexec.exe", "/i", finalPath.toString()).start()
                DesktopUpdateLaunch.INSTALLER
            }

            "trade-profit-windows-portable.exe" -> {
                val launcherValue = System.getenv(PORTABLE_LAUNCHER_ENV)
                    ?: error("The portable launcher path is unavailable.")
                val launcher = Path.of(launcherValue).toAbsolutePath().normalize()
                require(launcher.fileName.toString().endsWith(".exe", ignoreCase = true)) {
                    "The portable launcher path is invalid."
                }
                require(Files.isRegularFile(launcher)) {
                    "The portable launcher could not be found."
                }

                if (launcher != finalPath.toAbsolutePath().normalize()) {
                    val replacement = launcher.resolveSibling("${launcher.fileName}.update")
                    Files.copy(finalPath, replacement, StandardCopyOption.REPLACE_EXISTING)
                    try {
                        Files.move(
                            replacement,
                            launcher,
                            StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE
                        )
                    } catch (_: java.nio.file.AtomicMoveNotSupportedException) {
                        Files.move(replacement, launcher, StandardCopyOption.REPLACE_EXISTING)
                    }
                }
                ProcessBuilder(launcher.toString()).start()
                DesktopUpdateLaunch.PORTABLE_RESTART
            }

            else -> error("Unsupported Windows update package: ${update.assetName}")
        }
    }

    private fun openTrustedDownload(downloadUrl: String): HttpURLConnection {
        val source = URI(downloadUrl)
        require(source.scheme == "https" && source.host.equals("github.com", true))
        val connection = source.toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 30_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "TradeProfit/$DESKTOP_APP_VERSION")
        connection.connect()
        val finalUri = connection.url.toURI()
        require(
            finalUri.scheme == "https" &&
                finalUri.host.lowercase() in setOf(
                    "github.com",
                    "objects.githubusercontent.com",
                    "release-assets.githubusercontent.com"
                )
        ) { "GitHub redirected the update to an untrusted host." }
        return connection
    }
}
