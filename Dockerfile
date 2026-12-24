FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
RUN echo '<settings><mirrors><mirror><id>google-central</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' > settings.xml
COPY pom.xml .
COPY src ./src
RUN mvn -B -s settings.xml clean package -DskipTests
RUN mvn clean package -DskipTests


FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
