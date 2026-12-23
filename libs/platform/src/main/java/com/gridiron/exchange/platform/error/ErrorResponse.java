package com.gridiron.exchange.platform.error;

import java.time.Instant;

/**
 * Shared REST error body shape so every service returns the same error format. This is plumbing,
 * not business logic — services decide which status/code applies, this just fixes the shape.
 */
public record ErrorResponse(
    Instant timestamp, int status, String code, String message, String path) {
  public static ErrorResponse of(int status, String code, String message, String path) {
    return new ErrorResponse(Instant.now(), status, code, message, path);
  }
}
