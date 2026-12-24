/**
 * JPA entities for account-service: {@link com.gridiron.exchange.account.model.User}, {@link
 * com.gridiron.exchange.account.model.Group} (a league), {@link
 * com.gridiron.exchange.account.model.GroupMembership}, and {@link
 * com.gridiron.exchange.account.model.Invite}. Rows here mutate in place (unlike ledger-service's
 * append-only entries) — a membership and an invite each have a small, well-defined lifecycle.
 */
package com.gridiron.exchange.account.model;
