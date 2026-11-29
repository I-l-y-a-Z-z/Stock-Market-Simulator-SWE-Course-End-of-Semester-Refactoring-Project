package com.stockmarketsimulator.application;

import com.stockmarketsimulator.application.port.TickScheduler;
import java.time.Duration;
import java.util.Objects;
import java.util.function.Consumer;

public final class MarketRunner implements AutoCloseable {
  private final MarketEngine engine;
  private final TickScheduler scheduler;
  private final Duration period;
  private final Consumer<String> errors;
  private boolean started;
  private boolean closed;

  public MarketRunner(
      MarketEngine engine, TickScheduler scheduler, Duration period, Consumer<String> errors) {
    this.engine = Objects.requireNonNull(engine);
    this.scheduler = Objects.requireNonNull(scheduler);
    this.period = Objects.requireNonNull(period);
    this.errors = Objects.requireNonNull(errors);
    if (period.toMillis() <= 0) throw new IllegalArgumentException("Tick period must be positive");
  }

  public synchronized void start() {
    if (closed) throw new IllegalStateException("Simulation is closed");
    if (started) return;
    scheduler.start(
        () -> {
          try {
            engine.advance();
          } catch (RuntimeException e) {
            errors.accept("Market update failed: " + e.getMessage());
          }
        },
        period);
    started = true;
  }

  public synchronized void close() {
    if (!closed) {
      closed = true;
      scheduler.close();
    }
  }
}
