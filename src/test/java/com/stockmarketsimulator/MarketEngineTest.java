package com.stockmarketsimulator;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.application.port.TickScheduler;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class MarketEngineTest {
  @Test
  void ticksAndDividendsAreIndependentOfScreens() {
    var market = SeededMarketFactory.create();
    var account = new Account("Ada", Money.of("1000"));
    new TradingService(account, market).buy(new AssetId("BP"), 2);
    var before = account.balance();
    var engine =
        new MarketEngine(
            account,
            market,
            new DividendService(account, market),
            a -> a.quote().buy(),
            bound -> 0);
    for (int i = 1; i <= 10; i++) assertEquals(i, engine.advance().tick());
    assertEquals(before.plus(Money.of("0.11")), account.balance());
    assertEquals(10, engine.tick());
  }

  @Test
  void failedPriceUpdateDoesNotAdvanceTime() {
    var market = SeededMarketFactory.create();
    var account = new Account("Ada", Money.ZERO);
    var engine =
        new MarketEngine(
            account,
            market,
            new DividendService(account, market),
            a -> BigDecimal.ZERO,
            bound -> 0);
    assertThrows(IllegalArgumentException.class, engine::advance);
    assertEquals(0, engine.tick());
  }

  @Test
  void runnerStartsOnlyOnceAndStopsOwnedScheduler() {
    class FakeScheduler implements TickScheduler {
      Runnable action;
      int starts;
      boolean closed;

      public void start(Runnable action, Duration period) {
        this.action = action;
        starts++;
      }

      public void close() {
        closed = true;
      }
    }
    var market = SeededMarketFactory.create();
    var account = new Account("Ada", Money.ZERO);
    var engine =
        new MarketEngine(
            account,
            market,
            new DividendService(account, market),
            a -> a.quote().buy(),
            bound -> 0);
    var scheduler = new FakeScheduler();
    var errors = new ArrayList<String>();
    var runner = new MarketRunner(engine, scheduler, Duration.ofMillis(1500), errors::add);
    runner.start();
    runner.start();
    scheduler.action.run();
    assertEquals(1, scheduler.starts);
    assertEquals(1, engine.tick());
    assertTrue(errors.isEmpty());
    runner.close();
    runner.close();
    assertTrue(scheduler.closed);
    assertThrows(IllegalStateException.class, runner::start);
  }

  @Test
  void realSchedulerCanBeStoppedWithoutSleepBasedAssertions() throws Exception {
    var scheduler = new ExecutorTickScheduler();
    var fired = new CountDownLatch(1);
    try {
      scheduler.start(fired::countDown, Duration.ofMillis(5));
      assertTrue(fired.await(2, TimeUnit.SECONDS));
    } finally {
      scheduler.close();
    }
    assertTrue(scheduler.awaitStopped(Duration.ofSeconds(2)));
  }

  @Test
  void randomWalkHasControlledBoundsAndRejectsInvalidSamples() {
    var asset = SeededMarketFactory.create().asset(new AssetId("MSFT"));
    assertEquals(0, new BigDecimal("212.175").compareTo(new RandomWalk(() -> 0).nextPrice(asset)));
    assertEquals(
        0, new BigDecimal("235.750").compareTo(new RandomWalk(() -> 0.5).nextPrice(asset)));
    assertThrows(IllegalArgumentException.class, () -> new RandomWalk(() -> 1).nextPrice(asset));
  }
}
