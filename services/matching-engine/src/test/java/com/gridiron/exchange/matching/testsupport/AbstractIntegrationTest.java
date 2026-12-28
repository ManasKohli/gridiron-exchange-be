package com.gridiron.exchange.matching.testsupport;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.kafka.KafkaContainer;

/**
 * A real Kafka container for integration tests, started once per JVM and left running —
 * Testcontainers' Ryuk reaper cleans it up when the test JVM exits. matching-engine has no
 * database, so unlike the other services' {@code AbstractIntegrationTest} this only needs Kafka.
 */
public abstract class AbstractIntegrationTest {

  protected static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:3.8.0");

  static {
    KAFKA.start();
  }

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
  }
}
