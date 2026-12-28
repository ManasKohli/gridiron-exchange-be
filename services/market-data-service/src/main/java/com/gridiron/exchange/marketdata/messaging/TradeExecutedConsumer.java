package com.gridiron.exchange.marketdata.messaging;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import com.gridiron.exchange.marketdata.service.PriceService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes {@code trades} and overwrites the player's cached price on every delivery — a
 * redelivered trade just overwrites Redis with the same price it already set, which is a safe
 * no-op, so there's no separate dedupe here (unlike ledger-service, which must dedupe because it
 * moves money).
 */
@Component
public class TradeExecutedConsumer {

  private final PriceService priceService;
  private final PricePublisher pricePublisher;

  public TradeExecutedConsumer(PriceService priceService, PricePublisher pricePublisher) {
    this.priceService = priceService;
    this.pricePublisher = pricePublisher;
  }

  @KafkaListener(topics = Topics.TRADES, groupId = "${spring.kafka.consumer.group-id}")
  public void onTradeExecuted(TradeExecutedEvent event) {
    PriceSnapshot snapshot = priceService.recordTrade(event);
    pricePublisher.publish(snapshot);
  }
}
