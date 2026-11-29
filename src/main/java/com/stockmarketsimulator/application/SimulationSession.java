package com.stockmarketsimulator.application;

import com.stockmarketsimulator.application.port.*;
import com.stockmarketsimulator.domain.Account;
import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;

/** One account and one lifecycle shared by any presentation adapter. */
public final class SimulationSession implements AutoCloseable {
  public static final Duration TICK_PERIOD = Duration.ofMillis(1500);
  private final MarketEngine engine;
  private final TradingService trades;
  private final NotificationCenter notifications = new NotificationCenter();
  private final MarketRunner runner;
  private final MarketEvents.Subscription notificationSubscription;

  public SimulationSession(
      Account account,
      MarketCatalog market,
      PriceMovement movement,
      IntUnaryOperator selection,
      TickScheduler scheduler,
      Consumer<String> errors) {
    trades = new TradingService(account, market);
    engine =
        new MarketEngine(
            account, market, new DividendService(account, market), movement, selection);
    notificationSubscription = engine.events().subscribe(notifications);
    runner = new MarketRunner(engine, scheduler, TICK_PERIOD, errors);
  }

  public void start() {
    runner.start();
  }

  public TradingService trades() {
    return trades;
  }

  public MarketEngine engine() {
    return engine;
  }

  public MarketSnapshot snapshot() {
    return engine.snapshot();
  }

  public NotificationCenter notifications() {
    return notifications;
  }

  public void close() {
    runner.close();
    notificationSubscription.close();
  }
}
