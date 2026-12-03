# Stock Market Simulator: refactoring report

The fork began with nine Java files (780 lines), a 576-line static controller,
six repeated timer flows, no test suite or build descriptor, and tracked compiled
and IDE output. The original application and attribution remain accessible in
Git history. The refactoring preserves the 24 historical instruments, six asset
categories, account setup, purchases, whole-holding sales, portfolio and dividend
notifications, while correcting financial and navigation defects.

The result is a Java 17 application with a console interface, an optional JavaFX
desktop, deterministic tests, rendered UML, automated build/test configuration
and headless container packaging. It remains an educational in-memory simulator,
with no real market transactions or external prices.

## Findings and treatment

| Smell / defect | Original evidence | Implemented change and reason |
| --- | --- | --- |
| God class and mixed responsibilities | Controller performed input, rendering, seeds, prices, trades and dividends | Domain aggregates, application services, ports, infrastructure, bootstrap and presentation have distinct reasons to change |
| Duplicated simulation | Six near-identical timer bodies | One `MarketEngine` and owned `MarketRunner` lifecycle |
| Parallel arrays / long argument lists | Seed names, prices and subtype metadata passed separately through screens | Typed immutable seed definitions, a market catalogue and session composition |
| Instrument / holding confusion | `Assets` represented both market quotes and purchased quantities | Stable `AssetId`, `Asset`, immutable `Holding`, protected `Portfolio` and `Account` |
| Primitive obsession | `double` cash, names as keys, category integers and floating dividend intervals | Decimal `Money`, ID/category types and positive integer `DividendTerms` |
| Untestable globals | Static methods directly constructed timers, random sources and scanners | Injected scheduler, movement, catalogue, session factory, terminal and streams |
| Recursive navigation / thread leaks | Screens called other screens; tasks cancelled without owning timers closing | Iterative menus, explicit Exit/EOF and one closeable daemon executor |
| Data races | Input and timer threads mutated balance, lists and quotes independently | Shared session account monitor; immutable snapshots; observer delivery outside the monitor |
| Invalid purchases | Zero/negative quantities could reach balance mutation | Aggregate validates quantity, affordability and settled value before mutation |
| Unsafe sales | Holdings count indexed fixed-size market arrays; negative indexes were possible | ID lookup and whole-holding service operation, tested with all 24 holdings |
| Wrong sale price | Sale credited the current buy price | Current policy-specific sell quote is captured once and used for proceeds |
| Order-dependent dividends | Only the last matched dividend stock determined eligibility | Every owned stock independently checked against its interval |
| Overwritten dividend totals | Payout assigned rather than accumulated | Add all due settled payments and credit once |
| Contradictory messages | Notification amount used price instead of quantity | Immutable `DividendPayment` supplies both settlement and display |
| Unclear time semantics | Screens decremented ticks and displayed intervals as seconds despite a 1500-ms period | Positive logical ticks, once-per-tick payout, screen-independent time |
| Repeated readers / bad input | New `Scanner` for each prompt; invalid tokens crashed | One buffered reader, validated requests, safe EOF at nested prompts |
| Back fall-through / index collision | Back checked after category branches; index 6 also represented a seventh holding | Explicit loop navigation and stable IDs separate commands from assets |
| Exposed mutable collections | Callers modified the account's `ArrayList` directly | Read-only lists and immutable values; aggregate controls mutations |
| Ambiguous inheritance contracts | ETF `getName()` changed identity text; quote precision varied implicitly | Identity separate from display; pricing composition with explicit precision |
| OS-specific clearing | Windows `cmd` invoked on Ubuntu | Terminal adapter skips redirected/dumb consoles and preserves Windows support |
| Dead code and inconsistent naming/layout | Empty subtype classes, unused fields/imports and dense statements | Retired legacy hierarchy, package organization, named responsibilities and consistent formatting |
| Generated repository content | `.class`, `out/`, ZIP and local IntelliJ configuration tracked | Untracked generated output, ignore rules, wrapper and standard source/test layout |
| Inaccurate setup claims | README described compatibility/ignore work missing from main | Recovered existing branch fixes, verified setup and updated instructions |

