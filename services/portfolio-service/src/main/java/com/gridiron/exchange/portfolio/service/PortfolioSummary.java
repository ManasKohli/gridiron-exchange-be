package com.gridiron.exchange.portfolio.service;

import java.util.List;

/** One account's full picture: cash, every held player priced, and the grand total. */
public record PortfolioSummary(
    String accountId,
    long cashBalanceMinorUnits,
    long holdingsValueMinorUnits,
    long totalValueMinorUnits,
    List<HoldingValue> holdings) {}
