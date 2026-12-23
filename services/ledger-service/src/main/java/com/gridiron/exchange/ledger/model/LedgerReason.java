package com.gridiron.exchange.ledger.model;

/** Why a {@link LedgerEntry} exists — always paired with a referenceType/referenceId. */
public enum LedgerReason {
  TRADE_SETTLEMENT,
  DIVIDEND,
  DEPOSIT,
  ADJUSTMENT
}
