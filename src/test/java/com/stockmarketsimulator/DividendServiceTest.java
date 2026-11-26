package com.stockmarketsimulator;

import com.stockmarketsimulator.application.*;
import com.stockmarketsimulator.domain.*;
import com.stockmarketsimulator.infrastructure.SeededMarketFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DividendServiceTest {
    @Test void independentlyPaysOnlyEligibleHoldingsRegardlessOfPurchaseOrder() {
        for(boolean reverse:new boolean[]{false,true}) {
            var market=SeededMarketFactory.create(); var account=new Account("Ada",Money.of("1000"));
            var trades=new TradingService(account,market);
            if(reverse) { trades.buy(new AssetId("T"),3); trades.buy(new AssetId("BP"),2); }
            else { trades.buy(new AssetId("BP"),2); trades.buy(new AssetId("T"),3); }
            Money before=account.balance();
            var payments=new DividendService(account,market).pay(10);
            assertEquals(1,payments.size());
            assertEquals(new AssetId("BP"),payments.get(0).id());
            assertEquals(Money.of("0.11"),payments.get(0).amount());
            assertEquals(before.plus(Money.of("0.11")),account.balance());
        }
    }
    @Test void totalsAllDueAmountsAndNeverCreditsSameTickTwice() {
        var market=SeededMarketFactory.create(); var account=new Account("Ada",Money.of("1000"));
        var trades=new TradingService(account,market);
        trades.buy(new AssetId("BP"),2); trades.buy(new AssetId("T"),3);
        var service=new DividendService(account,market);
        var before=account.balance();
        assertTrue(service.pay(0).isEmpty());
        var payments=service.pay(80);
        assertEquals(2,payments.size());
        assertEquals(before.plus(Money.of("0.32")),account.balance());
        assertTrue(service.pay(80).isEmpty());
        assertEquals(before.plus(Money.of("0.32")),account.balance());
        assertThrows(IllegalArgumentException.class,()->service.pay(79));
    }
    @Test void emptyOrNonDividendPortfolioHasNoPayment() {
        var market=SeededMarketFactory.create(); var account=new Account("Ada",Money.of("1000"));
        var service=new DividendService(account,market);
        assertTrue(service.pay(1).isEmpty());
        new TradingService(account,market).buy(new AssetId("MSFT"),1);
        assertTrue(service.pay(10).isEmpty());
        assertThrows(IllegalArgumentException.class,()->service.pay(-1));
    }
}
