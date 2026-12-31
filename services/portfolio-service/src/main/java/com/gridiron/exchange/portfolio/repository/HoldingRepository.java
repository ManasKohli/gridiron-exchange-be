package com.gridiron.exchange.portfolio.repository;

import com.gridiron.exchange.portfolio.model.Holding;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {

  Optional<Holding> findByAccountIdAndPlayerId(String accountId, String playerId);

  List<Holding> findByAccountId(String accountId);

  /** Every account whose leaderboard score a change to this player's price could move. */
  @Query("select distinct h.accountId from Holding h where h.playerId = :playerId")
  List<String> findDistinctAccountIdByPlayerId(@Param("playerId") String playerId);
}
