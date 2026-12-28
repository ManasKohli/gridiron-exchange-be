package com.gridiron.exchange.marketdata.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The {@link ObjectMapper} {@link com.gridiron.exchange.marketdata.repository.RedisPriceRepository}
 * uses to (de)serialize {@code PriceSnapshot} — needs the JSR-310 module so the {@code Instant}
 * field serializes.
 */
@Configuration
public class JacksonConfig {

  @Bean
  public ObjectMapper objectMapper() {
    return new ObjectMapper().registerModule(new JavaTimeModule());
  }
}
