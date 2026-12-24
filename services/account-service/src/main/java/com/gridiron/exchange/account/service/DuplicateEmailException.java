package com.gridiron.exchange.account.service;

/** Thrown when registering a user whose email is already taken by a different Cognito subject. */
public class DuplicateEmailException extends RuntimeException {

  public DuplicateEmailException(String email) {
    super("Email " + email + " is already registered");
  }
}
