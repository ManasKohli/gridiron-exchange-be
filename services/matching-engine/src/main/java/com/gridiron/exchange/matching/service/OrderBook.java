package com.gridiron.exchange.matching.service;

import com.gridiron.exchange.matching.model.Order;
import com.gridiron.exchange.matching.model.OrderSide;
import com.gridiron.exchange.matching.model.Trade;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

/**
 * One player's order book: price-time priority, exactly one writer by construction because the
 * {@code orders} topic is partitioned by playerId (docs/adr/0005). Not thread-safe on purpose —
 * nothing in this repo calls it concurrently for the same player.
 *
 * <p>A resting order always fills at its own price; an incoming order always takes the resting
 * side's price. Quantity left over on an incoming market order is dropped rather than rested — this
 * repo has no concept of a standing market order, which is the one deliberate simplification here
 * versus a production matching engine.
 */
public final class OrderBook {

  private final NavigableMap<Long, Deque<Order>> bids = new TreeMap<>(Comparator.reverseOrder());
  private final NavigableMap<Long, Deque<Order>> asks = new TreeMap<>();
  private final Set<String> processedOrderIds = new HashSet<>();
  private long nextSequence = 0;

  /**
   * Applies one incoming order and returns every trade it produced, in execution order. A
   * redelivery of an order id already seen by this book is a safe no-op — see CLAUDE.md's "every
   * Kafka consumer is idempotent" rule.
   */
  public List<Trade> submit(Order incoming) {
    if (!processedOrderIds.add(incoming.getId())) {
      return List.of();
    }

    NavigableMap<Long, Deque<Order>> restingBook =
        incoming.getSide() == OrderSide.BUY ? asks : bids;
    List<Trade> trades = new ArrayList<>();

    while (!incoming.isFilled() && !restingBook.isEmpty()) {
      Map.Entry<Long, Deque<Order>> bestLevel = restingBook.firstEntry();
      long restingPrice = bestLevel.getKey();
      if (!crosses(incoming, restingPrice)) {
        break;
      }

      Deque<Order> ordersAtLevel = bestLevel.getValue();
      Order resting = ordersAtLevel.peekFirst();
      long quantity =
          Math.min(
              incoming.getRemainingQuantityMinorUnits(), resting.getRemainingQuantityMinorUnits());

      incoming.fill(quantity);
      resting.fill(quantity);
      trades.add(toTrade(incoming, resting, quantity, restingPrice));

      if (resting.isFilled()) {
        ordersAtLevel.pollFirst();
        if (ordersAtLevel.isEmpty()) {
          restingBook.remove(restingPrice);
        }
      }
    }

    if (!incoming.isFilled() && !incoming.isMarketOrder()) {
      rest(incoming);
    }

    return trades;
  }

  private boolean crosses(Order incoming, long restingPrice) {
    if (incoming.isMarketOrder()) {
      return true;
    }
    long limitPrice = incoming.getLimitPriceMinorUnits();
    return incoming.getSide() == OrderSide.BUY
        ? limitPrice >= restingPrice
        : limitPrice <= restingPrice;
  }

  private void rest(Order order) {
    order.assignSequence(nextSequence++);
    NavigableMap<Long, Deque<Order>> book = order.getSide() == OrderSide.BUY ? bids : asks;
    book.computeIfAbsent(order.getLimitPriceMinorUnits(), price -> new ArrayDeque<>())
        .addLast(order);
  }

  private Trade toTrade(Order incoming, Order resting, long quantity, long priceMinorUnits) {
    String buyOrderId = incoming.getSide() == OrderSide.BUY ? incoming.getId() : resting.getId();
    String sellOrderId = incoming.getSide() == OrderSide.BUY ? resting.getId() : incoming.getId();
    return new Trade(incoming.getPlayerId(), buyOrderId, sellOrderId, quantity, priceMinorUnits);
  }
}
