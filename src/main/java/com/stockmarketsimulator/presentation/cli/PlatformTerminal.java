package com.stockmarketsimulator.presentation.cli;

import java.io.IOException;
import java.io.PrintWriter;

/** Optional OS console operations are kept out of simulation rules. */
public final class PlatformTerminal implements Terminal {
  private final boolean interactive;
  private final String os;
  private final String term;
  private final PrintWriter out;
  private final Runnable windowsClear;

  public PlatformTerminal(
      boolean interactive, String os, String term, PrintWriter out, Runnable windowsClear) {
    this.interactive = interactive;
    this.os = os;
    this.term = term;
    this.out = out;
    this.windowsClear = windowsClear;
  }

  public static PlatformTerminal detect(PrintWriter out) {
    return new PlatformTerminal(
        System.console() != null,
        System.getProperty("os.name", ""),
        System.getenv("TERM"),
        out,
        () -> {
          try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
          } catch (IOException ignored) {
            /* Optional clearing must not prevent trading. */
          } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
          }
        });
  }

  public void clear() {
    if (!interactive) return;
    if (os.startsWith("Windows")) windowsClear.run();
    else if (term != null && !term.equalsIgnoreCase("dumb")) {
      out.print("\033[H\033[2J");
      out.flush();
    }
  }
}
