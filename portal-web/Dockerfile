FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline
COPY src src
RUN ./mvnw -B clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S mototaller && adduser -S mototaller -G mototaller
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN chown mototaller:mototaller app.jar
USER mototaller
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
