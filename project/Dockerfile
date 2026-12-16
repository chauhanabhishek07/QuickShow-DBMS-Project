# Stage 1: Build executable JAR with JDK 25
FROM maven:3.9-eclipse-temurin-25-alpine AS build
WORKDIR /app

# Cache dependencies before copying source code
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Minimal JRE 25 runtime
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Align JVM timezone with MySQL (Asia/Kolkata)
RUN apk add --no-cache tzdata
ENV TZ=Asia/Kolkata

COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]