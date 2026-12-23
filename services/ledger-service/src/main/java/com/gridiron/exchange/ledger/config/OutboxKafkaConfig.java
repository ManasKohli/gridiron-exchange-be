package com.gridiron.exchange.ledger.config;

import java.util.Map;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

/**
 * The outbox relay publishes already-serialized JSON strings (the service layer serializes each
 * event once, at write time, into {@code OutboxRecord.payloadJson}) — so it needs a plain
 * String/String producer, not Boot's default {@code KafkaTemplate<Object, Object>} with a JSON
 * value serializer, which would try to serialize an already-serialized string a second time.
 */
@Configuration
public class OutboxKafkaConfig {

  @Bean
  public ProducerFactory<String, String> outboxProducerFactory(KafkaProperties kafkaProperties) {
    Map<String, Object> props = kafkaProperties.buildProducerProperties();
    return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), new StringSerializer());
  }

  @Bean
  public KafkaTemplate<String, String> outboxKafkaTemplate(
      ProducerFactory<String, String> outboxProducerFactory) {
    return new KafkaTemplate<>(outboxProducerFactory);
  }
}
