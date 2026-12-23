package com.gridiron.exchange.ledger.repository;

import com.gridiron.exchange.ledger.model.OutboxRecord;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRecordRepository extends JpaRepository<OutboxRecord, UUID> {

  List<OutboxRecord> findByPublishedAtIsNullOrderByCreatedAtAsc();
}
