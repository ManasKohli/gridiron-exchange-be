package com.gridiron.exchange.order.service;

import com.gridiron.exchange.order.model.Order;
import com.gridiron.exchange.order.model.OrderSide;

public interface OrderService {

  /**
   * Places an order: calls ledger-service for a hold, then persists the outcome — and, if accepted,
   * an outbox row publishing {@code OrderPlacedEvent} for matching-engine — in one transaction. A
   * repeat call with the same {@code accountId}/{@code idempotencyKey} returns the original result
   * instead of placing a second hold.
   *
   * <p>BUY orders must include {@code limitPriceMinorUnits} — market orders aren't supported yet,
   * since sizing a cash hold needs a price to reserve against.
   */
  Order placeOrder(
      String accountId,
      String playerId,
      OrderSide side,
      long quantityMinorUnits,
      Long limitPriceMinorUnits,
      String idempotencyKey);
}
