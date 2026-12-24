package com.gridiron.exchange.order.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * An order accepted or rejected by order-service, keyed by {@code idempotencyKey} per account so a
 * retried request returns this same row instead of placing a second hold against ledger-service
 * (see docs/architecture.md "Order flow"). {@code holdId} is only set when {@link
 * OrderStatus#ACCEPTED} — a rejected order never had a hold placed.
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id private UUID id;

  @Column(name = "account_id", nullable = false)
  private String accountId;

  @Column(name = "player_id", nullable = false)
  private String playerId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderSide side;

  @Column(name = "quantity_minor_units", nullable = false)
  private long quantityMinorUnits;

  @Column(name = "limit_price_minor_units")
  private Long limitPriceMinorUnits;

  @Column(name = "idempotency_key", nullable = false)
  private String idempotencyKey;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status;

  @Column(name = "hold_id")
  private String holdId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected Order() {}

  private Order(
      String accountId,
      String playerId,
      OrderSide side,
      long quantityMinorUnits,
      Long limitPriceMinorUnits,
      String idempotencyKey,
      OrderStatus status,
      String holdId) {
    this.id = UUID.randomUUID();
    this.accountId = accountId;
    this.playerId = playerId;
    this.side = side;
    this.quantityMinorUnits = quantityMinorUnits;
    this.limitPriceMinorUnits = limitPriceMinorUnits;
    this.idempotencyKey = idempotencyKey;
    this.status = status;
    this.holdId = holdId;
    this.createdAt = Instant.now();
  }

  public static Order accepted(
      String accountId,
      String playerId,
      OrderSide side,
      long quantityMinorUnits,
      Long limitPriceMinorUnits,
      String idempotencyKey,
      String holdId) {
    return new Order(
        accountId,
        playerId,
        side,
        quantityMinorUnits,
        limitPriceMinorUnits,
        idempotencyKey,
        OrderStatus.ACCEPTED,
        holdId);
  }

  public static Order rejected(
      String accountId,
      String playerId,
      OrderSide side,
      long quantityMinorUnits,
      Long limitPriceMinorUnits,
      String idempotencyKey) {
    return new Order(
        accountId,
        playerId,
        side,
        quantityMinorUnits,
        limitPriceMinorUnits,
        idempotencyKey,
        OrderStatus.REJECTED,
        null);
  }

  public UUID getId() {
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

  public long getQuantityMinorUnits() {
    return quantityMinorUnits;
  }

  public Long getLimitPriceMinorUnits() {
    return limitPriceMinorUnits;
  }

  public String getIdempotencyKey() {
    return idempotencyKey;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public String getHoldId() {
    return holdId;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
