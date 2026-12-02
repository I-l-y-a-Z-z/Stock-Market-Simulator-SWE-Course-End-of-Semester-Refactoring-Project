# Headless container

The image packages the console simulator and its finite deterministic demo. It
does not run the JavaFX desktop or expose a network service. The build stage uses
the same pinned Maven version as the wrapper; the runtime needs only Java 17 and
runs under numeric non-root user 10001. Each run starts a new in-memory session.

```sh
docker build -t stock-market-simulator .
docker run --rm stock-market-simulator
docker run --rm -it stock-market-simulator --cli
```

The default demo prints a dividend payment, a sale and the final cash/tick state,
then exits. For CLI mode, an interactive terminal allows account/menu input.
No persistence volume, credentials, external API, exposed port or display server
is required. `.dockerignore` sends only the POM and headless source/test trees;
the private journal, Git history, local binaries and desktop sources stay out.

The GitHub workflow includes image build and demo execution on Ubuntu. Docker is
unavailable in the current local verification environment, so only Dockerfile
review, build-input checks and the equivalent packaged-JAR demo were executed
locally. A successful Docker build is not claimed until that job or a local engine
actually runs. The base image tags receive maintenance updates; immutable image
digests would be needed for byte-for-byte container reproducibility.
