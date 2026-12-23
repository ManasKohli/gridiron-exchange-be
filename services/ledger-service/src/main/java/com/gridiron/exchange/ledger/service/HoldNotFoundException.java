package com.gridiron.exchange.ledger.service;

import java.util.UUID;

/** Thrown when a hold id doesn't exist — e.g. releasing a hold that was never placed. */
public class HoldNotFoundException extends RuntimeException {

  public HoldNotFoundException(UUID holdId) {
    super("Hold " + holdId + " not found");
  }
}
