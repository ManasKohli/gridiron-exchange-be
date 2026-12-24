package com.gridiron.exchange.account.controller;

import com.gridiron.exchange.account.model.Invite;
import com.gridiron.exchange.account.model.InviteStatus;
import java.time.Instant;
import java.util.UUID;

public record InviteResponse(
    UUID inviteId,
    UUID groupId,
    String invitedEmail,
    UUID invitedByUserId,
    String token,
    InviteStatus status,
    Instant createdAt) {

  public static InviteResponse from(Invite invite) {
    return new InviteResponse(
        invite.getId(),
        invite.getGroupId(),
        invite.getInvitedEmail(),
        invite.getInvitedByUserId(),
        invite.getToken(),
        invite.getStatus(),
        invite.getCreatedAt());
  }
}
