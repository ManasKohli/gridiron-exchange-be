package com.gridiron.exchange.ledger.service;

/**
 * A point-in-time view of an account's position in one asset: the settled ledger balance, how much
 * of it is tied up in active holds, and what's left to trade with. Never stored — always derived
 * from {@code LedgerEntryRepository}/{@code HoldRepository} sums.
 */
public record Balance(long ledgerBalanceMinorUnits, long activeHoldsMinorUnits) {

  public long availableMinorUnits() {
    return ledgerBalanceMinorUnits - activeHoldsMinorUnits;
  }
}
