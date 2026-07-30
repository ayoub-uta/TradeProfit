package com.example.tradeprofit.core

import kotlinx.serialization.Serializable

const val DEFAULT_FEE_BASIS_POINTS = 200
const val MAX_FEE_BASIS_POINTS = 10_000
private const val BASIS_POINTS_SCALE = 10_000L

@Serializable
enum class TradeStatus(val label: String) {
    WATCHLIST("Watchlist"),
    BOUGHT("Bought"),
    LISTED("Listed"),
    SOLD("Sold");

    fun next(): TradeStatus? = when (this) {
        WATCHLIST -> BOUGHT
        BOUGHT -> LISTED
        LISTED -> SOLD
        SOLD -> null
    }
}

@Serializable
data class TradeRecord(
    val id: String,
    val name: String,
    val quantity: Long,
    val buyPricePerUnit: Long,
    val targetSalePricePerUnit: Long,
    val actualSalePricePerUnit: Long?,
    val feeBasisPoints: Int,
    val otherCosts: Long,
    val notes: String,
    val status: TradeStatus,
    val createdAt: Long,
    val updatedAt: Long,
    val ankamaId: Int? = null,
    val iconUrl: String? = null,
    val boughtAt: Long? = null,
    val listedAt: Long? = null,
    val soldAt: Long? = null,
    val listingPricePerUnit: Long? = null,
    val listingEvents: List<ListingEvent> = emptyList()
)

@Serializable
data class ListingEvent(
    val id: String,
    val timestamp: Long,
    val pricePerUnit: Long,
    val addedCost: Long
)

@Serializable
data class TradeCalculation(
    val purchaseTotal: Long,
    val revenue: Long,
    val marketFee: Long,
    val totalCost: Long,
    val profit: Long,
    val roi: Double
)

object TradeMath {
    fun calculateExpected(record: TradeRecord): TradeCalculation? = calculate(
        record.copy(
            status = TradeStatus.BOUGHT,
            actualSalePricePerUnit = null,
            listingPricePerUnit = null
        )
    )

    fun calculate(record: TradeRecord): TradeCalculation? = runCatching {
        require(record.quantity >= 1L)
        require(record.buyPricePerUnit >= 0L)
        require(record.targetSalePricePerUnit >= 0L)
        require(record.otherCosts >= 0L)
        require(record.feeBasisPoints in 0..MAX_FEE_BASIS_POINTS)

        val unitRevenue = when (record.status) {
            TradeStatus.SOLD -> requireNotNull(record.actualSalePricePerUnit)
            TradeStatus.LISTED -> record.listingPricePerUnit ?: record.targetSalePricePerUnit
            TradeStatus.WATCHLIST, TradeStatus.BOUGHT -> record.targetSalePricePerUnit
        }
        require(unitRevenue >= 0L)

        val purchaseTotal = Math.multiplyExact(record.buyPricePerUnit, record.quantity)
        val revenue = Math.multiplyExact(unitRevenue, record.quantity)
        val feeRate = record.feeBasisPoints.toLong()
        val feeWhole = Math.multiplyExact(revenue / BASIS_POINTS_SCALE, feeRate)
        val feeRemainderProduct = (revenue % BASIS_POINTS_SCALE) * feeRate
        val feeRemainder = (feeRemainderProduct + BASIS_POINTS_SCALE / 2L) / BASIS_POINTS_SCALE
        val marketFee = Math.addExact(feeWhole, feeRemainder)
        val costBeforeFee = Math.addExact(purchaseTotal, record.otherCosts)
        val totalCost = Math.addExact(costBeforeFee, marketFee)
        val profit = Math.subtractExact(revenue, totalCost)
        val roi = if (totalCost == 0L) 0.0 else profit.toDouble() / totalCost.toDouble() * 100.0
        require(roi.isFinite())

        TradeCalculation(
            purchaseTotal = purchaseTotal,
            revenue = revenue,
            marketFee = marketFee,
            totalCost = totalCost,
            profit = profit,
            roi = roi
        )
    }.getOrNull()
}
