package com.gridiron.exchange.portfolio.controller;

import com.gridiron.exchange.portfolio.service.PortfolioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * A brand-new account with no trades and no deposits yet is not an error — {@link
 * com.gridiron.exchange.portfolio.service.PortfolioServiceImpl#getPortfolioSummary} returns zeros
 * for it, so there is nothing for this controller to 404 on.
 */
@RestController
public class PortfolioController {

  private final PortfolioService portfolioService;

  public PortfolioController(PortfolioService portfolioService) {
    this.portfolioService = portfolioService;
  }

  @GetMapping("/accounts/{accountId}/portfolio")
  public PortfolioResponse getPortfolio(@PathVariable String accountId) {
    return PortfolioResponse.from(portfolioService.getPortfolioSummary(accountId));
  }
}
