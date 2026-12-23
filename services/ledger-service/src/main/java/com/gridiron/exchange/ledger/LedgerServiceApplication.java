package com.gridiron.exchange.ledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ledger-service owns cash, share positions, holds and dividends. It is the only service in
 * Gridiron Exchange that ever writes a balance-affecting row — see docs/adr/0004.
 */
@SpringBootApplication
public class LedgerServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(LedgerServiceApplication.class, args);
  }
}
