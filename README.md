# Stock Market Simulator — Software Engineering Course Project

A refactored Java 17 stock-market simulation with a console interface and an optional JavaFX desktop. It preserves the original 24 historical instruments across six categories, with validated buying/selling, portfolio cost basis, price changes and dividend notifications. All activity uses virtual cash and synthetic prices; no real trades or external market connections occur.

This repository is a fork of the application developed by [12iyad](https://github.com/12iyad), whose attribution and original history are preserved.

![JavaFX market interface](docs/images/javafx-dashboard.png)

## Requirements

- **JDK 17 or newer**, with `java` and `javac` on `PATH`. Local verification used JDK 17.
- Network access on the first build to download the pinned Maven distribution and dependencies. A separate Maven installation is unnecessary.
- Ubuntu wrapper tools: `curl` or `wget`, `unzip`, and `sha256sum`. The Windows wrapper uses PowerShell. Set `JAVA_HOME` to the JDK if needed.
- JavaFX additionally needs a graphical desktop; Linux desktops need GTK 3. The default CLI build needs no display or JavaFX installation.

## Build and verify

Ubuntu:

```sh
./mvnw clean verify
```

Windows (PowerShell or Command Prompt):

```powershell
.\mvnw.cmd clean verify
```

The wrapper pins Maven **3.9.16** and verifies its distribution checksum. Application and test code target Java 17. Dependency/plugin versions are explicit in `pom.xml`.

The default suite has **52 tests**. The JavaFX profile adds a headless scene test (**53 total**). JaCoCo measures all domain/application classes; the measured delivery result is **100% line and branch coverage** for that scope. The build enforces **85% lines / 80% branches** and treats Java compiler lint warnings as errors. UI, bootstrap and infrastructure are outside the percentage and have separate behavior tests.

Reports: `target/surefire-reports` and `target/site/jacoco/index.html`. Run tests alone with `./mvnw test` (Windows: `.\mvnw.cmd test`). See [verification scope and limitations](docs/testing.md).

## Console

After building, the command is the same on Ubuntu and Windows:

```sh
java -jar target/stock-market-simulator.jar
```

Enter a name and nonnegative starting balance. Choose **1 Portfolio**, **2 Assets**, or **3 Notifications**. Select a category and the displayed asset ID to buy; quantities must be positive whole numbers. Selling liquidates the selected holding. At menu/asset-selection prompts, **0** or **q** goes back or exits. End-of-input closes the session cleanly.

The market advances one logical tick every 1500 ms, independently of navigation. CLI menus refresh between commands so background updates do not overwrite pending input. Terminal clearing preserves Windows support, uses ANSI on suitable Unix terminals, and skips redirected, unset or `dumb` consoles.

For a finite deterministic demonstration without input:

```sh
java -jar target/stock-market-simulator.jar --demo
```

Expected final output includes `Demo complete | Tick: 10 | Balance: 9921.13`. Rebuild after source changes; the JAR includes runtime libraries and excludes test libraries.

## JavaFX desktop

Ubuntu:

```sh
./mvnw -Pjavafx javafx:run
```

Windows:

```powershell
.\mvnw.cmd -Pjavafx javafx:run
```

Create an account, select an instrument, enter quantity and choose **Buy**. **Sell holding** liquidates an owned selection. Search/category filters, Portfolio and Notifications tabs, dividend details, cash, liquidation equity and tick state all use the same application services as the CLI. Closing the window stops its scheduler and subscriptions.

Verify the desktop without a native display:

```sh
./mvnw -Pjavafx clean verify
```

The scene test uses Monocle/software rendering and saves `target/javafx-dashboard.png`. Desktop build output is isolated in `target/javafx`, preventing stale desktop classes/tests from contaminating the CLI when switching profiles. Native desktop and native Windows execution were not verified locally.

## Headless container

```sh
docker build -t stock-market-simulator .
docker run --rm stock-market-simulator
docker run --rm -it stock-market-simulator --cli
```

The multi-stage image runs under a non-root user and defaults to the finite demo. It does not host JavaFX or a network API. Docker was unavailable locally; image execution is configured as a CI/manual check. See [container scope](docs/container.md).

## Project structure and documentation

```text
src/main/java/com/stockmarketsimulator/
  domain/           cash, instruments, pricing contracts and holdings
  application/      trading, dividends, simulation, snapshots and ports
  infrastructure/   seeded catalogue, random walk and scheduler adapter
  bootstrap/        composition root and finite demo
  presentation/     shared view model and console adapter
src/javafx/java/    optional desktop view/controller
src/test/java/      default automated tests
src/javafx-test/    headless desktop scene test
```

- [Refactoring report](docs/refactoring-report.md): original smells, implemented patterns, SOLID evidence, deliberate rule changes and measured results.
- [Architecture and UML](docs/architecture.md): class diagrams, trading sequence, tick activity and editable PlantUML sources.
- [Programmatic service API](docs/service-api.md): shared client boundary and validation contracts; no REST server is claimed.
- [Demonstration walkthrough](docs/demo.md): reproducible CLI, desktop and test scenarios.
- [Validation summary](docs/validation-summary.json): measured counts and explicit environment limits.

Open `pom.xml` as a Maven project in your IDE and select JDK 17+. Activate the `javafx` profile for desktop sources. Local IDE configuration and generated output are ignored.

GitHub Actions defines Ubuntu/Windows core verification, Ubuntu headless-desktop verification, report/JAR artifacts, and Docker build/demo. Action commit IDs are pinned and the workflow passes local `actionlint`; hosted jobs have not run because these changes have not been pushed.

The existing build's Gson 2.11.0, JUnit 6.0.3 and Mockito 5.23.0 choices are preserved; Gson is available but not used by simulator rules. JavaFX 17.0.21 is optional. No persistence, live exchange/blockchain feed, partial sales or external API is implemented. Each process starts a new in-memory session. See the report for remaining limitations and future extensions.
