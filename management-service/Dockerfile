# an official OpenJDK runtime as a parent image
FROM openjdk:21-jdk-slim

# Set the working directory in the container
WORKDIR /app

# Copy the fat JAR created by Gradle.
COPY build/libs/management-service-all-1.0-SNAPSHOT.jar app.jar

# Expose the port the application runs on (as defined in config.properties: 9090)
EXPOSE 9090

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]