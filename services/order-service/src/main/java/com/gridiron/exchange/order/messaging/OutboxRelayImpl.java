package com.gridiron.exchange.order.messaging;

import com.gridiron.exchange.order.model.OutboxRecord;
import com.gridiron.exchange.order.repository.OutboxRecordRepository;
import com.gridiron.exchange.platform.outbox.OutboxMessage;
import com.gridiron.exchange.platform.outbox.OutboxRelay;
import java.util.List;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Polls order-service's outbox table and publishes unpublished rows to Kafka (docs/adr/0003) — this
 * is how {@code OrderPlacedEvent} actually reaches matching-engine; {@code
 * OrderServiceImpl.placeOrder} only ever writes the row, it never talks to Kafka directly. Delivery
 * is at-least-once: a crash between {@code KafkaTemplate#send} and {@code markPublished} can
 * redeliver, so matching-engine must dedupe by {@code eventId} like every other consumer.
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

  @Scheduled(fixedDelayString = "${order.outbox.relay-interval-ms:1000}")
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
