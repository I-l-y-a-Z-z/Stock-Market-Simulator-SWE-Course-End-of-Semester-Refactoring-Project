import com.stockmarketsimulator.domain.AssetCategory;
import com.stockmarketsimulator.infrastructure.MarketSeeds;

/** Temporary adapter while the original screens are replaced incrementally. */
public record LegacyMarketCatalog(Assets[][] standard, dividendCompanyStock[] dividends, cryptoAsset[] crypto) {
    public static LegacyMarketCatalog create() {
        Assets[][] standard = new Assets[4][];
        for (int i=0;i<standard.length;i++) {
            AssetCategory category = AssetCategory.values()[i];
            standard[i] = MarketSeeds.defaults().stream().filter(s -> s.category()==category)
                .map(LegacyMarketCatalog::createAsset).toArray(Assets[]::new);
        }
        dividendCompanyStock[] dividends = MarketSeeds.defaults().stream()
            .filter(s -> s.category()==AssetCategory.DIVIDEND_STOCK)
            .map(s -> (dividendCompanyStock) createAsset(s)).toArray(dividendCompanyStock[]::new);
        cryptoAsset[] crypto = MarketSeeds.defaults().stream().filter(s -> s.category()==AssetCategory.CRYPTO)
            .map(s -> (cryptoAsset) createAsset(s)).toArray(cryptoAsset[]::new);
        return new LegacyMarketCatalog(standard,dividends,crypto);
    }
    private static Assets createAsset(MarketSeeds.Seed seed) {
        double price = Double.parseDouble(seed.price());
        return switch(seed.category()) {
            case STOCK -> new companyStock(seed.name(),price);
            case COMMODITY -> new commodityAsset(seed.name(),price);
            case CURRENCY -> new currencyAsset(seed.name(),price,10000);
            case ETF -> new etfAsset(seed.name(),price,seed.country());
            case DIVIDEND_STOCK -> new dividendCompanyStock(seed.name(),price,seed.dividendInterval(),Double.parseDouble(seed.dividendPerShare()));
            case CRYPTO -> new cryptoAsset(seed.name(),price,seed.transactionSize(),0.8);
        };
    }
}
