package com.gridiron.exchange.marketdata.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import com.gridiron.exchange.marketdata.repository.PriceRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PriceServiceImplTest {

  @Mock private PriceRepository priceRepository;

  private PriceServiceImpl priceService;

  @BeforeEach
  void setUp() {
    priceService = new PriceServiceImpl(priceRepository);
  }

  @Test
  void getLastPriceReturnsTheStoredSnapshot() {
    PriceSnapshot snapshot = new PriceSnapshot("player-1", 100L, Instant.now());
    when(priceRepository.findByPlayerId("player-1")).thenReturn(Optional.of(snapshot));

    assertThat(priceService.getLastPrice("player-1")).isSameAs(snapshot);
  }

  @Test
  void getLastPriceThrowsWhenNoTradeHasEverPricedThePlayer() {
    when(priceRepository.findByPlayerId("player-1")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> priceService.getLastPrice("player-1"))
        .isInstanceOf(PlayerPriceNotFoundException.class);
  }

  @Test
  void recordTradeSavesAndReturnsTheNewSnapshot() {
    TradeExecutedEvent event =
        new TradeExecutedEvent(
            new EventEnvelope("event-1", "TradeExecuted", 1, Instant.now()),
            "trade-1",
            "player-1",
            "buy-1",
            "sell-1",
            10L,
            150L);

    PriceSnapshot snapshot = priceService.recordTrade(event);

    assertThat(snapshot.playerId()).isEqualTo("player-1");
    assertThat(snapshot.priceMinorUnits()).isEqualTo(150L);
    verify(priceRepository).save(snapshot);
  }
}
