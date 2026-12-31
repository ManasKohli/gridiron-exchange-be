package com.gridiron.exchange.portfolio.controller;

import com.gridiron.exchange.portfolio.service.PortfolioService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LeaderboardController {

  private static final int DEFAULT_LIMIT = 10;

  private final PortfolioService portfolioService;

  public LeaderboardController(PortfolioService portfolioService) {
    this.portfolioService = portfolioService;
  }

  @GetMapping("/leaderboard")
  public List<LeaderboardEntryResponse> getLeaderboard(
      @RequestParam(defaultValue = "" + DEFAULT_LIMIT) int limit) {
    return portfolioService.getLeaderboard(limit).stream()
        .map(LeaderboardEntryResponse::from)
        .toList();
  }
}
