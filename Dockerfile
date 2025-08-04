## Multi-stage build for the instrument service
# First stage: build the application using Maven
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy pom and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Package the application (skip tests for faster build)
RUN mvn package -DskipTests -B

# Second stage: minimal runtime image
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /app/target/instrument-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]