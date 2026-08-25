# syntax=docker/dockerfile:1

# ---------- Etapa 1: build ----------
# Compila y empaqueta el fat-jar con Maven sobre JDK 21.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Primero solo el pom: si no cambian las dependencias, esta capa se cachea entre builds.
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Ahora el codigo. Los tests de integracion necesitan Docker (Testcontainers) y no pueden
# correr dentro del build de la imagen: la CI ya los ejecuta con `mvn clean verify`.
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Etapa 2: runtime ----------
# Solo el JRE: la imagen final no lleva Maven ni el JDK completo.
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Usuario sin privilegios: el proceso nunca corre como root.
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

# Un unico artefacto, renombrado para no acoplar el ENTRYPOINT a la version.
COPY --from=build /build/target/*.jar app.jar

# Documental: Render enruta al puerto que anuncia el proceso via la variable PORT,
# que application.yml lee (server.port=${PORT:8080}).
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
