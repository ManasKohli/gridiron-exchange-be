package com.gridiron.exchange.marketdata.controller;

import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import java.time.Instant;

public record PriceResponse(String playerId, long priceMinorUnits, Instant asOf) {
  public static PriceResponse from(PriceSnapshot snapshot) {
    return new PriceResponse(snapshot.playerId(), snapshot.priceMinorUnits(), snapshot.asOf());
  }
}
