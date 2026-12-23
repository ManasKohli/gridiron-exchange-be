package com.gridiron.exchange.ledger.service;

import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.contracts.event.WeeklyPointsPublishedEvent;
import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.model.Hold;
import java.util.UUID;

public interface LedgerService {

  /**
   * Reserves {@code amountMinorUnits} of {@code assetType} against the account's available balance,
   * tagged with the order it backs so a later trade can be settled against it. {@code playerId}
   * must be set for {@code SHARE} holds and null for {@code CASH} holds.
   *
   * @throws InsufficientBalanceException if the account doesn't have that much available
   */
  Hold placeHold(
      String accountId,
      String orderId,
      AssetType assetType,
      String playerId,
      long amountMinorUnits);

  /**
   * Releases an active hold back to the account's available balance — e.g. the order it backed was
   * cancelled or rejected.
   *
   * @throws HoldNotFoundException if no hold exists with that id
   */
  void releaseHold(UUID holdId);

  /** The settled ledger balance, active holds, and available balance for one account/asset. */
  Balance getBalance(String accountId, AssetType assetType, String playerId);

  /**
   * Settles one trade exactly once: captures the buy/sell holds (by orderId) and writes the four
   * ledger legs (buyer cash out/shares in, seller shares out/cash in). A redelivered tradeId is a
   * no-op because the backing holds are no longer {@code ACTIVE}.
   */
  void settleTrade(TradeExecutedEvent event);

  /**
   * Pays a dividend to every account holding shares of {@code event.playerId()}, proportional to
   * shares held and real fantasy points earned that week. Idempotent per account per event.
   */
  void payDividend(WeeklyPointsPublishedEvent event);
}
