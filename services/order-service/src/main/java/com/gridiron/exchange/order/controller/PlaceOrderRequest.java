package com.gridiron.exchange.order.controller;

import com.gridiron.exchange.order.model.OrderSide;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Body of {@code POST /orders}. The idempotency key travels as the {@code Idempotency-Key} header,
 * not here — it identifies the request, not the order's content. {@code limitPriceMinorUnits} is
 * required for {@code BUY} (market orders aren't supported yet) and optional for {@code SELL},
 * enforced by the service layer, not here.
 */
public record PlaceOrderRequest(
    @NotBlank String accountId,
    @NotBlank String playerId,
    @NotNull OrderSide side,
    @Positive long quantityMinorUnits,
    @Positive Long limitPriceMinorUnits) {}
