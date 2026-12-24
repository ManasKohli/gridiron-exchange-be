package com.gridiron.exchange.account.controller;

import com.gridiron.exchange.account.service.DuplicateEmailException;
import com.gridiron.exchange.account.service.GroupNotFoundException;
import com.gridiron.exchange.account.service.InviteNotFoundException;
import com.gridiron.exchange.account.service.NotGroupMemberException;
import com.gridiron.exchange.account.service.UserNotFoundException;
import com.gridiron.exchange.platform.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates account-service's business exceptions into the shared {@link ErrorResponse} shape. */
@RestControllerAdvice
public class AccountExceptionHandler {

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleUserNotFound(
      UserNotFoundException e, HttpServletRequest request) {
    return error(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", e.getMessage(), request);
  }

  @ExceptionHandler(GroupNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleGroupNotFound(
      GroupNotFoundException e, HttpServletRequest request) {
    return error(HttpStatus.NOT_FOUND, "GROUP_NOT_FOUND", e.getMessage(), request);
  }

  @ExceptionHandler(InviteNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleInviteNotFound(
      InviteNotFoundException e, HttpServletRequest request) {
    return error(HttpStatus.NOT_FOUND, "INVITE_NOT_FOUND", e.getMessage(), request);
  }

  @ExceptionHandler(DuplicateEmailException.class)
  public ResponseEntity<ErrorResponse> handleDuplicateEmail(
      DuplicateEmailException e, HttpServletRequest request) {
    return error(HttpStatus.CONFLICT, "DUPLICATE_EMAIL", e.getMessage(), request);
  }

  @ExceptionHandler(NotGroupMemberException.class)
  public ResponseEntity<ErrorResponse> handleNotGroupMember(
      NotGroupMemberException e, HttpServletRequest request) {
    return error(HttpStatus.FORBIDDEN, "NOT_GROUP_MEMBER", e.getMessage(), request);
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
