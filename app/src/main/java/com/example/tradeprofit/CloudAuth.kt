package com.example.tradeprofit

import android.content.Context
import android.content.Intent
import com.example.tradeprofit.core.TradeCloudApi
import com.example.tradeprofit.core.TradeRecord
import com.example.tradeprofit.core.TradeSyncMerge
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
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

@Serializable
private data class AndroidTradeTombstone(
    @SerialName("device_id") val deviceId: String,
    @SerialName("client_updated_at") val clientUpdatedAt: String,
    @SerialName("deleted_at") val deletedAt: String
)

object AndroidCloudAuth {
    private const val DEEP_LINK_SCHEME = "tradeprofit"
    private const val DEEP_LINK_HOST = "auth"

    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() &&
            BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()

    val client: SupabaseClient? by lazy {
        if (!isConfigured) {
            null
        } else {
            createSupabaseClient(
                supabaseUrl = BuildConfig.SUPABASE_URL,
                supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
            ) {
                install(Auth) {
                    flowType = FlowType.PKCE
                    scheme = DEEP_LINK_SCHEME
                    host = DEEP_LINK_HOST
                }
                install(Postgrest)
            }
        }
    }

    fun handleIntent(intent: Intent) {
        client?.handleDeeplinks(intent)
    }

    suspend fun signInWithGoogle() {
        configuredClient().auth.signInWith(Google)
    }

    suspend fun signOut() {
        configuredClient().auth.signOut()
    }

    suspend fun sync(context: Context, records: List<TradeRecord>): List<TradeRecord> = withContext(Dispatchers.IO) {
        val session = configuredClient().auth.currentSessionOrNull()
            ?: error("Sign in before syncing.")
        val userId = session.user?.id ?: error("The signed-in account has no user id.")
        val api = TradeCloudApi(
            projectUrl = BuildConfig.SUPABASE_URL,
            publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        )
        val remote = api.pull(userId, session.accessToken)
        val merged = TradeSyncMerge.merge(records, remote)
        api.upsert(userId, deviceId(context), session.accessToken, merged.recordsToUpload)
        merged.records
    }

    suspend fun delete(context: Context, recordId: String) = withContext(Dispatchers.IO) {
        val session = configuredClient().auth.currentSessionOrNull()
            ?: error("Sign in before syncing.")
        val userId = session.user?.id ?: error("The signed-in account has no user id.")
        val timestamp = Instant.now().toString()
        configuredClient().from("trade_records").update(
            AndroidTradeTombstone(
                deviceId = deviceId(context),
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

    private fun deviceId(context: Context): String {
        val preferences = context.getSharedPreferences("cloud_sync", Context.MODE_PRIVATE)
        return preferences.getString("device_id", null) ?: UUID.randomUUID().toString().also {
            preferences.edit().putString("device_id", it).apply()
        }
    }

    private fun configuredClient(): SupabaseClient =
        client ?: error("Supabase is not configured for this build.")
}
