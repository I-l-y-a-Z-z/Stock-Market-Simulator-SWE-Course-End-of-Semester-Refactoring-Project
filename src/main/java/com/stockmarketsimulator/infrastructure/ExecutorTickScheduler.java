package com.stockmarketsimulator.infrastructure;

import com.stockmarketsimulator.application.port.TickScheduler;
import java.time.Duration;
import java.util.concurrent.*;

/** Adapter owns and shuts down its one daemon executor. */
public final class ExecutorTickScheduler implements TickScheduler {
  private final ScheduledExecutorService executor =
      Executors.newSingleThreadScheduledExecutor(
          action -> {
            Thread thread = new Thread(action, "market-tick");
            thread.setDaemon(true);
            return thread;
          });
  private ScheduledFuture<?> task;
  private boolean closed;

  public synchronized void start(Runnable action, Duration period) {
    if (closed) throw new IllegalStateException("Scheduler is closed");
    if (period.toMillis() <= 0) throw new IllegalArgumentException("Tick period must be positive");
    if (task == null)
      task =
          executor.scheduleAtFixedRate(
              action, period.toMillis(), period.toMillis(), TimeUnit.MILLISECONDS);
  }

  public synchronized void close() {
    if (!closed) {
      closed = true;
      if (task != null) task.cancel(false);
      executor.shutdownNow();
    }
  }

  public boolean awaitStopped(Duration timeout) throws InterruptedException {
    return executor.awaitTermination(timeout.toMillis(), TimeUnit.MILLISECONDS);
  }
}
