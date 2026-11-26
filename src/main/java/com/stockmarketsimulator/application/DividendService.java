package com.stockmarketsimulator.application;

import com.stockmarketsimulator.application.port.MarketCatalog;
import com.stockmarketsimulator.domain.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Fixed cash per share on positive logical tick multiples, once per tick. */
public final class DividendService {
    private final Account account;
    private final MarketCatalog market;
    private long lastProcessed;
    public DividendService(Account account, MarketCatalog market) {
        this.account=Objects.requireNonNull(account); this.market=Objects.requireNonNull(market);
    }
    public List<DividendPayment> pay(long tick) {
        synchronized(account) {
            if(tick<lastProcessed || tick<0) throw new IllegalArgumentException("Dividend time cannot move backwards");
            if(tick==lastProcessed) return List.of();
            List<DividendPayment> payments=new ArrayList<>();
            Money total=Money.ZERO;
            for(Holding holding:account.holdings()) {
                Asset asset=market.asset(holding.id());
                var terms=asset.dividends();
                if(terms.isPresent() && terms.get().due(tick)) {
                    Money amount=new Money(terms.get().perShare().multiply(BigDecimal.valueOf(holding.quantity())));
                    payments.add(new DividendPayment(asset.id(),asset.name(),amount,tick));
                    total=total.plus(amount);
                }
            }
            account.credit(total);
            lastProcessed=tick;
            return List.copyOf(payments);
        }
    }
}
