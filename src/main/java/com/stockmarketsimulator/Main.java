package com.stockmarketsimulator;

import com.stockmarketsimulator.bootstrap.Demo;
import com.stockmarketsimulator.bootstrap.Sessions;
import com.stockmarketsimulator.presentation.cli.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public final class Main {
  private Main() {}

  public static void main(String[] args) {
    if (args.length == 1 && args[0].equals("--demo")) {
      Demo.run(new PrintWriter(System.out, true));
      return;
    }
    if (args.length > 0 && !args[0].equals("--cli")) {
      System.out.println("Usage: java -jar stock-market-simulator.jar [--cli | --demo | --help]");
      return;
    }
    PrintWriter out = new PrintWriter(System.out, true);
    try {
      new ConsoleApplication(
              new InputStreamReader(System.in, StandardCharsets.UTF_8),
              out,
              PlatformTerminal.detect(out),
              Sessions::create)
          .run();
    } catch (IOException error) {
      System.err.println("Unable to read input: " + error.getMessage());
    }
  }
}
