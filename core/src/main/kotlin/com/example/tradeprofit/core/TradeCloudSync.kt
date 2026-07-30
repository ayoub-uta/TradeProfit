package com.example.tradeprofit.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URI
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Serializable
data class CloudTradeRow(
    @SerialName("user_id") val userId: String,
    val id: String,
    @SerialName("payload_version") val payloadVersion: Int,
    val payload: TradeRecord,
    @SerialName("device_id") val deviceId: String,
    @SerialName("client_updated_at") val clientUpdatedAt: String,
    @SerialName("server_updated_at") val serverUpdatedAt: String,
    val revision: Long,
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
private data class CloudTradeMutation(
    @SerialName("user_id") val userId: String,
    val id: String,
    @SerialName("payload_version") val payloadVersion: Int = 1,
    val payload: TradeRecord,
    @SerialName("device_id") val deviceId: String,
    @SerialName("client_updated_at") val clientUpdatedAt: String,
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
private data class TombstoneMutation(
    @SerialName("device_id") val deviceId: String,
    @SerialName("client_updated_at") val clientUpdatedAt: String,
    @SerialName("deleted_at") val deletedAt: String
)

data class SyncMergeResult(
    val records: List<TradeRecord>,
    val recordsToUpload: List<TradeRecord>
)

object TradeSyncMerge {
    fun merge(local: List<TradeRecord>, remote: List<CloudTradeRow>): SyncMergeResult {
        val localById = local.associateBy(TradeRecord::id).toMutableMap()
        val remoteById = remote.associateBy(CloudTradeRow::id)
        val upload = mutableListOf<TradeRecord>()

        remote.forEach { row ->
            val localRecord = localById[row.id]
            when {
                row.deletedAt != null -> localById.remove(row.id)
                localRecord == null -> localById[row.id] = row.payload
                row.payload.updatedAt > localRecord.updatedAt -> localById[row.id] = row.payload
                localRecord.updatedAt > row.payload.updatedAt -> upload += localRecord
            }
        }

        local.forEach { record ->
            if (remoteById[record.id] == null) upload += record
        }

        return SyncMergeResult(
            records = localById.values.sortedByDescending(TradeRecord::updatedAt),
            recordsToUpload = upload.distinctBy(TradeRecord::id)
        )
    }
}

class TradeCloudApi(
    private val projectUrl: String,
    private val publishableKey: String
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = true
    }

    init {
        require(projectUrl.startsWith("https://")) { "Supabase URL must use HTTPS." }
        require(publishableKey.startsWith("sb_publishable_") || publishableKey.count { it == '.' } == 2) {
            "A Supabase publishable key is required."
        }
    }

    fun pull(userId: String, accessToken: String): List<CloudTradeRow> {
        requireUuid(userId)
        val path = "/rest/v1/trade_records" +
            "?select=user_id,id,payload_version,payload,device_id,client_updated_at," +
            "server_updated_at,revision,deleted_at" +
            "&user_id=eq.$userId&order=server_updated_at.asc"
        val response = request("GET", path, accessToken)
        return json.decodeFromString(response)
    }

    fun upsert(
        userId: String,
        deviceId: String,
        accessToken: String,
        records: List<TradeRecord>
    ) {
        if (records.isEmpty()) return
        requireUuid(userId)
        requireUuid(deviceId)
        val body = json.encodeToString(
            records.map { record ->
                CloudTradeMutation(
                    userId = userId,
                    id = record.id,
                    payload = record,
                    deviceId = deviceId,
                    clientUpdatedAt = record.updatedAt.isoTimestamp()
                )
            }
        )
        request(
            method = "POST",
            path = "/rest/v1/trade_records?on_conflict=user_id,id",
            accessToken = accessToken,
            body = body,
            prefer = "resolution=merge-duplicates,return=minimal"
        )
    }

    fun tombstone(
        userId: String,
        recordId: String,
        deviceId: String,
        deletedAtMillis: Long,
        accessToken: String
    ) {
        requireUuid(userId)
        requireUuid(recordId)
        requireUuid(deviceId)
        val timestamp = deletedAtMillis.isoTimestamp()
        request(
            method = "PATCH",
            path = "/rest/v1/trade_records?user_id=eq.$userId&id=eq.$recordId",
            accessToken = accessToken,
            body = json.encodeToString(
                TombstoneMutation(
                    deviceId = deviceId,
                    clientUpdatedAt = timestamp,
                    deletedAt = timestamp
                )
            ),
            prefer = "return=minimal"
        )
    }

    private fun request(
        method: String,
        path: String,
        accessToken: String,
        body: String? = null,
        prefer: String? = null
    ): String {
        require(accessToken.isNotBlank())
        val target = URI.create(projectUrl.trimEnd('/') + path).toURL()
        val connection = target.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 8_000
            connection.readTimeout = 12_000
            connection.setRequestProperty("apikey", publishableKey)
            connection.setRequestProperty("Authorization", "Bearer $accessToken")
            connection.setRequestProperty("Accept", "application/json")
            prefer?.let { connection.setRequestProperty("Prefer", it) }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use {
                    it.write(body.toByteArray(StandardCharsets.UTF_8))
                }
            }

            val status = connection.responseCode
            val response = (if (status in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader(StandardCharsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()
            if (status !in 200..299) {
                throw TradeCloudException(status, response.take(500))
            }
            return response
        } finally {
            connection.disconnect()
        }
    }
}

class TradeCloudException(
    val statusCode: Int,
    response: String
) : Exception("Cloud sync failed ($statusCode): $response")

private fun requireUuid(value: String) {
    require(
        value.matches(
            Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$")
        )
    ) { "Expected a UUID." }
}

private val IsoTimestampFormatter = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue() = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        Locale.ROOT
    ).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
}

private fun Long.isoTimestamp(): String = IsoTimestampFormatter.get()!!.format(Date(this))
