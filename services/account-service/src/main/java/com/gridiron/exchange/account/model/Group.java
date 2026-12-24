package com.gridiron.exchange.account.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** A league: a named group of users who compete on the same leaderboard. */
@Entity
@Table(name = "groups")
public class Group {

  @Id private UUID id;

  @Column(nullable = false)
  private String name;

  @Column(name = "owner_id", nullable = false)
  private UUID ownerId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected Group() {}

  public Group(String name, UUID ownerId) {
    this.id = UUID.randomUUID();
    this.name = name;
    this.ownerId = ownerId;
    this.createdAt = Instant.now();
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public UUID getOwnerId() {
    return ownerId;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
