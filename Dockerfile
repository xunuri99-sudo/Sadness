FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY build/libs/SadnessServer-1.0-SNAPSHOT-all.jar /app/server.jar
EXPOSE 8765
ENV PORT=8765
ENTRYPOINT ["java", "-jar", "/app/server.jar"]