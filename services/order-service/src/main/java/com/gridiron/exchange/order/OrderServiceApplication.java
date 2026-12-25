package com.gridiron.exchange.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * order-service owns order intake, validation, and idempotency keys. It never moves money itself —
 * it calls ledger-service to place a hold before an order is accepted, then publishes it for
 * matching-engine to pick up.
 */
@SpringBootApplication
public class OrderServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(OrderServiceApplication.class, args);
  }
}
