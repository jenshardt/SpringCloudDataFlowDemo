FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/fulfillment-processor-*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
