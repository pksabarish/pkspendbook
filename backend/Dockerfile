# pkspendbook — Cloud Run image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S pkspendbook && adduser -S pkspendbook -G pkspendbook
USER pkspendbook
COPY target/pkspendbook-*.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
