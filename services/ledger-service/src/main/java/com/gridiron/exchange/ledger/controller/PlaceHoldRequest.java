package com.gridiron.exchange.ledger.controller;

import com.gridiron.exchange.ledger.model.AssetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Body of {@code POST /accounts/{accountId}/holds}. {@code playerId} is required for {@code SHARE}
 * holds and must be omitted for {@code CASH} holds — enforced by the service layer, not here.
 */
public record PlaceHoldRequest(
    @NotBlank String orderId,
    @NotNull AssetType assetType,
    String playerId,
    @Positive long amountMinorUnits) {}
