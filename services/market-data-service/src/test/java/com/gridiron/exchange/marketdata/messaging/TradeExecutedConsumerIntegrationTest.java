package com.gridiron.exchange.marketdata.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.PriceChangedEvent;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.marketdata.service.PlayerPriceNotFoundException;
import com.gridiron.exchange.marketdata.service.PriceService;
import com.gridiron.exchange.marketdata.testsupport.AbstractIntegrationTest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.support.serializer.JsonSerializer;

/**
 * Drives the app end to end over real Kafka + Redis: publishes a {@code TradeExecutedEvent} the way
 * matching-engine actually does (real {@link JsonSerializer}, so the type header is present), then
 * asserts both outcomes of {@link PricePublisher#publish}: Redis is updated (read back through
 * {@link PriceService}, same path the REST controller uses) and a {@code PriceChangedEvent} lands
 * on {@code prices}.
 */
@SpringBootTest
class TradeExecutedConsumerIntegrationTest extends AbstractIntegrationTest {

  private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

  @Autowired private PriceService priceService;

  @Test
  void aTradeUpdatesRedisAndPublishesAPriceChangedEvent() throws Exception {
    String playerId = "player-" + UUID.randomUUID();
    TradeExecutedEvent event =
        new TradeExecutedEvent(
            new EventEnvelope(UUID.randomUUID().toString(), "TradeExecuted", 1, Instant.now()),
            UUID.randomUUID().toString(),
            playerId,
            "buy-1",
            "sell-1",
            10L,
            150L);

    try (KafkaProducer<String, Object> producer = producer()) {
      producer.send(new ProducerRecord<>(Topics.TRADES, playerId, event)).get(10, TimeUnit.SECONDS);
    }

    await()
        .atMost(Duration.ofSeconds(30))
        .ignoreException(PlayerPriceNotFoundException.class)
        .untilAsserted(() ->
            assertThat(priceService.getLastPrice(playerId).priceMinorUnits()).isEqualTo(150L));

    try (KafkaConsumer<String, String> consumer = consumer()) {
      consumer.subscribe(List.of(Topics.PRICES));

      await()
          .atMost(Duration.ofSeconds(30))
          .untilAsserted(() -> {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
            for (ConsumerRecord<String, String> record : records) {
              PriceChangedEvent priceChanged =
                  objectMapper.readValue(record.value(), PriceChangedEvent.class);
              if (priceChanged.playerId().equals(playerId)) {
                assertThat(priceChanged.lastPriceMinorUnits()).isEqualTo(150L);
                return;
              }
            }
            throw new AssertionError("No PriceChangedEvent for " + playerId + " yet");
          });
    }
  }

  private KafkaProducer<String, Object> producer() {
    Properties props = new Properties();
    props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
    props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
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
