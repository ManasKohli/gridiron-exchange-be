package com.gridiron.exchange.ledger.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Enables the {@code @Scheduled} poll in {@code OutboxRelayImpl}. */
@Configuration
@EnableScheduling
public class SchedulingConfig {}
