package com.gridiron.exchange.account.controller;

import com.gridiron.exchange.account.model.Group;
import java.time.Instant;
import java.util.UUID;

public record GroupResponse(UUID groupId, String name, UUID ownerId, Instant createdAt) {

  public static GroupResponse from(Group group) {
    return new GroupResponse(
        group.getId(), group.getName(), group.getOwnerId(), group.getCreatedAt());
  }
}
