import com.stockmarketsimulator.domain.AssetCategory;
import com.stockmarketsimulator.infrastructure.MarketSeeds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarketSeedsTest {
    @Test void allTwentyFourInstrumentsHaveStableUniqueIds() {
        var seeds=MarketSeeds.defaults();
        assertEquals(24,seeds.size());
        assertEquals(24,seeds.stream().map(MarketSeeds.Seed::id).distinct().count());
        for(var category:AssetCategory.values()) assertEquals(4,seeds.stream().filter(s->s.category()==category).count());
    }
    @Test void legacyAdapterPreservesPricesAndSpecializedTypes() {
        var catalog=LegacyMarketCatalog.create();
        assertEquals(4,catalog.standard().length);
        assertEquals(0.8344,catalog.standard()[2][0].getBuyPrice());
        assertEquals("FTSE 100  (UK)",catalog.standard()[3][0].getName());
        assertEquals(10,catalog.dividends()[0].getDividendDate());
        assertEquals(0.0566,catalog.dividends()[0].getDividendYield());
        assertEquals(42981.32,catalog.crypto()[0].getBuyPrice());
    }
}
