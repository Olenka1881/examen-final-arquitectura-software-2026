FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S soporte && adduser -S soporte -G soporte
WORKDIR /app
COPY --from=build /app/target/soporte-1.0.0.jar app.jar
USER soporte
EXPOSE 8080
ENTRYPOINT ["java","-Xms64m","-Xmx256m","-XX:MaxMetaspaceSize=160m","-jar","app.jar"]
