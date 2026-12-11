# =====================================================================
# Serveur réseau Apache Derby 10.17 (équivalent du « Java DB » de NetBeans),
# initialisé au premier démarrage avec MobiliteBDD.sql et MobiliteDonnees.sql.
# À construire depuis la racine du projet (voir docker-compose.yml).
# Auteurs : Liutwin / Claude
# =====================================================================
FROM maven:3.9-eclipse-temurin-21 AS jars
WORKDIR /derby
COPY docker/derby/pom.xml .
RUN mvn -q -B dependency:copy-dependencies -DoutputDirectory=/derby/lib

FROM eclipse-temurin:21-jre
ENV DERBY_HOME=/opt/derby \
    DERBY_DATA=/data \
    TZ=Europe/Paris
COPY --from=jars /derby/lib/ /opt/derby/lib/
COPY src/main/resources/sql/ /opt/derby/sql/
COPY docker/derby/demarrer.sh /opt/derby/demarrer.sh
RUN chmod +x /opt/derby/demarrer.sh && mkdir -p /data
VOLUME /data
EXPOSE 1527
HEALTHCHECK --interval=5s --timeout=5s --start-period=20s --retries=12 \
    CMD test -f /data/.initialisee && java -cp "/opt/derby/lib/*" org.apache.derby.drda.NetworkServerControl ping -h localhost -p 1527 || exit 1
ENTRYPOINT ["/opt/derby/demarrer.sh"]
