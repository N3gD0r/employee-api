FROM maven:3.10.2-eclipse-temurin-17-alpine AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
LABEL authors="N3gD0r"
WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar
ARG PROFILE=prod
ENV SPRING_PROFILES_ACTIVE=${PROFILE}
ENTRYPOINT ["java", "-jar", "app.jar"]