package com.stockmarketsimulator.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record Quote(AssetId id, BigDecimal buy, BigDecimal sell) {
  public Quote {
    Objects.requireNonNull(id);
    Objects.requireNonNull(buy);
    Objects.requireNonNull(sell);
    if (buy.signum() <= 0 || sell.signum() < 0) throw new IllegalArgumentException("Invalid quote");
  }

  public Money cost(int quantity) {
    return new Money(buy.multiply(BigDecimal.valueOf(quantity)));
  }

  public Money proceeds(int quantity) {
    return new Money(sell.multiply(BigDecimal.valueOf(quantity)));
  }
}
