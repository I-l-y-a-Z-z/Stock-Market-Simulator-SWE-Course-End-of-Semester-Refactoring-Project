# Stock Market Simulator

## Project scope

An educational Java stock-market simulator for Windows, macOS and Linux, with a
console interface and an optional JavaFX desktop interface. It uses virtual cash
and simulated prices for 24 instruments across six categories.

Users can create an account, buy instruments, sell whole holdings, view their
portfolio and receive dividend notifications. Sessions are stored in memory and
start fresh when the application is restarted.

## How to run

Install **JDK 17 or newer** and make sure `java` and `javac` are on your `PATH`.
The Maven Wrapper downloads Maven and dependencies on the first build, so an
internet connection is needed. Run the commands below from the project folder.

### Windows

In PowerShell or Command Prompt:

```powershell
.\mvnw.cmd clean package
java -jar target/stock-market-simulator.jar
```

### Linux and macOS

```sh
chmod +x mvnw
./mvnw clean package
java -jar target/stock-market-simulator.jar
```

The Linux/macOS wrapper needs `curl` or `wget`, `unzip` and `sha256sum` or
`shasum`. The Windows wrapper uses PowerShell.

### JavaFX desktop

Linux needs GTK 3 for the desktop interface.

Windows:

```powershell
.\mvnw.cmd -Pjavafx compile javafx:run
```

Linux and macOS:

```sh
./mvnw -Pjavafx compile javafx:run
```

### Docker

With Docker installed and running:

```sh
docker build -t stock-market-simulator .
docker run --rm stock-market-simulator
```

The default container runs a finite demo and exits. For the interactive console:

```sh
docker run --rm -it stock-market-simulator --cli
```
