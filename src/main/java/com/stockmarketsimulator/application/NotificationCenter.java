package com.stockmarketsimulator.application;

import java.util.ArrayDeque;
import java.util.List;
import java.util.function.Consumer;

/** Bounded presentation history derived from authoritative payment events. */
public final class NotificationCenter implements Consumer<TickResult> {
  public record Notification(DividendPayment payment) {
    public String message() {
      return "Received "
          + payment.amount()
          + " from "
          + payment.name()
          + " at tick "
          + payment.tick();
    }
  }

  private static final int HISTORY_LIMIT = 100;
  private final ArrayDeque<Notification> history = new ArrayDeque<>();
  private int unread;

  public synchronized void accept(TickResult result) {
    for (var payment : result.payments()) {
      history.addFirst(new Notification(payment));
      if (history.size() > HISTORY_LIMIT) history.removeLast();
      unread = Math.min(history.size(), unread + 1);
    }
  }

  public synchronized int unread() {
    return unread;
  }

  public synchronized List<Notification> history() {
    return List.copyOf(history);
  }

  public synchronized List<Notification> readAll() {
    unread = 0;
    return history();
  }
}
