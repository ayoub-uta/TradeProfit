package com.example.tradeprofit

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.example.tradeprofit.core.AppUpdate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest

internal enum class InstallStartResult {
    STARTED,
    NEEDS_PERMISSION
}

internal object AppUpdateInstaller {
    suspend fun install(context: Context, update: AppUpdate): InstallStartResult {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return InstallStartResult.NEEDS_PERMISSION
        }
        return withContext(Dispatchers.IO) {
            streamIntoPackageInstaller(context, update)
            InstallStartResult.STARTED
        }
    }

    private fun streamIntoPackageInstaller(context: Context, update: AppUpdate) {
        val packageInstaller = context.packageManager.packageInstaller
        val parameters = PackageInstaller.SessionParams(
            PackageInstaller.SessionParams.MODE_FULL_INSTALL
        ).apply {
            setAppPackageName(context.packageName)
            setSize(update.sizeBytes)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
            }
        }
        val sessionId = packageInstaller.createSession(parameters)
        val session = packageInstaller.openSession(sessionId)
        try {
            val connection = openTrustedDownload(update.downloadUrl)
            try {
                check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                    "Update download failed (${connection.responseCode})."
                }
                val expectedLength = connection.contentLengthLong
                check(expectedLength <= 0 || expectedLength == update.sizeBytes) {
                    "The downloaded update size does not match the release."
                }
                val digest = MessageDigest.getInstance("SHA-256")
                var bytesWritten = 0L
                session.openWrite(update.assetName, 0, update.sizeBytes).use { output ->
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
                    session.fsync(output)
                }
                check(bytesWritten == update.sizeBytes) {
                    "The update download was incomplete."
                }
                update.sha256?.let { expected ->
                    val actual = digest.digest().joinToString("") { "%02x".format(it) }
                    check(actual == expected) { "The update checksum did not match GitHub." }
                }
            } finally {
                connection.disconnect()
            }

            val callbackIntent = Intent(context, UpdateInstallReceiver::class.java)
            val callback = PendingIntent.getBroadcast(
                context,
                sessionId,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            session.commit(callback.intentSender)
        } catch (error: Throwable) {
            runCatching { session.abandon() }
            throw error
        } finally {
            session.close()
        }
    }

    private fun openTrustedDownload(downloadUrl: String): HttpURLConnection {
        val source = URI(downloadUrl)
        require(source.scheme == "https" && source.host.equals("github.com", true))
        val connection = source.toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 30_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "TradeProfit/${BuildConfig.VERSION_NAME}")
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

class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                confirmation?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                confirmation?.let(context::startActivity)
            }
            PackageInstaller.STATUS_SUCCESS -> {
                Toast.makeText(context, "Trade Profit updated.", Toast.LENGTH_LONG).show()
            }
            else -> {
                val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                    ?: "Installation failed."
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }
    }
}
