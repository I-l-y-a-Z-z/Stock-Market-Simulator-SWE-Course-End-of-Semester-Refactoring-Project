package com.stockmarketsimulator.application;

import com.stockmarketsimulator.application.port.MarketCatalog;
import com.stockmarketsimulator.domain.*;
import java.util.Objects;

/** Serializes quote capture and cash/holding mutation on the session account. */
public final class TradingService {
    private final Account account;
    private final MarketCatalog market;
    public TradingService(Account account, MarketCatalog market) {
        this.account=Objects.requireNonNull(account); this.market=Objects.requireNonNull(market);
    }
    public TradeReceipt buy(AssetId id, int quantity) {
        synchronized(account) {
            Quote quote=market.asset(id).quote();
            account.buy(quote,quantity);
            return new TradeReceipt(id,quantity,quote.cost(quantity));
        }
    }
    public TradeReceipt sellAll(AssetId id) {
        synchronized(account) {
            Quote quote=market.asset(id).quote();
            Holding sold=account.sell(quote);
            return new TradeReceipt(id,sold.quantity(),quote.proceeds(sold.quantity()));
        }
    }
}
