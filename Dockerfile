# Stage 1: Build the application
FROM maven:3.9.5-eclipse-temurin-21 As builder

# Set work directory
WORKDIR /app
COPY pom.xml ./
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests -X

# Stage 2: Create the final image
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the jar file from the build stage
COPY --from=builder /app/target/email-service-0.0.1-SNAPSHOT.jar email-service.jar

EXPOSE 8080
CMD ["java", "-jar", "email-service.jar"]
