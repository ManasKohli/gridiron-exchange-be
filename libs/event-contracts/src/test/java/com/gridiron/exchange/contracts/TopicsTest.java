package com.gridiron.exchange.contracts;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TopicsTest {

  @Test
  void definesAllFiveTopics() {
    assertThat(Topics.ORDERS).isEqualTo("orders");
    assertThat(Topics.TRADES).isEqualTo("trades");
    assertThat(Topics.BALANCES).isEqualTo("balances");
    assertThat(Topics.PRICES).isEqualTo("prices");
    assertThat(Topics.WEEKLY_POINTS).isEqualTo("weekly-points");
  }
}
