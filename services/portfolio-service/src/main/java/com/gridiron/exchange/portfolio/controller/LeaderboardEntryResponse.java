package com.gridiron.exchange.portfolio.controller;

import com.gridiron.exchange.portfolio.service.LeaderboardEntry;

public record LeaderboardEntryResponse(int rank, String accountId, long totalValueMinorUnits) {
  public static LeaderboardEntryResponse from(LeaderboardEntry entry) {
    return new LeaderboardEntryResponse(
        entry.rank(), entry.accountId(), entry.totalValueMinorUnits());
  }
}
