# 4. ledger-service is the single writer of money

## Status

Accepted

## Context

Cash balances, share positions, holds, and dividends all touch "money." If more than one service can
write balance changes, reconciling double-counted or lost money after a bug becomes close to
impossible — there's no single place to audit.

## Decision

ledger-service is the only service that ever writes a balance-affecting row. It is implemented as an
append-only, double-entry ledger (every change is a new row referencing what it debits/credits, never
an in-place update of a balance column). order-service calls it synchronously to place holds;
matching-engine's trades and stats-ingestion-service's weekly points reach it asynchronously via
Kafka, and it settles them exactly once (dedup by `tradeId` / event id).

## Consequences

- Any money bug has exactly one service's code and one table's history to audit.
- order-service cannot "fix up" a balance directly under any circumstance, including error handling —
  it always goes through ledger-service's API or its event contracts.
- Append-only means balances are a derived aggregate (sum of ledger rows for an account), not a mutable
  column — slightly more read cost, but no in-place update ever loses history.
- This is the one service where correctness matters more than latency; it's acceptable for
  ledger-service to be the strictest, best-tested module in the repo.
