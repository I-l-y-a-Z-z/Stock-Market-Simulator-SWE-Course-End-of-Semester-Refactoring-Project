package com.stockmarketsimulator.bootstrap;

import com.stockmarketsimulator.application.SimulationSession;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.*;
import java.util.random.RandomGenerator;

/** Composition root; infrastructure choices stay outside domain/application code. */
public final class Sessions {
  private Sessions() {}

  public static SimulationSession create(String name, Money balance) {
    return seeded(name, balance, RandomGenerator.getDefault());
  }

  public static SimulationSession seeded(String name, Money balance, RandomGenerator random) {
    return new SimulationSession(
        new Account(name, balance),
        SeededMarketFactory.create(),
        new RandomWalk(random::nextDouble),
        random::nextInt,
        new ExecutorTickScheduler(),
        System.err::println);
  }
}
