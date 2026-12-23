package com.gridiron.exchange.contracts.event;

/**
 * Published to {@link com.gridiron.exchange.contracts.Topics#WEEKLY_POINTS} by
 * stats-ingestion-service after pulling real fantasy points from the Sleeper API.
 */
public record WeeklyPointsPublishedEvent(
    EventEnvelope envelope, String playerId, int season, int week, double fantasyPoints) {}
