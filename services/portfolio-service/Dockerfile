FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY build/libs/portfolio-service.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
