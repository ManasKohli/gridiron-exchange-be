# Gridiron Exchange

A fantasy-football stock market: every NFL player is a tradable stock. Users get fake money, buy and
sell player shares against a **real order book** (price-time matching, not a pricing formula), earn
dividends from real fantasy points after each NFL week, watch prices move live on game day over
WebSockets, and compete on leaderboards — season-long and weekly, overall and within a group.

> **Status: active work-in-progress.** The repo foundation (docs, build system, shared contracts) is
> in place; services are being built one at a time, in the open, following the roadmap below. See
> [Build-order roadmap](#build-order-roadmap) for exactly what exists today vs. what's next.

## Why this project exists

This is a backend/infrastructure portfolio project — the point is the architecture and the operational
story, not feature count. Every structural decision is a deliberate response to a real distributed-
systems problem, not boilerplate:

| Problem | Solution demonstrated here |
| --- | --- |
| Orders must match fairly, with no double-processing | A real matching engine, order books partitioned per player so there's exactly one writer per book |
| Money must never be lost, duplicated, or silently corrupted | An event-sourced, append-only ledger — one service is the single writer of money, full audit trail |
| High write throughput, many different read shapes | CQRS — a write-optimized order/matching path, separate read models for portfolios, charts, leaderboards |
| State must stream to every connected client in real time | WebSocket price/portfolio streaming from a dedicated market-data service |
| Network retries must not duplicate side effects | Idempotency keys end-to-end, exactly-once event processing via dedupe-by-id |
| Game-day events (a touchdown) cause sudden, uneven load | Kafka-backed async processing, consumer-lag-based autoscaling, k6 load testing of traffic spikes |
| Real-world data feeds must not become a single point of failure for trading | An isolated ingestion service is the only caller of the external (Sleeper) API, decoupled via Kafka |
| Analytics must never be able to slow down or break trading | Snowflake is fed asynchronously off the Kafka backbone, fully outside the trading path |
| Infrastructure cost must stay near zero for a project with no real traffic | Terraform-managed AWS environment that's `apply`'d for a demo and `destroy`'d the same day |

In short: this repo is a working demonstration of event-driven microservices, CQRS, the transactional
outbox pattern, exactly-once consumer semantics, a layered controller/service/repository/model
structure with boundaries enforced by ArchUnit (not just convention), and a local-to-cloud deployment
pipeline (Docker Compose → kind → Terraform/EKS/Argo CD) — built and documented the way a real system
would be, including the ADRs explaining every non-obvious call.

**This repo is backend only.** The React frontend lives in a separate repository and is built strictly
against the REST/OpenAPI and WebSocket contracts this repo exposes — the two are developed
independently, the way they would be on a real team.

## What the product does

- **Join**: sign up, or join a group (e.g. your fantasy league), and start with a fake balance.
- **Browse players**: price, price chart, recent fantasy points, trending news per player.
- **Trade**: place buy/sell orders on a real order book; prices move with actual supply and demand.
- **Collect dividends**: after each NFL week, every share pays a dividend from that player's real
  fantasy points, pulled from the Sleeper API.
- **Watch game day live**: prices and portfolios update in real time over WebSockets.
- **Compete**: leaderboards rank portfolios overall and within each group, season-long and weekly.

## Architecture at a glance

```mermaid
graph LR
    Browser["React app<br/>(separate repo)"] --> GW[api-gateway]
    GW --> ACC[account-service]
    GW --> ORD[order-service]
    GW -.->|WebSocket| MD[market-data-service]
    ORD -->|hold funds| LED[ledger-service]
    ORD -->|orders| ME[matching-engine]
    ME -->|trades| LED
    ME -->|trades| MD
    ME -->|trades| PF[portfolio-service]
    LED -->|balances| PF
    MD -->|prices| PF
    STATS[stats-ingestion-service] -->|weekly-points| LED
    Sleeper[("Sleeper API")] --> STATS
```

Eight Spring Boot services (seven domain services + an API gateway), each owning its own database,
talking only through Kafka or synchronous REST calls to each other's APIs — never another service's
tables. Full diagram, the buy-order sequence diagram, and the "why" behind every piece:
[`docs/architecture.md`](docs/architecture.md). Rationale for each major call: [`docs/adr/`](docs/adr).

### Services

| Service | Owns | Store | Talks via |
| --- | --- | --- | --- |
| `api-gateway` | Routing, JWT validation (Cognito), rate limits, WebSocket passthrough | — | Spring Cloud Gateway |
| `account-service` | Users, groups/leagues, invites | Postgres | REST |
| `order-service` | Order intake, validation, idempotency keys | Postgres + outbox | REST in; calls ledger-service to hold funds; publishes `orders` |
| `ledger-service` | Cash, positions, holds, dividends — **the only writer of money** | Postgres append-only ledger + outbox | REST for holds; consumes `trades`/`weekly-points`; publishes `balances` |
| `matching-engine` | One in-memory order book per player | Kafka replay + snapshots | Consumes `orders`; publishes `trades` |
| `market-data-service` | Last price, candles, live price stream | Redis | Consumes `trades`; publishes `prices`; WebSocket to browsers |
| `portfolio-service` | Read models: holdings value, rankings, leaderboards, fair value | Postgres + Redis sorted sets | Consumes `trades`, `balances`, `prices` |
| `stats-ingestion-service` | The only caller of the Sleeper API | Postgres | Scheduled job; publishes `weekly-points` |

### A buy order, end to end

1. Browser sends the order with an `Idempotency-Key` header — a retried request can never buy twice.
2. `order-service` calls `ledger-service` to hold the cash (or shares, for a sell). No hold, no order.
3. `order-service` saves the order and an outbox row in one DB transaction; an outbox relay publishes
   to `orders`, keyed by `playerId`.
4. `matching-engine` owns that player's partition — exactly one writer per order book — matches it, and
   publishes `trades`, keyed by `playerId`.
5. `ledger-service` settles the trade exactly once (dedup by `tradeId`), turning the hold into a
   position, and publishes `balances`.
6. `market-data-service` and `portfolio-service` update their read models; the new price streams to
   every connected browser over WebSocket.
7. After each NFL week, `stats-ingestion-service` publishes `weekly-points`, and `ledger-service` pays
   dividends as ledger entries.

Full Mermaid sequence diagram: [`docs/architecture.md`](docs/architecture.md).

## Tech stack

- **Language/build**: Java 25, Gradle 9.9.4 (Kotlin DSL), version catalog + `build-logic/` convention
  plugins.
- **Framework**: Spring Boot 4.1.4, Spring Cloud 2025.1.6 (Oakwood).
- **Messaging**: Apache Kafka (KRaft mode) via Spring for Apache Kafka.
- **Persistence**: Postgres + Spring Data JPA + Flyway (database per service), Redis for market data
  and leaderboards.
- **Auth**: Cognito via Spring Security OAuth2 Resource Server.
- **Testing**: JUnit 5, AssertJ, Testcontainers, ArchUnit (layering enforcement).
- **Code style**: Spotless + Google Java Format, enforced on every module's `check` task.
- **API docs**: springdoc-openapi — generated specs are the contract the frontend repo builds against.
- **Analytics**: Snowflake (Snowpipe Streaming, Dynamic Tables, Snowpark, Streamlit) — off the trading
  path, see [ADR 6](docs/adr/0006-snowflake-off-trading-path.md).
- **Infra (later phases)**: Docker Compose → kind locally; Terraform + EKS + Argo CD for bounded AWS
  demos, see [ADR 7](docs/adr/0007-demo-only-aws-terraform.md).

## Repository layout

```
gridiron-exchange-be/
  CLAUDE.md                     # guide for AI coding sessions in this repo
  settings.gradle.kts
  build.gradle.kts
  gradle/libs.versions.toml     # version catalog
  build-logic/                  # convention plugins (java, java-library, spring-boot-service, testing)
  libs/
    event-contracts/            # versioned event records, topic name constants
    platform/                   # thin cross-cutting helpers (error format, tracing, outbox relay)
  services/                     # added one at a time as each is built, see roadmap below
  infra/                        # docker-compose, helm, argocd, terraform (later phases)
  analytics/snowflake/          # Snowflake SQL/Python (later phase)
  load-tests/k6/                # game-day load test (later phase)
  docs/
    architecture.md
    adr/
```

## Running locally

```
./gradlew build                 # build + test everything currently in the repo

# Build the four Phase 1 service jars the Dockerfiles expect, then bring up the stack:
./gradlew :services:account-service:bootJar :services:order-service:bootJar \
          :services:ledger-service:bootJar :services:matching-engine:bootJar
docker compose -f infra/docker-compose/docker-compose.yml up -d --build

./gradlew :services:<name>:bootRun   # or run one service outside Docker against the compose infra
```

`infra/docker-compose/docker-compose.yml` brings up Postgres (one container, one database + role per
service via `init-multiple-dbs.sql`) and a single-node Kafka broker in KRaft mode, then builds and
starts `account-service`, `order-service`, `ledger-service` and `matching-engine` from their own
`Dockerfile`s. Redis and Grafana aren't needed until Phase 2/5 and aren't in the compose file yet.

## Build-order roadmap

Built incrementally, one deployable milestone at a time — each phase ends with something that actually
runs and can be demoed, not a pile of unfinished stubs.

- [x] **Phase 0 — Repo foundation**: `CLAUDE.md`, `docs/architecture.md`, ADRs, Gradle multi-module
      build (version catalog + `build-logic/` convention plugins), `libs/event-contracts`,
      `libs/platform`
- [x] **Phase 1 — Core trading loop, locally**: account-service, order-service, ledger-service,
      matching-engine on Docker Compose with Kafka and Postgres
- [ ] **Phase 2 — Live market**: market-data-service with WebSockets, portfolio-service and
      leaderboards (the React app is built in the other repo against these APIs)
- [ ] **Phase 3 — Real stats**: stats-ingestion-service from Sleeper, weekly dividends
- [ ] **Phase 4 — Snowflake**: Kafka connector, Dynamic Tables, Streamlit dashboard, fair value fed
      back into the app
- [ ] **Phase 5 — AWS**: Terraform, EKS, Argo CD, CI, and the game-day load test

Within Phase 1, services are being added in this order, each introducing one new concept on top of the
last:

1. `account-service` — simplest service: Spring Boot + controller/service/repository/model layout +
   ArchUnit layering checks, REST only, no Kafka yet.
2. `ledger-service` — the transactional outbox pattern and the append-only ledger model.
3. `order-service` — idempotency keys, a synchronous call to another service (ledger holds), and
   publishing to Kafka via the outbox.
4. `matching-engine` — consuming Kafka, in-memory per-player state, publishing trades; the first
   service with a plain-Java (non-Spring) domain core. ✅ done: a price-time-priority order book per
   player, dedup by order id, direct (non-outbox) publish to `trades` since it has no database.

## Design docs

- [`docs/architecture.md`](docs/architecture.md) — full system design: the requirement-to-decision
  mapping, service diagram, buy-order sequence diagram, Snowflake analytics layer, AWS deployment model.
- [`docs/adr/`](docs/adr) — architecture decision records for the calls that aren't obvious from the
  code alone: [monorepo + Gradle multi-module](docs/adr/0001-monorepo-gradle-multi-module.md),
  [database per service](docs/adr/0002-database-per-service.md),
  [transactional outbox](docs/adr/0003-transactional-outbox.md),
  [ledger as the single writer of money](docs/adr/0004-ledger-single-writer-of-money.md),
  [matching engine partitioned by player](docs/adr/0005-matching-engine-partitioned-by-player.md),
  [Snowflake off the trading path](docs/adr/0006-snowflake-off-trading-path.md),
  [demo-only AWS via Terraform apply/destroy](docs/adr/0007-demo-only-aws-terraform.md).
- [`CLAUDE.md`](CLAUDE.md) — the cross-cutting engineering rules every service follows (money as
  `long`, outbox everywhere, idempotent consumers, database per service, layering), written up as a
  standing reference rather than left implicit in code review.

## Demo video

_Placeholder — a recorded walkthrough of the AWS demo (Phase 5) goes here._
