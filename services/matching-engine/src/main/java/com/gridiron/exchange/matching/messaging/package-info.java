/**
 * Kafka I/O: consumes {@code orders}, publishes {@code trades}. matching-engine has no database, so
 * there is no outbox here — unlike every other service in this repo, a trade is published straight
 * off the Kafka listener thread once the in-memory book has decided it happened.
 */
package com.gridiron.exchange.matching.messaging;
