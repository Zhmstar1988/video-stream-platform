# ========== Dockerfile for community ==========
# Build context = repo root (CRITICAL for multi-module Maven build)
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /workspace

# Copy root pom + common modules first (layer cache)
COPY pom.xml .
COPY platform platform
COPY apps apps

# Build ONLY this service + auto-include dependencies (-am flag)
RUN mvn -B -ntp clean package -pl apps/community -am -DskipTests -Dmaven.javadoc.skip=true

# Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app

# Security: non-root user
RUN adduser --disabled-password --gecos "" appuser && chown -R appuser /app
USER appuser

# Copy jar
COPY --from=builder /workspace/apps/community/target/community.jar /app/app.jar

# JVM settings
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/dump"

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java  -jar /app/app.jar"]
