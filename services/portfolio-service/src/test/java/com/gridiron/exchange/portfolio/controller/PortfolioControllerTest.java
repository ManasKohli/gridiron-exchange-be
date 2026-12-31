package com.gridiron.exchange.portfolio.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gridiron.exchange.portfolio.service.HoldingValue;
import com.gridiron.exchange.portfolio.service.PortfolioService;
import com.gridiron.exchange.portfolio.service.PortfolioSummary;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PortfolioController.class)
class PortfolioControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private PortfolioService portfolioService;

  @Test
  void getPortfolioReturns200WithCashAndHoldings() throws Exception {
    PortfolioSummary summary =
        new PortfolioSummary(
            "acct-1", 1_000L, 500L, 1_500L, List.of(new HoldingValue("player-1", 10L, 50L, 500L)));
    when(portfolioService.getPortfolioSummary("acct-1")).thenReturn(summary);

    mockMvc
        .perform(get("/accounts/acct-1/portfolio"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountId").value("acct-1"))
        .andExpect(jsonPath("$.cashBalanceMinorUnits").value(1000))
        .andExpect(jsonPath("$.totalValueMinorUnits").value(1500))
        .andExpect(jsonPath("$.holdings[0].playerId").value("player-1"))
        .andExpect(jsonPath("$.holdings[0].valueMinorUnits").value(500));
  }

  @Test
  void getPortfolioReturns200WithZerosForABrandNewAccount() throws Exception {
    PortfolioSummary summary = new PortfolioSummary("acct-new", 0L, 0L, 0L, List.of());
    when(portfolioService.getPortfolioSummary("acct-new")).thenReturn(summary);

    mockMvc
        .perform(get("/accounts/acct-new/portfolio"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalValueMinorUnits").value(0))
        .andExpect(jsonPath("$.holdings").isEmpty());
  }
}
