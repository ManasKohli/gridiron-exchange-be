/**
 * Business logic for order-service: placing an order means calling ledger-service for a hold, then
 * persisting the outcome — and, if accepted, an outbox row for matching-engine — in one
 * transaction. Orchestrates {@code repository} and {@code messaging} calls; nothing outside this
 * package touches a repository or the ledger client directly (CLAUDE.md layering rule).
 */
package com.gridiron.exchange.order.service;
