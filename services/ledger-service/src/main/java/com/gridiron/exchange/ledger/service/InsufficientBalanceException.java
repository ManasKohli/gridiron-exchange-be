package com.gridiron.exchange.ledger.service;

/** Thrown when a hold would reserve more than an account's current available balance. */
public class InsufficientBalanceException extends RuntimeException {

  public InsufficientBalanceException(String message) {
    super(message);
  }
}
