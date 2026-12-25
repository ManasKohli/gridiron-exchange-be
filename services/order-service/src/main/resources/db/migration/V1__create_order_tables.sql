-- order-service owns order intake, validation, and idempotency keys (CLAUDE.md). A row here only
-- exists once the ledger-service hold decision is known: the whole point of persisting both outcomes
-- is that a retried request with the same idempotency key returns this same row instead of placing a
-- second hold.

create table orders (
    id                      uuid primary key,
    account_id              varchar(64) not null,
    player_id               varchar(64) not null,
    side                    varchar(8)  not null,
    quantity_minor_units    bigint      not null check (quantity_minor_units > 0),
    limit_price_minor_units bigint,
    idempotency_key         varchar(64) not null,
    status                  varchar(16) not null,
    hold_id                 varchar(64),
    created_at              timestamptz not null default now()
);

-- Idempotency is scoped per account: the same key from two different accounts is not a collision.
create unique index ux_orders_account_idempotency_key on orders (account_id, idempotency_key);
create index ix_orders_account on orders (account_id, created_at);

create table outbox_messages (
    id           uuid primary key,
    topic        varchar(64) not null,
    message_key  varchar(64) not null,
    payload_json text        not null,
    created_at   timestamptz not null default now(),
    published_at timestamptz
);

create index ix_outbox_unpublished
    on outbox_messages (created_at)
    where published_at is null;