The original randomly fabricated “public blockchain” text banner is intentionally
omitted. No live blockchain connection is implied. Cryptocurrency quote/trading
behavior remains; unused banner-generation metadata was removed from the seeds.
Exact old console text is not a compatibility goal. Useful dividend terms are
available in snapshots and both new interfaces.

## Financial rules clarified

Cash uses `BigDecimal` from decimal inputs, is nonnegative and settles to cents
with `HALF_UP`. Currency quotes retain four places; other quotes retain two.
Regular sell quotes use 90% of the buy quote, cryptocurrency 80%. Quotes are
rounded to their category precision before sale quantities are multiplied.
Repeated purchases accumulate actual total cost, with average cost derived for
display. A sub-cent purchase cannot create a free holding.

The original dividend amounts are treated as fixed cash per share, matching the
original screen wording. Each due holding's amount is settled to cents, then all
payments are summed. Tick zero has no payout, the same tick cannot be credited
twice by the session service, and time cannot move backwards. An engine tick
occurs every 1500 ms; it is not a second or an annual finance period.

For BP quantity 2 and AT&T quantity 3 at tick 10, the legacy helper probe reported
eligibility `false` in one holding order, payout helper `0.2094`, and a notification
amount `1.802236`. Reversing holdings changed eligibility. The corrected service
pays only BP, credits `0.11` and exposes that same amount in its result. At tick
80 both are due and total `0.32`; processing tick 80 again changes nothing.

Buying two MSFT shares at 235.75 settles 471.50. Selling at the unchanged regular
sell quote 212.18 returns 424.36, leaving 952.86 from an initial 1000. These values
are asserted through services, CLI and desktop controls.

## SOLID evidence

| Principle | Concrete implementation | Verification / tradeoff |
| --- | --- | --- |
| SRP | `TradingService`, `DividendService`, `MarketEngine`, `MarketRunner`, `NotificationCenter`, domain aggregate and presentation classes | Financial rules are tested without I/O; GUI assembly is split into focused sections |
| OCP | `SellPricePolicy` is injected into `Asset`; trading asks for a quote | A test supplies an alternate 50% policy without modifying `TradingService`; construction still explicitly chooses supported defaults |
| LSP | Explicit policy/quote contracts replace weakly differentiated subclasses | Invalid negative quotes rejected; display formatting cannot change identity. No unsupported claim of a formally proven legacy LSP violation |
| ISP | Small `MarketCatalog`, `PriceMovement`, `TickScheduler`, `SessionFactory` and `Terminal` contracts | Consumers require only their relevant operations; no giant simulator interface |
| DIP | Application depends on domain and ports; bootstrap wires infrastructure | Fake scheduler, controlled price inputs and supplied streams make tests deterministic; domain/application have no JavaFX or console imports |

`Account` owns both cash and portfolio because a trade must preserve their joint
invariant. This cohesion is intentional. Not every concrete business class needs
an interface, and direct constructor wiring avoids an unnecessary DI framework.

## Design patterns actually used

| Pattern | Classes | Why / cost |
| --- | --- | --- |
| Strategy (GoF) | `SellPricePolicy`, `SpreadPolicy`; injected `PriceMovement` | Real variation in spread/movement behavior without switches in trading; additional contracts are small and tested |
| Simple Factory (creation idiom) | `SeededMarketFactory`, typed `MarketSeeds` | One construction location for historical instruments and policy choices; this is not GoF Factory Method |
| Observer (GoF) | `MarketEvents`, `NotificationCenter`, desktop refresh subscription | Decouples tick production from consumers; handles must close, failures are recorded and other listeners still run |
| Adapter (GoF) | `ExecutorTickScheduler`, `PlatformTerminal` | Isolates JDK scheduling and OS console APIs behind the operations needed |
| Presentation Model / MVVM-style | `SimulatorViewModel`, `JavaFxApplication` | Commands/status and snapshots are testable without JavaFX; view marshals callbacks onto the FX thread |

