package com.gridiron.exchange.portfolio.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.gridiron.exchange.portfolio.testsupport.AbstractIntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
class RedisLeaderboardRepositoryTest extends AbstractIntegrationTest {

  private static final String LEADERBOARD_KEY = "leaderboard:overall";

  @Autowired private LeaderboardRepository leaderboardRepository;
  @Autowired private StringRedisTemplate redisTemplate;

  @BeforeEach
  void clearLeaderboard() {
    // The sorted set is a single shared key - without this, scores written by one test method
    // leak into the next and can shift what "top N" returns.
    redisTemplate.delete(LEADERBOARD_KEY);
  }

  @Test
  void topNReturnsHighestScoreFirst() {
    String acct1 = "acct-" + UUID.randomUUID();
    String acct2 = "acct-" + UUID.randomUUID();
    String acct3 = "acct-" + UUID.randomUUID();
    leaderboardRepository.updateScore(acct1, 1_000L);
    leaderboardRepository.updateScore(acct2, 3_000L);
    leaderboardRepository.updateScore(acct3, 2_000L);

    var top2 = leaderboardRepository.topN(2);

    assertThat(top2).hasSize(2);
    assertThat(top2.get(0).accountId()).isEqualTo(acct2);
    assertThat(top2.get(0).totalValueMinorUnits()).isEqualTo(3_000L);
    assertThat(top2.get(1).accountId()).isEqualTo(acct3);
  }

  @Test
  void updatingScoreTwiceOverwritesRatherThanDuplicates() {
    String accountId = "acct-" + UUID.randomUUID();
    leaderboardRepository.updateScore(accountId, 1_000L);
    leaderboardRepository.updateScore(accountId, 5_000L);

    assertThat(leaderboardRepository.getRank(accountId)).isPresent();
    var top = leaderboardRepository.topN(1);
    assertThat(top.get(0).accountId()).isEqualTo(accountId);
    assertThat(top.get(0).totalValueMinorUnits()).isEqualTo(5_000L);
  }

  @Test
  void getRankIsEmptyForAnAccountWithNoScoreYet() {
    assertThat(leaderboardRepository.getRank("never-scored-" + UUID.randomUUID())).isEmpty();
  }
}
