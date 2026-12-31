package com.gridiron.exchange.portfolio.service;

/** One row of the overall leaderboard, highest {@code totalValueMinorUnits} first. */
public record LeaderboardEntry(int rank, String accountId, long totalValueMinorUnits) {}
