FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/order-sink-*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
