package com.gridiron.exchange.account.controller;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** Body of {@code POST /invites/{token}/accept}. */
public record AcceptInviteRequest(@NotNull UUID userId) {}
