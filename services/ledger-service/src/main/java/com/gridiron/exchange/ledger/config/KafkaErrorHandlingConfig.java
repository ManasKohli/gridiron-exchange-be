package com.gridiron.exchange.ledger.config;

import java.util.Map;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

/**
 * A poison message (one that keeps throwing, e.g. a hold that was never placed) must not block the
 * partition forever by retrying indefinitely, and must not go back onto the original topic — see
 * the repo-wide Kafka rule in CLAUDE.md. Boot auto-wires the single {@link DefaultErrorHandler}
 * bean below into every {@code @KafkaListener} container: two retries, then the record is published
 * as-is to {@code <topic>.DLT} by {@link DeadLetterPublishingRecoverer}.
 */
@Configuration
public class KafkaErrorHandlingConfig {

  @Bean
  public ProducerFactory<String, Object> deadLetterProducerFactory(
      KafkaProperties kafkaProperties) {
    Map<String, Object> props = kafkaProperties.buildProducerProperties();
    return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), new JsonSerializer<>());
  }

  @Bean
  public KafkaTemplate<String, Object> deadLetterKafkaTemplate(
      ProducerFactory<String, Object> deadLetterProducerFactory) {
    return new KafkaTemplate<>(deadLetterProducerFactory);
  }

  @Bean
  public DefaultErrorHandler kafkaErrorHandler(
      KafkaTemplate<String, Object> deadLetterKafkaTemplate) {
    DeadLetterPublishingRecoverer recoverer =
        new DeadLetterPublishingRecoverer(deadLetterKafkaTemplate);
    return new DefaultErrorHandler(recoverer, new FixedBackOff(1_000L, 2));
  }
}
