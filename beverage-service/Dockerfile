# an official OpenJDK runtime as a parent image
FROM openjdk:21-jdk-slim

# Set the working directory in the container
WORKDIR /app

# Copy the fat JAR created by Gradle.
COPY build/libs/beverage-service-all-1.0-SNAPSHOT.jar app.jar

# Expose the port the application runs on (as defined in config.properties: 8080)
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]