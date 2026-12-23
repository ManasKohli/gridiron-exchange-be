package com.gridiron.exchange.platform.outbox;

import java.time.Instant;

/**
 * Row shape for the transactional outbox table each Kafka-publishing service owns (see
 * docs/adr/0003-transactional-outbox.md). A service writes its business row and an OutboxMessage in
 * the same transaction; an {@link OutboxRelay} implementation then publishes it and marks it sent.
 */
public record OutboxMessage(
    String id,
    String topic,
    String key,
    String payloadJson,
    Instant createdAt,
    Instant publishedAt) {
  public boolean isPublished() {
    return publishedAt != null;
  }
}
