-- Links a hold back to the order it was placed for. matching-engine's TradeExecutedEvent only
-- carries buyOrderId/sellOrderId (not accountId, by design — database-per-service means
-- ledger-service can't read order-service's tables), so settling a trade means looking up the
-- hold that order placed to recover which account to credit/debit.
alter table holds
    add column order_id varchar(64) not null;

create unique index ux_holds_order_id
    on holds (order_id);
