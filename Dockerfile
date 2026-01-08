# Use a specific, existing OpenJDK 21 slim image tag based on Debian Bookworm
FROM mcr.microsoft.com/openjdk/jdk:21-azurelinux AS build

WORKDIR /app

# Copy the Gradle build files
COPY build.gradle settings.gradle ./

# Copy source code
COPY src ./src

# Copy the built JAR file from the local build directory to the container
# Make sure to run './gradlew clean build' locally before building the docker image
COPY build/libs/*.jar app.jar

# Command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
