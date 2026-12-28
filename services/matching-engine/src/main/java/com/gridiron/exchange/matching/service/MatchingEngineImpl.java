package com.gridiron.exchange.matching.service;

import com.gridiron.exchange.matching.model.Order;
import com.gridiron.exchange.matching.model.Trade;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Holds one {@link OrderBook} per player. Kafka partitioning by playerId (docs/adr/0005) is what
 * guarantees a single book is never touched by two threads at once, not anything in this class —
 * {@link ConcurrentHashMap} here just protects the map of books itself, e.g. two different players'
 * first orders arriving on different consumer threads.
 */
@Service
public class MatchingEngineImpl implements MatchingEngine {

  private final Map<String, OrderBook> booksByPlayerId = new ConcurrentHashMap<>();

  @Override
  public List<Trade> submit(Order order) {
    OrderBook book = booksByPlayerId.computeIfAbsent(order.getPlayerId(), id -> new OrderBook());
    return book.submit(order);
  }
}
