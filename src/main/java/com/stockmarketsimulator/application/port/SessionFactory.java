package com.stockmarketsimulator.application.port;

import com.stockmarketsimulator.application.SimulationSession;
import com.stockmarketsimulator.domain.Money;

@FunctionalInterface
public interface SessionFactory {
  SimulationSession create(String name, Money balance);
}
