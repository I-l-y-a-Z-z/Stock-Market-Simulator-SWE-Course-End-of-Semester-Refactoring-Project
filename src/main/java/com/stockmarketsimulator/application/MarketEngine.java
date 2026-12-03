package com.stockmarketsimulator.application;

import com.stockmarketsimulator.application.port.*;
import com.stockmarketsimulator.domain.*;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

/** One logical clock. Ticks and trades share the same account monitor. */
public final class MarketEngine {
  private final Account account;
  private final MarketCatalog market;
  private final DividendService dividends;
  private final PriceMovement movement;
  private final IntUnaryOperator selection;
  private final MarketEvents events = new MarketEvents();
  private long tick;

  public MarketEngine(
      Account account,
      MarketCatalog market,
      DividendService dividends,
      PriceMovement movement,
      IntUnaryOperator selection) {
    this.account = Objects.requireNonNull(account);
    this.market = Objects.requireNonNull(market);
    this.dividends = Objects.requireNonNull(dividends);
    this.movement = Objects.requireNonNull(movement);
    this.selection = Objects.requireNonNull(selection);
  }

  public long tick() {
    synchronized (account) {
      return tick;
    }
  }

  public MarketEvents events() {
    return events;
  }

  public MarketSnapshot snapshot() {
    synchronized (account) {
      var assets =
          market.assets().stream()
              .map(
                  asset -> {
                    Quote quote = asset.quote();
                    return new MarketSnapshot.AssetView(
                        asset.id(),
                        asset.name(),
                        asset.category(),
                        quote.buy(),
                        quote.sell(),
                        asset.changePercent(),
                        asset.dividends());
                  })
              .toList();
      var positions =
          account.holdings().stream()
              .map(
                  holding -> {
                    Asset asset = market.asset(holding.id());
                    return new MarketSnapshot.PositionView(
                        holding.id(),
                        asset.name(),
                        holding.quantity(),
                        holding.totalCost(),
                        holding.averageCost(),
                        asset.quote().proceeds(holding.quantity()));
                  })
              .toList();
      return new MarketSnapshot(account.name(), account.balance(), tick, assets, positions);
    }
  }

  public synchronized TickResult advance() {
    TickResult result;
    synchronized (account) {
      long next = Math.incrementExact(tick);
      var assets = market.assets();
      int index = selection.applyAsInt(assets.size());
      if (index < 0 || index >= assets.size())
        throw new IllegalArgumentException("Invalid market selection");
      Asset asset = assets.get(index);
      asset.reprice(movement.nextPrice(asset));
      var payments = dividends.pay(next);
      tick = next;
      result = new TickResult(tick, payments);
    }
    events.publish(result);
    return result;
  }
}
