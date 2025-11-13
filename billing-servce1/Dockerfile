# ===== Stage 1: Build the application =====
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# ===== Stage 2: Run the application =====
FROM eclipse-temurin:21-jdk AS runner
WORKDIR /app

# Copy JAR from the builder stage
COPY --from=builder /app/target/*.jar ./app.jar

EXPOSE 4001
EXPOSE 9001

ENTRYPOINT ["java", "-jar","app.jar"]