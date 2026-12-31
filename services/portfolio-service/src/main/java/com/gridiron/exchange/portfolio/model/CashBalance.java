package com.gridiron.exchange.portfolio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * One account's cash balance, mirrored from ledger-service's {@code BalanceChangedEvent}. {@code
 * accountId} is the primary key directly — there is exactly one row per account, always looked up
 * by accountId, so a surrogate id would add nothing.
 */
@Entity
@Table(name = "cash_balances")
public class CashBalance {

  @Id
  @Column(name = "account_id")
  private String accountId;

  @Column(name = "cash_balance_minor_units", nullable = false)
  private long cashBalanceMinorUnits;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected CashBalance() {}

  public CashBalance(String accountId, long cashBalanceMinorUnits) {
    this.accountId = accountId;
    this.cashBalanceMinorUnits = cashBalanceMinorUnits;
    this.updatedAt = Instant.now();
  }

  public void updateBalance(long cashBalanceMinorUnits) {
    this.cashBalanceMinorUnits = cashBalanceMinorUnits;
    this.updatedAt = Instant.now();
  }

  public String getAccountId() {
    return accountId;
  }

  public long getCashBalanceMinorUnits() {
    return cashBalanceMinorUnits;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
