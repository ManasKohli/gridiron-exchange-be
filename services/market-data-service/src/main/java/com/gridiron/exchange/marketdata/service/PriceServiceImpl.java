package com.gridiron.exchange.marketdata.service;

import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import com.gridiron.exchange.marketdata.repository.PriceRepository;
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
}
