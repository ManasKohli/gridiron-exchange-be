# 3. Transactional outbox for every Postgres-backed publisher

## Status

Accepted

## Context

order-service, ledger-service, and others must write to Postgres and publish a Kafka event for the
same business action (e.g., "order accepted"). Writing to Postgres and publishing to Kafka as two
separate operations risks the classic dual-write problem: a crash between the two leaves the database
and the event stream inconsistent, and there is no way to tell which happened.

## Decision

Every service that writes to Postgres and publishes to Kafka uses the transactional outbox pattern: the
business row and an outbox row are written in the same database transaction; a separate relay process
polls the outbox table and publishes to Kafka, marking rows as sent (or using CDC later as an upgrade).

## Consequences

- Publishing an event becomes exactly as reliable as the database transaction — no dual-write window.
- Consumers still must dedupe by event id, because the relay can publish the same row more than once
  if it crashes after publishing but before marking the row sent (at-least-once delivery). This is why
  "every consumer is idempotent" is a repo-wide rule in `CLAUDE.md`.
- Adds an outbox table and a relay per publishing service — implemented once in `libs/platform` as a
  thin, reusable mechanism (not business logic), so each service wires it rather than reimplementing it.
- Debezium/CDC-based relay is a reasonable later upgrade over polling; the outbox table shape is
  designed not to preclude it.
