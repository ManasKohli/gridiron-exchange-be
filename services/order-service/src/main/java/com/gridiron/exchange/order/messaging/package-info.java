/**
 * Calls to other services, Kafka producers, and the outbox relay: {@link
 * com.gridiron.exchange.order.messaging.LedgerClient}'s real HTTP implementation (place/release a
 * hold against ledger-service), and {@link com.gridiron.exchange.order.messaging.OutboxRelayImpl},
 * which publishes order-service's outbox rows to the {@code orders} topic for matching-engine.
 * order-service has no {@code @KafkaListener} — it only publishes, never consumes.
 */
package com.gridiron.exchange.order.messaging;
