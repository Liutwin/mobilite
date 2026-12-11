# MobiliteServiceREST – version Spring Boot

Service RESTful de mobilité urbaine (M2 ILIADE, UBO), migré de Java EE 7 (GlassFish, JAX-RS, EJB, JPA)
vers **Spring Boot 4.1** (Spring MVC, Spring Data JPA, Hibernate 7, Jakarta EE 11) sur **JDK 21**.

Auteurs : Liutwin / Claude

## Fonctionnalités migrées

| Domaine | Ressource |
|---|---|
| trafic.1 | `GET /ligne/trafic?mode=&code=&etat=` (JSON ou XML) |
| espace.1 | `POST /espace/inscription`, `GET` et `PUT /espace/profil` (HTTP Basic) |
| titres.2 | `POST /portefeuille/titres`, `GET /portefeuille/titres/{id}` |
| horaire.3 | `GET /horaire/lignes/{ligneId}?date=&typeJour=&sens=&arret=` |
| itinéraire.2 | `GET /itineraire?depart=&arrivee=&date=&heure=&type=` |
| CRUD généré | `/arret`, `/ligne`, `/course`, `/jourferie`, `/titre`, `/typetitre`, `/utilisateur`, `/lignearret` |

Racine : `http://localhost:8080/MobiliteServiceREST/webresources` (identique à GlassFish : la suite SoapUI
et le client lourd fonctionnent sans modification).

## Démarrage rapide

1. Démarrer Java DB (Derby) avec la base `mobiliteBDD` (utilisateur et mot de passe `mobilite`),
   créée par `src/main/resources/sql/MobiliteBDD.sql` puis `MobiliteDonnees.sql`.
2. `mvn spring-boot:run` (ou *Run As > Spring Boot App* dans Eclipse Spring Tools).

## Tests

`mvn clean verify` lance les tests unitaires, d'intégration (scénarios SoapUI rejoués avec MockMvc) et SQL
sur une base Derby **en mémoire** (aucune base externe nécessaire), puis contrôle la couverture
(≥ 80 % des lignes des paquetages `services` et `web`). Rapport : `target/site/jacoco/index.html`.

## Docker

`docker compose up --build` démarre deux conteneurs : Derby (initialisé avec les scripts) et l'application.
Détails dans le document `docs/Migration-SpringBoot.docx`.

## Client lourd

`java -cp target/classes fr.ubo.mobilite.client.ClientTrafic [racineREST]` (application démarrée).
