package com.gridiron.exchange.marketdata.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import com.gridiron.exchange.marketdata.testsupport.AbstractIntegrationTest;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RedisPriceRepositoryTest extends AbstractIntegrationTest {

  @Autowired private PriceRepository priceRepository;

  @Test
  void findByPlayerIdReturnsEmptyWhenNothingHasBeenSaved() {
    assertThat(priceRepository.findByPlayerId("never-traded")).isEmpty();
  }

  @Test
  void saveThenFindRoundTripsTheSnapshot() {
    PriceSnapshot snapshot =
        new PriceSnapshot("player-1", 250L, Instant.parse("2026-01-01T00:00:00Z"));

    priceRepository.save(snapshot);

    Optional<PriceSnapshot> found = priceRepository.findByPlayerId("player-1");
    assertThat(found).contains(snapshot);
  }

  @Test
  void savingTwiceOverwritesTheOldPrice() {
    priceRepository.save(new PriceSnapshot("player-2", 100L, Instant.now()));
    priceRepository.save(new PriceSnapshot("player-2", 200L, Instant.now()));

    assertThat(priceRepository.findByPlayerId("player-2").orElseThrow().priceMinorUnits())
        .isEqualTo(200L);
  }
}
