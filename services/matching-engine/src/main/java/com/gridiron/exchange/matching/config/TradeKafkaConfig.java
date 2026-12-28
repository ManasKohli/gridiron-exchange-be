package com.gridiron.exchange.matching.config;

import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import java.util.Map;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

/**
 * A dedicated, strongly-typed template for publishing {@code TradeExecutedEvent}s — distinct from
 * {@link KafkaErrorHandlingConfig}'s dead-letter template so the two beans don't collide on
 * autowiring (both would otherwise be a raw {@code KafkaTemplate<String, Object>}).
 */
@Configuration
public class TradeKafkaConfig {

  @Bean
  public ProducerFactory<String, TradeExecutedEvent> tradeProducerFactory(
      KafkaProperties kafkaProperties) {
    Map<String, Object> props = kafkaProperties.buildProducerProperties();
    return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), new JsonSerializer<>());
  }

  @Bean
  public KafkaTemplate<String, TradeExecutedEvent> tradeKafkaTemplate(
      ProducerFactory<String, TradeExecutedEvent> tradeProducerFactory) {
    return new KafkaTemplate<>(tradeProducerFactory);
  }
}
