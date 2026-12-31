package com.gridiron.exchange.portfolio.repository;

import java.util.List;
import java.util.Optional;

public interface LeaderboardRepository {

  /** Overwrites {@code accountId}'s score — a redelivered event just re-sets the same score. */
  void updateScore(String accountId, long totalValueMinorUnits);

  /** Highest score first. */
  List<Entry> topN(int limit);

  /** 1-based rank, empty if {@code accountId} has never had a score recorded. */
  Optional<Integer> getRank(String accountId);

  record Entry(String accountId, long totalValueMinorUnits) {}
}
