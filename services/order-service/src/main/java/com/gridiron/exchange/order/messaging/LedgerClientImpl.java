package com.gridiron.exchange.order.messaging;

import com.gridiron.exchange.order.model.AssetType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * The real, synchronous call to ledger-service: {@code POST /accounts/{accountId}/holds} and {@code
 * DELETE /holds/{holdId}}. A {@code 409} from ledger-service means "no hold" — a real business
 * decision, not a transport failure — so it's the only status this translates into {@link
 * LedgerHoldRejectedException}; anything else (5xx, timeout, connection refused) propagates as-is,
 * since order-service never learned what ledger-service actually decided.
 */
@Component
public class LedgerClientImpl implements LedgerClient {

  private final RestClient ledgerRestClient;

  public LedgerClientImpl(RestClient ledgerRestClient) {
    this.ledgerRestClient = ledgerRestClient;
  }

  @Override
  public String placeHold(
      String accountId,
      String orderId,
      AssetType assetType,
      String playerId,
      long amountMinorUnits) {
    try {
      HoldHttpResponse response =
          ledgerRestClient
              .post()
              .uri("/accounts/{accountId}/holds", accountId)
              .body(new PlaceHoldHttpRequest(orderId, assetType, playerId, amountMinorUnits))
              .retrieve()
              .body(HoldHttpResponse.class);
      return response.holdId().toString();
    } catch (HttpClientErrorException.Conflict e) {
      throw new LedgerHoldRejectedException(e.getResponseBodyAsString());
    }
  }

  @Override
  public void releaseHold(String holdId) {
    ledgerRestClient.delete().uri("/holds/{holdId}", holdId).retrieve().toBodilessEntity();
  }
}
