package com.gridiron.exchange.marketdata.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.PriceChangedEvent;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@ExtendWith(MockitoExtension.class)
class PricePublisherTest {

  @Mock private KafkaTemplate<String, PriceChangedEvent> kafkaTemplate;
  @Mock private SimpMessagingTemplate messagingTemplate;
  @Captor private ArgumentCaptor<PriceChangedEvent> eventCaptor;

  @Test
  void publishSendsToBothKafkaAndTheWebSocketTopic() {
    PricePublisher publisher = new PricePublisher(kafkaTemplate, messagingTemplate);
    PriceSnapshot snapshot = new PriceSnapshot("player-1", 150L, Instant.now());

    publisher.publish(snapshot);

    verify(kafkaTemplate).send(eq(Topics.PRICES), eq("player-1"), eventCaptor.capture());
    assertThat(eventCaptor.getValue().playerId()).isEqualTo("player-1");
    assertThat(eventCaptor.getValue().lastPriceMinorUnits()).isEqualTo(150L);

    verify(messagingTemplate).convertAndSend(eq("/topic/prices/player-1"), eq(snapshot));
  }
}
