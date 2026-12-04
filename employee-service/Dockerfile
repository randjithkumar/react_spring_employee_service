
# ==================================
# Stage 1: Maven build
# ==================================

FROM maven:3.9.11-eclipse-temurin-21 AS builder

WORKDIR /app

COPY pom.xml .

RUN mvn -B dependency:go-offline

COPY src ./src

RUN mvn -B clean package -DskipTests \
    && cp target/*.jar /app/application.jar


# ==================================
# Stage 2: Java runtime
# ==================================

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S spring \
    && adduser -S spring -G spring

COPY --from=builder \
    /app/application.jar \
    /app/application.jar

RUN chown spring:spring /app/application.jar

USER spring:spring

EXPOSE 8080

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0"

HEALTHCHECK --interval=30s --timeout=5s \
    --start-period=60s --retries=3 \
    CMD wget -q -O /dev/null \
    http://127.0.0.1:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/application.jar"]