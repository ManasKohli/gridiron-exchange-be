package com.gridiron.exchange.account.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * One user's membership in one group. The unique (group, user) index in the migration is what makes
 * accepting an invite idempotent — a repeat accept just hits that constraint.
 */
@Entity
@Table(name = "group_memberships")
public class GroupMembership {

  @Id private UUID id;

  @Column(name = "group_id", nullable = false)
  private UUID groupId;

  @Column(name = "user_id", nullable = false)
  private UUID userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private GroupRole role;

  @Column(name = "joined_at", nullable = false)
  private Instant joinedAt;

  protected GroupMembership() {}

  public GroupMembership(UUID groupId, UUID userId, GroupRole role) {
    this.id = UUID.randomUUID();
    this.groupId = groupId;
    this.userId = userId;
    this.role = role;
    this.joinedAt = Instant.now();
  }

  public UUID getId() {
    return id;
  }

  public UUID getGroupId() {
    return groupId;
  }

  public UUID getUserId() {
    return userId;
  }

  public GroupRole getRole() {
    return role;
  }

  public Instant getJoinedAt() {
    return joinedAt;
  }
}
