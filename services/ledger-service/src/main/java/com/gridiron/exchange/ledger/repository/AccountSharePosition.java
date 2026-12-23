package com.gridiron.exchange.ledger.repository;

/**
 * Projection for "which accounts hold shares of this player, and how many" — used to fan out
 * dividend payments across every holder of a player after a weekly-points event.
 */
public interface AccountSharePosition {
  String getAccountId();

  long getTotalShares();
}
