package com.gridiron.exchange.portfolio.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Repository;

/**
 * One Redis sorted set, {@code leaderboard:overall}, scored by total portfolio value. A ZSET keeps
 * itself ordered on every write, so "top N" and "this account's rank" are both O(log N) instead of
 * a full scan or an ORDER BY over every account. Scores are stored as {@code double} — safe for any
 * realistic portfolio value in minor units, since doubles are exact up to 2^53.
 */
@Repository
public class RedisLeaderboardRepository implements LeaderboardRepository {

  private static final String KEY = "leaderboard:overall";

  private final StringRedisTemplate redisTemplate;

  public RedisLeaderboardRepository(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  @Override
  public void updateScore(String accountId, long totalValueMinorUnits) {
    redisTemplate.opsForZSet().add(KEY, accountId, totalValueMinorUnits);
  }

  @Override
  public List<Entry> topN(int limit) {
    Set<ZSetOperations.TypedTuple<String>> tuples =
        redisTemplate.opsForZSet().reverseRangeWithScores(KEY, 0, limit - 1L);
    if (tuples == null) {
      return List.of();
    }
    return tuples.stream()
        .map(tuple -> new Entry(tuple.getValue(), tuple.getScore().longValue()))
        .toList();
  }

  @Override
  public Optional<Integer> getRank(String accountId) {
    Long rank = redisTemplate.opsForZSet().reverseRank(KEY, accountId);
    return Optional.ofNullable(rank).map(r -> r.intValue() + 1);
  }
}
