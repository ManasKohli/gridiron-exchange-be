package com.gridiron.exchange.contracts.event;

/**
 * Published to {@link com.gridiron.exchange.contracts.Topics#ORDERS}, keyed by playerId.
 *
 * @param quantityMinorUnits order quantity in whole shares
 * @param limitPriceMinorUnits price in integer minor units (e.g. cents); null for market orders
 */
public record OrderPlacedEvent(
    EventEnvelope envelope,
    String orderId,
    String accountId,
    String playerId,
    OrderSide side,
    long quantityMinorUnits,
    Long limitPriceMinorUnits,
    String idempotencyKey) {
  public enum OrderSide {
    BUY,
    SELL
  }
}
