package com.gridiron.exchange.contracts.event;

/**
 * Published to {@link com.gridiron.exchange.contracts.Topics#BALANCES}, by ledger-service only —
 * ledger-service is the single writer of money (see docs/adr/0004).
 */
public record BalanceChangedEvent(
    EventEnvelope envelope,
    String accountId,
    String reason,
    long cashDeltaMinorUnits,
    long cashBalanceMinorUnits) {}
