package com.gridiron.exchange.ledger.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * A temporary reservation against an account's available balance — placed by order-service before
 * an order is accepted ("no hold, no order"), then either released (order cancelled/rejected) or
 * captured (order filled, becomes a real {@link LedgerEntry}). Not part of the ledger balance sum.
 */
@Entity
@Table(name = "holds")
public class Hold {

  @Id private UUID id;

  @Column(name = "account_id", nullable = false)
  private String accountId;

  @Column(name = "order_id", nullable = false)
  private String orderId;

  @Enumerated(EnumType.STRING)
  @Column(name = "asset_type", nullable = false)
  private AssetType assetType;

  @Column(name = "player_id")
  private String playerId;

  @Column(name = "amount_minor_units", nullable = false)
  private long amountMinorUnits;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private HoldStatus status;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "resolved_at")
  private Instant resolvedAt;

  protected Hold() {}

  public Hold(
      String accountId,
      String orderId,
      AssetType assetType,
      String playerId,
      long amountMinorUnits) {
    this.id = UUID.randomUUID();
    this.accountId = accountId;
    this.orderId = orderId;
    this.assetType = assetType;
    this.playerId = playerId;
    this.amountMinorUnits = amountMinorUnits;
    this.status = HoldStatus.ACTIVE;
    this.createdAt = Instant.now();
  }

  public void release() {
    requireActive();
    this.status = HoldStatus.RELEASED;
    this.resolvedAt = Instant.now();
  }

  public void capture() {
    requireActive();
    this.status = HoldStatus.CAPTURED;
    this.resolvedAt = Instant.now();
  }

  private void requireActive() {
    if (status != HoldStatus.ACTIVE) {
      throw new IllegalStateException("Hold " + id + " is already " + status);
    }
  }

  public UUID getId() {
    return id;
  }

  public String getAccountId() {
    return accountId;
  }

  public String getOrderId() {
    return orderId;
  }

  public AssetType getAssetType() {
    return assetType;
  }

  public String getPlayerId() {
    return playerId;
  }

  public long getAmountMinorUnits() {
    return amountMinorUnits;
  }

  public HoldStatus getStatus() {
    return status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getResolvedAt() {
    return resolvedAt;
  }
}
