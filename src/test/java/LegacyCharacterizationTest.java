import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Valid legacy contracts; known defects are documented rather than enshrined. */
class LegacyCharacterizationTest {
    @Test void preservesCashAndUsername() {
        Account account = new Account("Ada", 1000);
        assertEquals("Ada", account.getName());
        assertEquals(1000, account.getBalance());
        assertEquals(0, account.getTick());
        assertTrue(account.getOwnedAssets().isEmpty());
    }
    @Test void regularAssetsHaveTenPercentSellSpread() {
        Assets asset = new Assets("Gold", 24.06);
        assertEquals(24.06, asset.getBuyPrice());
        assertEquals(21.65, asset.getSellPrice());
    }
    @Test void currencyQuotesRetainFourDecimals() {
        currencyAsset currency = new currencyAsset("USD:EUR", 0.8344, 10000);
        assertEquals(0.8344, currency.getBuyPrice());
        assertEquals(0.7510, currency.getSellPrice());
    }
    @Test void cryptoHasItsOwnSpread() {
        cryptoAsset crypto = new cryptoAsset("BTC", 100, 1000, 0.8);
        assertEquals(80, crypto.getSellPrice());
    }
    @Test void etfDisplayIncludesCountry() {
        assertEquals("FTSE 100  (UK)", new etfAsset("FTSE 100",30.06,"UK").getName());
    }
    @Test void percentageChangeUsesInitialQuote() {
        Assets asset = new Assets("Example", 100);
        asset.setBuyPrice(110);
        assertEquals("(10.0)%  (bullish)",asset.getChange());
        asset.setBuyPrice(90);
        assertEquals("(-10.0)%  (bearish)",asset.getChange());
    }
    @Test void companyInitializationPreservesOrderAndPrices() {
        companyStock[] stocks = StockMarketSimulator.initCompanyStock(new String[]{"A","B"},new double[]{10,20});
        assertEquals(2,stocks.length);
        assertEquals("B",stocks[1].getName());
        assertEquals(20,stocks[1].getBuyPrice());
    }
    @Test void dividendStockStoresPerShareAmountAndTickInterval() {
        dividendCompanyStock bp = new dividendCompanyStock("BP",3.23,10,0.0566);
        assertEquals(0.0566,bp.getDividendYield());
        assertTrue(bp.isDividendDate(20));
        assertFalse(bp.isDividendDate(21));
    }
}
