# Stage 1: Build the executable JAR using Maven & Eclipse Temurin JDK 21
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Copy pom.xml first and download dependencies (leverages Docker layer caching)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build the application JAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Lightweight Alpine JRE Runtime Image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create a non-root user for container security best practices
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy the compiled JAR from Stage 1
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080

# Health check using Spring Boot Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]