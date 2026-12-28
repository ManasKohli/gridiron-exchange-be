package com.gridiron.exchange.marketdata.messaging;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import com.gridiron.exchange.marketdata.service.PriceService;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TradeExecutedConsumerTest {

  @Mock private PriceService priceService;
  @Mock private PricePublisher pricePublisher;

  @Test
  void onTradeExecutedRecordsThePriceThenPublishesIt() {
    TradeExecutedConsumer consumer = new TradeExecutedConsumer(priceService, pricePublisher);
    TradeExecutedEvent event =
        new TradeExecutedEvent(
            new EventEnvelope("event-1", "TradeExecuted", 1, Instant.now()),
            "trade-1",
            "player-1",
            "buy-1",
            "sell-1",
            10L,
            150L);
    PriceSnapshot snapshot = new PriceSnapshot("player-1", 150L, Instant.now());
    when(priceService.recordTrade(event)).thenReturn(snapshot);

    consumer.onTradeExecuted(event);

    verify(pricePublisher).publish(snapshot);
  }
}
