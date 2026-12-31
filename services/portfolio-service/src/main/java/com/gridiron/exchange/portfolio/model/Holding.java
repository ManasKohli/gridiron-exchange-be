package com.gridiron.exchange.portfolio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * One account's share position in one player, mirrored from ledger-service's {@code
 * SharePositionChangedEvent}. {@code sharesOwned} is always set to the event's authoritative
 * balance-after figure, never incremented by a delta — see {@code package-info}.
 */
@Entity
@Table(name = "holdings")
public class Holding {

  @Id private UUID id;

  @Column(name = "account_id", nullable = false)
  private String accountId;

  @Column(name = "player_id", nullable = false)
  private String playerId;

  @Column(name = "shares_owned", nullable = false)
  private long sharesOwned;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected Holding() {}

  public Holding(String accountId, String playerId, long sharesOwned) {
    this.id = UUID.randomUUID();
    this.accountId = accountId;
    this.playerId = playerId;
    this.sharesOwned = sharesOwned;
    this.updatedAt = Instant.now();
  }

  public void updateShares(long sharesOwned) {
    this.sharesOwned = sharesOwned;
    this.updatedAt = Instant.now();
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

  public long getSharesOwned() {
    return sharesOwned;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
