package com.stockmarketsimulator.support;

import com.stockmarketsimulator.application.SimulationSession;
import com.stockmarketsimulator.application.port.TickScheduler;
import com.stockmarketsimulator.domain.Account;
import com.stockmarketsimulator.domain.Money;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import java.time.Duration;

/** Shared deterministic session setup for service and presentation tests. */
public final class SessionFixtures {
  private SessionFixtures() {}

  public static SimulationSession manual(String name, Money balance) {
    TickScheduler scheduler =
        new TickScheduler() {
          public void start(Runnable action, Duration period) {}

          public void close() {}
        };
    return new SimulationSession(
        new Account(name, balance),
        SeededMarketFactory.create(),
        a -> a.quote().buy(),
        bound -> 0,
        scheduler,
        error -> {
          throw new AssertionError(error);
        });
  }
}
