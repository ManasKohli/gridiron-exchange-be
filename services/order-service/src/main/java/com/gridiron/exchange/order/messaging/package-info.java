/**
 * Calls to other services, Kafka producers/consumers, and the outbox relay. For now this only holds
 * {@link com.gridiron.exchange.order.messaging.LedgerClient} — the port the service layer calls to
 * place/release a hold against ledger-service. Its HTTP implementation, the outbox relay, and any
 * Kafka consumers land in a later phase.
 */
package com.gridiron.exchange.order.messaging;
