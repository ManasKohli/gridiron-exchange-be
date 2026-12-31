package com.gridiron.exchange.portfolio.messaging;

import static org.mockito.Mockito.verify;

import com.gridiron.exchange.contracts.event.BalanceChangedEvent;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.SharePositionChangedEvent;
import com.gridiron.exchange.portfolio.service.PortfolioService;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BalancesConsumerTest {

  @Mock private PortfolioService portfolioService;

  private BalancesConsumer consumer;

  @BeforeEach
  void setUp() {
    consumer = new BalancesConsumer(portfolioService);
  }

  @Test
  void onBalanceChangedRecordsTheCashBalance() {
    BalanceChangedEvent event =
        new BalanceChangedEvent(
            envelope("BalanceChanged"), "acct-1", "TRADE_SETTLEMENT", -500L, 1_500L);

    consumer.onBalanceChanged(event);

    verify(portfolioService).recordCashBalance("acct-1", 1_500L);
  }

  @Test
  void onSharePositionChangedRecordsTheHolding() {
    SharePositionChangedEvent event =
        new SharePositionChangedEvent(
            envelope("SharePositionChanged"), "acct-1", "player-1", 10L, 25L);

    consumer.onSharePositionChanged(event);

    verify(portfolioService).recordHolding("acct-1", "player-1", 25L);
  }

  private EventEnvelope envelope(String type) {
    return new EventEnvelope(UUID.randomUUID().toString(), type, 1, Instant.now());
  }
}
