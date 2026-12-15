# syntax=docker/dockerfile:1

# ---- Compilación ----
FROM docker.io/library/maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
# Las pruebas necesitan PostgreSQL (papertory_test): se ejecutan fuera de la imagen.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q package -DskipTests && cp target/*.jar app.jar
# Capas de Spring Boot: las dependencias cambian poco y quedan en capas cacheables.
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

# ---- Ejecución ----
FROM docker.io/library/eclipse-temurin:21-jre
RUN groupadd --system papertory && useradd --system --gid papertory --no-create-home papertory
WORKDIR /app
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./
USER papertory
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
