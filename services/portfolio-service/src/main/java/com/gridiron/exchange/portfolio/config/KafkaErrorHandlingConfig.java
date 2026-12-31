package com.gridiron.exchange.portfolio.config;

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
 * Same poison-message handling as every other consumer in this repo: two retries, then the record
 * is published as-is to {@code <topic>.DLT} instead of blocking the account's or player's partition
 * forever. This is the only thing portfolio-service ever publishes to Kafka — it has no outbound
 * events of its own.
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
