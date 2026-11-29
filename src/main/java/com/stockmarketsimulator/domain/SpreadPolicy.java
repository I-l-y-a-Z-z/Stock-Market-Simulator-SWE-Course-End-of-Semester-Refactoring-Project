package com.stockmarketsimulator.domain;

import java.math.BigDecimal;

/** Strategy implementations for the two existing sell-spread rules. */
public enum SpreadPolicy implements SellPricePolicy {
  STANDARD("0.90"),
  CRYPTO("0.80");
  private final BigDecimal multiplier;

  SpreadPolicy(String multiplier) {
    this.multiplier = new BigDecimal(multiplier);
  }

  public BigDecimal sellPrice(BigDecimal buyPrice) {
    return buyPrice.multiply(multiplier);
  }
}
