package com.gridiron.exchange.ledger.messaging;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.WeeklyPointsPublishedEvent;
import com.gridiron.exchange.ledger.service.LedgerService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Pays dividends after each NFL week's real fantasy points are published. Idempotency is enforced
 * inside {@link LedgerService#payDividend} — a redelivered event is a no-op per account because
 * each payout is deduped by (eventId, accountId).
 */
@Component
public class WeeklyPointsConsumer {

  private final LedgerService ledgerService;

  public WeeklyPointsConsumer(LedgerService ledgerService) {
    this.ledgerService = ledgerService;
  }

  @KafkaListener(topics = Topics.WEEKLY_POINTS, groupId = "${spring.kafka.consumer.group-id}")
  public void onWeeklyPointsPublished(WeeklyPointsPublishedEvent event) {
    ledgerService.payDividend(event);
  }
}
