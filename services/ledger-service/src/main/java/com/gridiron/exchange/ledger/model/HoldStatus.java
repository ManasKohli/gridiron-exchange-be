package com.gridiron.exchange.ledger.model;

/** Lifecycle of a {@link Hold}: reserved, then either released back or captured into a trade. */
public enum HoldStatus {
  ACTIVE,
  RELEASED,
  CAPTURED
}
