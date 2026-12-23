package com.gridiron.exchange.contracts.event;

/**
 * Published to {@link com.gridiron.exchange.contracts.Topics#PRICES}, keyed by playerId, by
 * market-data-service after consuming a trade.
 */
public record PriceChangedEvent(
    EventEnvelope envelope, String playerId, long lastPriceMinorUnits) {}
