# ========== Dockerfile for gateway (Reactive) ==========
# Build context = repo root
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY pom.xml .
COPY platform platform
COPY apps apps
RUN mvn -B -ntp clean package -pl apps/gateway -am -DskipTests -Dmaven.javadoc.skip=true

# Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN adduser --disabled-password --gecos "" appuser && chown -R appuser /app
USER appuser
COPY --from=builder /workspace/apps/gateway/target/gateway.jar /app/gateway.jar

# Gateway MUST use Netty pooled allocator for reactive!
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -Dio.netty.allocator.type=pooled -Dio.netty.maxDirectMemory=256m"

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java  -jar /app/gateway.jar"]
