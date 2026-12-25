package com.gridiron.exchange.order.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gridiron.exchange.order.model.Order;
import com.gridiron.exchange.order.model.OrderSide;
import com.gridiron.exchange.order.service.OrderService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

  @Autowired private MockMvc mockMvc;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @MockitoBean private OrderService orderService;

  @Test
  void placeOrderReturns201WithTheAcceptedOrder() throws Exception {
    Order order =
        Order.accepted(
            UUID.randomUUID(), "acct-1", "player-1", OrderSide.BUY, 10L, 500L, "idem-1", "hold-1");
    when(orderService.placeOrder(
            eq("acct-1"), eq("player-1"), eq(OrderSide.BUY), eq(10L), eq(500L), eq("idem-1")))
        .thenReturn(order);

    mockMvc
        .perform(
            post("/orders")
                .header("Idempotency-Key", "idem-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new PlaceOrderRequest("acct-1", "player-1", OrderSide.BUY, 10L, 500L))))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("ACCEPTED"))
        .andExpect(jsonPath("$.holdId").value("hold-1"));
  }

  @Test
  void placeOrderReturns422WithARejectedOrder() throws Exception {
    Order order =
        Order.rejected(UUID.randomUUID(), "acct-1", "player-1", OrderSide.BUY, 10L, 500L, "idem-1");
    when(orderService.placeOrder(
            eq("acct-1"), eq("player-1"), eq(OrderSide.BUY), eq(10L), eq(500L), eq("idem-1")))
        .thenReturn(order);

    mockMvc
        .perform(
            post("/orders")
                .header("Idempotency-Key", "idem-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new PlaceOrderRequest("acct-1", "player-1", OrderSide.BUY, 10L, 500L))))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.status").value("REJECTED"))
        .andExpect(jsonPath("$.holdId").doesNotExist());
  }

  @Test
  void placeOrderReturns400WhenRequestFailsValidation() throws Exception {
    mockMvc
        .perform(
            post("/orders")
                .header("Idempotency-Key", "idem-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new PlaceOrderRequest("", "", null, -10L, -500L))))
        .andExpect(status().isBadRequest());
  }

  @Test
  void placeOrderReturns400WhenIdempotencyKeyHeaderIsMissing() throws Exception {
    mockMvc
        .perform(
            post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new PlaceOrderRequest("acct-1", "player-1", OrderSide.BUY, 10L, 500L))))
        .andExpect(status().isBadRequest());
  }

  @Test
  void placeOrderReturns400WhenServiceRejectsAMarketBuyOrder() throws Exception {
    when(orderService.placeOrder(
            eq("acct-1"), eq("player-1"), eq(OrderSide.BUY), eq(10L), isNull(), eq("idem-1")))
        .thenThrow(new IllegalArgumentException("BUY orders must include limitPriceMinorUnits"));

    mockMvc
        .perform(
            post("/orders")
                .header("Idempotency-Key", "idem-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        new PlaceOrderRequest("acct-1", "player-1", OrderSide.BUY, 10L, null))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
  }
}
