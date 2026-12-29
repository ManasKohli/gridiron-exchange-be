package com.gridiron.exchange.portfolio.testsupport;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.kafka.KafkaContainer;

/**
 * Shared real Postgres + Kafka containers for integration tests, started once per JVM (the
 * Testcontainers "singleton container" pattern) and left running — Testcontainers' Ryuk reaper
 * cleans them up when the test JVM exits. A Redis container is added when the leaderboard layer
 * lands.
 */
public abstract class AbstractIntegrationTest {

  protected static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("portfolio")
          .withUsername("portfolio")
          .withPassword("portfolio");

  protected static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:3.8.0");

  static {
    POSTGRES.start();
    KAFKA.start();
  }

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
  }
}
