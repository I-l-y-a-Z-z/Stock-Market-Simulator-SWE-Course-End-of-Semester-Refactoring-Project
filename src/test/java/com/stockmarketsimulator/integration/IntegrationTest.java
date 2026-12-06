package com.stockmarketsimulator.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.bootstrap.Demo;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import com.stockmarketsimulator.presentation.cli.ConsoleApplication;
import com.stockmarketsimulator.support.SessionFixtures;
import java.io.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IntegrationTest {
  @Test
  void ticksAndTradesShareOneAtomicMutationBoundary() throws Exception {
    var market = SeededMarketFactory.create();
    var account = new Account("Ada", Money.of("1000000"));
    var trades = new TradingService(account, market);
    var engine =
        new MarketEngine(
            account,
            market,
            new DividendService(account, market),
            a -> a.quote().buy(),
            bound -> 0);
    var executor = Executors.newFixedThreadPool(2);
    var start = new CountDownLatch(1);
    try {
      var ticking =
          executor.submit(
              () -> {
                start.await();
                for (int i = 0; i < 100; i++) engine.advance();
                return null;
              });
      var trading =
          executor.submit(
              () -> {
                start.await();
                for (int i = 0; i < 100; i++) {
                  trades.buy(new AssetId("MSFT"), 1);
                  trades.sellAll(new AssetId("MSFT"));
                }
                return null;
              });
      start.countDown();
      ticking.get(10, TimeUnit.SECONDS);
      trading.get(10, TimeUnit.SECONDS);
      assertEquals(100, engine.snapshot().tick());
      assertEquals(Money.of("997643.00"), engine.snapshot().balance());
      assertTrue(engine.snapshot().positions().isEmpty());
    } finally {
      executor.shutdownNow();
      assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
    }
  }

  @Test
  void thousandsOfBackOperationsDoNotGrowTheCallStack() throws Exception {
    var out = new StringWriter();
    var input = new StringReader("Ada\n1000\n" + "1\n0\n".repeat(2000) + "0\n");
    new ConsoleApplication(input, new PrintWriter(out), () -> {}, SessionFixtures::manual).run();
    assertTrue(out.toString().endsWith("Goodbye\n") || out.toString().endsWith("Goodbye\r\n"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"", "Ada\n", "Ada\n1000\n2\n", "Ada\n1000\n2\n1\nMSFT\n", "Ada\n1000\n1\n"})
  void eofAtEveryPromptClosesTheSession(String input) throws Exception {
    var out = new StringWriter();
    new ConsoleApplication(
            new StringReader(input), new PrintWriter(out), () -> {}, SessionFixtures::manual)
        .run();
    assertTrue(out.toString().contains("Goodbye"));
  }

  @Test
  void headlessDemoIsFiniteAndRepeatable() {
    var first = new StringWriter();
    var second = new StringWriter();
    var state = Demo.run(new PrintWriter(first));
    Demo.run(new PrintWriter(second));
    assertEquals(first.toString(), second.toString());
    assertEquals(10, state.tick());
    assertEquals(1, state.positions().size());
    assertTrue(first.toString().contains("Received 0.57"));
  }
}
