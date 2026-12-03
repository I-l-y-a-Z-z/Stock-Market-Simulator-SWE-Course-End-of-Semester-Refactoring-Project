# Verification and coverage

From the repository root with JDK 17+:

```sh
./mvnw clean verify
./mvnw -Pjavafx clean verify
java -jar target/stock-market-simulator.jar --demo
```

The default build runs the domain, application, infrastructure, CLI and
presentation-model tests. The optional profile adds a real JavaFX scene test
using Monocle/software rendering, including account validation, table contents,
button-driven trades, balance feedback and scheduler closure. Desktop output is
isolated under `target/javafx`; default output stays under `target`.

Windows uses `.\mvnw.cmd` instead of `./mvnw`. CI defines both Ubuntu and Windows
core builds, an Ubuntu headless-desktop build, and a Docker build/demo job. Those
hosted jobs require an actual push or manual workflow run; local success does not
claim they have executed.

## Gates

Java compilation enables `-Xlint:all` and `-Werror`. JaCoCo 0.8.14 gates **all
domain and application classes** at 85% line and 80% branch coverage during
`verify`. Reports are generated as HTML/XML/CSV in `target/site/jacoco` (desktop
profile: `target/javafx/site/jacoco`). Presentation, bootstrap and infrastructure
are outside that percentage, with their behavior checked separately. There are
no exclusions for difficult individual core classes or methods.

Coverage measures execution, not correctness. Assertions check cash, quantities,
settlement precision, repeated cost basis, spread selection, due-stock ordering,
multiple payments, duplicate ticks and unchanged state after rejection. Additional
boundary checks cover integer overflow, sub-cent purchases, invalid quote
policies and scheduler failures. Concurrent tests synchronize with latches and
bounded waits; they do not assume timing through arbitrary sleeps.

The final review also ran two targeted negative controls in temporary copies:
changing the standard sell multiplier from 0.90 to 0.99, and overwriting the
dividend total instead of accumulating it. The relevant tests failed for both.
This demonstrates those assertions catch the regressions; it is not a complete
mutation-testing score. No mutant is present in the delivered source.

## Practical limits

Monocle is a virtual display, not proof of native Windows/Linux desktop rendering.
The scene test saves `target/javafx-dashboard.png` for inspection. Native desktop
use needs a display and Linux GTK 3 where applicable. Docker is not installed in
the local verification environment; image build/run remains a CI/manual check.

Runtime diagnostics about Mockito/JVM class sharing, the headless JavaFX unnamed
module, or duplicate manifests/module descriptors during shading do not represent
compiler warnings or test failures. The delivered runtime is not claimed to be a
modular `jlink` image. Dependency downloads need network access on the first run;
subsequent verification can use the warmed cache with `--offline`.
