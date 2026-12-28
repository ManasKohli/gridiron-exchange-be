FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY build/libs/matching-engine.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
