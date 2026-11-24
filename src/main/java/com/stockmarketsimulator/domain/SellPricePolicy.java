package com.stockmarketsimulator.domain;

import java.math.BigDecimal;

@FunctionalInterface
public interface SellPricePolicy {
    BigDecimal sellPrice(BigDecimal buyPrice);
}
