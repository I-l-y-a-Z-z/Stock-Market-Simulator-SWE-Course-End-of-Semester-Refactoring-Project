package com.stockmarketsimulator.infrastructure;

import com.stockmarketsimulator.application.port.MarketCatalog;
import com.stockmarketsimulator.domain.*;
import java.math.BigDecimal;

/** Simple Factory shares the historical seed data with the migration adapter. */
public final class SeededMarketFactory {
  private SeededMarketFactory() {}

  public static MarketCatalog create() {
    return new InMemoryMarketCatalog(
        MarketSeeds.defaults().stream()
            .map(
                seed ->
                    new Asset(
                        new AssetId(seed.id()),
                        seed.country().isEmpty()
                            ? seed.name()
                            : seed.name() + " (" + seed.country() + ")",
                        seed.category(),
                        new BigDecimal(seed.price()),
                        seed.category() == AssetCategory.CRYPTO
                            ? SpreadPolicy.CRYPTO
                            : SpreadPolicy.STANDARD,
                        seed.dividendInterval() == 0
                            ? null
                            : new DividendTerms(
                                seed.dividendInterval(), new BigDecimal(seed.dividendPerShare()))))
            .toList());
  }
}
