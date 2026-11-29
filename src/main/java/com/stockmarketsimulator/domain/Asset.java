package com.stockmarketsimulator.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

/** Instrument definition and current quote; purchased quantity belongs to Holding. */
public final class Asset {
  private final AssetId id;
  private final String name;
  private final AssetCategory category;
  private final SellPricePolicy sellPolicy;
  private final DividendTerms dividends;
  private final BigDecimal initialPrice;
  private BigDecimal price;

  public Asset(
      AssetId id,
      String name,
      AssetCategory category,
      BigDecimal price,
      SellPricePolicy sellPolicy,
      DividendTerms dividends) {
    this.id = Objects.requireNonNull(id);
    if (name == null || name.isBlank())
      throw new IllegalArgumentException("Asset name is required");
    this.name = name;
    this.category = Objects.requireNonNull(category);
    this.sellPolicy = Objects.requireNonNull(sellPolicy);
    this.dividends = dividends;
    reprice(price);
    this.initialPrice = this.price;
  }

  public AssetId id() {
    return id;
  }

  public String name() {
    return name;
  }

  public AssetCategory category() {
    return category;
  }

  public BigDecimal initialPrice() {
    return initialPrice;
  }

  public Optional<DividendTerms> dividends() {
    return Optional.ofNullable(dividends);
  }

  public Quote quote() {
    return new Quote(
        id,
        price,
        sellPolicy.sellPrice(price).setScale(category.quoteScale(), RoundingMode.HALF_UP));
  }

  /** Application mutation boundary must serialize repricing and trading. */
  public void reprice(BigDecimal next) {
    Objects.requireNonNull(next, "price");
    BigDecimal rounded = next.setScale(category.quoteScale(), RoundingMode.HALF_UP);
    if (next.signum() <= 0 || rounded.signum() <= 0)
      throw new IllegalArgumentException("Price must be positive at quote precision");
    price = rounded;
  }

  public BigDecimal changePercent() {
    return price
        .subtract(initialPrice)
        .multiply(BigDecimal.valueOf(100))
        .divide(initialPrice, 2, RoundingMode.HALF_UP);
  }
}
