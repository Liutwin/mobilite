# =====================================================================
# Image de l'application MobiliteServiceREST (Spring Boot 4, JDK 21)
# Construction en deux étapes : compilation Maven, puis image d'exécution légère (JRE).
#   docker build -t mobilite-service .
# Pour lancer aussi les tests pendant la construction :
#   docker build --build-arg OPTIONS_MAVEN="" -t mobilite-service .
# Auteurs : Liutwin / Claude
# =====================================================================

# ---- Étape 1 : compilation ----
FROM maven:3.9-eclipse-temurin-21 AS construction
WORKDIR /src
# Dépendances d'abord : cette couche reste en cache tant que pom.xml ne change pas
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
ARG OPTIONS_MAVEN=-DskipTests
RUN mvn -q -B package ${OPTIONS_MAVEN}

# ---- Étape 2 : exécution ----
FROM eclipse-temurin:21-jre
# Fuseau du réseau (journaux lisibles ; les règles métier utilisent déjà Europe/Paris)
ENV TZ=Europe/Paris
RUN groupadd --system mobilite && useradd --system --gid mobilite mobilite
WORKDIR /app
COPY --from=construction /src/target/MobiliteServiceREST-2.0.0.jar app.jar
USER mobilite
EXPOSE 8080
# L'URL de la base se règle par variable d'environnement, ex. :
#   SPRING_DATASOURCE_URL=jdbc:derby://derby:1527/mobiliteBDD
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
