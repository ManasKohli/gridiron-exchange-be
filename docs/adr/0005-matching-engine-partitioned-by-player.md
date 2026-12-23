# 5. Matching engine partitioned by player

## Status

Accepted

## Context

Order matching for a single player's stock must be strictly ordered (price-time priority) and free of
races — two orders for the same player can never be matched concurrently against inconsistent views of
that player's book. But different players' order books are fully independent of each other, and game
day can produce very uneven load (a touchdown spikes trading on one player while others are quiet).

## Decision

The `orders` and `trades` Kafka topics are keyed by `playerId`. matching-engine holds one in-memory
order book per player and relies on Kafka's per-partition ordering guarantee so that exactly one
consumer instance ever owns a given player's partition at a time — one writer per order book, by
construction, with no additional locking. State is rebuilt by replaying `orders` from a periodic
snapshot plus whatever has arrived since.

## Consequences

- No distributed lock or coordination service is needed for correctness within a player's book.
- Hot players (large partitions) can create consumer lag under a game-day spike — this is the
  motivation for the k6 "touchdown spike" load test and KEDA autoscaling on consumer lag (see
  `docs/architecture.md` section 5). Partition count is a capacity-planning knob, not a correctness
  one.
- Rebuilding state from a replay means matching-engine must be able to replay quickly enough after a
  restart; periodic snapshots bound replay time. This is a deliberate simplification over a
  dedicated event store for the scope of this project.
