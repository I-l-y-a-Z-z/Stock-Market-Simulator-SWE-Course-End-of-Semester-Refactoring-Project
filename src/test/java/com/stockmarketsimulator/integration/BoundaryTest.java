package com.stockmarketsimulator.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.application.port.TickScheduler;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BoundaryTest {
  @Test
  void quantityOverflowCannotPartiallyDebitCash() {
    var account = new Account("Ada", Money.of("1000000000000"));
    var market = SeededMarketFactory.create();
    var trades = new TradingService(account, market);
    var id = new AssetId("XRP");
    trades.buy(id, Integer.MAX_VALUE);
    var balance = account.balance();
    var holdings = account.holdings();
    assertThrows(IllegalArgumentException.class, () -> trades.buy(id, 1));
    assertEquals(balance, account.balance());
    assertEquals(holdings, account.holdings());
  }

  @Test
  void subCentPurchasesCannotCreateFreeHoldings() {
    var account = new Account("Ada", Money.of("1"));
    var market = SeededMarketFactory.create();
    var id = new AssetId("USD:EUR");
    market.asset(id).reprice(new BigDecimal("0.0001"));
    var trades = new TradingService(account, market);
    assertThrows(IllegalArgumentException.class, () -> trades.buy(id, 1));
    assertEquals(Money.of("1"), account.balance());
    assertTrue(account.holdings().isEmpty());
    assertEquals(Money.of("0.01"), trades.buy(id, 100).value());
    assertThrows(
        IllegalArgumentException.class, () -> market.asset(id).reprice(new BigDecimal("0.00001")));
  }

  @Test
  void alternativePricingStrategyNeedsNoTradingServiceModification() {
    var id = new AssetId("HALF");
    var asset =
        new Asset(
            id,
            "Alternate spread",
            AssetCategory.STOCK,
            new BigDecimal("10"),
            buy -> buy.multiply(new BigDecimal("0.5")),
            null);
    var account = new Account("Ada", Money.of("100"));
    var trades = new TradingService(account, new InMemoryMarketCatalog(List.of(asset)));
    trades.buy(id, 2);
    assertEquals(Money.of("10"), trades.sellAll(id).value());
    assertEquals(Money.of("90"), account.balance());
  }

  @Test
  void invalidQuotesAndDefinitionsFailBeforeTrading() {
    var id = new AssetId("BAD");
    assertThrows(IllegalArgumentException.class, () -> new AssetId(null));
    assertThrows(IllegalArgumentException.class, () -> new Account(null, Money.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> new Asset(id, "", AssetCategory.STOCK, BigDecimal.ONE, SpreadPolicy.STANDARD, null));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new Asset(id, null, AssetCategory.STOCK, BigDecimal.ONE, SpreadPolicy.STANDARD, null));
    assertThrows(
        IllegalArgumentException.class, () -> new Quote(id, BigDecimal.ZERO, BigDecimal.ZERO));
    var broken =
        new Asset(
            id,
            "Broken policy",
            AssetCategory.STOCK,
            BigDecimal.ONE,
            buy -> new BigDecimal("-1"),
            null);
    var account = new Account("Ada", Money.of("10"));
    var trades = new TradingService(account, new InMemoryMarketCatalog(List.of(broken)));
    assertThrows(IllegalArgumentException.class, () -> trades.buy(id, 1));
    assertEquals(Money.of("10"), account.balance());
    assertTrue(account.holdings().isEmpty());
  }

  @Test
  void badPriceSelectionAndSchedulerErrorsRemainObservable() {
    var account = new Account("Ada", Money.ZERO);
    var market = SeededMarketFactory.create();
    for (int invalid : new int[] {-1, 24}) {
      var engine =
          new MarketEngine(
              account,
              market,
              new DividendService(account, market),
              a -> a.quote().buy(),
              bound -> invalid);
      assertThrows(IllegalArgumentException.class, engine::advance);
      assertEquals(0, engine.tick());
    }
    class ManualScheduler implements TickScheduler {
      Runnable action;

      public void start(Runnable action, Duration period) {
        this.action = action;
      }

      public void close() {}
    }
    var scheduler = new ManualScheduler();
    var errors = new ArrayList<String>();
    var engine =
        new MarketEngine(
            account,
            market,
            new DividendService(account, market),
            a -> BigDecimal.ZERO,
            bound -> 0);
    assertThrows(
        IllegalArgumentException.class,
        () -> new MarketRunner(engine, scheduler, Duration.ZERO, errors::add));
    try (var runner = new MarketRunner(engine, scheduler, Duration.ofMillis(1), errors::add)) {
      runner.start();
      scheduler.action.run();
      assertEquals(0, engine.tick());
      assertEquals(1, errors.size());
      assertTrue(errors.get(0).contains("Price must be positive"));
    }
  }
}
