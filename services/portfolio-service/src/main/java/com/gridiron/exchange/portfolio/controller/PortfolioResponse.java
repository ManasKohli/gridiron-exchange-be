package com.gridiron.exchange.portfolio.controller;

import com.gridiron.exchange.portfolio.service.PortfolioSummary;
import java.util.List;

public record PortfolioResponse(
    String accountId,
    long cashBalanceMinorUnits,
    long holdingsValueMinorUnits,
    long totalValueMinorUnits,
    List<HoldingResponse> holdings) {
  public static PortfolioResponse from(PortfolioSummary summary) {
    return new PortfolioResponse(
        summary.accountId(),
        summary.cashBalanceMinorUnits(),
        summary.holdingsValueMinorUnits(),
        summary.totalValueMinorUnits(),
        summary.holdings().stream().map(HoldingResponse::from).toList());
  }
}
