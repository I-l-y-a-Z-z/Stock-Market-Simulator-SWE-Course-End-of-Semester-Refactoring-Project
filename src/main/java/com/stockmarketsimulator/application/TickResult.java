package com.stockmarketsimulator.application;

import java.util.List;

public record TickResult(long tick, List<DividendPayment> payments) {
  public TickResult {
    payments = List.copyOf(payments);
  }
}
