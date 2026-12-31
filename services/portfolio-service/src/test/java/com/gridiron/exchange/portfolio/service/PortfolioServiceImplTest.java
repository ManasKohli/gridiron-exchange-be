package com.gridiron.exchange.portfolio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gridiron.exchange.portfolio.model.CashBalance;
import com.gridiron.exchange.portfolio.model.Holding;
import com.gridiron.exchange.portfolio.model.PlayerPrice;
import com.gridiron.exchange.portfolio.repository.CashBalanceRepository;
import com.gridiron.exchange.portfolio.repository.HoldingRepository;
import com.gridiron.exchange.portfolio.repository.LeaderboardRepository;
import com.gridiron.exchange.portfolio.repository.PlayerPriceRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceImplTest {

  @Mock private HoldingRepository holdingRepository;
  @Mock private CashBalanceRepository cashBalanceRepository;
  @Mock private PlayerPriceRepository playerPriceRepository;
  @Mock private LeaderboardRepository leaderboardRepository;

  private PortfolioServiceImpl portfolioService;

  @BeforeEach
  void setUp() {
    portfolioService =
        new PortfolioServiceImpl(
            holdingRepository, cashBalanceRepository, playerPriceRepository, leaderboardRepository);
  }

  @Test
  void recordHoldingInsertsWhenNoRowExistsYet() {
    when(holdingRepository.findByAccountIdAndPlayerId("acct-1", "player-1"))
        .thenReturn(Optional.empty());

    portfolioService.recordHolding("acct-1", "player-1", 10L);

    verify(holdingRepository)
        .save(
            org.mockito.ArgumentMatchers.argThat(
                h -> h.getAccountId().equals("acct-1") && h.getSharesOwned() == 10L));
  }

  @Test
  void recordHoldingOverwritesAnExistingRowInsteadOfIncrementingIt() {
    Holding existing = new Holding("acct-1", "player-1", 10L);
    when(holdingRepository.findByAccountIdAndPlayerId("acct-1", "player-1"))
        .thenReturn(Optional.of(existing));

    portfolioService.recordHolding("acct-1", "player-1", 7L);

    assertThat(existing.getSharesOwned()).isEqualTo(7L);
    verify(holdingRepository).save(existing);
  }

  @Test
  void recordCashBalanceOverwritesRatherThanIncrements() {
    CashBalance existing = new CashBalance("acct-1", 500L);
    when(cashBalanceRepository.findById("acct-1")).thenReturn(Optional.of(existing));

    portfolioService.recordCashBalance("acct-1", 300L);

    assertThat(existing.getCashBalanceMinorUnits()).isEqualTo(300L);
  }

  @Test
  void recordPriceOverwritesRatherThanIncrements() {
    PlayerPrice existing = new PlayerPrice("player-1", 100L);
    when(playerPriceRepository.findById("player-1")).thenReturn(Optional.of(existing));

    portfolioService.recordPrice("player-1", 150L);

    assertThat(existing.getPriceMinorUnits()).isEqualTo(150L);
  }

  @Test
  void getPortfolioSummaryAddsCashToHoldingsValuedAtTheirLastPrice() {
    when(cashBalanceRepository.findById("acct-1"))
        .thenReturn(Optional.of(new CashBalance("acct-1", 1_000L)));
    when(holdingRepository.findByAccountId("acct-1"))
        .thenReturn(List.of(new Holding("acct-1", "player-1", 10L)));
    when(playerPriceRepository.findAllById(List.of("player-1")))
        .thenReturn(List.of(new PlayerPrice("player-1", 50L)));

    PortfolioSummary summary = portfolioService.getPortfolioSummary("acct-1");

    assertThat(summary.cashBalanceMinorUnits()).isEqualTo(1_000L);
    assertThat(summary.holdingsValueMinorUnits()).isEqualTo(500L);
    assertThat(summary.totalValueMinorUnits()).isEqualTo(1_500L);
    assertThat(summary.holdings()).hasSize(1);
    assertThat(summary.holdings().get(0).valueMinorUnits()).isEqualTo(500L);
  }

  @Test
  void getPortfolioSummaryValuesAHeldPlayerWithNoRecordedPriceYetAsZero() {
    when(cashBalanceRepository.findById("acct-1")).thenReturn(Optional.empty());
    when(holdingRepository.findByAccountId("acct-1"))
        .thenReturn(List.of(new Holding("acct-1", "player-1", 10L)));
    when(playerPriceRepository.findAllById(any())).thenReturn(List.of());

    PortfolioSummary summary = portfolioService.getPortfolioSummary("acct-1");

    assertThat(summary.cashBalanceMinorUnits()).isZero();
    assertThat(summary.holdings().get(0).priceMinorUnits()).isZero();
    assertThat(summary.totalValueMinorUnits()).isZero();
  }

  @Test
  void recordCashBalanceRefreshesOnlyThatAccountsLeaderboardEntry() {
    // getPortfolioSummary re-reads via the same mock, so the stub must reflect the update
    // recordCashBalance just made - a plain mock doesn't simulate persistence across calls.
    CashBalance existing = new CashBalance("acct-1", 0L);
    when(cashBalanceRepository.findById("acct-1")).thenReturn(Optional.of(existing));

    portfolioService.recordCashBalance("acct-1", 1_000L);

    verify(leaderboardRepository).updateScore("acct-1", 1_000L);
  }

  @Test
  void recordPriceRefreshesEveryAccountHoldingThatPlayer() {
    when(holdingRepository.findDistinctAccountIdByPlayerId("player-1"))
        .thenReturn(List.of("acct-1", "acct-2"));
    when(holdingRepository.findByAccountId("acct-1"))
        .thenReturn(List.of(new Holding("acct-1", "player-1", 10L)));
    when(holdingRepository.findByAccountId("acct-2"))
        .thenReturn(List.of(new Holding("acct-2", "player-1", 5L)));
    when(playerPriceRepository.findAllById(any()))
        .thenReturn(List.of(new PlayerPrice("player-1", 100L)));

    portfolioService.recordPrice("player-1", 100L);

    verify(leaderboardRepository).updateScore("acct-1", 1_000L);
    verify(leaderboardRepository).updateScore("acct-2", 500L);
  }

  @Test
  void getLeaderboardRanksHighestTotalValueFirst() {
    when(leaderboardRepository.topN(2))
        .thenReturn(
            List.of(
                new LeaderboardRepository.Entry("acct-1", 5_000L),
                new LeaderboardRepository.Entry("acct-2", 3_000L)));

    List<LeaderboardEntry> leaderboard = portfolioService.getLeaderboard(2);

    assertThat(leaderboard)
        .containsExactly(
            new LeaderboardEntry(1, "acct-1", 5_000L), new LeaderboardEntry(2, "acct-2", 3_000L));
  }
}
