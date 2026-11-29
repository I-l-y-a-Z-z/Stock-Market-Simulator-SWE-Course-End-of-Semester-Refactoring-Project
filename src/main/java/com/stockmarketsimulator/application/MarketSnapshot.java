package com.stockmarketsimulator.application;

import com.stockmarketsimulator.domain.*;
import java.math.BigDecimal;
import java.util.List;

public record MarketSnapshot(
    String username,
    Money balance,
    long tick,
    List<AssetView> assets,
    List<PositionView> positions) {
  public MarketSnapshot {
    assets = List.copyOf(assets);
    positions = List.copyOf(positions);
  }

  public record AssetView(
      AssetId id,
      String name,
      AssetCategory category,
      BigDecimal buy,
      BigDecimal sell,
      BigDecimal changePercent) {}

  public record PositionView(
      AssetId id,
      String name,
      int quantity,
      Money totalCost,
      BigDecimal averageCost,
      Money currentValue) {}
}
