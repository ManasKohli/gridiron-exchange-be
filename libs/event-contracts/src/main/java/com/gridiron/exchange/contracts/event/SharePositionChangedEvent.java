package com.gridiron.exchange.contracts.event;

/**
 * Published to {@link com.gridiron.exchange.contracts.Topics#BALANCES}, by ledger-service only —
 * the share-position sibling of {@link BalanceChangedEvent}. ledger-service owns positions as well
 * as cash (see docs/architecture.md), so a trade settlement publishes one of these per account
 * alongside the cash-side {@link BalanceChangedEvent}, both on the same topic.
 */
public record SharePositionChangedEvent(
    EventEnvelope envelope,
    String accountId,
    String playerId,
    long shareDeltaMinorUnits,
    long shareBalanceMinorUnits) {}
