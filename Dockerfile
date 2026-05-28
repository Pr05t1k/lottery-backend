FROM eclipse-temurin:17-jdk-slim
WORKDIR /app
COPY target/lottery-backend-1.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]