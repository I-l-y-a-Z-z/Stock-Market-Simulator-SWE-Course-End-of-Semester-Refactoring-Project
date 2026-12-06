package com.stockmarketsimulator.presentation.cli;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.support.SessionFixtures;
import java.io.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class ConsoleApplicationTest {
  @Test
  void buysAndSellsThroughIterativeMenus() throws Exception {
    var reference = new AtomicReference<SimulationSession>();
    var output = new StringWriter();
    String input = "Ada\n1000\n2\n1\nMSFT\n2\n0\n0\n1\nMSFT\n0\n0\n";
    new ConsoleApplication(
            new StringReader(input),
            new PrintWriter(output),
            () -> {},
            (name, balance) -> {
              var session = SessionFixtures.manual(name, balance);
              reference.set(session);
              return session;
            })
        .run();
    assertTrue(output.toString().contains("Bought 2 MSFT"));
    assertTrue(output.toString().contains("Sold 2 MSFT"));
    assertEquals(Money.of("952.86"), reference.get().snapshot().balance());
    assertTrue(reference.get().snapshot().positions().isEmpty());
  }

  @Test
  void invalidInputAndEofAreSafe() throws Exception {
    var output = new StringWriter();
    new ConsoleApplication(
            new StringReader("\nAda\n-1\nwrong\n1000\nwrong\n2\n9\n0\n"),
            new PrintWriter(output),
            () -> {},
            SessionFixtures::manual)
        .run();
    assertTrue(output.toString().contains("Invalid"));
    assertTrue(output.toString().contains("Goodbye"));
  }

  @Test
  void dividendCatalogueShowsPaymentTerms() throws Exception {
    var output = new StringWriter();
    new ConsoleApplication(
            new StringReader("Ada\n1000\n2\n5\n0\n0\n0\n"),
            new PrintWriter(output),
            () -> {},
            SessionFixtures::manual)
        .run();
    assertTrue(output.toString().contains("Dividend 0.0566 per share every 10 ticks"));
  }

  @Test
  void redirectedAndDumbTerminalsDoNotClear() {
    var output = new StringWriter();
    new PlatformTerminal(
            false, "Linux", "xterm", new PrintWriter(output), () -> fail("Windows invoked"))
        .clear();
    new PlatformTerminal(
            true, "Linux", "dumb", new PrintWriter(output), () -> fail("Windows invoked"))
        .clear();
    assertEquals("", output.toString());
    new PlatformTerminal(
            true, "Linux", "xterm", new PrintWriter(output), () -> fail("Windows invoked"))
        .clear();
    assertEquals("\033[H\033[2J", output.toString());
  }
}
