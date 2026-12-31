package com.gridiron.exchange.ledger.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.contracts.Topics;
import com.gridiron.exchange.contracts.event.BalanceChangedEvent;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.SharePositionChangedEvent;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.contracts.event.WeeklyPointsPublishedEvent;
import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.model.Hold;
import com.gridiron.exchange.ledger.model.HoldStatus;
import com.gridiron.exchange.ledger.model.LedgerEntry;
import com.gridiron.exchange.ledger.model.LedgerReason;
import com.gridiron.exchange.ledger.model.OutboxRecord;
import com.gridiron.exchange.ledger.model.ReferenceType;
import com.gridiron.exchange.ledger.repository.AccountSharePosition;
import com.gridiron.exchange.ledger.repository.HoldRepository;
import com.gridiron.exchange.ledger.repository.LedgerEntryRepository;
import com.gridiron.exchange.ledger.repository.OutboxRecordRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LedgerServiceImpl implements LedgerService {

  /**
   * Placeholder payout rate: minor currency units paid per fantasy point, per share held. A real
   * figure would come from product/finance, not from this service's code — flagged here as a
   * simplification for the learning project, not a modeled business rule.
   */
  private static final double DIVIDEND_MINOR_UNITS_PER_POINT_PER_SHARE = 100.0;

  private final LedgerEntryRepository ledgerEntryRepository;
  private final HoldRepository holdRepository;
  private final OutboxRecordRepository outboxRecordRepository;
  private final ObjectMapper objectMapper;

  public LedgerServiceImpl(
      LedgerEntryRepository ledgerEntryRepository,
      HoldRepository holdRepository,
      OutboxRecordRepository outboxRecordRepository,
      ObjectMapper objectMapper) {
    this.ledgerEntryRepository = ledgerEntryRepository;
    this.holdRepository = holdRepository;
    this.outboxRecordRepository = outboxRecordRepository;
    this.objectMapper = objectMapper;
  }

  @Override
  @Transactional
  public Hold placeHold(
      String accountId,
      String orderId,
      AssetType assetType,
      String playerId,
      long amountMinorUnits) {
    validatePlayerId(assetType, playerId);

    Balance balance = getBalance(accountId, assetType, playerId);
    if (balance.availableMinorUnits() < amountMinorUnits) {
      throw new InsufficientBalanceException(
          "Account "
              + accountId
              + " has "
              + balance.availableMinorUnits()
              + " available but requested a hold of "
              + amountMinorUnits);
    }

    Hold hold = new Hold(accountId, orderId, assetType, playerId, amountMinorUnits);
    return holdRepository.save(hold);
  }

  @Override
  @Transactional
  public void releaseHold(UUID holdId) {
    Hold hold =
        holdRepository.findById(holdId).orElseThrow(() -> new HoldNotFoundException(holdId));
    hold.release();
  }

  @Override
  @Transactional(readOnly = true)
  public Balance getBalance(String accountId, AssetType assetType, String playerId) {
    validatePlayerId(assetType, playerId);

    if (assetType == AssetType.CASH) {
      return new Balance(
          ledgerEntryRepository.sumCashBalance(accountId),
          holdRepository.sumActiveCashHolds(accountId));
    }

    return new Balance(
        ledgerEntryRepository.sumShareBalance(accountId, playerId),
        holdRepository.sumActiveShareHolds(accountId, playerId));
  }

  @Override
  @Transactional
  public void settleTrade(TradeExecutedEvent event) {
    settleLeg(event, event.buyOrderId(), +1);
    settleLeg(event, event.sellOrderId(), -1);
  }

  /**
   * Settles one side of a trade. {@code direction} is +1 for the buyer (pays cash, receives shares)
   * and -1 for the seller (receives cash, gives up shares). Total cash moved is assumed to be
   * {@code priceMinorUnits * quantityMinorUnits}, i.e. quantity is treated as a plain share count
   * already expressed in the same minor-unit scale as price — revisit if matching-engine defines
   * fractional-share quantities differently.
   */
  private void settleLeg(TradeExecutedEvent event, String orderId, int direction) {
    Hold hold =
        holdRepository
            .findByOrderId(orderId)
            .orElseThrow(() -> new IllegalStateException("No hold found for order " + orderId));

    if (hold.getStatus() != HoldStatus.ACTIVE) {
      // Already settled by an earlier (possibly redelivered) copy of this trade event.
      return;
    }
    hold.capture();

    long totalCostMinorUnits = event.priceMinorUnits() * event.quantityMinorUnits();
    recordCashChange(
        hold.getAccountId(),
        -direction * totalCostMinorUnits,
        ReferenceType.TRADE,
        event.tradeId());
    recordShareChange(
        hold.getAccountId(),
        event.playerId(),
        direction * event.quantityMinorUnits(),
        event.tradeId());
  }

  @Override
  @Transactional
  public void payDividend(WeeklyPointsPublishedEvent event) {
    String eventId = event.envelope().eventId();

    for (AccountSharePosition holder :
        ledgerEntryRepository.findShareHoldersByPlayerId(event.playerId())) {
      boolean alreadyPaid =
          ledgerEntryRepository.existsByReferenceTypeAndReferenceIdAndAccountIdAndAssetType(
              ReferenceType.WEEKLY_POINTS_EVENT, eventId, holder.getAccountId(), AssetType.CASH);
      if (alreadyPaid) {
        continue;
      }

      long payoutMinorUnits =
          Math.round(
              holder.getTotalShares()
                  * event.fantasyPoints()
                  * DIVIDEND_MINOR_UNITS_PER_POINT_PER_SHARE);
      if (payoutMinorUnits <= 0) {
        continue;
      }

      recordCashChange(
          holder.getAccountId(), payoutMinorUnits, ReferenceType.WEEKLY_POINTS_EVENT, eventId);
    }
  }

  /**
   * Writes a CASH ledger entry and, in the same transaction, an outbox row carrying the resulting
   * {@link BalanceChangedEvent} — the transactional-outbox pattern from docs/adr/0003. The relay
   * (messaging layer) publishes it to Kafka later; this method only has to commit both rows
   * together.
   */
  private void recordCashChange(
      String accountId, long deltaMinorUnits, ReferenceType referenceType, String referenceId) {
    LedgerReason reason =
        referenceType == ReferenceType.TRADE
            ? LedgerReason.TRADE_SETTLEMENT
            : LedgerReason.DIVIDEND;
    LedgerEntry entry =
        new LedgerEntry(
            accountId, AssetType.CASH, null, deltaMinorUnits, reason, referenceType, referenceId);
    ledgerEntryRepository.save(entry);

    long balanceAfter = ledgerEntryRepository.sumCashBalance(accountId);
    EventEnvelope envelope =
        new EventEnvelope(UUID.randomUUID().toString(), "BalanceChanged", 1, Instant.now());
    BalanceChangedEvent balanceChanged =
        new BalanceChangedEvent(envelope, accountId, reason.name(), deltaMinorUnits, balanceAfter);

    outboxRecordRepository.save(
        new OutboxRecord(Topics.BALANCES, accountId, toJson(balanceChanged)));
  }

  /**
   * The share-position sibling of {@link #recordCashChange} — same outbox pattern, same {@code
   * balances} topic, but a {@link SharePositionChangedEvent} instead of a {@link
   * BalanceChangedEvent}. ledger-service owns positions as well as cash (docs/architecture.md), so
   * this is how portfolio-service learns an account's holdings changed without portfolio-service
   * ever needing to resolve an orderId to an accountId itself.
   */
  private void recordShareChange(
      String accountId, String playerId, long deltaMinorUnits, String tradeId) {
    LedgerEntry entry =
        new LedgerEntry(
            accountId,
            AssetType.SHARE,
            playerId,
            deltaMinorUnits,
            LedgerReason.TRADE_SETTLEMENT,
            ReferenceType.TRADE,
            tradeId);
    ledgerEntryRepository.save(entry);

    long balanceAfter = ledgerEntryRepository.sumShareBalance(accountId, playerId);
    EventEnvelope envelope =
        new EventEnvelope(UUID.randomUUID().toString(), "SharePositionChanged", 1, Instant.now());
    SharePositionChangedEvent shareChanged =
        new SharePositionChangedEvent(envelope, accountId, playerId, deltaMinorUnits, balanceAfter);

    outboxRecordRepository.save(new OutboxRecord(Topics.BALANCES, accountId, toJson(shareChanged)));
  }

  private String toJson(Object value) {
    try {
      return objectMapper.writeValueAsString(value);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to serialize " + value.getClass().getSimpleName(), e);
    }
  }

  private void validatePlayerId(AssetType assetType, String playerId) {
    if (assetType == AssetType.CASH && playerId != null) {
      throw new IllegalArgumentException("CASH must not have a playerId");
    }
    if (assetType == AssetType.SHARE && playerId == null) {
      throw new IllegalArgumentException("SHARE requires a playerId");
    }
  }
}
