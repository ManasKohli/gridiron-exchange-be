package com.gridiron.exchange.matching.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.OrderPlacedEvent;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.matching.testsupport.AbstractIntegrationTest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Drives the real matching-engine app over Kafka end to end: publishes a crossing sell and buy on
 * {@code orders}, then asserts a {@code TradeExecutedEvent} comes out on {@code trades}. This is
 * the one test that exercises {@link OrderPlacedConsumer} as Spring actually wires it, including
 * JSON (de)serialization.
 */
@SpringBootTest
class OrderPlacedConsumerIntegrationTest extends AbstractIntegrationTest {

  private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

  @Test
  void aCrossingBuyAndSellProduceATradeOnTheTradesTopic() throws Exception {
    String playerId = "player-" + UUID.randomUUID();

    try (KafkaProducer<String, String> producer = producer()) {
      producer.send(orderRecord(playerId, sellOrder(playerId))).get();
      producer.send(orderRecord(playerId, buyOrder(playerId))).get();
    }

    try (KafkaConsumer<String, String> consumer = consumer()) {
      consumer.subscribe(List.of(Topics.TRADES));

      await()
          .atMost(Duration.ofSeconds(30))
          .untilAsserted(() -> {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
            for (ConsumerRecord<String, String> record : records) {
              TradeExecutedEvent trade =
                  objectMapper.readValue(record.value(), TradeExecutedEvent.class);
              if (trade.playerId().equals(playerId)) {
                assertThat(trade.quantityMinorUnits()).isEqualTo(10L);
                assertThat(trade.priceMinorUnits()).isEqualTo(100L);
                return;
              }
            }
            throw new AssertionError("No trade for " + playerId + " yet");
          });
    }
  }

  private OrderPlacedEvent sellOrder(String playerId) {
    return orderPlacedEvent(playerId, OrderPlacedEvent.OrderSide.SELL, 100L);
  }

  private OrderPlacedEvent buyOrder(String playerId) {
    return orderPlacedEvent(playerId, OrderPlacedEvent.OrderSide.BUY, 100L);
  }

  private OrderPlacedEvent orderPlacedEvent(
      String playerId, OrderPlacedEvent.OrderSide side, long limitPriceMinorUnits) {
    EventEnvelope envelope =
        new EventEnvelope(UUID.randomUUID().toString(), "OrderPlaced", 1, Instant.now());
    return new OrderPlacedEvent(
        envelope,
        UUID.randomUUID().toString(),
        "acct-1",
        playerId,
        side,
        10L,
        limitPriceMinorUnits,
        UUID.randomUUID().toString());
  }

  private ProducerRecord<String, String> orderRecord(String playerId, OrderPlacedEvent event)
      throws Exception {
    return new ProducerRecord<>(Topics.ORDERS, playerId, objectMapper.writeValueAsString(event));
  }

  private KafkaProducer<String, String> producer() {
    Properties props = new Properties();
    props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
    props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    return new KafkaProducer<>(props);
  }

  private KafkaConsumer<String, String> consumer() {
    Properties props = new Properties();
    props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
    props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID());
    props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
    props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
    props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
    return new KafkaConsumer<>(props);
  }
}
