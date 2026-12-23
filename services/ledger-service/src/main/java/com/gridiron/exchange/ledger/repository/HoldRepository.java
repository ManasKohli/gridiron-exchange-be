package com.gridiron.exchange.ledger.repository;

import com.gridiron.exchange.ledger.model.Hold;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HoldRepository extends JpaRepository<Hold, UUID> {

  Optional<Hold> findByOrderId(String orderId);

  @Query(
      "select coalesce(sum(h.amountMinorUnits), 0) from Hold h "
          + "where h.accountId = :accountId and h.assetType = com.gridiron.exchange.ledger.model.AssetType.CASH "
          + "and h.status = com.gridiron.exchange.ledger.model.HoldStatus.ACTIVE")
  long sumActiveCashHolds(@Param("accountId") String accountId);

  @Query(
      "select coalesce(sum(h.amountMinorUnits), 0) from Hold h "
          + "where h.accountId = :accountId and h.assetType = com.gridiron.exchange.ledger.model.AssetType.SHARE "
          + "and h.playerId = :playerId and h.status = com.gridiron.exchange.ledger.model.HoldStatus.ACTIVE")
  long sumActiveShareHolds(
      @Param("accountId") String accountId, @Param("playerId") String playerId);
}
