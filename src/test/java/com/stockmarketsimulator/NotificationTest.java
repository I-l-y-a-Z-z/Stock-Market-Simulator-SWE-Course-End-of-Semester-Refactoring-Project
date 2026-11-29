package com.stockmarketsimulator;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class NotificationTest {
  @Test
  void notificationsUseTheCreditedAmountAndCanBeRead() {
    var market = SeededMarketFactory.create();
    var account = new Account("Ada", Money.of("1000"));
    new TradingService(account, market).buy(new AssetId("BP"), 2);
    var engine =
        new MarketEngine(
            account,
            market,
            new DividendService(account, market),
            a -> a.quote().buy(),
            bound -> 0);
    var center = new NotificationCenter();
    var subscription = engine.events().subscribe(center);
    var before = engine.snapshot();
    for (int i = 0; i < 10; i++) engine.advance();
    assertEquals(1, center.unread());
    assertEquals(Money.of("0.11"), center.history().get(0).payment().amount());
    assertTrue(center.readAll().get(0).message().contains("0.11"));
    assertEquals(0, center.unread());
    assertEquals(before.balance().plus(Money.of("0.11")), engine.snapshot().balance());
    assertEquals(0, before.tick());
    assertThrows(UnsupportedOperationException.class, () -> before.assets().clear());
    subscription.close();
    subscription.close();
    for (int i = 0; i < 10; i++) engine.advance();
    assertEquals(1, center.history().size());
  }

  @Test
  void brokenObserverDoesNotStarveOtherObservers() {
    var events = new MarketEvents();
    var delivered = new ArrayList<Long>();
    events.subscribe(
        result -> {
          throw new IllegalStateException("view failed");
        });
    events.subscribe(result -> delivered.add(result.tick()));
    events.publish(new TickResult(1, List.of()));
    assertEquals(List.of(1L), delivered);
    assertEquals("view failed", events.lastFailure().orElseThrow().getMessage());
  }

  @Test
  void notificationHistoryIsBounded() {
    var center = new NotificationCenter();
    for (int i = 1; i <= 150; i++)
      center.accept(
          new TickResult(
              i, List.of(new DividendPayment(new AssetId("BP"), "BP", Money.of("1"), i))));
    assertEquals(100, center.history().size());
    assertEquals(100, center.unread());
  }
}
