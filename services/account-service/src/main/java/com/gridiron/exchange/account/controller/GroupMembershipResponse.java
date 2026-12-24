package com.gridiron.exchange.account.controller;

import com.gridiron.exchange.account.model.GroupMembership;
import com.gridiron.exchange.account.model.GroupRole;
import java.time.Instant;
import java.util.UUID;

public record GroupMembershipResponse(UUID groupId, UUID userId, GroupRole role, Instant joinedAt) {

  public static GroupMembershipResponse from(GroupMembership membership) {
    return new GroupMembershipResponse(
        membership.getGroupId(),
        membership.getUserId(),
        membership.getRole(),
        membership.getJoinedAt());
  }
}
