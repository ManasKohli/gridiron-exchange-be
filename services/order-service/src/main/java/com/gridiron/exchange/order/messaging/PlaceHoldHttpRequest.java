package com.gridiron.exchange.order.messaging;

import com.gridiron.exchange.order.model.AssetType;

/**
 * Wire shape for ledger-service's {@code POST /accounts/{accountId}/holds} body. Field names mirror
 * ledger-service's own {@code PlaceHoldRequest} exactly — the two services aren't allowed to share
 * a Java type (database-per-service, separate deployables), only this wire contract.
 */
record PlaceHoldHttpRequest(
    String orderId, AssetType assetType, String playerId, long amountMinorUnits) {}
