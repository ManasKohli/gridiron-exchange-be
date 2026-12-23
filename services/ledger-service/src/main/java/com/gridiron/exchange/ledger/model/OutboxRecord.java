package com.gridiron.exchange.ledger.model;

import com.gridiron.exchange.platform.outbox.OutboxMessage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * JPA mapping for ledger-service's own outbox table (docs/adr/0003). {@link OutboxMessage} is the
 * shared, store-agnostic shape every outbox-publishing service converts to/from; this entity is
 * ledger-service's persistence of it.
 */
@Entity
@Table(name = "outbox_messages")
public class OutboxRecord {

  @Id private UUID id;

  @Column(nullable = false)
  private String topic;

  @Column(name = "message_key", nullable = false)
  private String messageKey;

  @Column(name = "payload_json", nullable = false, columnDefinition = "text")
  private String payloadJson;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "published_at")
  private Instant publishedAt;

  protected OutboxRecord() {}

  public OutboxRecord(String topic, String messageKey, String payloadJson) {
    this.id = UUID.randomUUID();
    this.topic = topic;
    this.messageKey = messageKey;
    this.payloadJson = payloadJson;
    this.createdAt = Instant.now();
  }

  public void markPublished() {
    this.publishedAt = Instant.now();
  }

  public OutboxMessage toMessage() {
    return new OutboxMessage(id.toString(), topic, messageKey, payloadJson, createdAt, publishedAt);
  }

  public UUID getId() {
    return id;
  }

  public String getTopic() {
    return topic;
  }

  public String getMessageKey() {
    return messageKey;
  }

  public String getPayloadJson() {
    return payloadJson;
  }

  public Instant getPublishedAt() {
    return publishedAt;
  }
}
