package com.gridiron.exchange.portfolio.repository;

import com.gridiron.exchange.portfolio.model.Holding;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {

  Optional<Holding> findByAccountIdAndPlayerId(String accountId, String playerId);

  List<Holding> findByAccountId(String accountId);
}
