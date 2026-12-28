package com.gridiron.exchange.marketdata.messaging;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.PriceChangedEvent;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import java.time.Instant;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Fans a new {@link PriceSnapshot} out to the two things listening for it: other backend services
 * (via {@code prices} on Kafka) and any browser currently subscribed to this player's live price
 * (via STOMP/WebSocket) — the same fact, two different audiences.
 */
@Component
public class PricePublisher {

  private static final String PRICE_TOPIC_PREFIX = "/topic/prices/";

  private final KafkaTemplate<String, PriceChangedEvent> kafkaTemplate;
  private final SimpMessagingTemplate messagingTemplate;

  public PricePublisher(
      KafkaTemplate<String, PriceChangedEvent> kafkaTemplate,
      SimpMessagingTemplate messagingTemplate) {
    this.kafkaTemplate = kafkaTemplate;
    this.messagingTemplate = messagingTemplate;
  }

  public void publish(PriceSnapshot snapshot) {
    EventEnvelope envelope =
        new EventEnvelope(UUID.randomUUID().toString(), "PriceChanged", 1, Instant.now());
    PriceChangedEvent event =
        new PriceChangedEvent(envelope, snapshot.playerId(), snapshot.priceMinorUnits());

    kafkaTemplate.send(Topics.PRICES, snapshot.playerId(), event);
    messagingTemplate.convertAndSend(PRICE_TOPIC_PREFIX + snapshot.playerId(), snapshot);
  }
}
