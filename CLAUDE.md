# CLAUDE.md

Guide for Claude Code sessions working in this repository. Read this before making changes.

## What this is

Gridiron Exchange (working name): a stock market where every NFL player is a stock. Users get fake
money, buy and sell player shares on a real order book (not a pricing formula), collect dividends
based on real fantasy points after each NFL week, watch prices move live on game day, and compete on
leaderboards. This is a portfolio project whose point is the **architecture and DevOps**, not feature
breadth — every structural decision below exists because a specific requirement forces it (see
`docs/architecture.md` section 2 for the full mapping).

**This repo is backend only.** The React frontend lives in a separate repository and is built against
the REST/OpenAPI and WebSocket contracts this repo exposes. Never add frontend code here.

## Services

Eight Spring Boot modules talking through Kafka. Database per service — never read another service's
tables directly.

| Service | Owns | Store | Talks via |
| --- | --- | --- | --- |
| api-gateway | Routing, JWT validation (Cognito), rate limits, WebSocket passthrough | None | Spring Cloud Gateway |
| account-service | Users, groups/leagues, invites | Postgres | REST |
| order-service | Order intake, validation, idempotency keys | Postgres + outbox | REST in; calls ledger-service to hold funds; publishes `orders` |
| ledger-service | Cash, positions, holds, dividends — **the only writer of money** | Postgres append-only ledger + outbox | REST for holds; consumes `trades`, `weekly-points`; publishes `balances` |
| matching-engine | One in-memory order book per player | Kafka (rebuilds by replaying `orders` + snapshots) | Consumes `orders`; publishes `trades` |
| market-data-service | Last price, candles, live price stream | Redis | Consumes `trades`; publishes `prices`; WebSocket to browsers |
| portfolio-service | Read models: holdings value, rankings, leaderboards, fair value from Snowflake | Postgres + Redis sorted sets | Consumes `trades`, `balances`, `prices` |
| stats-ingestion-service | The only caller of the Sleeper API | Postgres | Scheduled job; publishes `weekly-points` |

## Order flow (buy order, end to end)

1. Browser sends the order with an `Idempotency-Key` header — a retry must never buy twice.
2. order-service calls ledger-service to place a hold on cash (or shares, for a sell). No hold, no order.
3. order-service saves the order + an outbox row in one DB transaction; the outbox relay publishes to
   `orders`, keyed by `playerId`.
4. matching-engine owns that player's partition (one writer per order book), matches, publishes
   `trades`, keyed by `playerId`.
5. ledger-service settles each trade exactly once (dedup by `tradeId`), turns holds into positions,
   publishes `balances` via its own outbox.
6. market-data-service and portfolio-service update their read models; new prices stream to every
   connected browser over WebSocket.
7. After each NFL week, stats-ingestion-service publishes `weekly-points`; ledger-service pays
   dividends as ledger entries.

See `docs/architecture.md` for the Mermaid sequence diagram.

## Kafka topics

`orders`, `trades`, `balances`, `prices`, `weekly-points`.

- Key by `playerId` where per-player ordering matters: `orders`, `trades`, `prices`.
- Every event carries an `eventId`, a `type`, a schema `version`, and a `timestamp`.
- Consumers must be idempotent — dedupe by `eventId` (or the domain id, e.g. `tradeId`).
- Poison messages go to a dead-letter topic, not back into the main topic.

## Rules that apply everywhere

- **Money is a `long` in integer minor units.** Never `double`/`float`/`BigDecimal` for money on the
  write path.
- **Transactional outbox** for every service that writes Postgres and publishes to Kafka — the DB write
  and the outbox row commit in one transaction; a relay polls the outbox and publishes.
- **Every Kafka consumer is idempotent** — dedupe by event id before applying an event.
- **Database per service.** No service queries another service's schema. Cross-service reads go through
  that service's API or through published events.
- **Ledger-service is the only writer of money.** Every other service that needs a balance change calls
  it or reacts to its `balances` events.
- **Matching-engine is partitioned by player** — exactly one writer per order book, no cross-player
  coordination needed.
- **Layering inside each service** (enforced by ArchUnit — see below).
- **No shared "common" business-logic module.** Shared code is limited to `libs/event-contracts`
  (versioned event records + topic names) and `libs/platform` (thin cross-cutting helpers: error
  format, tracing, outbox relay plumbing). If you're tempted to add domain logic to either, it belongs
  in a service instead.
- **Snowflake stays off the trading path.** Analytics is fed asynchronously from Kafka; a slow Snowflake
  query must never block a trade.

## Repository layout

