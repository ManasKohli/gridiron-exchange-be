package com.gridiron.exchange.marketdata.controller;

import com.gridiron.exchange.marketdata.service.PriceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PriceController {

  private final PriceService priceService;

  public PriceController(PriceService priceService) {
    this.priceService = priceService;
  }

  @GetMapping("/players/{playerId}/price")
  public PriceResponse getLastPrice(@PathVariable String playerId) {
    return PriceResponse.from(priceService.getLastPrice(playerId));
  }
}
