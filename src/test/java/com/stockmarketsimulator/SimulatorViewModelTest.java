package com.stockmarketsimulator;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.presentation.SimulatorViewModel;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class SimulatorViewModelTest {
  @Test
  void invalidViewCommandsLeaveAuthoritativeStateUnchanged() {
    try (var model =
        new SimulatorViewModel(ConsoleApplicationTest.manual("Ada", Money.of("1000")))) {
      var before = model.snapshot();
      assertFalse(model.buy("MSFT", "-1"));
      assertEquals(before.balance(), model.snapshot().balance());
      assertFalse(model.buy(null, "1"));
      assertFalse(model.buy("MSFT", "wrong"));
      assertFalse(model.sell("MSFT"));
      assertTrue(model.buy("msft", "2"));
      assertEquals(2, model.snapshot().positions().get(0).quantity());
      assertTrue(model.sell("MSFT"));
      assertEquals(Money.of("952.86"), model.snapshot().balance());
      assertTrue(model.status().contains("Sold"));
    }
  }

  @Test
  void refreshSubscriptionAndClosureHaveExplicitLifetimes() {
    var session = ConsoleApplicationTest.manual("Ada", Money.of("1000"));
    var model = new SimulatorViewModel(session);
    var refreshes = new AtomicInteger();
    var subscription = model.subscribe(refreshes::incrementAndGet);
    model.start();
    session.engine().advance();
    assertEquals(1, refreshes.get());
    subscription.close();
    session.engine().advance();
    assertEquals(1, refreshes.get());
    model.close();
    model.close();
    assertTrue(model.isClosed());
    assertThrows(IllegalStateException.class, model::snapshot);
  }
}
