package com.gridiron.exchange.portfolio.service;

import com.gridiron.exchange.portfolio.model.CashBalance;
import com.gridiron.exchange.portfolio.model.Holding;
import com.gridiron.exchange.portfolio.model.PlayerPrice;
import com.gridiron.exchange.portfolio.repository.CashBalanceRepository;
import com.gridiron.exchange.portfolio.repository.HoldingRepository;
import com.gridiron.exchange.portfolio.repository.LeaderboardRepository;
import com.gridiron.exchange.portfolio.repository.PlayerPriceRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Every {@code record*} method here overwrites with the event's own authoritative figure rather
 * than incrementing a running total — safe under at-least-once redelivery because Kafka only ever
 * redelivers events in their original order within a partition, and every one of these topics is
 * keyed by the id this method upserts against (accountId or playerId), so there is exactly one
 * partition, and therefore one order, per thing being updated.
 */
@Service
public class PortfolioServiceImpl implements PortfolioService {

  private final HoldingRepository holdingRepository;
  private final CashBalanceRepository cashBalanceRepository;
  private final PlayerPriceRepository playerPriceRepository;
  private final LeaderboardRepository leaderboardRepository;

  public PortfolioServiceImpl(
      HoldingRepository holdingRepository,
      CashBalanceRepository cashBalanceRepository,
      PlayerPriceRepository playerPriceRepository,
      LeaderboardRepository leaderboardRepository) {
    this.holdingRepository = holdingRepository;
    this.cashBalanceRepository = cashBalanceRepository;
    this.playerPriceRepository = playerPriceRepository;
    this.leaderboardRepository = leaderboardRepository;
  }

  @Override
  @Transactional
  public void recordHolding(String accountId, String playerId, long sharesOwned) {
    Holding holding =
        holdingRepository
            .findByAccountIdAndPlayerId(accountId, playerId)
            .orElseGet(() -> new Holding(accountId, playerId, sharesOwned));
    holding.updateShares(sharesOwned);
    holdingRepository.save(holding);
    refreshLeaderboardEntry(accountId);
  }

  @Override
  @Transactional
  public void recordCashBalance(String accountId, long cashBalanceMinorUnits) {
    CashBalance cashBalance =
        cashBalanceRepository
            .findById(accountId)
            .orElseGet(() -> new CashBalance(accountId, cashBalanceMinorUnits));
    cashBalance.updateBalance(cashBalanceMinorUnits);
    cashBalanceRepository.save(cashBalance);
    refreshLeaderboardEntry(accountId);
  }

  @Override
  @Transactional
  public void recordPrice(String playerId, long priceMinorUnits) {
    PlayerPrice playerPrice =
        playerPriceRepository
            .findById(playerId)
            .orElseGet(() -> new PlayerPrice(playerId, priceMinorUnits));
    playerPrice.updatePrice(priceMinorUnits);
    playerPriceRepository.save(playerPrice);

    // A single player's price can move every account that holds it, not just one - unlike the
    // cash/share cases above, which only ever affect the account the event is about.
    for (String accountId : holdingRepository.findDistinctAccountIdByPlayerId(playerId)) {
      refreshLeaderboardEntry(accountId);
    }
  }

  @Override
  @Transactional(readOnly = true)
  public PortfolioSummary getPortfolioSummary(String accountId) {
    long cashBalanceMinorUnits =
        cashBalanceRepository
            .findById(accountId)
            .map(CashBalance::getCashBalanceMinorUnits)
            .orElse(0L);

    List<Holding> holdings = holdingRepository.findByAccountId(accountId);
    Map<String, Long> pricesByPlayerId =
        playerPriceRepository
            .findAllById(holdings.stream().map(Holding::getPlayerId).toList())
            .stream()
            .collect(Collectors.toMap(PlayerPrice::getPlayerId, PlayerPrice::getPriceMinorUnits));

    List<HoldingValue> holdingValues =
        holdings.stream().map(holding -> toHoldingValue(holding, pricesByPlayerId)).toList();
    long holdingsValueMinorUnits =
        holdingValues.stream().mapToLong(HoldingValue::valueMinorUnits).sum();

    return new PortfolioSummary(
        accountId,
        cashBalanceMinorUnits,
        holdingsValueMinorUnits,
        cashBalanceMinorUnits + holdingsValueMinorUnits,
        holdingValues);
  }

  @Override
  @Transactional(readOnly = true)
  public List<LeaderboardEntry> getLeaderboard(int limit) {
    List<LeaderboardRepository.Entry> entries = leaderboardRepository.topN(limit);
    return IntStream.range(0, entries.size())
        .mapToObj(i ->
            new LeaderboardEntry(
                i + 1, entries.get(i).accountId(), entries.get(i).totalValueMinorUnits()))
        .toList();
  }

  private void refreshLeaderboardEntry(String accountId) {
    PortfolioSummary summary = getPortfolioSummary(accountId);
    leaderboardRepository.updateScore(accountId, summary.totalValueMinorUnits());
  }

  private HoldingValue toHoldingValue(Holding holding, Map<String, Long> pricesByPlayerId) {
    long priceMinorUnits = pricesByPlayerId.getOrDefault(holding.getPlayerId(), 0L);
    return new HoldingValue(
        holding.getPlayerId(),
        holding.getSharesOwned(),
        priceMinorUnits,
        holding.getSharesOwned() * priceMinorUnits);
  }
}
