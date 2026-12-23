package com.gridiron.exchange.ledger.repository;

import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.model.LedgerEntry;
import com.gridiron.exchange.ledger.model.ReferenceType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {

  @Query(
      "select e.accountId as accountId, sum(e.amountMinorUnits) as totalShares from LedgerEntry e "
          + "where e.assetType = com.gridiron.exchange.ledger.model.AssetType.SHARE and e.playerId = :playerId "
          + "group by e.accountId having sum(e.amountMinorUnits) > 0")
  List<AccountSharePosition> findShareHoldersByPlayerId(@Param("playerId") String playerId);

  @Query(
      "select coalesce(sum(e.amountMinorUnits), 0) from LedgerEntry e "
          + "where e.accountId = :accountId and e.assetType = com.gridiron.exchange.ledger.model.AssetType.CASH")
  long sumCashBalance(@Param("accountId") String accountId);

  @Query(
      "select coalesce(sum(e.amountMinorUnits), 0) from LedgerEntry e "
          + "where e.accountId = :accountId and e.assetType = com.gridiron.exchange.ledger.model.AssetType.SHARE "
          + "and e.playerId = :playerId")
  long sumShareBalance(@Param("accountId") String accountId, @Param("playerId") String playerId);

  boolean existsByReferenceTypeAndReferenceIdAndAccountIdAndAssetType(
      ReferenceType referenceType, String referenceId, String accountId, AssetType assetType);
}
