FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/payment-processor-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
