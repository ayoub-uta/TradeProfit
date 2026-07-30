package com.example.tradeprofit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TradeMathTest {
    @Test
    fun expectedProfitIncludesPurchaseFeeAndOtherCosts() {
        val record = record(
            quantity = 2,
            buyPricePerUnit = 100,
            targetSalePricePerUnit = 200,
            feeBasisPoints = 200,
            otherCosts = 10
        )

        assertEquals(
            TradeCalculation(
                purchaseTotal = 200,
                revenue = 400,
                marketFee = 8,
                totalCost = 218,
                profit = 182,
                roi = 83.4862385321101
            ),
            TradeMath.calculateExpected(record)
        )
    }

    @Test
    fun soldTradeUsesActualPrice() {
        val record = record(
            status = TradeStatus.SOLD,
            actualSalePricePerUnit = 150
        )

        assertEquals(47, TradeMath.calculate(record)?.profit)
    }

    @Test
    fun invalidOrOverflowingTradeReturnsNull() {
        assertNull(TradeMath.calculateExpected(record(quantity = 0)))
        assertNull(
            TradeMath.calculateExpected(
                record(quantity = Long.MAX_VALUE, buyPricePerUnit = 2)
            )
        )
    }

    private fun record(
        quantity: Long = 1,
        buyPricePerUnit: Long = 100,
        targetSalePricePerUnit: Long = 150,
        actualSalePricePerUnit: Long? = null,
        feeBasisPoints: Int = 200,
        otherCosts: Long = 0,
        status: TradeStatus = TradeStatus.BOUGHT
    ) = TradeRecord(
        id = "00000000-0000-0000-0000-000000000001",
        name = "Test item",
        quantity = quantity,
        buyPricePerUnit = buyPricePerUnit,
        targetSalePricePerUnit = targetSalePricePerUnit,
        actualSalePricePerUnit = actualSalePricePerUnit,
        feeBasisPoints = feeBasisPoints,
        otherCosts = otherCosts,
        notes = "",
        status = status,
        createdAt = 1,
        updatedAt = 1
    )
}
