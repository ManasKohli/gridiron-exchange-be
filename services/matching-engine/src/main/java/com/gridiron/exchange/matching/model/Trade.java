package com.gridiron.exchange.matching.model;

/** One match produced by {@link OrderBook#submit}, ready to become a {@code TradeExecutedEvent}. */
public record Trade(
    String playerId,
    String buyOrderId,
    String sellOrderId,
    long quantityMinorUnits,
    long priceMinorUnits) {}
