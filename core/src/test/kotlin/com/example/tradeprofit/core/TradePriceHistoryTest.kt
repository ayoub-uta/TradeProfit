package com.example.tradeprofit.core

import kotlin.test.Test
import kotlin.test.assertEquals

class TradePriceHistoryTest {
    @Test
    fun derivesBuyTargetListingAndSalePricesFromATrade() {
        val record = trade(
            id = "sold",
            actualSalePricePerUnit = 180,
            status = TradeStatus.SOLD,
            listingPricePerUnit = 170,
            listingEvents = listOf(
                ListingEvent("listed", 3_000, 170, 0)
            ),
            soldAt = 4_000
        )

        val points = TradePriceHistory.forTrade(record)

        assertEquals(
            listOf(TradePriceKind.SALE, TradePriceKind.LISTING, TradePriceKind.BUY, TradePriceKind.TARGET),
            points.map { it.kind }
        )
        assertEquals(listOf(180L, 170L, 100L, 160L), points.map { it.pricePerUnit })
    }

    @Test
    fun groupsRecordsByAnkamaIdAndIgnoresZeroPlaceholders() {
        val first = trade(id = "first", ankamaId = 42, buyPricePerUnit = 0, targetSalePricePerUnit = 0)
        val second = trade(id = "second", ankamaId = 42, buyPricePerUnit = 120)
        val other = trade(id = "other", ankamaId = 99, buyPricePerUnit = 999)

        val points = TradePriceHistory.forItem(listOf(first, second, other), first)

        assertEquals(listOf("second"), points.map { it.tradeId }.distinct())
        assertEquals(listOf(120L, 160L), points.map { it.pricePerUnit })
    }

    private fun trade(
        id: String,
        ankamaId: Int? = 1,
        buyPricePerUnit: Long = 100,
        targetSalePricePerUnit: Long = 160,
        actualSalePricePerUnit: Long? = null,
        status: TradeStatus = TradeStatus.BOUGHT,
        listingPricePerUnit: Long? = null,
        listingEvents: List<ListingEvent> = emptyList(),
        soldAt: Long? = null
    ) = TradeRecord(
        id = id,
        name = "Test item",
        quantity = 2,
        buyPricePerUnit = buyPricePerUnit,
        targetSalePricePerUnit = targetSalePricePerUnit,
        actualSalePricePerUnit = actualSalePricePerUnit,
        feeBasisPoints = 200,
        otherCosts = 0,
        notes = "",
        status = status,
        createdAt = 1_000,
        updatedAt = soldAt ?: 2_000,
        ankamaId = ankamaId,
        boughtAt = 2_000,
        listedAt = listingEvents.firstOrNull()?.timestamp,
        soldAt = soldAt,
        listingPricePerUnit = listingPricePerUnit,
        listingEvents = listingEvents
    )
}
