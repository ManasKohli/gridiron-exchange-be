package com.gridiron.exchange.marketdata.testsupport;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Real Redis and Kafka containers for integration tests, started once per JVM and left running —
 * Testcontainers' Ryuk reaper cleans them up when the test JVM exits. There's no official
 * Testcontainers Redis module in the BOM, so this uses a plain {@link GenericContainer}.
 */
public abstract class AbstractIntegrationTest {

  protected static final GenericContainer<?> REDIS =
      new GenericContainer<>(DockerImageName.parse("redis:7-alpine")).withExposedPorts(6379);

  protected static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:3.8.0");

  static {
    REDIS.start();
    KAFKA.start();
  }

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.redis.host", REDIS::getHost);
    registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
  }
}
