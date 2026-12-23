# 2. Database per service

## Status

Accepted

## Context

Seven services each have distinct data: accounts, orders, ledger entries, order books, prices,
portfolios, and weekly stats. A shared database is the easy path early on, but it quietly couples
services' schemas and lets one service's migration break another's queries.

## Decision

Each service owns its own Postgres database (or Redis keyspace, for market-data-service). No service
is ever given credentials to another service's database. Cross-service reads go through that service's
API, or through the Kafka events it already publishes.

## Consequences

- Services can change their schema freely as long as their API/event contracts don't change.
- Rules out ad hoc SQL joins across service boundaries — read models that need data from multiple
  services (portfolio-service, in particular) are built by consuming Kafka events, not by querying
  other services' tables. This is what motivates CQRS read models in portfolio-service and
  market-data-service.
- Local dev needs one Postgres instance per service (or one Postgres container with a database per
  service) — see `infra/docker-compose/`.
- Trade-off: more operational surface (more databases, more migrations to track) for the benefit of
  real service isolation. Acceptable given the project's explicit goal of demonstrating this pattern.
