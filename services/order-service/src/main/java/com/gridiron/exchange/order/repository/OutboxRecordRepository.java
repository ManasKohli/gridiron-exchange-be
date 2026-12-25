package com.gridiron.exchange.order.repository;

import com.gridiron.exchange.order.model.OutboxRecord;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRecordRepository extends JpaRepository<OutboxRecord, UUID> {

  List<OutboxRecord> findByPublishedAtIsNullOrderByCreatedAtAsc();
}
