package com.gridiron.exchange.ledger.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The {@link ObjectMapper} used to serialize outbox payloads — needs the JSR-310 module so {@code
 * Instant} fields on event records (e.g. {@code EventEnvelope.timestamp}) serialize.
 */
@Configuration
public class JacksonConfig {

  @Bean
  public ObjectMapper objectMapper() {
    return new ObjectMapper().registerModule(new JavaTimeModule());
  }
}
