package com.gridiron.exchange.platform.error;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ErrorResponseTest {

  @Test
  void ofPopulatesAllFields() {
    ErrorResponse response = ErrorResponse.of(404, "NOT_FOUND", "player not found", "/players/42");

    assertThat(response.status()).isEqualTo(404);
    assertThat(response.code()).isEqualTo("NOT_FOUND");
    assertThat(response.message()).isEqualTo("player not found");
    assertThat(response.path()).isEqualTo("/players/42");
    assertThat(response.timestamp()).isNotNull();
  }
}
