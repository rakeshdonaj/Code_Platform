# Build stage
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Build the application (skipping tests for faster build)
RUN mvn clean package -DskipTests

# Run stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/codejudge-0.0.1-SNAPSHOT.jar app.jar

# Install JDK in alpine to get javac and java which are required by ProcessBuilder in CodeExecutionEngine
RUN apk add --no-cache openjdk21

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
