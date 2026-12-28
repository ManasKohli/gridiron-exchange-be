/**
 * Plain-Java domain types for the order book — no JPA, no Spring. matching-engine keeps state only
 * in memory (see docs/adr/0005), so there is no {@code repository} layer to go with this one.
 */
package com.gridiron.exchange.matching.model;
