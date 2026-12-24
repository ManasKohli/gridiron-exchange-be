package com.gridiron.exchange.account.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Body of {@code POST /users}. */
public record RegisterUserRequest(
    @NotBlank String cognitoSubjectId,
    @NotBlank @Email String email,
    @NotBlank String displayName) {}
