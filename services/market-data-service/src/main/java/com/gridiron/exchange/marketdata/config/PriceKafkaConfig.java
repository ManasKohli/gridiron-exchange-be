package com.gridiron.exchange.marketdata.config;

import com.gridiron.exchange.contracts.event.PriceChangedEvent;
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
 * A dedicated, strongly-typed template for publishing {@code PriceChangedEvent}s — same reason
 * matching-engine has its own {@code TradeKafkaConfig}: a raw {@code KafkaTemplate<String, Object>}
 * would collide with the dead-letter template declared in {@link KafkaErrorHandlingConfig}.
 */
@Configuration
public class PriceKafkaConfig {

  @Bean
  public ProducerFactory<String, PriceChangedEvent> priceProducerFactory(
      KafkaProperties kafkaProperties) {
    Map<String, Object> props = kafkaProperties.buildProducerProperties();
    return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), new JsonSerializer<>());
  }

  @Bean
  public KafkaTemplate<String, PriceChangedEvent> priceKafkaTemplate(
      ProducerFactory<String, PriceChangedEvent> priceProducerFactory) {
    return new KafkaTemplate<>(priceProducerFactory);
  }
}
