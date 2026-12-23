package com.gridiron.exchange.ledger.messaging;

import com.gridiron.exchange.ledger.model.OutboxRecord;
import com.gridiron.exchange.ledger.repository.OutboxRecordRepository;
import com.gridiron.exchange.platform.outbox.OutboxMessage;
import com.gridiron.exchange.platform.outbox.OutboxRelay;
import java.util.List;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Polls ledger-service's outbox table and publishes unpublished rows to Kafka (docs/adr/0003).
 * Delivery is at-least-once: {@code relayPending} marks a row published only after {@code
 * KafkaTemplate#send} completes, but a crash in that window can redeliver — every consumer of
 * {@code balances} must dedupe by {@code eventId}, same as every other topic in this system.
 */
@Component
public class OutboxRelayImpl implements OutboxRelay {

  private final OutboxRecordRepository outboxRecordRepository;
  private final KafkaTemplate<String, String> kafkaTemplate;

  public OutboxRelayImpl(
      OutboxRecordRepository outboxRecordRepository, KafkaTemplate<String, String> kafkaTemplate) {
    this.outboxRecordRepository = outboxRecordRepository;
    this.kafkaTemplate = kafkaTemplate;
  }

  @Scheduled(fixedDelayString = "${ledger.outbox.relay-interval-ms:1000}")
  @Override
  @Transactional
  public int relayPending() {
    List<OutboxRecord> pending =
        outboxRecordRepository.findByPublishedAtIsNullOrderByCreatedAtAsc();

    for (OutboxRecord record : pending) {
      OutboxMessage message = record.toMessage();
      kafkaTemplate.send(message.topic(), message.key(), message.payloadJson()).join();
      record.markPublished();
    }

    return pending.size();
  }
}
