package com.gridiron.exchange.account.controller;

import jakarta.validation.constraints.NotBlank;

/** Body of {@code POST /users/{ownerId}/groups}. */
public record CreateGroupRequest(@NotBlank String name) {}
