# Architecture

## 1. Why the architecture looks like this

This project is an architecture and DevOps showcase: every structural decision below exists because a
concrete product requirement forces it.

| Requirement | What it calls for |
| --- | --- |
| Buy and sell orders must match fairly | An order matching engine, one writer per player's order book, partitioned by player |
| Money must never be lost or double-counted | An event-sourced, append-only ledger; the Ledger is the only service that writes money |
| Fast writes, many different views | CQRS: the write side matches orders; read models serve portfolios, charts, leaderboards |
| Prices update live for everyone | WebSocket streaming of price changes |
| A retried request must not buy twice | Idempotency keys and exactly-once handling (dedupe by id) |
| Touchdowns cause sudden trading bursts | Kafka queues, autoscaling on consumer lag, load testing of game-day spikes |
| Weekly payouts from real stats | A scheduled ingestion service that is the only caller of the Sleeper API |

## 2. Services

```mermaid
graph LR
    Browser["React app<br/>(separate repo)"]
    GW[api-gateway]
    ACC[account-service]
    ORD[order-service]
    LED[ledger-service]
    ME[matching-engine]
    MD[market-data-service]
    PF[portfolio-service]
    STATS[stats-ingestion-service]

    Browser -->|REST / WebSocket| GW
    GW --> ACC
    GW --> ORD
    GW -.->|WS passthrough| MD

    ORD -->|REST hold| LED
    ORD -->|orders topic| ME
    ME -->|trades topic| LED
    ME -->|trades topic| MD
    ME -->|trades topic| PF
    LED -->|balances topic| PF
    MD -->|prices topic| PF
    STATS -->|weekly-points topic| LED

    subgraph Kafka
      T_orders[(orders)]
      T_trades[(trades)]
      T_balances[(balances)]
      T_prices[(prices)]
      T_wp[(weekly-points)]
    end

    Sleeper[(Sleeper API)] --> STATS
```

Each service owns its own database — no service reads another service's tables.

| Service | Owns | Store | Talks via |
| --- | --- | --- | --- |
| api-gateway | Routing, JWT validation (Cognito), rate limits, WebSocket passthrough | None | Spring Cloud Gateway in front of everything |
| account-service | Users, groups and leagues, invites | Postgres | REST |
| order-service | Order intake, validation, idempotency keys | Postgres + transactional outbox | REST in; calls ledger-service synchronously to place a hold; publishes `orders` |
| ledger-service | Cash, share positions, holds, dividends. The ONLY writer of money | Postgres, append-only double-entry ledger + outbox | REST for holds; consumes `trades` and `weekly-points`; publishes `balances` |
| matching-engine | One in-memory order book per player | Kafka (rebuilds state by replaying `orders`, plus periodic snapshots) | Consumes `orders`; publishes `trades` |
| market-data-service | Last price, candles, live price stream | Redis | Consumes `trades`; publishes `prices`; WebSocket (STOMP or raw) to browsers |
| portfolio-service | Read models: holdings value, rankings, leaderboards; reads fair value from Snowflake output | Postgres + Redis sorted sets | Consumes `trades`, `balances`, `prices` |
| stats-ingestion-service | The only caller of the Sleeper API; weekly fantasy points | Postgres | Scheduled job; publishes `weekly-points` |

### Buy-order flow

```mermaid
sequenceDiagram
    participant B as Browser
    participant GW as api-gateway
    participant O as order-service
    participant L as ledger-service
    participant K as Kafka (orders)
    participant M as matching-engine
    participant T as Kafka (trades)
    participant MD as market-data-service
    participant PF as portfolio-service

    B->>GW: POST /orders (Idempotency-Key)
    GW->>O: forward request
    O->>L: hold cash/shares
    L-->>O: hold placed
    O->>O: save order + outbox row (1 tx)
    O->>K: outbox relay publishes order (key: playerId)
    K->>M: consume order
    M->>M: match against that player's book
    M->>T: publish trade (key: playerId)
    T->>L: consume trade, settle (dedupe tradeId)
    L->>L: hold -> position, outbox balances event
    T->>MD: consume trade, update last price
    T->>PF: consume trade, update holdings
    MD-->>B: stream new price over WebSocket
```

### Kafka topics

`orders`, `trades`, `balances`, `prices`, `weekly-points`.

