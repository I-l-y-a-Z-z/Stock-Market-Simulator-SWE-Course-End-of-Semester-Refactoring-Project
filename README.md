# Stock Market Simulator — Software Engineering Course Project

This repository is a fork of an existing Java stock market simulator, used as the starting point for an end-of-semester software engineering project. The original application was developed by [12iyad](https://github.com/12iyad), as recorded in the repository's Git history.

The purpose of this fork is to improve the existing codebase using the practices taught in the course. Planned work includes refactoring, SOLID principles, appropriate design patterns, automated testing, and CI/CD. The scope will evolve as additional topics are covered during the semester.

Work completed so far includes portable terminal clearing, Git ignore rules for generated files and local IDE configuration, and a Java 17 Maven build.

## Requirements

- Ubuntu or Windows with **JDK 17 or newer**. Application and test code target Java 17.
- `java` and `javac` on your `PATH`; set `JAVA_HOME` to the JDK installation if needed.
- Internet access on the first build to download Maven and dependencies. The Maven Wrapper is included, so a separate Maven installation is unnecessary.
- On Ubuntu, the wrapper needs `curl` or `wget`, `unzip`, and `sha256sum`. The Windows wrapper uses PowerShell.

## Build and test

Run commands from the cloned repository. The wrapper pins Maven **3.9.16** and verifies its distribution checksum. Dependency and plugin versions are pinned in `pom.xml`.

Ubuntu:

```sh
./mvnw clean verify
```

Windows (PowerShell or Command Prompt):

```powershell
.\mvnw.cmd clean verify
```

Run tests alone with `./mvnw test` on Ubuntu or `.\mvnw.cmd test` on Windows. The current `CourseDependenciesTest` checks JUnit parameterized tests, Mockito's extension, and Gson integration; simulator behavior tests are planned next.

Application sources are in `src/main/java`, tests are in `src/test/java`, and all generated build output is in the ignored `target/` directory. The sources retain their existing class names and default package while the refactoring proceeds.

## Run

After a successful build, run the same command on Ubuntu or Windows:

```sh
java -jar target/stock-market-simulator.jar
```

Rebuild after source changes. The runnable JAR includes runtime dependencies; JUnit and Mockito are test-only dependencies and are not packaged with the application.

Enter a username and starting balance, then use the numbered menus. Choose an asset by its displayed ID when buying or selling. Enter **0** to go back or exit; end-of-input also exits cleanly. The market advances every 1500 ms independently of navigation. Menus refresh between commands so background updates do not overwrite typed input.

## JavaFX interface

On a desktop with JDK 17+ and a graphical display, run `./mvnw -Pjavafx javafx:run`
(Windows: `.\mvnw.cmd -Pjavafx javafx:run`). The optional profile downloads the
platform-specific JavaFX 17 libraries. Linux desktops need GTK 3.

Create an account, select an instrument, enter a positive quantity and choose
**Buy**. **Sell holding** liquidates the selected owned instrument. The Portfolio
and Notifications tabs share the CLI's services. Closing the window stops its
scheduler and unsubscribes view updates. Data lasts for the current session only.

`./mvnw -Pjavafx clean verify` also runs a headless scene test using Monocle.
The default build and CLI do not require JavaFX or a display.
Desktop build output is isolated in `target/javafx` so switching profiles does
not leave desktop tests or classes in the CLI build.

## Build dependencies

The following versions are retained from the existing build setup:

| Component | Version | Purpose |
| --- | --- | --- |
| Java target | 17 | Application and test bytecode |
| JUnit Jupiter | 6.0.3 | Automated tests |
| Mockito JUnit Jupiter | 5.23.0 | Test doubles and JUnit integration |
| Gson | 2.11.0 | JSON library available for later project work; not used by simulator logic yet |
| Maven Shade Plugin | 3.6.0 | Runnable JAR including runtime libraries |

The JUnit BOM aligns the test platform modules. The wrapper and supporting build plugins also have explicit versions; see `pom.xml` and `.mvn/wrapper/maven-wrapper.properties`.

## IDE setup

Open `pom.xml` as a Maven project and select JDK 17 or newer. Let the IDE import its source roots and dependencies. Local IDE files are ignored by Git.

## Terminal compatibility

- **Windows:** screen clearing uses the built-in `cmd /c cls` command.
- **Ubuntu:** screen clearing uses ANSI escape sequences in a terminal such as GNOME Terminal; no external `clear` command is needed.
- When Java has no interactive console (for example, redirected output or an IDE output pane), screen clearing is skipped. On Ubuntu it is also skipped when `TERM` is unset or `dumb`.
- If the Windows clear command is unavailable, the simulator continues without clearing the screen.

This is still a developing project, so bugs may remain.
