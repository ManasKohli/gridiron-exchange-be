package com.gridiron.exchange.account.service;

/** Thrown when an invite token doesn't match any invite. */
public class InviteNotFoundException extends RuntimeException {

  public InviteNotFoundException(String token) {
    super("Invite with token " + token + " not found");
  }
}
