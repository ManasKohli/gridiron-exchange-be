package com.gridiron.exchange.portfolio.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gridiron.exchange.portfolio.service.LeaderboardEntry;
import com.gridiron.exchange.portfolio.service.PortfolioService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LeaderboardController.class)
class LeaderboardControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private PortfolioService portfolioService;

  @Test
  void getLeaderboardDefaultsToTopTen() throws Exception {
    when(portfolioService.getLeaderboard(10))
        .thenReturn(List.of(new LeaderboardEntry(1, "acct-1", 5_000L)));

    mockMvc
        .perform(get("/leaderboard"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].rank").value(1))
        .andExpect(jsonPath("$[0].accountId").value("acct-1"))
        .andExpect(jsonPath("$[0].totalValueMinorUnits").value(5000));
  }

  @Test
  void getLeaderboardHonorsALimitQueryParam() throws Exception {
    when(portfolioService.getLeaderboard(3)).thenReturn(List.of());

    mockMvc.perform(get("/leaderboard?limit=3")).andExpect(status().isOk());
  }
}
