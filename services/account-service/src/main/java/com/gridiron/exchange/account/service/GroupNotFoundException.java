package com.gridiron.exchange.account.service;

import java.util.UUID;

/** Thrown when a group (league) id doesn't exist. */
public class GroupNotFoundException extends RuntimeException {

  public GroupNotFoundException(UUID groupId) {
    super("Group " + groupId + " not found");
  }
}
