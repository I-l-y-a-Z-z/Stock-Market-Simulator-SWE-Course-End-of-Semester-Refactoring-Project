package com.stockmarketsimulator.infrastructure;

import com.stockmarketsimulator.domain.AssetCategory;
import java.util.List;
import static com.stockmarketsimulator.domain.AssetCategory.*;

/** Historical simulation inputs, not live market data. */
public final class MarketSeeds {
    public record Seed(String id, String name, AssetCategory category, String price,
                       String country, int dividendInterval, String dividendPerShare,
                       int transactionSize) {}
    private MarketSeeds() {}
    private static Seed asset(String id, String name, AssetCategory category, String price) {
        return new Seed(id,name,category,price,"",0,"0",0);
    }
    private static Seed etf(String id, String name, String price, String country) {
        return new Seed(id,name,ETF,price,country,0,"0",0);
    }
    private static Seed dividend(String id, String name, String price, int interval, String amount) {
        return new Seed(id,name,DIVIDEND_STOCK,price,"",interval,amount,0);
    }
    private static Seed crypto(String id, String price, int size) {
        return new Seed(id,id,CRYPTO,price,"",0,"0",size);
    }
    public static List<Seed> defaults() {
        return List.of(
            asset("MSFT","Microsoft (MSFT)",STOCK,"235.75"),
            asset("AAPL","Apple (AAPL)",STOCK,"121.03"),
            asset("TSLA","Tesla (TSLA)",STOCK,"693.73"),
            asset("GME","GameStop (GME)",STOCK,"5645.33"),
            asset("GOLD","Physical Gold",COMMODITY,"24.06"),
            asset("OIL","Crude Oil",COMMODITY,"5.13"),
            asset("SILVER","Physical Silver",COMMODITY,"17.27"),
            asset("PLATINUM","Physical Platinum",COMMODITY,"93.62"),
            asset("USD:EUR","USD:EUR",CURRENCY,"0.8344"),
            asset("EUR:GBP","EUR:GBP",CURRENCY,"0.8575"),
            asset("GBP:NZD","GBP:NZD",CURRENCY,"1.9401"),
            asset("GBP:CAD","GBP:CAD",CURRENCY,"1.7547"),
            etf("FTSE100","FTSE 100","30.06","UK"),
            etf("SP500","S&P 500","53.68","USA"),
            etf("CLEAN","Global Clean Energy","51.66","Global"),
            etf("FTSEJP","FTSE Japan","22.18","Japan"),
            dividend("BP","BP PLC (BP)","3.23",10,"0.0566"),
            dividend("T","AT&T (T)","25.82",16,"0.0698"),
            dividend("IBM","IBM (IBM)","123.60",9,"0.051"),
            dividend("XOM","Exxon Mobil (XOM)","58.94",14,"0.0562"),
            crypto("BTC","42981.32",100000000),crypto("ETH","1248.18",1000000),
            crypto("LTC","161.61",10000),crypto("XRP","0.33",1000));
    }
}
