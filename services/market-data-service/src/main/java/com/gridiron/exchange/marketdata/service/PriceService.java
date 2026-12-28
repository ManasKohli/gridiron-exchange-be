package com.gridiron.exchange.marketdata.service;

import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;

public interface PriceService {

  /**
   * @throws PlayerPriceNotFoundException if no trade has ever priced this player
   */
  PriceSnapshot getLastPrice(String playerId);

  /** Overwrites the player's cached price with the price this just-settled trade happened at. */
  PriceSnapshot recordTrade(TradeExecutedEvent event);
}
