#!/bin/sh
# Démarre le serveur réseau Derby et, au premier lancement, crée la base mobiliteBDD
# (utilisateur mobilite, donc schéma MOBILITE) puis exécute les scripts du projet.
set -e
CP="${DERBY_HOME}/lib/*"
OPTIONS="-Dderby.system.home=${DERBY_DATA} -Dderby.ui.codeset=UTF-8"

java ${OPTIONS} -cp "${CP}" org.apache.derby.drda.NetworkServerControl start -h 0.0.0.0 -p 1527 &
SERVEUR=$!

# Attente du serveur (60 s maximum)
i=0
until java -cp "${CP}" org.apache.derby.drda.NetworkServerControl ping -h localhost -p 1527 >/dev/null 2>&1; do
    i=$((i + 1))
    if [ "$i" -ge 60 ]; then echo "Derby ne répond pas" >&2; exit 1; fi
    sleep 1
done

if [ ! -f "${DERBY_DATA}/.initialisee" ]; then
    echo "Première exécution : création de mobiliteBDD et chargement des données"
    cat > /tmp/init.sql <<SQL
connect 'jdbc:derby://localhost:1527/mobiliteBDD;create=true;user=mobilite;password=mobilite';
run '${DERBY_HOME}/sql/MobiliteBDD.sql';
run '${DERBY_HOME}/sql/MobiliteDonnees.sql';
exit;
SQL
    java ${OPTIONS} -cp "${CP}" org.apache.derby.tools.ij /tmp/init.sql
    touch "${DERBY_DATA}/.initialisee"
    echo "Base mobiliteBDD prête"
fi

wait "${SERVEUR}"
