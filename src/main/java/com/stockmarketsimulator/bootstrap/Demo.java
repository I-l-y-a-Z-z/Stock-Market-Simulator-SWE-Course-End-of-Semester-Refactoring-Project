package com.stockmarketsimulator.bootstrap;

import com.stockmarketsimulator.application.MarketSnapshot;
import com.stockmarketsimulator.domain.*;
import java.io.PrintWriter;
import java.util.Random;

/** Finite deterministic example for CI, containers and demonstrations. */
public final class Demo {
    private Demo() {}
    public static MarketSnapshot run(PrintWriter out) {
        try(var session=Sessions.seeded("Demo",Money.of("10000"),new Random(42))) {
            session.trades().buy(new AssetId("MSFT"),2);
            session.trades().buy(new AssetId("BP"),10);
            for(int i=0;i<10;i++) session.engine().advance();
            var sale=session.trades().sellAll(new AssetId("MSFT"));
            session.notifications().history().forEach(n->out.println(n.message()));
            var snapshot=session.snapshot();
            out.println("Sold "+sale.quantity()+" "+sale.id()+" for "+sale.value());
            out.println("Demo complete | Tick: "+snapshot.tick()+" | Balance: "+snapshot.balance());
            out.flush();
            return snapshot;
        }
    }
}
