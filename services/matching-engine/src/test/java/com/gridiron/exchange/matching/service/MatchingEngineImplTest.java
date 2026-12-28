package com.gridiron.exchange.matching.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.gridiron.exchange.matching.model.Order;
import com.gridiron.exchange.matching.model.OrderSide;
import com.gridiron.exchange.matching.model.Trade;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatchingEngineImplTest {

  private final MatchingEngineImpl matchingEngine = new MatchingEngineImpl();

  @Test
  void ordersForDifferentPlayersNeverMatchEachOther() {
    matchingEngine.submit(new Order("ask-1", "acct-1", "player-1", OrderSide.SELL, 10, 100L));

    List<Trade> trades =
        matchingEngine.submit(new Order("bid-1", "acct-2", "player-2", OrderSide.BUY, 10, 100L));

    assertThat(trades).isEmpty();
  }

  @Test
  void crossingOrdersForTheSamePlayerMatch() {
    matchingEngine.submit(new Order("ask-1", "acct-1", "player-1", OrderSide.SELL, 10, 100L));

    List<Trade> trades =
        matchingEngine.submit(new Order("bid-1", "acct-2", "player-1", OrderSide.BUY, 10, 100L));

    assertThat(trades).hasSize(1);
    assertThat(trades.get(0).playerId()).isEqualTo("player-1");
  }
}