- Keyed by `playerId` where per-player ordering matters (`orders`, `trades`, `prices`).
- Every event carries `eventId`, `type`, a schema `version`, and `timestamp`.
- Consumers are idempotent (dedupe by event id).
- Dead-letter topics catch poison messages.

### Rules that apply everywhere

- Money is stored as integer minor units (`long`), never floating point.
- Transactional outbox for every service that writes to Postgres and publishes to Kafka.
- Every consumer deduplicates by event id.
- Event schemas live in `libs/event-contracts` as versioned Java records (JSON on the wire). A schema
  registry with Avro is a later upgrade — the module is structured to leave room for it.
- No shared "common" module full of business logic. Shared code is limited to event contracts and thin
  platform helpers (tracing, error format).

## 3. Inside each service: controller / service / repository / model

For example `order-service`:

```
com.gridiron.exchange.order
  controller/       # REST controllers, request/response DTOs, exception handlers
  service/          # business logic — orchestrates repository and messaging calls
  repository/       # Spring Data JPA repositories, data access only
  model/            # JPA entities and shared DTOs/value objects
  messaging/         # Kafka producers/consumers, outbox relay, HTTP clients to other services
  config/
```

Enforced with ArchUnit: `controller` depends only on `service`; `service` depends on `repository`,
`messaging` and `model`; `repository` depends only on `model`; nothing depends on `controller` except
`config`. `matching-engine`'s core is plain Java (no JPA), wrapped by Spring Boot only for wiring and
Kafka — it uses the same `service`/`model` split without a `repository` layer.

## 4. Analytics in Snowflake

Snowflake is the analytics layer, fed from Kafka and kept off the trading path, so a slow query never
blocks a trade. It also powers one feature back in the app.

- **Ingest**: Snowflake Connector for Kafka (Snowpipe Streaming) streams `orders`, `trades`, `balances`
  and `weekly-points` into raw tables.
- **Model**: Dynamic Tables build price history, price versus real fantasy points, user P&L, and group
  standings over time.
- **Show**: a Streamlit in Snowflake dashboard answering "does the market price players correctly?" and
  "who trades on news first?"
- **Feed back**: a nightly Snowpark job computes a fair value per player from points and projections.
  `portfolio-service` reads it and exposes it so the app can show it next to the market price.
- **Cost**: trial account, one X-Small warehouse with auto-suspend at 60 seconds; data loaded from a
  local Kafka run.

All Snowflake code lives in `analytics/snowflake/`, as versioned SQL and Python files.

## 5. Deployment on AWS

Nothing stays deployed except the React app (S3 + CloudFront, in the other repo). Day to day, everything
runs locally on Docker Compose, then kind. For a demo, Terraform builds the AWS environment from the
same Helm charts, a walkthrough is recorded, and Terraform destroys it the same day.

| Layer | Local | AWS |
| --- | --- | --- |
| Ingress | Gateway on localhost | ALB via AWS Load Balancer Controller |
| Compute | Docker Compose, then kind | EKS with a small Spot node group |
| Postgres | Container | RDS Postgres, one small instance, a database per service |
| Redis | Container | In-cluster Redis (ElastiCache as an optional upgrade) |
| Kafka | Container in KRaft mode | Strimzi in EKS (MSK bills hourly, one-off demo only) |
| Auth | Cognito dev user pool | Cognito user pool |
| Images and secrets | Local builds, `.env` | ECR, Secrets Manager via External Secrets Operator |
| Observability | Grafana LGTM container | OpenTelemetry to Grafana, Prometheus and Loki in the cluster |

- CI/CD: GitHub Actions builds and tests each service (Testcontainers), builds images (Jib or
  Buildpacks), pushes to ECR; Argo CD syncs Helm charts to EKS.
- Game-day test: a k6 "touchdown spike" scenario floods one player's order book; KEDA scales consumers
  on Kafka lag.
- Cost traps: EKS control plane, NAT gateways and load balancers bill hourly even when idle. Use public
  subnets for nodes, no NAT gateway, and always `terraform destroy` after a demo. Terraform state in S3.
- Demo runbook: `terraform apply` brings up VPC, EKS, RDS, ECR, and Argo CD deploys everything; run the
  k6 spike and record the walkthrough; `terraform destroy` the same day.

See `docs/adr/` for the rationale behind each of these decisions, and the root `README.md` for the
phased build-order roadmap.
