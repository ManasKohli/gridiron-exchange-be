package com.gridiron.exchange.portfolio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * portfolio-service's own copy of a player's last price, mirrored from market-data-service's {@code
 * PriceChangedEvent}. Kept locally rather than calling market-data-service's REST endpoint so
 * computing holdings value for a leaderboard doesn't mean one HTTP call per player — same reasoning
 * as every other read model in this service.
 */
@Entity
@Table(name = "player_prices")
public class PlayerPrice {

  @Id
  @Column(name = "player_id")
  private String playerId;

  @Column(name = "price_minor_units", nullable = false)
  private long priceMinorUnits;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected PlayerPrice() {}

  public PlayerPrice(String playerId, long priceMinorUnits) {
    this.playerId = playerId;
    this.priceMinorUnits = priceMinorUnits;
    this.updatedAt = Instant.now();
  }

  public void updatePrice(long priceMinorUnits) {
    this.priceMinorUnits = priceMinorUnits;
    this.updatedAt = Instant.now();
  }

  public String getPlayerId() {
    return playerId;
  }

  public long getPriceMinorUnits() {
    return priceMinorUnits;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
