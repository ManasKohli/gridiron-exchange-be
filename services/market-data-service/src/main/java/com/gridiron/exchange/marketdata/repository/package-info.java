/**
 * Redis access only, no business logic — the same role a JPA repository plays in every other
 * service, except the store here is Redis, not Postgres (market-data-service has no database).
 */
package com.gridiron.exchange.marketdata.repository;
