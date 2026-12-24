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
 * An invitation for {@code invitedEmail} to join a group, resolved by whoever redeems {@code token}
 * — the invited email doesn't have to match the account that accepts it, since a user's email may
 * differ from where the invite was sent.
 */
@Entity
@Table(name = "invites")
public class Invite {

  @Id private UUID id;

  @Column(name = "group_id", nullable = false)
  private UUID groupId;

  @Column(name = "invited_email", nullable = false)
  private String invitedEmail;

  @Column(name = "invited_by_user_id", nullable = false)
  private UUID invitedByUserId;

  @Column(nullable = false)
  private String token;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private InviteStatus status;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "resolved_at")
  private Instant resolvedAt;

  protected Invite() {}

  public Invite(UUID groupId, String invitedEmail, UUID invitedByUserId) {
    this.id = UUID.randomUUID();
    this.groupId = groupId;
    this.invitedEmail = invitedEmail;
    this.invitedByUserId = invitedByUserId;
    this.token = UUID.randomUUID().toString();
    this.status = InviteStatus.PENDING;
    this.createdAt = Instant.now();
  }

  public void accept() {
    requirePending();
    this.status = InviteStatus.ACCEPTED;
    this.resolvedAt = Instant.now();
  }

  public void decline() {
    requirePending();
    this.status = InviteStatus.DECLINED;
    this.resolvedAt = Instant.now();
  }

  private void requirePending() {
    if (status != InviteStatus.PENDING) {
      throw new IllegalStateException("Invite " + id + " is already " + status);
    }
  }

  public UUID getId() {
    return id;
  }

  public UUID getGroupId() {
    return groupId;
  }

  public String getInvitedEmail() {
    return invitedEmail;
  }

  public UUID getInvitedByUserId() {
    return invitedByUserId;
  }

  public String getToken() {
    return token;
  }

  public InviteStatus getStatus() {
    return status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getResolvedAt() {
    return resolvedAt;
  }
}
