package com.gridiron.exchange.order.controller;

import com.gridiron.exchange.order.model.Order;
import com.gridiron.exchange.order.model.OrderStatus;
import com.gridiron.exchange.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * order-service's only REST surface: order intake. A rejection (insufficient balance) is a normal
 * outcome, not an error — it comes back as {@code 422} with the same {@link OrderResponse} shape an
 * accepted order gets, just with {@code status: REJECTED}, rather than as a thrown exception.
 */
@RestController
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping("/orders")
  public ResponseEntity<OrderResponse> placeOrder(
      @RequestHeader("Idempotency-Key") String idempotencyKey,
      @Valid @RequestBody PlaceOrderRequest request) {
    Order order =
        orderService.placeOrder(
            request.accountId(),
            request.playerId(),
            request.side(),
            request.quantityMinorUnits(),
            request.limitPriceMinorUnits(),
            idempotencyKey);

    HttpStatus status =
        order.getStatus() == OrderStatus.ACCEPTED
            ? HttpStatus.CREATED
            : HttpStatus.UNPROCESSABLE_CONTENT;
    return ResponseEntity.status(status).body(OrderResponse.from(order));
  }
}
