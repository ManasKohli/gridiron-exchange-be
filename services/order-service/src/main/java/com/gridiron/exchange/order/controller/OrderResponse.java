package com.gridiron.exchange.order.controller;

import com.gridiron.exchange.order.model.Order;
import com.gridiron.exchange.order.model.OrderSide;
import com.gridiron.exchange.order.model.OrderStatus;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
    UUID orderId,
    String accountId,
    String playerId,
    OrderSide side,
    long quantityMinorUnits,
    Long limitPriceMinorUnits,
    String idempotencyKey,
    OrderStatus status,
    String holdId,
    Instant createdAt) {

  public static OrderResponse from(Order order) {
    return new OrderResponse(
        order.getId(),
        order.getAccountId(),
        order.getPlayerId(),
        order.getSide(),
        order.getQuantityMinorUnits(),
        order.getLimitPriceMinorUnits(),
        order.getIdempotencyKey(),
        order.getStatus(),
        order.getHoldId(),
        order.getCreatedAt());
  }
}
