package com.gridiron.exchange.order.messaging;

/**
 * Thrown when ledger-service rejects a hold — the account doesn't have enough available balance.
 */
public class LedgerHoldRejectedException extends RuntimeException {

  public LedgerHoldRejectedException(String message) {
    super(message);
  }
}
