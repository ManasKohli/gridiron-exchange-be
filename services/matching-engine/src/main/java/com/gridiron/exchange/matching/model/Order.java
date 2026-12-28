package com.gridiron.exchange.matching.model;

/**
 * A resting or incoming order inside one player's order book (see {@code
 * com.gridiron.exchange.matching.service.OrderBook}). {@code sequence} is assigned by the book on
 * arrival and breaks ties between orders at the same price — the "time" half of price-time
 * priority. {@code remainingQuantityMinorUnits} is mutated in place as the book fills this order; a
 * fully filled order is removed from the book rather than kept at zero.
 */
public final class Order {

  private final String id;
  private final String accountId;
  private final String playerId;
  private final OrderSide side;
  private final Long limitPriceMinorUnits;
  private long sequence;
  private long remainingQuantityMinorUnits;

  public Order(
      String id,
      String accountId,
      String playerId,
      OrderSide side,
      long quantityMinorUnits,
      Long limitPriceMinorUnits) {
    this.id = id;
    this.accountId = accountId;
    this.playerId = playerId;
    this.side = side;
    this.remainingQuantityMinorUnits = quantityMinorUnits;
    this.limitPriceMinorUnits = limitPriceMinorUnits;
  }

  public boolean isMarketOrder() {
    return limitPriceMinorUnits == null;
  }

  public void assignSequence(long sequence) {
    this.sequence = sequence;
  }

  public void fill(long quantityMinorUnits) {
    this.remainingQuantityMinorUnits -= quantityMinorUnits;
  }

  public boolean isFilled() {
    return remainingQuantityMinorUnits <= 0;
  }

  public String getId() {
    return id;
  }

  public String getAccountId() {
    return accountId;
  }

  public String getPlayerId() {
    return playerId;
  }

  public OrderSide getSide() {
    return side;
  }

  public Long getLimitPriceMinorUnits() {
    return limitPriceMinorUnits;
  }

  public long getSequence() {
    return sequence;
  }

  public long getRemainingQuantityMinorUnits() {
    return remainingQuantityMinorUnits;
  }
}
