package com.example.tradeprofit.desktop

import com.example.tradeprofit.core.AppUpdate
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

internal const val DESKTOP_APP_VERSION = "3.6.0"

internal object DesktopAppUpdater {
    fun downloadAndLaunch(update: AppUpdate) {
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

        ProcessBuilder("msiexec.exe", "/i", finalPath.toString()).start()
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
