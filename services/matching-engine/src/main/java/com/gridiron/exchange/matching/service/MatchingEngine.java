package com.gridiron.exchange.matching.service;

import com.gridiron.exchange.matching.model.Order;
import com.gridiron.exchange.matching.model.Trade;
import java.util.List;

public interface MatchingEngine {

  /** Routes {@code order} to its player's book and returns every trade it produced. */
  List<Trade> submit(Order order);
}
