package com.stockmarketsimulator.application;

import static org.junit.jupiter.api.Assertions.*;

import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.support.SessionFixtures;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SnapshotContractTest {
  @Test
  void presentationsCanInspectIncomeTermsWithoutMutableDomainAccess() {
    try (var session = SessionFixtures.manual("Ada", Money.of("1000"))) {
      var assets = session.snapshot().assets();
      var bp =
          assets.stream().filter(a -> a.id().equals(new AssetId("BP"))).findFirst().orElseThrow();
      var terms = bp.dividends().orElseThrow();
      assertEquals(10, terms.interval());
      assertEquals(new BigDecimal("0.0566"), terms.perShare());
      assertTrue(
          assets.stream()
              .filter(a -> a.id().equals(new AssetId("MSFT")))
              .findFirst()
              .orElseThrow()
              .dividends()
              .isEmpty());
    }
  }
}
