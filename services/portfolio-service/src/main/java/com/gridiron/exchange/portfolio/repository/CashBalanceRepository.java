package com.gridiron.exchange.portfolio.repository;

import com.gridiron.exchange.portfolio.model.CashBalance;
import org.springframework.data.jpa.repository.JpaRepository;

/** {@code accountId} is the primary key, so {@link #findById} is the lookup — no custom query. */
public interface CashBalanceRepository extends JpaRepository<CashBalance, String> {}
