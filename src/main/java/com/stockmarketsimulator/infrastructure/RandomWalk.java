package com.stockmarketsimulator.infrastructure;

import com.stockmarketsimulator.application.port.PriceMovement;
import com.stockmarketsimulator.domain.Asset;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.DoubleSupplier;

public final class RandomWalk implements PriceMovement {
  private final DoubleSupplier random;

  public RandomWalk(DoubleSupplier random) {
    this.random = Objects.requireNonNull(random);
  }

  public BigDecimal nextPrice(Asset asset) {
    double sample = random.getAsDouble();
    if (!(sample >= 0 && sample < 1))
      throw new IllegalArgumentException("Random sample must be in [0,1)");
    BigDecimal factor =
        new BigDecimal("0.9").add(BigDecimal.valueOf(sample).multiply(new BigDecimal("0.2")));
    return asset.quote().buy().multiply(factor);
  }
}
