package com.gridiron.exchange.order.messaging;

import com.gridiron.exchange.order.model.AssetType;

/**
 * order-service's synchronous call to ledger-service: "no hold, no order" (docs/architecture.md).
 * Placing and releasing a hold happen over REST, not Kafka — order-service needs the answer inside
 * the same request before it can accept or reject an order. The concrete HTTP implementation lands
 * with the rest of this package's messaging work (Kafka producer, outbox relay).
 */
public interface LedgerClient {

  /**
   * @return the id of the hold ledger-service placed
   * @throws LedgerHoldRejectedException if the account doesn't have enough available balance
   */
  String placeHold(
      String accountId,
      String orderId,
      AssetType assetType,
      String playerId,
      long amountMinorUnits);

  /** Releases a previously placed hold — e.g. the order it backed was rejected or cancelled. */
  void releaseHold(String holdId);
}
