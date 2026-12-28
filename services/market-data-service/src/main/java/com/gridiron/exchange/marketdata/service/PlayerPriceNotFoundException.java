package com.gridiron.exchange.marketdata.service;

/** No trade has ever priced this player, so there is nothing in Redis to return yet. */
public class PlayerPriceNotFoundException extends RuntimeException {

  public PlayerPriceNotFoundException(String playerId) {
    super("No price recorded for player " + playerId);
  }
}
