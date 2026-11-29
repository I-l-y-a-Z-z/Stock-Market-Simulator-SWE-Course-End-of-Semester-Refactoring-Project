package com.stockmarketsimulator.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record DividendTerms(int interval, BigDecimal perShare) {
  public DividendTerms {
    Objects.requireNonNull(perShare, "per-share dividend");
    if (interval <= 0 || perShare.signum() < 0)
      throw new IllegalArgumentException("Invalid dividend terms");
  }

  public boolean due(long tick) {
    return tick > 0 && tick % interval == 0;
  }
}
