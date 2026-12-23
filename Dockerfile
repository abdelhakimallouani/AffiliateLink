
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre

WORKDIR /app

RUN useradd --system --uid 1001 appuser

COPY --from=build /app/target/*.war app.war

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.war"]
