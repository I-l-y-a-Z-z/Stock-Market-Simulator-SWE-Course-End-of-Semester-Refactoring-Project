FROM maven:3.9.16-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml ./
COPY src/main ./src/main
COPY src/test ./src/test
RUN mvn --batch-mode --no-transfer-progress clean verify

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /build/target/stock-market-simulator.jar /app/simulator.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/simulator.jar"]
CMD ["--demo"]
