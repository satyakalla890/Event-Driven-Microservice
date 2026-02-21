FROM maven:3.9.6-eclipse-temurin-17
WORKDIR /app
COPY pom.xml ./
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "target/event-driven-0.0.1-SNAPSHOT.jar"]
