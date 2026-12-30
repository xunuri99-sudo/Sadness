FROM gradle:8-jdk21 AS builder
WORKDIR /app
COPY . .
RUN gradle fatJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/SadnessServer-1.0-SNAPSHOT-all.jar /app/server.jar
EXPOSE 8080
ENV PORT=8080
CMD ["java", "-jar", "/app/server.jar"]
