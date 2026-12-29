create table holdings (
    id uuid primary key,
    account_id varchar(255) not null,
    player_id varchar(255) not null,
    shares_owned bigint not null,
    updated_at timestamptz not null,
    constraint uk_holdings_account_player unique (account_id, player_id)
);

create index idx_holdings_account_id on holdings (account_id);
create index idx_holdings_player_id on holdings (player_id);

create table cash_balances (
    account_id varchar(255) primary key,
    cash_balance_minor_units bigint not null,
    updated_at timestamptz not null
);

create table player_prices (
    player_id varchar(255) primary key,
    price_minor_units bigint not null,
    updated_at timestamptz not null
);
