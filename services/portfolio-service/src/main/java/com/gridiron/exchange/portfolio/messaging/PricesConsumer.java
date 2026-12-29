package com.gridiron.exchange.portfolio.messaging;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.PriceChangedEvent;
import com.gridiron.exchange.portfolio.service.PortfolioService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes {@code prices} to keep this service's own price cache current — see {@code
 * PlayerPrice}'s javadoc for why portfolio-service keeps its own copy instead of calling
 * market-data-service per player.
 */
@Component
public class PricesConsumer {

  private final PortfolioService portfolioService;

  public PricesConsumer(PortfolioService portfolioService) {
    this.portfolioService = portfolioService;
  }

  @KafkaListener(topics = Topics.PRICES, groupId = "${spring.kafka.consumer.group-id}")
  public void onPriceChanged(PriceChangedEvent event) {
    portfolioService.recordPrice(event.playerId(), event.lastPriceMinorUnits());
  }
}
