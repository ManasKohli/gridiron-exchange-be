package com.gridiron.exchange.account.service;

import java.util.UUID;

/** Thrown when a user id doesn't exist. */
public class UserNotFoundException extends RuntimeException {

  public UserNotFoundException(UUID userId) {
    super("User " + userId + " not found");
  }
}