Singleton, abstract factory hierarchies, a distributed event bus and database
Repository were rejected because a local single-session simulator does not need
them. No pattern was added only to increase the report's pattern count.

## TDD and test evidence

Valid legacy behavior was characterized before migration. New domain, service,
engine and presentation contracts were written and run before their APIs existed;
the recorded initial red runs were compilation failures for those missing types
or operations. Implementations then made the assertions green, followed by
regression runs after extraction, formatting and legacy removal. Infrastructure,
documentation and every cleanup are not falsely described as test-first work.

The final audit found dividend metadata missing from read models. A snapshot
contract test failed first, then the metadata was exposed immutably and asserted
through CLI output and desktop controls. A leftover synthetic-feed seed field was
removed during that review.

| Verification | Measured result |
| --- | --- |
| Default clean build | 52 tests, zero failures/errors/skips |
| Optional desktop clean build | 53 tests, including a real headless JavaFX scene |
| Domain/application line coverage | 297/297, 100% |
| Domain/application branch coverage | 72/72, 100% |
| Enforced minimums | 85% lines, 80% branches |
| Concurrent integration | 100 ticks alongside 100 buy/sell cycles; expected cash and empty portfolio |
| Navigation stress | 2,000 portfolio/Back operations without recursion |
| Packaged demo | Finite deterministic tick 10, BP dividend 0.57, final cash 9921.13 |
| Workflow syntax | `actionlint` passed |

The coverage percentage applies to all **domain/application classes**, not the
entire GUI/infrastructure codebase. Presentation, bootstrap and infrastructure
have separate tests but are outside that percentage; no difficult individual core
class is excluded. Coverage is not proof that every possible defect is absent.

Two targeted negative controls in temporary copies changed the regular sell
multiplier to 0.99 and replaced dividend accumulation with assignment. Financial
assertions failed for both, demonstrating detection of those regressions. This
is not a full mutation-testing score. Production files were untouched by these
experiments. Tests also reject integer overflow and free sub-cent holdings,
preserve state after failure, and expose scheduler/observer failures.

## Build, CI/CD, API and container scope

Maven Wrapper pins and checksums Maven 3.9.16. Java 17, dependency and plugin
versions are explicit. Compiler lint uses `-Xlint:all -Werror`. Mockito loads as a startup
agent so tests do not depend on dynamic self-attachment permissions. JavaFX output
is isolated in `target/javafx`, preventing stale desktop tests from contaminating
default builds when profiles change.

GitHub Actions defines Ubuntu/Windows core builds, an Ubuntu headless-desktop
build and a Docker build/demo. Official action commit IDs are pinned. The pipeline
stores the runnable JAR, coverage, reports and desktop scene image; it publishes
no deployment. Hosted execution has not been triggered because work remains local.

The [programmatic service API](service-api.md) is the shared client boundary.
A REST server is not applicable to the current local interfaces and is not claimed
as delivered. The [multi-stage Docker image](container.md) is useful for the
headless demo/CLI, runs as a non-root user and contains no journal or Git history.
Docker/Podman is unavailable locally, so actual image execution remains a CI/manual
verification item. Base tags are maintained tags, not immutable image digests.

## UML and desktop evidence

- [Historical class structure](uml/baseline.svg) / [editable source](uml/baseline.puml)
- [Implemented class structure](uml/architecture.svg) / [editable source](uml/architecture.puml)
- [Trade sequence](uml/trade-sequence.svg) / [editable source](uml/trade-sequence.puml)
- [Tick activity](uml/market-activity.svg) / [editable source](uml/market-activity.puml)

![JavaFX market after a verified purchase](images/javafx-dashboard.png)

The screenshot comes from the actual scene test, using a virtual display. Native
desktop rendering and native Windows execution are not claimed as locally tested.
Closing the interface unsubscribes updates and stops the scheduler. Data is lost
on exit by design; persistence and partial sales remain future features.
