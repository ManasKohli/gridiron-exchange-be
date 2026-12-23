package com.gridiron.exchange.ledger.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.model.Hold;
import com.gridiron.exchange.ledger.service.Balance;
import com.gridiron.exchange.ledger.service.HoldNotFoundException;
import com.gridiron.exchange.ledger.service.InsufficientBalanceException;
import com.gridiron.exchange.ledger.service.LedgerService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LedgerController.class)
class LedgerControllerTest {

  @Autowired private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @MockitoBean private LedgerService ledgerService;

  @Test
  void placeHoldReturns201WithTheCreatedHold() throws Exception {
    Hold hold = new Hold("acct-1", "order-1", AssetType.CASH, null, 5_000L);
    when(ledgerService.placeHold(
            eq("acct-1"), eq("order-1"), eq(AssetType.CASH), isNull(), eq(5_000L)))
        .thenReturn(hold);

    mockMvc
        .perform(
            post("/accounts/acct-1/holds")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new PlaceHoldRequest("order-1", AssetType.CASH, null, 5_000L))))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.accountId").value("acct-1"))
        .andExpect(jsonPath("$.orderId").value("order-1"))
        .andExpect(jsonPath("$.amountMinorUnits").value(5_000));
  }

  @Test
  void placeHoldReturns409WhenBalanceIsInsufficient() throws Exception {
    when(ledgerService.placeHold(
            any(), any(), any(), any(), org.mockito.ArgumentMatchers.anyLong()))
        .thenThrow(new InsufficientBalanceException("not enough"));

    mockMvc
        .perform(
            post("/accounts/acct-1/holds")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new PlaceHoldRequest("order-1", AssetType.CASH, null, 5_000L))))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("INSUFFICIENT_BALANCE"));
  }

  @Test
  void placeHoldReturns400WhenRequestFailsValidation() throws Exception {
    mockMvc
        .perform(
            post("/accounts/acct-1/holds")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(new PlaceHoldRequest("", null, null, -5L))))
        .andExpect(status().isBadRequest());
  }

  @Test
  void releaseHoldReturns204() throws Exception {
    UUID holdId = UUID.randomUUID();

    mockMvc.perform(delete("/holds/{holdId}", holdId)).andExpect(status().isNoContent());
  }

  @Test
  void releaseHoldReturns404WhenHoldDoesNotExist() throws Exception {
    UUID holdId = UUID.randomUUID();
    org.mockito.Mockito.doThrow(new HoldNotFoundException(holdId))
        .when(ledgerService)
        .releaseHold(holdId);

    mockMvc
        .perform(delete("/holds/{holdId}", holdId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("HOLD_NOT_FOUND"));
  }

  @Test
  void getBalanceReturnsLedgerHeldAndAvailableAmounts() throws Exception {
    when(ledgerService.getBalance("acct-1", AssetType.CASH, null))
        .thenReturn(new Balance(10_000L, 2_000L));

    mockMvc
        .perform(get("/accounts/acct-1/balance").queryParam("assetType", "CASH"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.ledgerBalanceMinorUnits").value(10_000))
        .andExpect(jsonPath("$.activeHoldsMinorUnits").value(2_000))
        .andExpect(jsonPath("$.availableMinorUnits").value(8_000));
  }
}
