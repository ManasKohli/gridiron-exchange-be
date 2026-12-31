package com.gridiron.exchange.portfolio.messaging;

import static org.mockito.Mockito.verify;

import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.PriceChangedEvent;
import com.gridiron.exchange.portfolio.service.PortfolioService;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PricesConsumerTest {

  @Mock private PortfolioService portfolioService;

  private PricesConsumer consumer;

  @BeforeEach
  void setUp() {
    consumer = new PricesConsumer(portfolioService);
  }

  @Test
  void onPriceChangedRecordsThePrice() {
    PriceChangedEvent event =
        new PriceChangedEvent(
            new EventEnvelope(UUID.randomUUID().toString(), "PriceChanged", 1, Instant.now()),
            "player-1",
            150L);

    consumer.onPriceChanged(event);

    verify(portfolioService).recordPrice("player-1", 150L);
  }
}
