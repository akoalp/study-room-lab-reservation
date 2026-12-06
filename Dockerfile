FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
RUN mvn -B verify
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/reservation.jar .
ENV RESERVATION_FILE=/data/reservations.tsv
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "reservation.jar"]
