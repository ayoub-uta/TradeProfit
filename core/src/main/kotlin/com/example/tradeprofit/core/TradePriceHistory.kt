package com.example.tradeprofit.core

import java.util.Locale

enum class TradePriceKind(val label: String) {
    BUY("Bought"),
    TARGET("Target"),
    LISTING("Listed"),
    SALE("Sold")
}

data class TradePricePoint(
    val id: String,
    val tradeId: String,
    val kind: TradePriceKind,
    val timestamp: Long,
    val pricePerUnit: Long,
    val quantity: Long
)

object TradePriceHistory {
    fun forTrade(record: TradeRecord): List<TradePricePoint> = buildList {
        addPrice(
            id = "${record.id}:buy",
            record = record,
            kind = TradePriceKind.BUY,
            timestamp = record.boughtAt ?: record.createdAt,
            price = record.buyPricePerUnit
        )
        addPrice(
            id = "${record.id}:target",
            record = record,
            kind = TradePriceKind.TARGET,
            timestamp = record.createdAt,
            price = record.targetSalePricePerUnit
        )
        record.listingEvents.forEach { event ->
            addPrice(
                id = "${record.id}:listing:${event.id}",
                record = record,
                kind = TradePriceKind.LISTING,
                timestamp = event.timestamp,
                price = event.pricePerUnit
            )
        }
        if (
            record.listingPricePerUnit != null &&
            record.listingEvents.none { it.pricePerUnit == record.listingPricePerUnit }
        ) {
            addPrice(
                id = "${record.id}:listing",
                record = record,
                kind = TradePriceKind.LISTING,
                timestamp = record.listedAt ?: record.updatedAt,
                price = record.listingPricePerUnit
            )
        }
        if (record.status == TradeStatus.SOLD && record.actualSalePricePerUnit != null) {
            addPrice(
                id = "${record.id}:sale",
                record = record,
                kind = TradePriceKind.SALE,
                timestamp = record.soldAt ?: record.updatedAt,
                price = record.actualSalePricePerUnit
            )
        }
    }.sortedWith(compareByDescending<TradePricePoint> { it.timestamp }.thenBy { it.kind.ordinal })

    fun forItem(records: List<TradeRecord>, selected: TradeRecord): List<TradePricePoint> =
        records.asSequence()
            .filter { it.sameItemAs(selected) }
            .flatMap { forTrade(it).asSequence() }
            .sortedWith(compareByDescending<TradePricePoint> { it.timestamp }.thenBy { it.kind.ordinal })
            .toList()

    private fun MutableList<TradePricePoint>.addPrice(
        id: String,
        record: TradeRecord,
        kind: TradePriceKind,
        timestamp: Long,
        price: Long?
    ) {
        if (price == null || price <= 0L) return
        add(
            TradePricePoint(
                id = id,
                tradeId = record.id,
                kind = kind,
                timestamp = timestamp,
                pricePerUnit = price,
                quantity = record.quantity
            )
        )
    }

    private fun TradeRecord.sameItemAs(other: TradeRecord): Boolean =
        if (ankamaId != null && other.ankamaId != null) {
            ankamaId == other.ankamaId
        } else {
            name.trim().lowercase(Locale.ROOT) == other.name.trim().lowercase(Locale.ROOT)
        }
}
