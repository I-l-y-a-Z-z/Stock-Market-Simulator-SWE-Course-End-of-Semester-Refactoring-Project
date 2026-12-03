package com.stockmarketsimulator.presentation.cli;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.application.port.SessionFactory;
import com.stockmarketsimulator.domain.*;
import java.io.*;
import java.util.Locale;

/** Iterative navigation with one reader; background ticks never redraw prompts. */
public final class ConsoleApplication {
  private final BufferedReader input;
  private final PrintWriter out;
  private final Terminal terminal;
  private final SessionFactory sessions;
  private boolean eof;

  public ConsoleApplication(
      Reader input, PrintWriter out, Terminal terminal, SessionFactory sessions) {
    this.input = new BufferedReader(input);
    this.out = out;
    this.terminal = terminal;
    this.sessions = sessions;
  }

  public void run() throws IOException {
    out.println("Stock Market Simulator — simulated data, no real trades");
    try {
      setup();
    } finally {
      out.println("Goodbye");
      out.flush();
    }
  }

  private void setup() throws IOException {
    String name;
    do {
      name = read("Username: ");
      if (eof) return;
      if (name.isBlank()) out.println("Invalid username");
    } while (name.isBlank());
    Money balance = null;
    while (!eof && balance == null) {
      String text = read("Starting balance: ");
      if (eof) return;
      try {
        balance = Money.of(text);
      } catch (IllegalArgumentException invalid) {
        out.println("Invalid balance: enter a nonnegative decimal");
      }
    }
    try (SimulationSession session = sessions.create(name, balance)) {
      session.start();
      mainMenu(session);
    }
  }

  private void mainMenu(SimulationSession session) throws IOException {
    while (!eof) {
      terminal.clear();
      var snapshot = session.snapshot();
      out.println(
          snapshot.username()
              + " | Balance: "
              + snapshot.balance()
              + " | Tick: "
              + snapshot.tick());
      out.println(
          "1 Portfolio | 2 Assets | 3 Notifications ("
              + session.notifications().unread()
              + " new) | 0 Exit");
      String choice = read("Choice: ");
      if (back(choice)) return;
      switch (choice) {
        case "1" -> portfolio(session);
        case "2" -> categories(session);
        case "3" -> {
          var notifications = session.notifications().readAll();
          if (notifications.isEmpty()) out.println("No dividends received");
          notifications.forEach(n -> out.println(n.message()));
        }
        default -> out.println("Invalid option");
      }
    }
  }

  private void categories(SimulationSession session) throws IOException {
    while (!eof) {
      var categories = AssetCategory.values();
      for (int i = 0; i < categories.length; i++)
        out.println((i + 1) + " " + categories[i].label());
      String choice = read("Category (0 back): ");
      if (back(choice)) return;
      try {
        int index = Integer.parseInt(choice) - 1;
        if (index < 0 || index >= categories.length)
          throw new IllegalArgumentException("Unknown category");
        assets(session, categories[index]);
      } catch (IllegalArgumentException invalid) {
        out.println("Invalid category");
      }
    }
  }

  private void assets(SimulationSession session, AssetCategory category) throws IOException {
    while (!eof) {
      var assets =
          session.snapshot().assets().stream().filter(a -> a.category() == category).toList();
      assets.forEach(
          a ->
              out.println(
                  a.id()
                      + " | "
                      + a.name()
                      + " | Buy "
                      + a.buy()
                      + " | Sell "
                      + a.sell()
                      + " | "
                      + a.changePercent()
                      + "%"
                      + a.dividends()
                          .map(
                              terms ->
                                  " | Dividend "
                                      + terms.perShare()
                                      + " per share every "
                                      + terms.interval()
                                      + " ticks")
                          .orElse("")));
      String selected = read("Buy asset id (0 back): ");
      if (back(selected)) return;
      try {
        AssetId id = id(selected);
        if (assets.stream().noneMatch(a -> a.id().equals(id)))
          throw new IllegalArgumentException("Choose an asset in this category");
        String quantity = read("Quantity: ");
        if (eof) return;
        var receipt = session.trades().buy(id, Integer.parseInt(quantity));
        out.println("Bought " + receipt.quantity() + " " + id + " for " + receipt.value());
      } catch (IllegalArgumentException invalid) {
        out.println("Invalid request: " + invalid.getMessage());
      }
    }
  }

  private void portfolio(SimulationSession session) throws IOException {
    while (!eof) {
      var positions = session.snapshot().positions();
      if (positions.isEmpty()) out.println("You do not own any assets");
      positions.forEach(
          p ->
              out.println(
                  p.id()
                      + " | "
                      + p.name()
                      + " | Quantity "
                      + p.quantity()
                      + " | Cost "
                      + p.totalCost()
                      + " | Sell value "
                      + p.currentValue()));
      String selected = read("Sell asset id (0 back): ");
      if (back(selected)) return;
      try {
        var receipt = session.trades().sellAll(id(selected));
        out.println("Sold " + receipt.quantity() + " " + receipt.id() + " for " + receipt.value());
      } catch (IllegalArgumentException invalid) {
        out.println("Invalid request: " + invalid.getMessage());
      }
    }
  }

  private String read(String prompt) throws IOException {
    out.print(prompt);
    out.flush();
    String value = input.readLine();
    if (value == null) eof = true;
    return value == null ? null : value.trim();
  }

  private static boolean back(String value) {
    return value == null || value.equals("0") || value.equalsIgnoreCase("q");
  }

  private static AssetId id(String value) {
    return new AssetId(value.toUpperCase(Locale.ROOT));
  }
}
