package com.gridiron.exchange.ledger.model;

/** What kind of external id a {@link LedgerEntry} points back to. */
public enum ReferenceType {
  TRADE,
  WEEKLY_POINTS_EVENT,
  MANUAL
}
