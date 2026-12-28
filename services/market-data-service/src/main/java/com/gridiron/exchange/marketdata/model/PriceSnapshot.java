package com.gridiron.exchange.marketdata.model;

import java.time.Instant;

/** The last known traded price for one player, as currently held in Redis. */
public record PriceSnapshot(String playerId, long priceMinorUnits, Instant asOf) {}
