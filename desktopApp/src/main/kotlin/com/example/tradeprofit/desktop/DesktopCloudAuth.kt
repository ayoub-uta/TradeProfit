package com.example.tradeprofit.desktop

import com.example.tradeprofit.core.TradeCloudApi
import com.example.tradeprofit.core.TradeRecord
import com.example.tradeprofit.core.TradeSyncMerge
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID
import java.util.prefs.Preferences
import kotlin.time.Duration.Companion.milliseconds

internal const val DESKTOP_OAUTH_TIMEOUT_MILLIS = 75_000L

internal val DESKTOP_AUTH_SUCCESS_HTML = """
    <!doctype html>
    <html lang="en">
    <head>
      <meta charset="utf-8">
      <meta name="viewport" content="width=device-width,initial-scale=1">
      <meta name="color-scheme" content="dark">
      <title>Trade Profit connected</title>
      <style>
        * { box-sizing: border-box; }
        html, body { min-height: 100%; }
        body {
          margin: 0;
          display: grid;
          place-items: center;
          padding: 24px;
          background: #0d1014;
          color: #f4f4f5;
          font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
        }
        main {
          width: min(100%, 420px);
          padding: 28px;
          background: #171a1f;
          border: 1px solid #30343b;
          border-radius: 12px;
          box-shadow: 0 18px 50px rgba(0, 0, 0, .28);
        }
        .state {
          display: flex;
          align-items: center;
          gap: 10px;
          margin-bottom: 18px;
          color: #6dde8b;
          font-size: 14px;
          font-weight: 650;
        }
        .state::before {
          content: "";
          width: 8px;
          height: 8px;
          background: currentColor;
          border-radius: 50%;
        }
        h1 { margin: 0; font-size: 24px; line-height: 1.25; letter-spacing: -.3px; }
        p { margin: 9px 0 0; color: #a8adb6; font-size: 15px; line-height: 1.55; }
        button {
          width: 100%;
          margin-top: 26px;
          min-height: 46px;
          color: #191400;
          background: #f1bd34;
          border: 1px solid #f1bd34;
          border-radius: 8px;
          font: inherit;
          font-weight: 700;
          cursor: pointer;
        }
        button:hover { background: #ffd45c; }
        small { display: block; margin-top: 12px; color: #7c838e; font-size: 12px; text-align: center; }
      </style>
    </head>
    <body>
      <main>
        <div class="state">Signed in</div>
        <h1>Google account connected</h1>
        <p>Trade Profit can now sync your journal. Return to the app to continue.</p>
        <button type="button" onclick="window.close()">Close this tab</button>
        <small>You can also close this tab from your browser.</small>
      </main>
    </body>
    </html>
""".trimIndent()

@Serializable
private data class DesktopTradeTombstone(
    @SerialName("device_id") val deviceId: String,
    @SerialName("client_updated_at") val clientUpdatedAt: String,
    @SerialName("deleted_at") val deletedAt: String
)

internal class DesktopCloudAuth {
    private val projectUrl = "https://vffuwkorbgipwftjtcst.supabase.co"
    private val publishableKey = "sb_publishable_GN-0hXQ9Ty_SwHAv6pduXw_3iccZZsZ"
    private val deviceId = Preferences.userRoot()
        .node("com/example/tradeprofit")
        .let { preferences ->
            preferences.get("device_id", null) ?: UUID.randomUUID().toString().also {
                preferences.put("device_id", it)
            }
        }

    private val client = createSupabaseClient(
        supabaseUrl = projectUrl,
        supabaseKey = publishableKey
    ) {
        install(Auth) {
            flowType = FlowType.PKCE
            httpCallbackConfig {
                timeout = DESKTOP_OAUTH_TIMEOUT_MILLIS.milliseconds
                htmlTitle = "Trade Profit connected"
                redirectHtml = DESKTOP_AUTH_SUCCESS_HTML
            }
        }
        install(Postgrest)
    }

    suspend fun initialize() {
        client.auth.awaitInitialization()
    }

    fun email(): String? = client.auth.currentUserOrNull()?.email

    suspend fun signInWithGoogle() {
        client.auth.signInWith(Google)
    }

    suspend fun signOut() {
        client.auth.signOut()
    }

    suspend fun sync(records: List<TradeRecord>): List<TradeRecord> = withContext(Dispatchers.IO) {
        val session = client.auth.currentSessionOrNull() ?: error("Sign in before syncing.")
        val userId = session.user?.id ?: error("The signed-in account has no user id.")
        val api = TradeCloudApi(projectUrl, publishableKey)
        val remote = api.pull(userId, session.accessToken)
        val merged = TradeSyncMerge.merge(records, remote)
        api.upsert(userId, deviceId, session.accessToken, merged.recordsToUpload)
        merged.records
    }

    suspend fun delete(recordId: String) = withContext(Dispatchers.IO) {
        val session = client.auth.currentSessionOrNull() ?: error("Sign in before syncing.")
        val userId = session.user?.id ?: error("The signed-in account has no user id.")
        val timestamp = Instant.now().toString()
        client.from("trade_records").update(
            DesktopTradeTombstone(
                deviceId = deviceId,
                clientUpdatedAt = timestamp,
                deletedAt = timestamp
            )
        ) {
            filter {
                eq("user_id", userId)
                eq("id", recordId)
            }
        }
    }
}
