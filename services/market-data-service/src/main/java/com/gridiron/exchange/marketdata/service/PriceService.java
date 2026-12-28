package com.gridiron.exchange.marketdata.service;

import com.gridiron.exchange.marketdata.model.PriceSnapshot;

public interface PriceService {

  /** @throws PlayerPriceNotFoundException if no trade has ever priced this player */
  PriceSnapshot getLastPrice(String playerId);
}
