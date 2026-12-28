package com.gridiron.exchange.matching;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * matching-engine owns one in-memory order book per player and is the only service in Gridiron
 * Exchange that decides whether a buy and a sell actually cross. It has no database of its own —
 * state lives entirely in memory, rebuilt on startup by replaying {@code orders} from the beginning
 * (see docs/adr/0005).
 */
@SpringBootApplication
public class MatchingEngineApplication {

  public static void main(String[] args) {
    SpringApplication.run(MatchingEngineApplication.class, args);
  }
}
