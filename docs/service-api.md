# Programmatic API

CLI and JavaFX use the same in-process API. No HTTP server, real exchange client,
authentication service or persistent account store is required for this local,
single-session simulator. A REST adapter can be added later if a real integration
requires one; this project does not claim to implement a REST API.

```java
import com.stockmarketsimulator.bootstrap.Sessions;
import com.stockmarketsimulator.domain.AssetId;
import com.stockmarketsimulator.domain.Money;

try (var session = Sessions.create("Ada", Money.of("1000"))) {
    var purchase = session.trades().buy(new AssetId("MSFT"), 2);
    System.out.println(purchase.value()); // 471.50
    System.out.println(session.snapshot().balance()); // 528.50
    var sale = session.trades().sellAll(new AssetId("MSFT"));
    System.out.println(sale.value()); // 424.36
    System.out.println(session.snapshot().balance()); // 952.86
}
```

Without `session.start()`, time advances only when the caller invokes
`session.engine().advance()`. Calling `start()` begins 1500-ms scheduled ticks;
choose scheduled or manual advancement according to the client. `close()` stops
the owned scheduler and removes its notification subscription.

| Operation | Result / contract |
| --- | --- |
| `trades().buy(id, quantity)` | Positive whole units, sufficient cash and a total of at least 0.01; immutable receipt |
| `trades().sellAll(id)` | Liquidate the whole owned holding at its current sell quote; immutable receipt |
| `snapshot()` | Immutable account, tick, quotes, dividend terms and position views |
| `notifications().history()` | Immutable bounded history; does not mark read |
| `notifications().readAll()` | Read history and reset unread count |
| `engine().events().subscribe(listener)` | Session-scoped Observer subscription; close the returned handle |

Unknown IDs, invalid quantities, insufficient funds, absent holdings and quantity
overflow raise `IllegalArgumentException` without partially changing cash or
holdings. Cash and quote precision follow the [documented rules](architecture.md).
Authoritative `DividendPayment.amount()` is the amount credited to the account;
presentation must not recalculate it from a displayed price.

Services and engine coordinate on one account monitor. UI readers should use
snapshots, and JavaFX callbacks must marshal onto the FX thread. The catalogue
contains live mutable instruments for engine use; clients must not bypass the
application boundary to reprice them concurrently. There is no claim that every
domain object independently provides thread safety.
