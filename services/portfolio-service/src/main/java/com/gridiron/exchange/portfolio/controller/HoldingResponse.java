package com.gridiron.exchange.portfolio.controller;

import com.gridiron.exchange.portfolio.service.HoldingValue;

public record HoldingResponse(
    String playerId, long sharesOwned, long priceMinorUnits, long valueMinorUnits) {
  public static HoldingResponse from(HoldingValue holdingValue) {
    return new HoldingResponse(
        holdingValue.playerId(),
        holdingValue.sharesOwned(),
        holdingValue.priceMinorUnits(),
        holdingValue.valueMinorUnits());
  }
}
