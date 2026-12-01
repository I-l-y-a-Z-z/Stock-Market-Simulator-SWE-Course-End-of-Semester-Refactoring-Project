# Architecture and rule decisions

The simulator is one Java process with one in-memory account and 24 historical
seed instruments. It has no connection to an exchange and executes no real trades.

The composition root is `bootstrap.Sessions`. Presentation calls application
services; application uses domain objects and small ports. Infrastructure supplies
the catalogue, random walk and scheduler. Domain and application import neither
console utilities nor JavaFX. `SimulationSession` owns start/stop and subscriptions.

`Account` protects cash and a private `Portfolio`; consumers receive immutable
`Holding` values or `MarketSnapshot` views. Services serialize tick updates,
quote capture and trading on the same account monitor. Observer delivery happens
after that monitor is released. The engine serializes tick publication, and a
failed observer is recorded without starving other subscribers.

## Explicit business rules

- Instrument IDs are independent of display names. All original categories and
  seed prices remain. ETF country metadata belongs in display text.
- Cash uses `BigDecimal`, settles to two places with `HALF_UP`, and never becomes
  negative. Quotes retain two places, or four for currency pairs.
- Regular sell quotes are 90% of the current buy quote; cryptocurrency uses 80%.
  Quote precision is applied before multiplying sale quantities. Trade totals
  settle to cents once per transaction. A purchase settling below 0.01 is rejected.
- Repeated buys accumulate actual transaction cost and quantity; average cost is
  derived for display. Sales liquidate the entire selected holding.
- The original dividend decimals mean fixed cash per share. Each stock is eligible
  independently on positive multiples of its interval. Each instrument's payment
  settles to cents, all due amounts are added, and a tick is processed once.
- A tick is logical simulation time; by default one tick occurs every 1500 ms.
  Navigation never increments/decrements it. Stopping does not catch up elapsed
  wall-clock time. `DividendService` processes the supplied tick, not missed ticks.
- One scheduler belongs to each session and shuts down with it. CLI background
  ticks do not redraw a pending input prompt. Notifications retain 100 entries.

## Patterns and alternatives

`SellPricePolicy` is Strategy with two real pricing rules. `SeededMarketFactory`
is a Simple Factory (a creation idiom, not GoF Factory Method). `MarketEvents`
implements session-scoped Observer for notifications and additional views.
`ExecutorTickScheduler` and `PlatformTerminal` are adapters around external APIs.
Constructor injection is wired directly, without a container or Singleton.

Persistence, a Repository layer, a REST server, abstract factory hierarchies and a
distributed event bus add no value to the current single-session use case. The
programmatic service API is the shared boundary for additional presentation.

## Diagrams

- [Original class structure](uml/baseline.svg) ([source](uml/baseline.puml))
- [Core class structure](uml/architecture.svg) ([source](uml/architecture.puml))
- [Trading sequence](uml/trade-sequence.svg) ([source](uml/trade-sequence.puml))
- [Market tick activity](uml/market-activity.svg) ([source](uml/market-activity.puml))

The baseline diagram is historical. The other diagrams describe the implemented
core and optional JavaFX adapter. `SimulatorViewModel` exposes commands and state
without JavaFX imports; `JavaFxApplication` marshals event callbacks onto the FX
thread and unsubscribes/stops the session when its window closes.
