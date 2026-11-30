
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace

# base image doesnt have uzip, which is require to unzip distribution mentioned in mvn-wrapper.properties
RUN apt-get update && apt-get install -y --no-install-recommends unzip && rm -rf /var/lib/apt/lists/*

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# dependency:go-offline to download all required dependencies without compiling
RUN chmod +x mvnw && ./mvnw dependency:go-offline

COPY src/ src/

RUN ./mvnw package -DskipTests 



FROM eclipse-temurin:21-jre-jammy AS run

WORKDIR /deployments

RUN groupadd -r appuser && useradd -r -g appuser appuser

COPY --from=build --chown=appuser:appuser /workspace/target/quarkus-app/lib/ /deployments/lib/
COPY --from=build --chown=appuser:appuser /workspace/target/quarkus-app/*.jar /deployments/
COPY --from=build --chown=appuser:appuser /workspace/target/quarkus-app/app/ /deployments/app/
COPY --from=build --chown=appuser:appuser /workspace/target/quarkus-app/quarkus/ /deployments/quarkus/

USER appuser
EXPOSE 8080

ENTRYPOINT ["java", "-Dquarkus.http.host=0.0.0.0", "-Djava.util.logging.manager=org.jboss.logmanager.LogManager", "-jar", "/deployments/quarkus-run.jar"]