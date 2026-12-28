package com.gridiron.exchange.marketdata.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gridiron.exchange.marketdata.model.PriceSnapshot;
import com.gridiron.exchange.marketdata.service.PlayerPriceNotFoundException;
import com.gridiron.exchange.marketdata.service.PriceService;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PriceController.class)
class PriceControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private PriceService priceService;

  @Test
  void getLastPriceReturns200WithThePrice() throws Exception {
    when(priceService.getLastPrice("player-1"))
        .thenReturn(new PriceSnapshot("player-1", 150L, Instant.parse("2026-01-01T00:00:00Z")));

    mockMvc
        .perform(get("/players/player-1/price"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.playerId").value("player-1"))
        .andExpect(jsonPath("$.priceMinorUnits").value(150));
  }

  @Test
  void getLastPriceReturns404WhenNoTradeHasEverPricedThePlayer() throws Exception {
    when(priceService.getLastPrice("player-1"))
        .thenThrow(new PlayerPriceNotFoundException("player-1"));

    mockMvc
        .perform(get("/players/player-1/price"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("PLAYER_PRICE_NOT_FOUND"));
  }
}
