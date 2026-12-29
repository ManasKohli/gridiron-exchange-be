package com.gridiron.exchange.portfolio.testsupport;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * A shared real Postgres container for integration tests, started once per JVM (the Testcontainers
 * "singleton container" pattern) and left running — Testcontainers' Ryuk reaper cleans it up when
 * the test JVM exits. Kafka and Redis containers are added in later commits as those layers land.
 */
public abstract class AbstractIntegrationTest {

  protected static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("portfolio")
          .withUsername("portfolio")
          .withPassword("portfolio");

  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
  }
}
