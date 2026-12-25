package com.gridiron.exchange.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.OrderPlacedEvent;
import com.gridiron.exchange.order.messaging.LedgerClient;
import com.gridiron.exchange.order.messaging.LedgerHoldRejectedException;
import com.gridiron.exchange.order.model.AssetType;
import com.gridiron.exchange.order.model.Order;
import com.gridiron.exchange.order.model.OrderSide;
import com.gridiron.exchange.order.model.OutboxRecord;
import com.gridiron.exchange.order.repository.OrderRepository;
import com.gridiron.exchange.order.repository.OutboxRecordRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {

  private final OrderRepository orderRepository;
  private final OutboxRecordRepository outboxRecordRepository;
  private final LedgerClient ledgerClient;
  private final ObjectMapper objectMapper;

  public OrderServiceImpl(
      OrderRepository orderRepository,
      OutboxRecordRepository outboxRecordRepository,
      LedgerClient ledgerClient,
      ObjectMapper objectMapper) {
    this.orderRepository = orderRepository;
    this.outboxRecordRepository = outboxRecordRepository;
    this.ledgerClient = ledgerClient;
    this.objectMapper = objectMapper;
  }

  @Override
  @Transactional
  public Order placeOrder(
      String accountId,
      String playerId,
      OrderSide side,
      long quantityMinorUnits,
      Long limitPriceMinorUnits,
      String idempotencyKey) {
    Optional<Order> existing =
        orderRepository.findByAccountIdAndIdempotencyKey(accountId, idempotencyKey);
    if (existing.isPresent()) {
      return existing.get();
    }

    if (side == OrderSide.BUY && limitPriceMinorUnits == null) {
      throw new IllegalArgumentException(
          "BUY orders must include limitPriceMinorUnits; market orders aren't supported yet");
    }

    UUID orderId = UUID.randomUUID();
    AssetType holdAssetType = side == OrderSide.BUY ? AssetType.CASH : AssetType.SHARE;
    String holdPlayerId = side == OrderSide.BUY ? null : playerId;
    long holdAmountMinorUnits =
        side == OrderSide.BUY ? quantityMinorUnits * limitPriceMinorUnits : quantityMinorUnits;

    try {
      String holdId =
          ledgerClient.placeHold(
              accountId, orderId.toString(), holdAssetType, holdPlayerId, holdAmountMinorUnits);
      Order order =
          Order.accepted(
              orderId,
              accountId,
              playerId,
              side,
              quantityMinorUnits,
              limitPriceMinorUnits,
              idempotencyKey,
              holdId);
      orderRepository.save(order);
      outboxRecordRepository.save(orderPlacedOutboxRecord(order));
      return order;
    } catch (LedgerHoldRejectedException e) {
      Order order =
          Order.rejected(
              orderId,
              accountId,
              playerId,
              side,
              quantityMinorUnits,
              limitPriceMinorUnits,
              idempotencyKey);
      return orderRepository.save(order);
    }
  }

  /**
   * Builds the outbox row carrying {@code OrderPlacedEvent} for matching-engine — written in the
   * same transaction as the {@link Order} row itself (docs/adr/0003), keyed by playerId so
   * matching-engine's per-player partitioning (ADR-0005) sees it in order.
   */
  private OutboxRecord orderPlacedOutboxRecord(Order order) {
    EventEnvelope envelope =
        new EventEnvelope(UUID.randomUUID().toString(), "OrderPlaced", 1, Instant.now());
    OrderPlacedEvent.OrderSide eventSide =
        order.getSide() == OrderSide.BUY
            ? OrderPlacedEvent.OrderSide.BUY
            : OrderPlacedEvent.OrderSide.SELL;
    OrderPlacedEvent event =
        new OrderPlacedEvent(
            envelope,
            order.getId().toString(),
            order.getAccountId(),
            order.getPlayerId(),
            eventSide,
            order.getQuantityMinorUnits(),
            order.getLimitPriceMinorUnits(),
            order.getIdempotencyKey());
    return new OutboxRecord(Topics.ORDERS, order.getPlayerId(), toJson(event));
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to serialize " + value.getClass().getSimpleName(), e);
    }
  }
}
