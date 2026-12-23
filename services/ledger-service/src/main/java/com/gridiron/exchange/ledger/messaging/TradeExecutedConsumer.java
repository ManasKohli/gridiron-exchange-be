package com.gridiron.exchange.ledger.messaging;

import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.ledger.service.LedgerService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Settles each trade exactly once (docs/adr/0004). Idempotency is enforced inside {@link
 * LedgerService#settleTrade}, not here — a redelivered event is a safe no-op because the holds it
 * would capture are no longer {@code ACTIVE}.
 */
@Component
public class TradeExecutedConsumer {

  private final LedgerService ledgerService;

  public TradeExecutedConsumer(LedgerService ledgerService) {
    this.ledgerService = ledgerService;
  }

  @KafkaListener(topics = Topics.TRADES, groupId = "${spring.kafka.consumer.group-id}")
  public void onTradeExecuted(TradeExecutedEvent event) {
    ledgerService.settleTrade(event);
  }
}
