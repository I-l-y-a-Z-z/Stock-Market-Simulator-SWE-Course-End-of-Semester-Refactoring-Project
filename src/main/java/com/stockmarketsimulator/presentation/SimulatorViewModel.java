package com.stockmarketsimulator.presentation;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.domain.AssetId;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Presentation model usable without starting a JavaFX runtime. */
public final class SimulatorViewModel implements AutoCloseable {
  private final SimulationSession session;
  private volatile boolean closed;
  private String status = "Ready";

  public SimulatorViewModel(SimulationSession session) {
    this.session = Objects.requireNonNull(session);
  }

  public void start() {
    ensureOpen();
    session.start();
  }

  public boolean isClosed() {
    return closed;
  }

  public MarketSnapshot snapshot() {
    ensureOpen();
    return session.snapshot();
  }

  public String status() {
    return status;
  }

  public int unread() {
    return session.notifications().unread();
  }

  public List<NotificationCenter.Notification> notifications() {
    return session.notifications().history();
  }

  public void markNotificationsRead() {
    session.notifications().readAll();
  }

  public MarketEvents.Subscription subscribe(Runnable refresh) {
    ensureOpen();
    Objects.requireNonNull(refresh);
    return session.engine().events().subscribe(result -> refresh.run());
  }

  public boolean buy(String id, String quantity) {
    ensureOpen();
    try {
      TradeReceipt receipt = session.trades().buy(parseId(id), Integer.parseInt(quantity));
      status = "Bought " + receipt.quantity() + " " + receipt.id() + " for " + receipt.value();
      return true;
    } catch (IllegalArgumentException invalid) {
      status = invalid.getMessage();
      return false;
    }
  }

  public boolean sell(String id) {
    ensureOpen();
    try {
      TradeReceipt receipt = session.trades().sellAll(parseId(id));
      status = "Sold " + receipt.quantity() + " " + receipt.id() + " for " + receipt.value();
      return true;
    } catch (IllegalArgumentException invalid) {
      status = invalid.getMessage();
      return false;
    }
  }

  private static AssetId parseId(String id) {
    if (id == null || id.isBlank()) throw new IllegalArgumentException("Choose an asset");
    return new AssetId(id.trim().toUpperCase(Locale.ROOT));
  }

  private void ensureOpen() {
    if (closed) throw new IllegalStateException("Session is closed");
  }

  public void close() {
    if (!closed) {
      closed = true;
      session.close();
    }
  }
}
