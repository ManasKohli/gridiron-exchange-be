FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY build/libs/market-data-service.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
