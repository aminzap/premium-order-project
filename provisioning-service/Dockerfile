# Stage 1: Build the application using Maven with Java 21
FROM maven:3.9-eclipse-temurin-21 AS build

# Set the working directory to the root of the project
WORKDIR /app

# Copy the entire project context into the container
COPY . .

# Run 'mvn install' from the root directory.
# This builds ALL modules and makes them available.
RUN mvn clean install -DskipTests

# Stage 2: Create the final, lightweight runtime image with Java 21
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the already-built JAR from the provisioning-service's target folder
COPY --from=build /app/provisioning-service/target/*.jar app.jar

# Expose the correct port for this service
EXPOSE 8085

# The command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]