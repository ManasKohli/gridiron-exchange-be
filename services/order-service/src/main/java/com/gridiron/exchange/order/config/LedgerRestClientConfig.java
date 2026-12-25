package com.gridiron.exchange.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** The {@link RestClient} {@code LedgerClientImpl} uses to call ledger-service. */
@Configuration
public class LedgerRestClientConfig {

  @Bean
  public RestClient ledgerRestClient(@Value("${ledger-service.base-url}") String baseUrl) {
    return RestClient.builder().baseUrl(baseUrl).build();
  }
}
