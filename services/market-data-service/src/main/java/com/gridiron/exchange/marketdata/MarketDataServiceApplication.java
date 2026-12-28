package com.gridiron.exchange.marketdata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * market-data-service owns the last traded price, candles, and the live price stream. It has no
 * database — everything it serves lives in Redis, kept current by consuming {@code trades} (added
 * in a later step) and read by browsers over REST today, WebSocket later.
 */
@SpringBootApplication
public class MarketDataServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(MarketDataServiceApplication.class, args);
  }
}
