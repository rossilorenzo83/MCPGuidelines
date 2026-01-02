# Build stage
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Copy pom.xml first for dependency caching
COPY pom.xml .

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src src

# Build the application
RUN mvn package -DskipTests -q

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the built JAR
COPY --from=builder /app/target/mcp-guidelines-server-1.0-SNAPSHOT.jar app.jar

# MCP servers use STDIO, so we just run the JAR
# No ports needed - communication is via stdin/stdout
ENTRYPOINT ["java", "-jar", "app.jar"]
