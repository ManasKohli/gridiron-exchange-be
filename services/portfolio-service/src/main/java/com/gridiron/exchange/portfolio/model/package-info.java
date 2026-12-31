/**
 * JPA entities for portfolio-service's read models. Every one of these is derived state — the
 * authoritative figure lives elsewhere (ledger-service for cash/shares, market-data-service for
 * price) — so each row here is always overwritten with the latest known value from an event, never
 * incremented from the previous row. That's what makes applying a redelivered event safe.
 */
package com.gridiron.exchange.portfolio.model;
