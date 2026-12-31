package com.gridiron.exchange.portfolio.service;

import java.util.List;

public interface PortfolioService {

  /** Upserts a share position from ledger-service's {@code SharePositionChangedEvent}. */
  void recordHolding(String accountId, String playerId, long sharesOwned);

  /** Upserts a cash balance from ledger-service's {@code BalanceChangedEvent}. */
  void recordCashBalance(String accountId, long cashBalanceMinorUnits);

  /** Upserts a player's last price from market-data-service's {@code PriceChangedEvent}. */
  void recordPrice(String playerId, long priceMinorUnits);

  /**
   * Cash plus every held player valued at its last known price. A held player with no recorded
   * price yet (a trade has settled but the {@code PriceChangedEvent} hasn't arrived) is valued at
   * zero rather than failing the whole summary.
   */
  PortfolioSummary getPortfolioSummary(String accountId);

  /** Highest total value first. Ranks are computed from the leaderboard sorted set, not here. */
  List<LeaderboardEntry> getLeaderboard(int limit);
}
