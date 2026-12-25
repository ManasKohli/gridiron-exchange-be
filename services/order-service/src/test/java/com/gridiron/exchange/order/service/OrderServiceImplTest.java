package com.gridiron.exchange.order.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.order.messaging.LedgerClient;
import com.gridiron.exchange.order.messaging.LedgerHoldRejectedException;
import com.gridiron.exchange.order.model.AssetType;
import com.gridiron.exchange.order.model.Order;
import com.gridiron.exchange.order.model.OrderSide;
import com.gridiron.exchange.order.model.OrderStatus;
import com.gridiron.exchange.order.model.OutboxRecord;
import com.gridiron.exchange.order.repository.OrderRepository;
import com.gridiron.exchange.order.repository.OutboxRecordRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

  @Mock private OrderRepository orderRepository;
  @Mock private OutboxRecordRepository outboxRecordRepository;
  @Mock private LedgerClient ledgerClient;

  private OrderServiceImpl orderService;

  @BeforeEach
  void setUp() {
    orderService =
        new OrderServiceImpl(
            orderRepository,
            outboxRecordRepository,
            ledgerClient,
            new ObjectMapper().findAndRegisterModules());
  }

  @Test
  void placeOrderReturnsTheExistingOrderOnARetryWithTheSameIdempotencyKey() {
    Order existing =
        Order.accepted(
            java.util.UUID.randomUUID(),
            "acct-1",
            "player-1",
            OrderSide.BUY,
            10L,
            500L,
            "idem-1",
            "hold-1");
    when(orderRepository.findByAccountIdAndIdempotencyKey("acct-1", "idem-1"))
        .thenReturn(Optional.of(existing));

    Order result =
        orderService.placeOrder("acct-1", "player-1", OrderSide.BUY, 10L, 500L, "idem-1");

    assertThat(result).isSameAs(existing);
    verify(ledgerClient, never()).placeHold(any(), any(), any(), any(), anyLong());
  }

  @Test
  void placeOrderRejectsABuyOrderWithoutALimitPrice() {
    when(orderRepository.findByAccountIdAndIdempotencyKey("acct-1", "idem-1"))
        .thenReturn(Optional.empty());

    assertThatThrownBy(
            () -> orderService.placeOrder("acct-1", "player-1", OrderSide.BUY, 10L, null, "idem-1"))
        .isInstanceOf(IllegalArgumentException.class);

    verify(ledgerClient, never()).placeHold(any(), any(), any(), any(), anyLong());
  }

  @Test
  void placeOrderPlacesACashHoldSizedByQuantityTimesPriceForABuy() {
    when(orderRepository.findByAccountIdAndIdempotencyKey("acct-1", "idem-1"))
        .thenReturn(Optional.empty());
    when(ledgerClient.placeHold(eq("acct-1"), any(), eq(AssetType.CASH), isNull(), eq(5_000L)))
        .thenReturn("hold-1");
    when(orderRepository.save(any(Order.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Order order = orderService.placeOrder("acct-1", "player-1", OrderSide.BUY, 10L, 500L, "idem-1");

    assertThat(order.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
    assertThat(order.getHoldId()).isEqualTo("hold-1");
    verify(outboxRecordRepository).save(any(OutboxRecord.class));
  }

  @Test
  void placeOrderPlacesAShareHoldSizedByQuantityForASell() {
    when(orderRepository.findByAccountIdAndIdempotencyKey("acct-1", "idem-1"))
        .thenReturn(Optional.empty());
    when(ledgerClient.placeHold(eq("acct-1"), any(), eq(AssetType.SHARE), eq("player-1"), eq(10L)))
        .thenReturn("hold-1");
    when(orderRepository.save(any(Order.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Order order =
        orderService.placeOrder("acct-1", "player-1", OrderSide.SELL, 10L, null, "idem-1");

    assertThat(order.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
    assertThat(order.getSide()).isEqualTo(OrderSide.SELL);
  }

  @Test
  void placeOrderSavesARejectedOrderWhenTheLedgerRejectsTheHold() {
    when(orderRepository.findByAccountIdAndIdempotencyKey("acct-1", "idem-1"))
        .thenReturn(Optional.empty());
    when(ledgerClient.placeHold(any(), any(), any(), any(), anyLong()))
        .thenThrow(new LedgerHoldRejectedException("not enough available"));
    when(orderRepository.save(any(Order.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Order order = orderService.placeOrder("acct-1", "player-1", OrderSide.BUY, 10L, 500L, "idem-1");

    assertThat(order.getStatus()).isEqualTo(OrderStatus.REJECTED);
    assertThat(order.getHoldId()).isNull();
    verify(outboxRecordRepository, never()).save(any());
  }
}
