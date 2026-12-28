package com.gridiron.exchange.marketdata.repository;

import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import java.util.Optional;

public interface PriceRepository {

  void save(PriceSnapshot snapshot);

  Optional<PriceSnapshot> findByPlayerId(String playerId);
}
