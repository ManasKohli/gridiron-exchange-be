# 6. Snowflake analytics kept off the trading path

## Status

Accepted

## Context

The project wants rich analytics (price history vs. real fantasy performance, P&L over time, "who
trades on news first") and one feature — a computed fair value — fed back into the live app. Running
these queries against the transactional Postgres databases, or putting the trading path on Snowflake's
critical path, would let a slow analytical query degrade or block live trading.

## Decision

Snowflake is populated asynchronously from the same Kafka topics the services already publish
(`orders`, `trades`, `balances`, `weekly-points`) via Snowpipe Streaming — it is a consumer like any
other, never in the request path of a trade. The one feedback loop into the app (fair value) is a
nightly batch Snowpark job whose output portfolio-service reads on its own schedule, not synchronously
per request.

## Consequences

- A Snowflake outage or slow warehouse never causes a trade to fail or stall.
- Analytics freshness is bounded by Kafka consumer lag and the nightly batch cadence, not real-time —
  acceptable, since nothing in the product requires analytics to be real-time.
- Keeps Snowflake cost contained to a single trial-account, auto-suspending X-Small warehouse, since it
  only needs to run during local demo sessions, not continuously.
