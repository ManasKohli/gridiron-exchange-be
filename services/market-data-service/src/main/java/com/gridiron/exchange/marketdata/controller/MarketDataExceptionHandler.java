package com.gridiron.exchange.marketdata.controller;

import com.gridiron.exchange.marketdata.service.PlayerPriceNotFoundException;
import com.gridiron.exchange.platform.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MarketDataExceptionHandler {

  @ExceptionHandler(PlayerPriceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handlePlayerPriceNotFound(
      PlayerPriceNotFoundException e, HttpServletRequest request) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(
            ErrorResponse.of(
                HttpStatus.NOT_FOUND.value(),
                "PLAYER_PRICE_NOT_FOUND",
                e.getMessage(),
                request.getRequestURI()));
  }
}
