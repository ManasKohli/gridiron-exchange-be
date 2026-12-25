package com.gridiron.exchange.order.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

/** Only the field order-service needs from ledger-service's {@code HoldResponse}. */
@JsonIgnoreProperties(ignoreUnknown = true)
record HoldHttpResponse(UUID holdId) {}
