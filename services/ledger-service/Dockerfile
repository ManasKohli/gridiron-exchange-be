FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY build/libs/ledger-service.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
