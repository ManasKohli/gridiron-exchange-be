package com.gridiron.exchange.account.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** Body of {@code POST /groups/{groupId}/invites}. */
public record CreateInviteRequest(
    @NotNull UUID invitedByUserId, @NotBlank @Email String invitedEmail) {}
