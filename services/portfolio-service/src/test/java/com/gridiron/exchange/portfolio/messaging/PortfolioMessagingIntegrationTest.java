package com.gridiron.exchange.portfolio.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.BalanceChangedEvent;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.PriceChangedEvent;
import com.gridiron.exchange.contracts.event.SharePositionChangedEvent;
import com.gridiron.exchange.portfolio.service.PortfolioService;
import com.gridiron.exchange.portfolio.service.PortfolioSummary;
import com.gridiron.exchange.portfolio.testsupport.AbstractIntegrationTest;
import java.time.Duration;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.support.serializer.JsonSerializer;

/**
 * Drives the real app over Kafka: publishes a {@code BalanceChangedEvent} and a {@code
 * SharePositionChangedEvent} on {@code balances} (both with real type headers, exercising {@link
 * BalancesConsumer}'s class-level dispatch) and a {@code PriceChangedEvent} on {@code prices}, then
 * asserts the resulting {@link PortfolioSummary} reflects all three.
 */
@SpringBootTest
class PortfolioMessagingIntegrationTest extends AbstractIntegrationTest {

  @Autowired private PortfolioService portfolioService;

  @Test
  void balancesAndPricesEventsUpdateThePortfolioSummary() throws Exception {
    String accountId = "acct-" + UUID.randomUUID();
    String playerId = "player-" + UUID.randomUUID();

    try (KafkaProducer<String, Object> producer = producer()) {
      producer
          .send(
              new ProducerRecord<>(
                  Topics.BALANCES,
                  accountId,
                  new BalanceChangedEvent(
                      envelope("BalanceChanged"), accountId, "TRADE_SETTLEMENT", -1_000L, 2_000L)))
          .get();
      producer
          .send(
              new ProducerRecord<>(
                  Topics.BALANCES,
                  accountId,
                  new SharePositionChangedEvent(
                      envelope("SharePositionChanged"), accountId, playerId, 10L, 10L)))
          .get();
      producer
          .send(
              new ProducerRecord<>(
                  Topics.PRICES,
                  playerId,
                  new PriceChangedEvent(envelope("PriceChanged"), playerId, 50L)))
          .get();
    }

    await()
        .atMost(Duration.ofSeconds(30))
        .untilAsserted(() -> {
          PortfolioSummary summary = portfolioService.getPortfolioSummary(accountId);
          assertThat(summary.cashBalanceMinorUnits()).isEqualTo(2_000L);
          assertThat(summary.holdingsValueMinorUnits()).isEqualTo(500L);
          assertThat(summary.totalValueMinorUnits()).isEqualTo(2_500L);
        });
  }

  private EventEnvelope envelope(String type) {
    return new EventEnvelope(UUID.randomUUID().toString(), type, 1, Instant.now());
  }

  private KafkaProducer<String, Object> producer() {
    Properties props = new Properties();
    props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
    props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
    return new KafkaProducer<>(props);
  }
}
