import com.stockmarketsimulator.domain.AssetCategory;
import com.stockmarketsimulator.infrastructure.MarketSeeds;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import com.stockmarketsimulator.domain.AssetId;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarketSeedsTest {
    @Test void allTwentyFourInstrumentsHaveStableUniqueIds() {
        var seeds=MarketSeeds.defaults();
        assertEquals(24,seeds.size());
        assertEquals(24,seeds.stream().map(MarketSeeds.Seed::id).distinct().count());
        for(var category:AssetCategory.values()) assertEquals(4,seeds.stream().filter(s->s.category()==category).count());
    }
    @Test void typedFactoryPreservesHistoricPricesAndDividendTerms() {
        var catalog=SeededMarketFactory.create();
        assertEquals(new BigDecimal("0.8344"),catalog.asset(new AssetId("USD:EUR")).quote().buy());
        assertEquals("FTSE 100 (UK)",catalog.asset(new AssetId("FTSE100")).name());
        var bp=catalog.asset(new AssetId("BP")).dividends().orElseThrow();
        assertEquals(10,bp.interval());
        assertEquals(new BigDecimal("0.0566"),bp.perShare());
        assertEquals(new BigDecimal("42981.32"),catalog.asset(new AssetId("BTC")).quote().buy());
    }
}