```
gridiron-exchange-be/
  CLAUDE.md
  README.md
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml          # version catalog — single source of truth for dependency versions
  build-logic/                       # convention plugins (java, java-library, spring-boot-service, testing)
  libs/
    event-contracts/                 # versioned event records, topic name constants
    platform/                        # thin helpers: error format, tracing, outbox relay
  services/
    api-gateway/
    account-service/
    order-service/
    ledger-service/
    matching-engine/
    market-data-service/
    portfolio-service/
    stats-ingestion-service/
  infra/
    docker-compose/                  # local stack: Postgres, Redis, Kafka (KRaft), Grafana LGTM
    helm/                            # one chart per service + umbrella chart (later phase)
    argocd/                          # Argo CD applications (later phase)
    terraform/                       # AWS: VPC, EKS, RDS, ECR, S3+CloudFront, Cognito (later phase)
  analytics/
    snowflake/                       # raw tables, Dynamic Tables, Snowpark job, Streamlit app (later phase)
  load-tests/
    k6/                              # game-day "touchdown spike" scenario (later phase)
  docs/
    architecture.md
    adr/                             # architecture decision records, numbered
  .github/workflows/
```

### Inside a service: controller / service / repository / model

Example for `order-service`, package root `com.gridiron.exchange.order`:

```
controller/       # REST controllers, request/response DTOs, exception handlers
service/          # business logic — interfaces + impl, orchestrates repository/messaging calls
repository/       # Spring Data JPA repositories (data access only, no business logic)
model/            # JPA entities and shared DTOs/value objects
messaging/         # Kafka producers/consumers, outbox relay, HTTP clients to other services
config/           # Spring @Configuration — bean wiring only
```

Rules, enforced with ArchUnit in each service's test suite:

- `controller` depends only on `service` — never calls a `repository` or `messaging` class directly.
- `service` depends on `repository`, `messaging`, and `model`. This is where business logic lives.
- `repository` depends only on `model` — no business logic in a repository.
- `model` depends on nothing else in the service (plain entities/DTOs).
- Nothing depends on `controller` except `config` (e.g. exception-handler wiring).

`matching-engine`'s core matching logic is plain Java with no JPA, wrapped by Spring Boot only for
wiring and Kafka I/O — it keeps an in-memory `model`/`service` split but has no `repository`.

This is the classic layered Spring Boot convention (same spirit as MVC "controller → service →
repository" in most Java tutorials, or Express's route/service/model split) — simpler to navigate than
ports-and-adapters, with `messaging` pulled out as its own package so Kafka consumers/producers and the
outbox relay don't get buried inside `service`.

## Tech stack and pinned versions

Versions live in `gradle/libs.versions.toml` — check there, not here, before assuming a version; this
list exists to explain *why* these were picked.

- Java 25, Gradle 9.9.4 (Kotlin DSL), version catalog + `build-logic/` convention plugins.
- Spring Boot 4.1.4, Spring Cloud 2025.1.6 (Oakwood — the release train compatible with Boot 4.1.x).
- Spring Web / WebFlux (gateway only), Spring Cloud Gateway, Spring for Apache Kafka, Spring Data JPA,
  Flyway, Spring Security OAuth2 Resource Server, Spring Boot Actuator, Micrometer + OpenTelemetry.
- Postgres, Redis, Kafka in KRaft mode (no ZooKeeper).
- JUnit 5, AssertJ, Testcontainers for integration tests, ArchUnit for layering.
- Spotless + Google Java Format for code style, wired into every module's `check` task via the
  `gridiron.java-conventions` convention plugin — run `./gradlew spotlessApply` before committing;
  CI (once added) fails on unformatted code.
- springdoc-openapi — the generated OpenAPI spec per service is the contract the frontend repo builds
  against. Treat breaking changes to a published endpoint as a breaking API change.

## Local ports

Fixed per service so they don't collide when run together via Docker Compose: `api-gateway` 8080,
`account-service` 8081, `order-service` 8082, `ledger-service` 8083, `matching-engine` 8084,
`market-data-service` 8085, `portfolio-service` 8086, `stats-ingestion-service` 8087. Set `server.port`
in each service's `application.yml` accordingly.

## Build and test commands

```
./gradlew build                      # build + test everything (includes spotlessCheck)
./gradlew spotlessApply              # auto-fix formatting
./gradlew :services:order-service:test
./gradlew :services:order-service:bootRun
docker compose -f infra/docker-compose/docker-compose.yml up -d   # local Postgres/Redis/Kafka/Grafana
```

## Coding conventions

- Package root: `com.gridiron.exchange.<service>`, then the controller/service/repository/model/messaging
  layers above.
- New Kafka event types are versioned records in `libs/event-contracts`, never ad hoc DTOs on the wire.
- REST request/response DTOs stay in `controller` (or `model` if also persisted); never return a JPA
  entity straight out of a controller method.
- Prefer constructor injection; no field injection.
- Don't add a shared abstraction until at least two services need the identical behavior — and even
  then, it goes in `libs/platform` only if it's genuinely cross-cutting (not business logic).
- Do not implement business logic into service modules beyond what's needed to make the scaffold build
  and pass one smoke test, unless explicitly asked — this repo is being built up service by service as a
  learning project; check with the user before expanding a service's scope.
