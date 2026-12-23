package com.gridiron.exchange.ledger.controller;

import com.gridiron.exchange.ledger.service.HoldNotFoundException;
import com.gridiron.exchange.ledger.service.InsufficientBalanceException;
import com.gridiron.exchange.platform.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates ledger-service's business exceptions into the shared {@link ErrorResponse} shape. */
@RestControllerAdvice
public class LedgerExceptionHandler {

  @ExceptionHandler(InsufficientBalanceException.class)
  public ResponseEntity<ErrorResponse> handleInsufficientBalance(
      InsufficientBalanceException e, HttpServletRequest request) {
    return error(HttpStatus.CONFLICT, "INSUFFICIENT_BALANCE", e.getMessage(), request);
  }

  @ExceptionHandler(HoldNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleHoldNotFound(
      HoldNotFoundException e, HttpServletRequest request) {
    return error(HttpStatus.NOT_FOUND, "HOLD_NOT_FOUND", e.getMessage(), request);
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ErrorResponse> handleIllegalState(
      IllegalStateException e, HttpServletRequest request) {
    return error(HttpStatus.CONFLICT, "INVALID_STATE", e.getMessage(), request);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(
      IllegalArgumentException e, HttpServletRequest request) {
    return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", e.getMessage(), request);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(
      MethodArgumentNotValidException e, HttpServletRequest request) {
    return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", e.getMessage(), request);
  }

  private ResponseEntity<ErrorResponse> error(
      HttpStatus status, String code, String message, HttpServletRequest request) {
    return ResponseEntity.status(status)
        .body(ErrorResponse.of(status.value(), code, message, request.getRequestURI()));
  }
}
