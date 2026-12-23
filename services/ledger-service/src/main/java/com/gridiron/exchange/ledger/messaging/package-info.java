/**
 * Kafka producers/consumers, the transactional outbox relay, and HTTP clients to other services.
 * Consumers call into {@code service} to process incoming events; {@code service} calls back into
 * this package to publish outgoing events via the outbox.
 */
package com.gridiron.exchange.ledger.messaging;
