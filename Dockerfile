FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY settings.xml pom.xml ./
RUN mvn -B -s settings.xml dependency:go-offline
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn -B -s settings.xml clean package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]