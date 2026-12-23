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
 * One append-only row in the double-entry ledger (docs/adr/0004). Never updated after insert — a
 * balance is always {@code SUM(amountMinorUnits)} over the matching account/assetType/playerId, not
 * a column on this row. {@code amountMinorUnits} is signed: positive credits the account, negative
 * debits it.
 */
@Entity
@Table(name = "ledger_entries")
public class LedgerEntry {

  @Id private UUID id;

  @Column(name = "account_id", nullable = false)
  private String accountId;

  @Enumerated(EnumType.STRING)
  @Column(name = "asset_type", nullable = false)
  private AssetType assetType;

  @Column(name = "player_id")
  private String playerId;

  @Column(name = "amount_minor_units", nullable = false)
  private long amountMinorUnits;

  @Enumerated(EnumType.STRING)
  @Column(name = "reason", nullable = false)
  private LedgerReason reason;

  @Enumerated(EnumType.STRING)
  @Column(name = "reference_type", nullable = false)
  private ReferenceType referenceType;

  @Column(name = "reference_id", nullable = false)
  private String referenceId;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected LedgerEntry() {}

  public LedgerEntry(
      String accountId,
      AssetType assetType,
      String playerId,
      long amountMinorUnits,
      LedgerReason reason,
      ReferenceType referenceType,
      String referenceId) {
    this.id = UUID.randomUUID();
    this.accountId = accountId;
    this.assetType = assetType;
    this.playerId = playerId;
    this.amountMinorUnits = amountMinorUnits;
    this.reason = reason;
    this.referenceType = referenceType;
    this.referenceId = referenceId;
    this.createdAt = Instant.now();
  }

  public UUID getId() {
    return id;
  }

  public String getAccountId() {
    return accountId;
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

  public LedgerReason getReason() {
    return reason;
  }

  public ReferenceType getReferenceType() {
    return referenceType;
  }

  public String getReferenceId() {
    return referenceId;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
