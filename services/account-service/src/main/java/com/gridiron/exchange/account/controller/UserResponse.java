package com.gridiron.exchange.account.controller;

import com.gridiron.exchange.account.model.User;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
    UUID userId, String cognitoSubjectId, String email, String displayName, Instant createdAt) {

  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(),
        user.getCognitoSubjectId(),
        user.getEmail(),
        user.getDisplayName(),
        user.getCreatedAt());
  }
}
