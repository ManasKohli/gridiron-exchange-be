package com.gridiron.exchange.account.service;

import java.util.UUID;

/** Thrown when a user who isn't a member of a group tries to do something only members can do. */
public class NotGroupMemberException extends RuntimeException {

  public NotGroupMemberException(UUID userId, UUID groupId) {
    super("User " + userId + " is not a member of group " + groupId);
  }
}
