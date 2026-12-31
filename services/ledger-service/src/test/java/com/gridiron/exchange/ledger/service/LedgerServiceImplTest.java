package com.gridiron.exchange.ledger.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.contracts.event.EventEnvelope;
import com.gridiron.exchange.contracts.event.TradeExecutedEvent;
import com.gridiron.exchange.contracts.event.WeeklyPointsPublishedEvent;
import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.model.Hold;
import com.gridiron.exchange.ledger.model.LedgerEntry;
import com.gridiron.exchange.ledger.model.ReferenceType;
import com.gridiron.exchange.ledger.repository.AccountSharePosition;
import com.gridiron.exchange.ledger.repository.HoldRepository;
import com.gridiron.exchange.ledger.repository.LedgerEntryRepository;
import com.gridiron.exchange.ledger.repository.OutboxRecordRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LedgerServiceImplTest {

  @Mock private LedgerEntryRepository ledgerEntryRepository;
  @Mock private HoldRepository holdRepository;
  @Mock private OutboxRecordRepository outboxRecordRepository;

  private LedgerServiceImpl ledgerService;

  @BeforeEach
  void setUp() {
    ledgerService =
        new LedgerServiceImpl(
            ledgerEntryRepository,
            holdRepository,
            outboxRecordRepository,
            new ObjectMapper().findAndRegisterModules());
  }

  @Test
  void placeHoldSucceedsWhenEnoughIsAvailable() {
    when(ledgerEntryRepository.sumCashBalance("acct-1")).thenReturn(10_000L);
    when(holdRepository.sumActiveCashHolds("acct-1")).thenReturn(2_000L);
    when(holdRepository.save(any(Hold.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Hold hold = ledgerService.placeHold("acct-1", "order-1", AssetType.CASH, null, 5_000L);

    assertThat(hold.getAccountId()).isEqualTo("acct-1");
    assertThat(hold.getOrderId()).isEqualTo("order-1");
    assertThat(hold.getAmountMinorUnits()).isEqualTo(5_000L);
  }

  @Test
  void placeHoldRejectsWhenNotEnoughIsAvailable() {
    when(ledgerEntryRepository.sumCashBalance("acct-1")).thenReturn(10_000L);
    when(holdRepository.sumActiveCashHolds("acct-1")).thenReturn(8_000L);

    assertThatThrownBy(
            () -> ledgerService.placeHold("acct-1", "order-1", AssetType.CASH, null, 5_000L))
        .isInstanceOf(InsufficientBalanceException.class);

    verify(holdRepository, never()).save(any());
  }

  @Test
  void placeHoldRejectsCashHoldWithPlayerId() {
    assertThatThrownBy(
            () -> ledgerService.placeHold("acct-1", "order-1", AssetType.CASH, "player-1", 100L))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void placeHoldRejectsShareHoldWithoutPlayerId() {
    assertThatThrownBy(
            () -> ledgerService.placeHold("acct-1", "order-1", AssetType.SHARE, null, 100L))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void releaseHoldReleasesAnActiveHold() {
    Hold hold = new Hold("acct-1", "order-1", AssetType.CASH, null, 5_000L);
    UUID holdId = hold.getId();
    when(holdRepository.findById(holdId)).thenReturn(Optional.of(hold));

    ledgerService.releaseHold(holdId);

    assertThat(hold.getStatus().name()).isEqualTo("RELEASED");
  }

  @Test
  void releaseHoldThrowsWhenHoldDoesNotExist() {
    UUID holdId = UUID.randomUUID();
    when(holdRepository.findById(holdId)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> ledgerService.releaseHold(holdId))
        .isInstanceOf(HoldNotFoundException.class);
  }

  @Test
  void getBalanceComputesAvailableAsLedgerMinusHolds() {
    when(ledgerEntryRepository.sumShareBalance("acct-1", "player-1")).thenReturn(300L);
    when(holdRepository.sumActiveShareHolds("acct-1", "player-1")).thenReturn(50L);

    Balance balance = ledgerService.getBalance("acct-1", AssetType.SHARE, "player-1");

    assertThat(balance.ledgerBalanceMinorUnits()).isEqualTo(300L);
    assertThat(balance.activeHoldsMinorUnits()).isEqualTo(50L);
    assertThat(balance.availableMinorUnits()).isEqualTo(250L);
  }

  @Test
  void settleTradeCapturesBothHoldsAndWritesFourLedgerLegs() {
    Hold buyHold = new Hold("buyer", "buy-order", AssetType.CASH, null, 1_000L);
    Hold sellHold = new Hold("seller", "sell-order", AssetType.SHARE, "player-1", 10L);
    when(holdRepository.findByOrderId("buy-order")).thenReturn(Optional.of(buyHold));
    when(holdRepository.findByOrderId("sell-order")).thenReturn(Optional.of(sellHold));

    TradeExecutedEvent event =
        new TradeExecutedEvent(
            new EventEnvelope(UUID.randomUUID().toString(), "TradeExecuted", 1, Instant.now()),
            "trade-1",
            "player-1",
            "buy-order",
            "sell-order",
            10L,
            100L);

    ledgerService.settleTrade(event);

    assertThat(buyHold.getStatus().name()).isEqualTo("CAPTURED");
    assertThat(sellHold.getStatus().name()).isEqualTo("CAPTURED");

    // Buyer: cash out (-1000), shares in (+10). Seller: cash in (+1000), shares out (-10).
    verify(ledgerEntryRepository, org.mockito.Mockito.times(1))
        .save(argThatEntry("buyer", AssetType.CASH, -1_000L));
    verify(ledgerEntryRepository, org.mockito.Mockito.times(1))
        .save(argThatEntry("buyer", AssetType.SHARE, 10L));
    verify(ledgerEntryRepository, org.mockito.Mockito.times(1))
        .save(argThatEntry("seller", AssetType.CASH, 1_000L));
    verify(ledgerEntryRepository, org.mockito.Mockito.times(1))
        .save(argThatEntry("seller", AssetType.SHARE, -10L));

    // Four outbox rows: one cash leg and one share leg per account.
    verify(outboxRecordRepository, org.mockito.Mockito.times(4)).save(any());
  }

  @Test
  void settleTradeIsANoOpWhenHoldAlreadyCaptured() {
    Hold buyHold = new Hold("buyer", "buy-order", AssetType.CASH, null, 1_000L);
    buyHold.capture();
    Hold sellHold = new Hold("seller", "sell-order", AssetType.SHARE, "player-1", 10L);
    sellHold.capture();
    when(holdRepository.findByOrderId("buy-order")).thenReturn(Optional.of(buyHold));
    when(holdRepository.findByOrderId("sell-order")).thenReturn(Optional.of(sellHold));

    TradeExecutedEvent event =
        new TradeExecutedEvent(
            new EventEnvelope(UUID.randomUUID().toString(), "TradeExecuted", 1, Instant.now()),
            "trade-1",
            "player-1",
            "buy-order",
            "sell-order",
            10L,
            100L);

    ledgerService.settleTrade(event);

    verify(ledgerEntryRepository, never()).save(any());
    verify(outboxRecordRepository, never()).save(any());
  }

  @Test
  void payDividendPaysEveryHolderProportionally() {
    when(ledgerEntryRepository.findShareHoldersByPlayerId("player-1"))
        .thenReturn(List.of(sharePosition("acct-1", 100L)));
    when(ledgerEntryRepository.existsByReferenceTypeAndReferenceIdAndAccountIdAndAssetType(
            eq(ReferenceType.WEEKLY_POINTS_EVENT), any(), eq("acct-1"), eq(AssetType.CASH)))
        .thenReturn(false);

    WeeklyPointsPublishedEvent event =
        new WeeklyPointsPublishedEvent(
            new EventEnvelope(
                UUID.randomUUID().toString(), "WeeklyPointsPublished", 1, Instant.now()),
            "player-1",
            2026,
            16,
            20.0);

    ledgerService.payDividend(event);

    // 100 shares * 20.0 points * 100 minor-units-per-point-per-share = 200_000.
    verify(ledgerEntryRepository).save(argThatEntry("acct-1", AssetType.CASH, 200_000L));
    verify(outboxRecordRepository).save(any());
  }

  @Test
  void payDividendSkipsAccountsAlreadyPaidForThisEvent() {
    when(ledgerEntryRepository.findShareHoldersByPlayerId("player-1"))
        .thenReturn(List.of(sharePosition("acct-1", 100L)));
    when(ledgerEntryRepository.existsByReferenceTypeAndReferenceIdAndAccountIdAndAssetType(
            eq(ReferenceType.WEEKLY_POINTS_EVENT), any(), eq("acct-1"), eq(AssetType.CASH)))
        .thenReturn(true);

    WeeklyPointsPublishedEvent event =
        new WeeklyPointsPublishedEvent(
            new EventEnvelope(
                UUID.randomUUID().toString(), "WeeklyPointsPublished", 1, Instant.now()),
            "player-1",
            2026,
            16,
            20.0);

    ledgerService.payDividend(event);

    verify(ledgerEntryRepository, never()).save(any());
    verify(outboxRecordRepository, never()).save(any());
  }

  private LedgerEntry argThatEntry(String accountId, AssetType assetType, long amountMinorUnits) {
    return org.mockito.ArgumentMatchers.argThat(entry ->
        entry.getAccountId().equals(accountId)
            && entry.getAssetType() == assetType
            && entry.getAmountMinorUnits() == amountMinorUnits);
  }

  private AccountSharePosition sharePosition(String accountId, long totalShares) {
    return new AccountSharePosition() {
      @Override
      public String getAccountId() {
        return accountId;
      }

      @Override
      public long getTotalShares() {
        return totalShares;
      }
    };
  }
}
