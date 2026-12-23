package com.gridiron.exchange.contracts;

/**
 * Kafka topic names shared by every service. Orders, trades and prices are keyed by playerId so a
 * single player's events stay strictly ordered within a partition.
 */
public final class Topics {

  public static final String ORDERS = "orders";
  public static final String TRADES = "trades";
  public static final String BALANCES = "balances";
  public static final String PRICES = "prices";
  public static final String WEEKLY_POINTS = "weekly-points";

  private Topics() {}
}
