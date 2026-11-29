package com.stockmarketsimulator.application.port;

import com.stockmarketsimulator.domain.Asset;
import java.math.BigDecimal;

@FunctionalInterface
public interface PriceMovement {
  BigDecimal nextPrice(Asset asset);
}
