
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build --chown=spring:spring /app/target/*.war app.war
USER spring
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=5 \
  CMD wget -qO- http://127.0.0.1:8080/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60", "-jar", "app.war"]

# # Stage 2: Runtime
# FROM eclipse-temurin:17-jre

# WORKDIR /app

# RUN useradd --system --uid 1001 appuser

# COPY --from=build /app/target/*.war app.war

# USER appuser

# EXPOSE 8080

# ENTRYPOINT ["java", "-jar", "app.war"]
