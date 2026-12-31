package com.gridiron.exchange.portfolio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * portfolio-service owns read models only: holdings value, rankings, leaderboards. It never writes
 * money or positions itself — it mirrors what ledger-service and matching-engine have already
 * decided, consumed off {@code trades}, {@code balances}, and {@code prices}, so account-facing
 * pages don't have to call three other services on every page load.
 */
@SpringBootApplication
public class PortfolioServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(PortfolioServiceApplication.class, args);
  }
}
