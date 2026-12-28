package com.gridiron.exchange.matching.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.gridiron.exchange.matching.model.Order;
import com.gridiron.exchange.matching.model.OrderSide;
import com.gridiron.exchange.matching.model.Trade;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderBookTest {

  private static final String PLAYER = "player-1";

  private OrderBook book;

  @BeforeEach
  void setUp() {
    book = new OrderBook();
  }

  @Test
  void aNonCrossingLimitOrderJustRests() {
    List<Trade> trades = book.submit(order("bid-1", OrderSide.BUY, 10, 100L));

    assertThat(trades).isEmpty();
  }

  @Test
  void aCrossingLimitOrderFillsAtTheRestingPrice() {
    book.submit(order("ask-1", OrderSide.SELL, 10, 100L));

    List<Trade> trades = book.submit(order("bid-1", OrderSide.BUY, 10, 105L));

    assertThat(trades).hasSize(1);
    Trade trade = trades.get(0);
    assertThat(trade.priceMinorUnits()).isEqualTo(100L);
    assertThat(trade.quantityMinorUnits()).isEqualTo(10L);
    assertThat(trade.buyOrderId()).isEqualTo("bid-1");
    assertThat(trade.sellOrderId()).isEqualTo("ask-1");
  }

  @Test
  void sameSidePriceLevelFillsInArrivalOrder() {
    book.submit(order("ask-1", OrderSide.SELL, 5, 100L));
    book.submit(order("ask-2", OrderSide.SELL, 5, 100L));

    List<Trade> trades = book.submit(order("bid-1", OrderSide.BUY, 5, 100L));

    assertThat(trades).hasSize(1);
    assertThat(trades.get(0).sellOrderId()).isEqualTo("ask-1");
  }

  @Test
  void aLargerIncomingOrderSweepsMultiplePriceLevels() {
    book.submit(order("ask-1", OrderSide.SELL, 5, 100L));
    book.submit(order("ask-2", OrderSide.SELL, 5, 101L));

    List<Trade> trades = book.submit(order("bid-1", OrderSide.BUY, 10, 101L));

    assertThat(trades).hasSize(2);
    assertThat(trades.get(0).priceMinorUnits()).isEqualTo(100L);
    assertThat(trades.get(1).priceMinorUnits()).isEqualTo(101L);
  }

  @Test
  void aLimitOrderThatOnlyPartiallyFillsRestsForTheRemainder() {
    book.submit(order("ask-1", OrderSide.SELL, 5, 100L));

    List<Trade> trades = book.submit(order("bid-1", OrderSide.BUY, 10, 100L));
    assertThat(trades).hasSize(1);
    assertThat(trades.get(0).quantityMinorUnits()).isEqualTo(5L);

    List<Trade> secondTrades = book.submit(order("ask-2", OrderSide.SELL, 5, 99L));
    assertThat(secondTrades).hasSize(1);
    assertThat(secondTrades.get(0).buyOrderId()).isEqualTo("bid-1");
  }

  @Test
  void aMarketOrderCrossesRegardlessOfRestingPrice() {
    book.submit(order("ask-1", OrderSide.SELL, 10, 100L));

    List<Trade> trades = book.submit(new Order("bid-1", "acct-1", PLAYER, OrderSide.BUY, 10, null));

    assertThat(trades).hasSize(1);
    assertThat(trades.get(0).priceMinorUnits()).isEqualTo(100L);
  }

  @Test
  void aMarketOrderDropsAnyUnfillableRemainderInsteadOfResting() {
    book.submit(order("ask-1", OrderSide.SELL, 5, 100L));

    List<Trade> trades = book.submit(new Order("bid-1", "acct-1", PLAYER, OrderSide.BUY, 10, null));

    assertThat(trades).hasSize(1);
    assertThat(trades.get(0).quantityMinorUnits()).isEqualTo(5L);

    // Nothing rested for the leftover 5 — a fresh opposing order at any price should not match it.
    List<Trade> followUp = book.submit(order("ask-2", OrderSide.SELL, 5, 1L));
    assertThat(followUp).isEmpty();
  }

  @Test
  void resubmittingAnAlreadyProcessedOrderIdIsANoOp() {
    book.submit(order("ask-1", OrderSide.SELL, 10, 100L));
    book.submit(order("bid-1", OrderSide.BUY, 10, 100L));

    List<Trade> trades = book.submit(order("bid-1", OrderSide.BUY, 10, 100L));

    assertThat(trades).isEmpty();
  }

  private Order order(String id, OrderSide side, long quantity, long limitPrice) {
    return new Order(id, "acct-1", PLAYER, side, quantity, limitPrice);
  }
}
