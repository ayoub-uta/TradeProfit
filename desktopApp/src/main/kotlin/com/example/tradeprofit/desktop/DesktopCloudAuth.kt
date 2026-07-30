package com.example.tradeprofit.desktop

import com.example.tradeprofit.core.TradeCloudApi
import com.example.tradeprofit.core.TradeRecord
import com.example.tradeprofit.core.TradeSyncMerge
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.createSupabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.prefs.Preferences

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
        }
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
        TradeCloudApi(projectUrl, publishableKey).tombstone(
            userId = userId,
            recordId = recordId,
            deviceId = deviceId,
            deletedAtMillis = System.currentTimeMillis(),
            accessToken = session.accessToken
        )
    }
}
