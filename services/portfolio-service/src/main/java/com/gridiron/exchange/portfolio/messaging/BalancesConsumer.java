package com.gridiron.exchange.portfolio.messaging;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.BalanceChangedEvent;
import com.gridiron.exchange.contracts.event.SharePositionChangedEvent;
import com.gridiron.exchange.portfolio.service.PortfolioService;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * {@code balances} carries two event types from ledger-service — cash and share-position changes
 * (see docs/adr and {@code SharePositionChangedEvent}'s javadoc) — so this is a class-level
 * {@code @KafkaListener} with one {@code @KafkaHandler} per type; Spring Kafka dispatches to the
 * matching method based on the deserialized payload's Java type, which JsonDeserializer can tell
 * apart because both producers write a real type header (see {@code TradeKafkaConfig} in other
 * services for the equivalent on the producing side).
 */
@Component
@KafkaListener(topics = Topics.BALANCES, groupId = "${spring.kafka.consumer.group-id}")
public class BalancesConsumer {

  private final PortfolioService portfolioService;

  public BalancesConsumer(PortfolioService portfolioService) {
    this.portfolioService = portfolioService;
  }

  @KafkaHandler
  public void onBalanceChanged(BalanceChangedEvent event) {
    portfolioService.recordCashBalance(event.accountId(), event.cashBalanceMinorUnits());
  }

  @KafkaHandler
  public void onSharePositionChanged(SharePositionChangedEvent event) {
    portfolioService.recordHolding(
        event.accountId(), event.playerId(), event.shareBalanceMinorUnits());
  }
}
