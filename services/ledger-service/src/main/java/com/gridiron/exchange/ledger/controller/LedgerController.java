package com.gridiron.exchange.ledger.controller;

import com.gridiron.exchange.ledger.model.AssetType;
import com.gridiron.exchange.ledger.model.Hold;
import com.gridiron.exchange.ledger.service.Balance;
import com.gridiron.exchange.ledger.service.LedgerService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The only synchronous REST surface ledger-service exposes: placing/releasing holds (called by
 * order-service before an order is accepted) and reading a balance. Trade settlement and dividend
 * payment happen asynchronously via Kafka (see {@code messaging}), not through this controller.
 */
@RestController
public class LedgerController {

  private final LedgerService ledgerService;

  public LedgerController(LedgerService ledgerService) {
    this.ledgerService = ledgerService;
  }

  @PostMapping("/accounts/{accountId}/holds")
  public ResponseEntity<HoldResponse> placeHold(
      @PathVariable String accountId, @Valid @RequestBody PlaceHoldRequest request) {
    Hold hold =
        ledgerService.placeHold(
            accountId,
            request.orderId(),
            request.assetType(),
            request.playerId(),
            request.amountMinorUnits());
    return ResponseEntity.status(HttpStatus.CREATED).body(HoldResponse.from(hold));
  }

  @DeleteMapping("/holds/{holdId}")
  public ResponseEntity<Void> releaseHold(@PathVariable UUID holdId) {
    ledgerService.releaseHold(holdId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/accounts/{accountId}/balance")
  public BalanceResponse getBalance(
      @PathVariable String accountId,
      @RequestParam AssetType assetType,
      @RequestParam(required = false) String playerId) {
    Balance balance = ledgerService.getBalance(accountId, assetType, playerId);
    return BalanceResponse.from(accountId, assetType, playerId, balance);
  }
}
