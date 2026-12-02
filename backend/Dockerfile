FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system gamevault && useradd --system --gid gamevault gamevault
COPY --from=build --chown=gamevault:gamevault /workspace/target/gamevault.jar ./gamevault.jar
USER gamevault
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "gamevault.jar"]
