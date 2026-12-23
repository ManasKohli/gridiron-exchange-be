/**
 * JPA entities and value types backing the append-only ledger (docs/adr/0004). {@link
 * com.gridiron.exchange.ledger.model.LedgerEntry} rows are never updated after insert; {@link
 * com.gridiron.exchange.ledger.model.Hold} and {@link
 * com.gridiron.exchange.ledger.model.OutboxRecord} are the two mutable exceptions (a hold resolves,
 * an outbox row gets marked published).
 */
package com.gridiron.exchange.ledger.model;
