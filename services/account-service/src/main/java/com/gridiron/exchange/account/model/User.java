package com.gridiron.exchange.account.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * A user's profile, keyed by the Cognito subject that api-gateway's JWT validation already trusts.
 * This row never holds credentials — Cognito is the only identity provider.
 */
@Entity
@Table(name = "users")
public class User {

  @Id private UUID id;

  @Column(name = "cognito_subject_id", nullable = false)
  private String cognitoSubjectId;

  @Column(nullable = false)
  private String email;

  @Column(name = "display_name", nullable = false)
  private String displayName;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected User() {}

  public User(String cognitoSubjectId, String email, String displayName) {
    this.id = UUID.randomUUID();
    this.cognitoSubjectId = cognitoSubjectId;
    this.email = email;
    this.displayName = displayName;
    this.createdAt = Instant.now();
  }

  public UUID getId() {
    return id;
  }

  public String getCognitoSubjectId() {
    return cognitoSubjectId;
  }

  public String getEmail() {
    return email;
  }

  public String getDisplayName() {
    return displayName;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
