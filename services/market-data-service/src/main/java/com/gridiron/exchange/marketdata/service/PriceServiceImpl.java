package com.gridiron.exchange.marketdata.service;

import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import com.gridiron.exchange.marketdata.repository.PriceRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class PriceServiceImpl implements PriceService {

  private final PriceRepository priceRepository;

  public PriceServiceImpl(PriceRepository priceRepository) {
    this.priceRepository = priceRepository;
  }

  @Override
  public PriceSnapshot getLastPrice(String playerId) {
    return priceRepository
        .findByPlayerId(playerId)
        .orElseThrow(() -> new PlayerPriceNotFoundException(playerId));
  }

  @Override
  public PriceSnapshot recordTrade(TradeExecutedEvent event) {
    PriceSnapshot snapshot =
        new PriceSnapshot(event.playerId(), event.priceMinorUnits(), Instant.now());
    priceRepository.save(snapshot);
    return snapshot;
  }
}
