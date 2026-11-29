package com.stockmarketsimulator.application;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** Session-scoped Observer dispatch. One failing view cannot stop other listeners. */
public final class MarketEvents {
  @FunctionalInterface
  public interface Subscription extends AutoCloseable {
    void close();
  }

  private final CopyOnWriteArrayList<Consumer<TickResult>> listeners = new CopyOnWriteArrayList<>();
  private volatile RuntimeException lastFailure;

  public Subscription subscribe(Consumer<TickResult> listener) {
    Objects.requireNonNull(listener);
    listeners.add(listener);
    AtomicBoolean active = new AtomicBoolean(true);
    return () -> {
      if (active.compareAndSet(true, false)) listeners.remove(listener);
    };
  }

  public void publish(TickResult result) {
    for (var listener : listeners) {
      try {
        listener.accept(result);
      } catch (RuntimeException failure) {
        lastFailure = failure;
      }
    }
  }

  public Optional<RuntimeException> lastFailure() {
    return Optional.ofNullable(lastFailure);
  }
}
