package com.gridiron.exchange.contracts.event;

/**
 * Published to {@link com.gridiron.exchange.contracts.Topics#TRADES}, keyed by playerId.
 * ledger-service settles each trade exactly once, deduplicated by tradeId.
 */
public record TradeExecutedEvent(
    EventEnvelope envelope,
    String tradeId,
    String playerId,
    String buyOrderId,
    String sellOrderId,
    long quantityMinorUnits,
    long priceMinorUnits) {}
