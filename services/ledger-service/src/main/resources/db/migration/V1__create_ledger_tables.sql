-- Append-only double-entry ledger (ADR-0004): balances are never stored as a mutable column,
-- only ever derived by summing ledger_entries for an account/asset/player.

create table ledger_entries (
    id                 uuid primary key,
    account_id         varchar(64)  not null,
    asset_type         varchar(16)  not null,
    player_id          varchar(64),
    amount_minor_units bigint       not null,
    reason             varchar(32)  not null,
    reference_type     varchar(32)  not null,
    reference_id       varchar(64)  not null,
    created_at         timestamptz  not null default now()
);

-- One row per (reference, account, asset leg) is the dedup key Kafka consumers rely on to be
-- idempotent: re-delivering the same trade/dividend event hits this unique index and fails as a
-- conflict instead of double-counting a balance.
create unique index ux_ledger_entries_reference
    on ledger_entries (reference_type, reference_id, account_id, asset_type);

create index ix_ledger_entries_account
    on ledger_entries (account_id, asset_type, player_id);

create table holds (
    id                 uuid primary key,
    account_id         varchar(64) not null,
    asset_type         varchar(16) not null,
    player_id          varchar(64),
    amount_minor_units bigint      not null check (amount_minor_units > 0),
    status             varchar(16) not null,
    created_at         timestamptz not null default now(),
    resolved_at        timestamptz
);

create index ix_holds_account_status
    on holds (account_id, status);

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
