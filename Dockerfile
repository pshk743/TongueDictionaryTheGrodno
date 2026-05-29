FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY culture-api/pom.xml culture-api/pom.xml
COPY culture-service/pom.xml culture-service/pom.xml
COPY culture-api/src culture-api/src
COPY culture-service/src culture-service/src
RUN mvn -q -pl culture-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/culture-service/target/culture-service-*.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "app.jar"]
