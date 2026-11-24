package com.stockmarketsimulator.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Holding(AssetId id, int quantity, Money totalCost) {
    public Holding {
        Objects.requireNonNull(id); Objects.requireNonNull(totalCost);
        if(quantity<=0) throw new IllegalArgumentException("Quantity must be positive");
    }
    public BigDecimal averageCost() {
        return totalCost.value().divide(BigDecimal.valueOf(quantity),4,RoundingMode.HALF_UP);
    }
}
