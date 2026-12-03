package com.stockmarketsimulator;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DomainTest {
  @Test
  void cashHasExplicitDecimalRounding() {
    assertEquals(Money.of("0.30"), Money.of("0.10").plus(Money.of("0.20")));
    assertEquals("1.01", Money.of("1.005").toString());
    assertThrows(IllegalArgumentException.class, () -> Money.of("-0.001"));
    assertThrows(IllegalArgumentException.class, () -> Money.of("NaN"));
    assertThrows(IllegalArgumentException.class, () -> Money.ZERO.minus(Money.of("1")));
  }

  @Test
  void stableIdsAreIndependentOfDisplayNames() {
    var market = SeededMarketFactory.create();
    assertEquals(24, market.assets().size());
    assertEquals("FTSE 100 (UK)", market.asset(new AssetId("FTSE100")).name());
    assertThrows(IllegalArgumentException.class, () -> new AssetId("bad id"));
    assertThrows(IllegalArgumentException.class, () -> market.asset(new AssetId("UNKNOWN")));
    assertThrows(UnsupportedOperationException.class, () -> market.assets().clear());
  }

  @Test
  void quotePrecisionAndSpreadsAreExplicitPolicies() {
    var market = SeededMarketFactory.create();
    assertEquals(new BigDecimal("0.8344"), market.asset(new AssetId("USD:EUR")).quote().buy());
    assertEquals(new BigDecimal("0.7510"), market.asset(new AssetId("USD:EUR")).quote().sell());
    assertEquals(new BigDecimal("34385.06"), market.asset(new AssetId("BTC")).quote().sell());
    assertEquals(new BigDecimal("212.18"), market.asset(new AssetId("MSFT")).quote().sell());
  }

  @Test
  void quoteUpdatesDoNotChangeIdentityOrInitialPrice() {
    var asset = SeededMarketFactory.create().asset(new AssetId("MSFT"));
    asset.reprice(new BigDecimal("259.325"));
    assertEquals(new BigDecimal("259.33"), asset.quote().buy());
    assertEquals(new BigDecimal("235.75"), asset.initialPrice());
    assertEquals(new BigDecimal("10.00"), asset.changePercent());
    asset.reprice(new BigDecimal("212.175"));
    assertEquals(new BigDecimal("-10.00"), asset.changePercent());
    assertThrows(IllegalArgumentException.class, () -> asset.reprice(BigDecimal.ZERO));
  }

  @Test
  void accountStartsWithProtectedEmptyHoldings() {
    var account = new Account(" Ada ", Money.of("1000"));
    assertEquals("Ada", account.name());
    assertEquals(Money.of("1000"), account.balance());
    assertThrows(UnsupportedOperationException.class, () -> account.holdings().clear());
    assertThrows(IllegalArgumentException.class, () -> new Account(" ", Money.ZERO));
  }

  @Test
  void invalidDividendAndHoldingContractsAreRejected() {
    assertThrows(IllegalArgumentException.class, () -> new DividendTerms(0, new BigDecimal("1")));
    assertThrows(IllegalArgumentException.class, () -> new DividendTerms(10, new BigDecimal("-1")));
    assertThrows(
        IllegalArgumentException.class, () -> new Holding(new AssetId("MSFT"), 0, Money.ZERO));
    var terms = new DividendTerms(10, new BigDecimal("0.0566"));
    assertFalse(terms.due(0));
    assertTrue(terms.due(20));
    assertFalse(terms.due(21));
  }
}
