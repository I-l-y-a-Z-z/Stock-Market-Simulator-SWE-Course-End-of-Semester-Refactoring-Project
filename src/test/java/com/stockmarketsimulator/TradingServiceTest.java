package com.stockmarketsimulator;

import com.stockmarketsimulator.application.TradingService;
import com.stockmarketsimulator.application.port.MarketCatalog;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class TradingServiceTest {
    private final Account account=new Account("Ada",Money.of("1000"));
    private final MarketCatalog market=SeededMarketFactory.create();
    private final TradingService trades=new TradingService(account,market);
    private final AssetId msft=new AssetId("MSFT");

    @Test void buysAtOneCurrentQuote() {
        var receipt=trades.buy(msft,2);
        assertEquals(Money.of("471.50"),receipt.value());
        assertEquals(Money.of("528.50"),account.balance());
        assertEquals(2,account.holdings().get(0).quantity());
    }
    @ParameterizedTest @ValueSource(ints={0,-1,Integer.MIN_VALUE})
    void rejectsNonpositiveQuantityWithoutChangingState(int quantity) {
        assertThrows(IllegalArgumentException.class,()->trades.buy(msft,quantity));
        assertEquals(Money.of("1000"),account.balance());
        assertTrue(account.holdings().isEmpty());
    }
    @Test void failedPurchaseLeavesCashAndHoldingsUntouched() {
        trades.buy(msft,1);
        var before=account.holdings(); var cash=account.balance();
        assertThrows(IllegalArgumentException.class,()->trades.buy(msft,100));
        assertEquals(before,account.holdings()); assertEquals(cash,account.balance());
        assertThrows(IllegalArgumentException.class,()->trades.buy(new AssetId("UNKNOWN"),1));
        assertEquals(cash,account.balance());
    }
    @Test void repeatedPurchasesKeepTotalCostWithoutRoundedAverageDrift() {
        trades.buy(msft,2);
        market.asset(msft).reprice(new BigDecimal("100"));
        trades.buy(msft,3);
        var holding=account.holdings().get(0);
        assertEquals(5,holding.quantity());
        assertEquals(Money.of("771.50"),holding.totalCost());
        assertEquals(new BigDecimal("154.3000"),holding.averageCost());
        assertEquals(Money.of("228.50"),account.balance());
    }
    @Test void currencyTotalIsRoundedAtSettlementRatherThanPerUnit() {
        var receipt=trades.buy(new AssetId("USD:EUR"),100);
        assertEquals(Money.of("83.44"),receipt.value());
    }
}
