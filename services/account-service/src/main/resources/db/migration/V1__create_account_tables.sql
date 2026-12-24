-- account-service owns users, groups/leagues, and group invites (CLAUDE.md). Auth itself (Cognito,
-- JWT validation) is api-gateway's job; a user row here is a profile keyed by the Cognito subject.

create table users (
    id                 uuid primary key,
    cognito_subject_id varchar(128) not null,
    email              varchar(254) not null,
    display_name       varchar(64)  not null,
    created_at         timestamptz  not null default now()
);

create unique index ux_users_cognito_subject_id on users (cognito_subject_id);
create unique index ux_users_email on users (email);

create table groups (
    id         uuid primary key,
    name       varchar(64) not null,
    owner_id   uuid        not null references users (id),
    created_at timestamptz not null default now()
);

create table group_memberships (
    id        uuid primary key,
    group_id  uuid        not null references groups (id),
    user_id   uuid        not null references users (id),
    role      varchar(16) not null,
    joined_at timestamptz not null default now()
);

-- A user can only belong to a group once; this is also what makes accepting an invite idempotent.
create unique index ux_group_memberships_group_user on group_memberships (group_id, user_id);
create index ix_group_memberships_user on group_memberships (user_id);

create table invites (
    id                  uuid primary key,
    group_id            uuid         not null references groups (id),
    invited_email       varchar(254) not null,
    invited_by_user_id  uuid         not null references users (id),
    token               varchar(64)  not null,
    status              varchar(16)  not null,
    created_at          timestamptz  not null default now(),
    resolved_at         timestamptz
);

create unique index ux_invites_token on invites (token);
create index ix_invites_group_status on invites (group_id, status);
