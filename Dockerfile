# syntax=docker/dockerfile:1.7
# ───────────────────────── build ─────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src

COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline -DskipTests || true

COPY src ./src
RUN mvn -B -ntp -DskipTests package

# ───────────────────────── runtime ───────────────────────
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

RUN useradd -r -u 10001 -g root app
COPY --from=build --chown=app:root /src/target/*.jar /app/app.jar

USER app
EXPOSE 8088
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget -qO- http://localhost:8088/actuator/health/liveness || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
