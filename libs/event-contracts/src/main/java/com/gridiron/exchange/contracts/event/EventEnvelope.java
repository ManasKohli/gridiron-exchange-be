package com.gridiron.exchange.contracts.event;

import java.time.Instant;

/**
 * Fields every event on every topic carries, regardless of payload. Consumers dedupe by eventId.
 */
public record EventEnvelope(String eventId, String type, int schemaVersion, Instant timestamp) {}
