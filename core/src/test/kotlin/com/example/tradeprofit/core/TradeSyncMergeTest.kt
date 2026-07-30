package com.example.tradeprofit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TradeSyncMergeTest {
    @Test
    fun remoteNewerRecordWins() {
        val local = record(id = ID_ONE, updatedAt = 100, name = "Local")
        val remoteRecord = record(id = ID_ONE, updatedAt = 200, name = "Remote")

        val result = TradeSyncMerge.merge(listOf(local), listOf(row(remoteRecord)))

        assertEquals(listOf(remoteRecord), result.records)
        assertTrue(result.recordsToUpload.isEmpty())
    }

    @Test
    fun localNewerRecordIsQueuedForUpload() {
        val local = record(id = ID_ONE, updatedAt = 300, name = "Local")
        val remoteRecord = record(id = ID_ONE, updatedAt = 200, name = "Remote")

        val result = TradeSyncMerge.merge(listOf(local), listOf(row(remoteRecord)))

        assertEquals(listOf(local), result.records)
        assertEquals(listOf(local), result.recordsToUpload)
    }

    @Test
    fun tombstoneRemovesLocalRecord() {
        val local = record(id = ID_ONE, updatedAt = 300)

        val result = TradeSyncMerge.merge(
            listOf(local),
            listOf(row(local, deletedAt = "2026-07-28T10:00:00Z"))
        )

        assertTrue(result.records.isEmpty())
        assertTrue(result.recordsToUpload.isEmpty())
    }

    @Test
    fun firstLoginQueuesLocalOnlyRecords() {
        val local = record(id = ID_ONE, updatedAt = 300)

        val result = TradeSyncMerge.merge(listOf(local), emptyList())

        assertEquals(listOf(local), result.records)
        assertEquals(listOf(local), result.recordsToUpload)
    }

    private fun row(record: TradeRecord, deletedAt: String? = null) = CloudTradeRow(
        userId = USER_ID,
        id = record.id,
        payloadVersion = 1,
        payload = record,
        deviceId = DEVICE_ID,
        clientUpdatedAt = "2026-07-28T10:00:00Z",
        serverUpdatedAt = "2026-07-28T10:00:00Z",
        revision = 1,
        deletedAt = deletedAt
    )

    private fun record(
        id: String,
        updatedAt: Long,
        name: String = "Item"
    ) = TradeRecord(
        id = id,
        name = name,
        quantity = 1,
        buyPricePerUnit = 100,
        targetSalePricePerUnit = 200,
        actualSalePricePerUnit = null,
        feeBasisPoints = 200,
        otherCosts = 0,
        notes = "",
        status = TradeStatus.BOUGHT,
        createdAt = 1,
        updatedAt = updatedAt
    )

    private companion object {
        const val USER_ID = "00000000-0000-4000-8000-000000000001"
        const val DEVICE_ID = "00000000-0000-4000-8000-000000000002"
        const val ID_ONE = "00000000-0000-4000-8000-000000000003"
    }
}
