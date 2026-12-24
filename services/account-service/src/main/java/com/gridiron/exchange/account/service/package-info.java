/**
 * Business logic for account-service: registering users, creating groups (leagues), and
 * inviting/accepting members into them. Orchestrates {@code repository} calls; nothing outside this
 * package touches a repository directly (CLAUDE.md layering rule).
 */
package com.gridiron.exchange.account.service;
