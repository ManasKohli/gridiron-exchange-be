package com.gridiron.exchange.ledger.controller;

import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.service.Balance;

public record BalanceResponse(
    String accountId,
    AssetType assetType,
    String playerId,
    long ledgerBalanceMinorUnits,
    long activeHoldsMinorUnits,
    long availableMinorUnits) {

  public static BalanceResponse from(
      String accountId, AssetType assetType, String playerId, Balance balance) {
    return new BalanceResponse(
        accountId,
        assetType,
        playerId,
        balance.ledgerBalanceMinorUnits(),
        balance.activeHoldsMinorUnits(),
        balance.availableMinorUnits());
  }
}
