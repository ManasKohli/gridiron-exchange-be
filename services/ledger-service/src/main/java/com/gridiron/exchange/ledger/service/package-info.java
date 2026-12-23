/**
 * Business logic — placing holds, settling trades, paying dividends as append-only ledger entries.
 * Orchestrates {@code repository} and {@code messaging} calls; this is where ledger-service's
 * single-writer-of-money rule (docs/adr/0004) is actually enforced.
 */
package com.gridiron.exchange.ledger.service;
