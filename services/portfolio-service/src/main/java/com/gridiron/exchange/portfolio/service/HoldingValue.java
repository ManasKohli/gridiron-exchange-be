package com.gridiron.exchange.portfolio.service;

/** One line of a {@link PortfolioSummary} — a held player priced at its last known price. */
public record HoldingValue(
    String playerId, long sharesOwned, long priceMinorUnits, long valueMinorUnits) {}
