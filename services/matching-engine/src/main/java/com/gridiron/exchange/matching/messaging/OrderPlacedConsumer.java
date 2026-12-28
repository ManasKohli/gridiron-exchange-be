package com.gridiron.exchange.matching.messaging;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.OrderPlacedEvent;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.matching.model.Order;
import com.gridiron.exchange.matching.model.OrderSide;
import com.gridiron.exchange.matching.model.Trade;
import com.gridiron.exchange.matching.service.MatchingEngine;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Consumes {@code orders}, keyed by playerId, and turns every resulting {@link Trade} into a {@code
 * TradeExecutedEvent} on {@code trades}, also keyed by playerId, for ledger-service to settle.
 * Idempotency is enforced inside {@link com.gridiron.exchange.matching.service.OrderBook#submit} —
 * a redelivered order id is a no-op there, so this listener does not need its own dedupe.
 */
@Component
public class OrderPlacedConsumer {

  private final MatchingEngine matchingEngine;
  private final KafkaTemplate<String, TradeExecutedEvent> kafkaTemplate;

  public OrderPlacedConsumer(
      MatchingEngine matchingEngine, KafkaTemplate<String, TradeExecutedEvent> kafkaTemplate) {
    this.matchingEngine = matchingEngine;
    this.kafkaTemplate = kafkaTemplate;
  }

  @KafkaListener(topics = Topics.ORDERS, groupId = "${spring.kafka.consumer.group-id}")
  public void onOrderPlaced(OrderPlacedEvent event) {
    Order order = toDomainOrder(event);
    List<Trade> trades = matchingEngine.submit(order);
    for (Trade trade : trades) {
      kafkaTemplate.send(Topics.TRADES, trade.playerId(), toTradeExecutedEvent(trade));
    }
  }

  private Order toDomainOrder(OrderPlacedEvent event) {
    OrderSide side =
        event.side() == OrderPlacedEvent.OrderSide.BUY ? OrderSide.BUY : OrderSide.SELL;
    return new Order(
        event.orderId(),
        event.accountId(),
        event.playerId(),
        side,
        event.quantityMinorUnits(),
        event.limitPriceMinorUnits());
  }

  private TradeExecutedEvent toTradeExecutedEvent(Trade trade) {
    EventEnvelope envelope =
        new EventEnvelope(UUID.randomUUID().toString(), "TradeExecuted", 1, Instant.now());
    return new TradeExecutedEvent(
        envelope,
        UUID.randomUUID().toString(),
        trade.playerId(),
        trade.buyOrderId(),
        trade.sellOrderId(),
        trade.quantityMinorUnits(),
        trade.priceMinorUnits());
  }
}
