package com.gridiron.exchange.ledger.controller;

import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.model.Hold;
import com.gridiron.exchange.ledger.model.HoldStatus;
import java.time.Instant;
import java.util.UUID;

public record HoldResponse(
    UUID holdId,
    String accountId,
    String orderId,
    AssetType assetType,
    String playerId,
    long amountMinorUnits,
    HoldStatus status,
    Instant createdAt) {

  public static HoldResponse from(Hold hold) {
    return new HoldResponse(
        hold.getId(),
        hold.getAccountId(),
        hold.getOrderId(),
        hold.getAssetType(),
        hold.getPlayerId(),
        hold.getAmountMinorUnits(),
        hold.getStatus(),
        hold.getCreatedAt());
  }
}
