package com.gridiron.exchange.order.model;

/**
 * Terminal outcome of order intake. There is no in-between state: a row is only written once the
 * ledger-service hold decision is known, so it lands as one of these two from the start.
 */
public enum OrderStatus {
  ACCEPTED,
  REJECTED
}
