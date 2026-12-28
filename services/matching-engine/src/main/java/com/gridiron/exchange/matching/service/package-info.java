/**
 * The matching logic itself: one {@link com.gridiron.exchange.matching.service.OrderBook} per
 * player, price-time priority, no JPA. This is the plain-Java domain core CLAUDE.md calls out —
 * Spring Boot only wraps it for Kafka wiring, it never appears in a transaction or a repository.
 */
package com.gridiron.exchange.matching.service;
