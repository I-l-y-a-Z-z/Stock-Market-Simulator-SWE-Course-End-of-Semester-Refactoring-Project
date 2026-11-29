package com.stockmarketsimulator.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Nonnegative simulation cash, settled to cents using HALF_UP. */
public record Money(BigDecimal value) implements Comparable<Money> {
  public static final Money ZERO = of("0");

  public Money {
    Objects.requireNonNull(value, "amount");
    if (value.signum() < 0) throw new IllegalArgumentException("Amount cannot be negative");
    value = value.setScale(2, RoundingMode.HALF_UP);
  }

  public static Money of(String value) {
    return new Money(new BigDecimal(value));
  }

  public Money plus(Money other) {
    return new Money(value.add(other.value));
  }

  public Money minus(Money other) {
    return new Money(value.subtract(other.value));
  }

  public int compareTo(Money other) {
    return value.compareTo(other.value);
  }

  public String toString() {
    return value.toPlainString();
  }
}
